package com.example.foodmapvn.data.firebase

import android.net.Uri
import com.example.foodmapvn.data.cloudinary.CloudinaryImageUploader
import com.google.firebase.firestore.FirebaseFirestore
import java.text.Normalizer

/**
 * CÔNG CỤ DEBUG – gắn ẢNH MINH HOẠ cho đặc sản và quán ở TP. Hồ Chí Minh.
 *
 * Ảnh lấy từ Wikimedia Commons (giấy phép tự do: CC BY / CC BY-SA / public domain), tải về trong máy
 * rồi đưa lên Cloudinary của nhóm. Đây là ảnh minh hoạ món ăn nói chung, KHÔNG phải ảnh thật của quán;
 * báo cáo cần ghi rõ "ảnh minh hoạ, nguồn Wikimedia Commons".
 *
 * Ghi vào Firestore (cần tài khoản Admin):
 * - dishes/{id}: imageUrl + photos (ảnh chung của đặc sản, tra theo tên món)
 * - places/{id}: photos = [ảnh món chính của quán], menu[].photos = ảnh của từng món quán bán
 * Quán cùng món được xoay vòng các ảnh khác nhau để danh sách không giống hệt nhau.
 */
class HcmIllustrationPhotos(
    private val db: FirebaseFirestore,
    private val uploader: CloudinaryImageUploader,
) {
    /** Từ khoá (tên món không dấu, ở đầu tên) -> tên file trên Wikimedia Commons. */
    private val sources: List<Pair<String, List<String>>> = listOf(
        "com tam" to listOf(
            "Cơm tấm SG lề đường (cơm sườn, miếng sườn nướng mật ong) ng30th7n2022 (3).jpg",
            "Cơm Tấm, Da Nang, Vietnam.jpg",
            "Cơm tấm sườn bì chả.jpg",
            "Cơm tấm bì chả.jpg",
        ),
        "hu tieu" to listOf(
            "Hủ tiếu Nam Vang Sài Gòn.jpg",
            "Hủ tiếu Nam Vang.jpg",
            "Hu Tieu Nam Vang.jpg",
            "Hủ tiếu Nam vang giò.jpg",
        ),
        "banh mi" to listOf(
            "Bánh mì đặc trưng Sàigòn.JPG",
            "Bánh mì.jpg",
            "Bánh mì chả cá SG ng11th10n2022 (1).jpg",
            "Bánh mì Việt Anh, Thành phố Hồ Chí Minh.jpg",
        ),
        "banh khot" to listOf(
            "Bánh khọt trên khuôn.jpg",
            "Brodard - Banh khot.jpg",
            "Bánh khọt by Baoothersks.jpg",
        ),
        "bo bia" to listOf(
            "Bò bía.jpg",
            "Bo Bia Jicama Rolls.jpg",
        ),
        "banh canh" to listOf(
            "Bánh canh cua.jpg",
            "Bánh Canh Cua.jpg",
            "Banhcanhcua.jpg",
        ),
        "pha lau" to listOf(
            "Phá lấu as served in Vietnam.jpeg",
        ),
        "oc" to listOf(
            "Ốc bươu nướng tiêu Cần Thơ.jpg",
            "Oc nui Tay Ninh.jpg",
        ),
    )

    private val uploaded = mutableMapOf<String, String?>()

    /** Ảnh Cloudinary của món theo từ khoá; ảnh tải lỗi thì bỏ qua. */
    private suspend fun imagesFor(key: String, onProgress: (String) -> Unit): List<String> {
        val files = sources.firstOrNull { it.first == key }?.second.orEmpty()
        return files.mapNotNull { file ->
            uploaded.getOrPut(file) {
                onProgress("Đang tải ảnh: $file")
                val url = "https://commons.wikimedia.org/wiki/Special:FilePath/${Uri.encode(file)}?width=1200"
                uploader.uploadFromUrl(url).getOrNull()
            }
        }
    }

    /** Tìm từ khoá của món theo tên ("Cơm tấm Sài Gòn" -> "com tam"). */
    private fun keyOf(dishName: String): String? {
        val f = fold(dishName)
        return sources.map { it.first }.firstOrNull { key -> f == key || f.startsWith("$key ") }
    }

    /** Chạy toàn bộ; trả về câu tóm tắt. */
    suspend fun attachAll(onProgress: (String) -> Unit): Result<String> = runCatching {
        val regionId = REGION_ID
        val dishDocs = db.collection(FirestorePaths.DISHES).whereEqualTo("regionId", regionId).get().awaitTask().documents
        val dishNames = dishDocs.associate { it.id to (it.getString("name") ?: it.id) }
        val dishKey = dishNames.mapValues { (_, name) -> keyOf(name) }

        // 1) Ảnh chung của đặc sản
        var dishCount = 0
        val skippedDishes = mutableListOf<String>()
        for (d in dishDocs) {
            val key = dishKey[d.id]
            val images = key?.let { imagesFor(it, onProgress) }.orEmpty()
            if (images.isEmpty()) { skippedDishes += dishNames[d.id].orEmpty(); continue }
            d.reference.update(mapOf("imageUrl" to images.first(), "photos" to images.take(5))).awaitTask()
            dishCount++
        }

        // 2) Ảnh quán = ảnh món chính; ảnh từng món trong menu của quán
        val places = db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", regionId).get().awaitTask().documents
            .sortedBy { it.id }
        val turn = mutableMapOf<String, Int>()   // xoay vòng ảnh theo từng món
        var placeCount = 0
        for (p in places) {
            onProgress("Đang gắn ảnh quán: ${p.getString("name").orEmpty()}")
            val dishIds = (p.get("dishIds") as? List<*>).orEmpty().mapNotNull { it as? String }
            val chosen = mutableMapOf<String, String>()
            for (id in dishIds) {
                val key = dishKey[id] ?: keyOf(id.replace('-', ' ')) ?: continue
                val images = imagesFor(key, onProgress)
                if (images.isEmpty()) continue
                val i = turn.getOrDefault(key, 0)
                turn[key] = i + 1
                chosen[id] = images[i % images.size]
            }
            val main = dishIds.firstOrNull { it in chosen }?.let { chosen.getValue(it) } ?: continue
            @Suppress("UNCHECKED_CAST")
            val oldMenu = (p.get("menu") as? List<*>).orEmpty().mapNotNull { it as? Map<String, Any?> }
            val menu = buildList {
                for (id in dishIds) {
                    val base = oldMenu.firstOrNull { it["dishId"] == id }
                        ?: mapOf("dishId" to id, "name" to (dishNames[id] ?: id))
                    add(chosen[id]?.let { base + ("photos" to listOf(it)) } ?: base)
                }
                // Mục menu không còn trong dishIds: giữ nguyên
                addAll(oldMenu.filter { it["dishId"] !in dishIds })
            }
            p.reference.update(mapOf("photos" to listOf(main), "menu" to menu)).awaitTask()
            placeCount++
        }
        buildString {
            append("Đã gắn ảnh minh hoạ cho $dishCount đặc sản và $placeCount quán ở TP.HCM")
            if (skippedDishes.isNotEmpty()) append(". Chưa có ảnh: ${skippedDishes.joinToString()}")
        }
    }

    private fun fold(text: String): String =
        Normalizer.normalize(text.lowercase().replace('đ', 'd'), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()

    companion object {
        const val REGION_ID = "ho-chi-minh"
    }
}
