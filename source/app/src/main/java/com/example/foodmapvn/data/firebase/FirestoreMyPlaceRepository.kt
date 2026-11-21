package com.example.foodmapvn.data.firebase

import com.example.foodmapvn.data.firebase.mapper.toAppeal
import com.example.foodmapvn.data.model.DishDraft
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.MyPlace
import com.example.foodmapvn.data.model.MyPlaceDish
import com.example.foodmapvn.data.repository.MyPlaceRepository
import com.example.foodmapvn.domain.Slugs
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

/**
 * Quán của chủ doanh nghiệp: places.suggestedBy == uid (gán khi Admin duyệt đề xuất).
 * Rules (firestore.rules > match /places): chủ quán sửa thông tin hiển thị (tên, địa chỉ, vị trí, loại món, ảnh,
 * món + giá, giờ mở cửa), không sửa uy tín / trạng thái.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreMyPlaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
) : MyPlaceRepository {

    private fun place(id: String) = db.collection(FirestorePaths.PLACES).document(id)

    private suspend fun <T> attempt(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val msg = when {
            e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Không có quyền sửa quán (cần doanh nghiệp đã xác minh, đúng chủ quán, và Rules mới đã Publish)"
            e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.UNAVAILABLE -> "Không có kết nối mạng"
            else -> e.message ?: "Đã có lỗi xảy ra"
        }
        Result.failure(Exception(msg, e))
    }

    override fun getMyPlaces(): Flow<List<MyPlace>> = auth.uidFlow().flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList())
        else kotlinx.coroutines.flow.combine(
            db.collection(FirestorePaths.PLACES).whereEqualTo("suggestedBy", uid).asFlow("quán của bạn"),
            db.collection(FirestorePaths.APPEALS).whereEqualTo("ownerId", uid).asFlow("kháng cáo")
                .map { s -> s.documents.mapNotNull { it.toAppeal() } }
                // Rules chưa Publish / lỗi đọc -> vẫn hiện quán, chỉ thiếu kháng cáo
                .onStart { emit(emptyList()) }
                .catch { emit(emptyList()) },
        ) { snap, appeals ->
            snap.documents.map { d ->
                toMyPlace(d).copy(appeal = appeals.filter { it.placeId == d.id }.maxByOrNull { it.createdAtMillis ?: Long.MAX_VALUE })
            }.sortedBy { it.name }
        }
    }

    override suspend fun sendAppeal(place: MyPlace, message: String): Result<Unit> = attempt {
        val uid = auth.currentUser?.uid ?: error("Bạn cần đăng nhập")
        val text = message.trim()
        require(text.length >= 10) { "Nội dung kháng cáo cần ít nhất 10 ký tự" }
        require(text.length <= 1000) { "Nội dung kháng cáo tối đa 1000 ký tự" }
        require(place.status != "active") { "Quán đang hoạt động, không cần kháng cáo" }
        require(place.appeal?.status != com.example.foodmapvn.data.model.AppealStatus.PENDING) { "Bạn đã gửi kháng cáo, đang chờ Admin xử lý" }
        val name = runCatching { db.collection(FirestorePaths.USERS).document(uid).get().awaitTask().getString("name") }.getOrNull()
        db.collection(FirestorePaths.APPEALS).document().set(
            buildMap<String, Any> {
                put("placeId", place.id); put("placeName", place.name); put("regionId", place.regionId)
                put("ownerId", uid); put("ownerName", name ?: "Chủ quán")
                put("placeStatus", place.status)
                place.statusReason?.let { put("statusReason", it) }
                put("message", text); put("status", "pending")
                put("createdAt", FieldValue.serverTimestamp())
            },
        ).awaitTask()
        Unit
    }

    private fun DocumentSnapshot.toDraft(): DishDraft = DishDraft(
        name = getString("name") ?: id,
        photos = (get("photos") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty().ifEmpty { listOfNotNull(getString("imageUrl")) },
        description = getString("description"),
        tips = (get("tips") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty(),
        bestTime = getString("bestTime"),
        unit = getString("unit") ?: "tô",
        category = getString("category"),
        art = getString("art") ?: "BUN_BO",
    )

    private suspend fun toMyPlace(d: DocumentSnapshot): MyPlace {
        val uid = auth.currentUser?.uid
        val dishIds = (d.get("dishIds") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()
        val menu = (d.get("menu") as? List<*>)?.mapNotNull { it as? Map<*, *> }.orEmpty()
        val minPrices = (d.get("minPriceByDish") as? Map<*, *>).orEmpty()
        val dishes = dishIds.map { id ->
            val dish = runCatching { db.collection(FirestorePaths.DISHES).document(id).get().awaitTask() }.getOrNull()
            val item = menu.firstOrNull { it["dishId"] == id }
            val pending = dish?.getString("status") == "hidden"
            val rejected = pending && dish?.getString("reviewStatus") == "rejected"
            MyPlaceDish(
                id = id,
                // Tên món tại quán (menu[].name) trước, không có thì tên đặc sản
                name = (item?.get("name") as? String)?.takeIf { it.isNotBlank() } ?: dish?.getString("name") ?: id,
                price = (item?.get("price") as? Number)?.toLong() ?: (minPrices[id] as? Number)?.toLong(),
                pending = pending,
                editable = pending && dish?.getString("createdBy") == uid,
                info = dish?.takeIf { it.exists() }?.toDraft() ?: DishDraft(item?.get("name")?.toString() ?: id),
                placePhotos = (item?.get("photos") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty(),
                rejectReason = if (rejected) dish?.getString("rejectReason") ?: "Không rõ lý do" else null,
                menuDescription = item?.get("description") as? String,
                menuBestTime = item?.get("bestTime") as? String,
                menuTips = (item?.get("tips") as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            )
        }
        val g = d.getGeoPoint("location")
        return MyPlace(
            id = d.id,
            name = d.getString("name") ?: "",
            address = d.getString("address") ?: "",
            regionId = d.getString("regionId") ?: "",
            status = d.getString("status") ?: "active",
            trustScore = (d.getLong("trustScore") ?: 0L).toInt(),
            ratingAvg = d.getDouble("ratingAvg") ?: 0.0,
            reviewCount = (d.getLong("reviewCount") ?: 0L).toInt(),
            checkInCount = (d.getLong("checkInCount") ?: 0L).toInt(),
            isVerified = d.getBoolean("isVerified") ?: false,
            priceWarning = d.getBoolean("priceWarning") ?: false,
            openTime = d.getString("openTime"),
            closeTime = d.getString("closeTime"),
            photos = (d.get("photos") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty(),
            category = d.getString("category"),
            dishes = dishes,
            location = g?.let { LatLng(it.latitude, it.longitude) },
            description = d.getString("description"),
            statusReason = d.getString("statusReason"),
        )
    }

    /** Một dòng thực đơn của quán: món, giá tại quán, ảnh món chụp tại quán. */
    private data class MenuItem(
        val id: String, val name: String, val price: Long?, val photos: List<String>,
        val description: String? = null, val bestTime: String? = null, val tips: List<String> = emptyList(),
    )

    /** Ghi lại menu + minPriceByDish (giá "từ …đ" người dùng thấy ở Chi tiết quán / Chi tiết đặc sản). */
    private fun priceFields(items: List<MenuItem>): Map<String, Any> = mapOf(
        "menu" to items.map { m ->
            buildMap<String, Any> {
                put("dishId", m.id); put("name", m.name)
                m.price?.let { put("price", it) }
                if (m.photos.isNotEmpty()) put("photos", m.photos.take(MyPlaceRepository.MAX_DISH_PHOTOS))
                m.description?.takeIf { it.isNotBlank() }?.let { put("description", it) }
                m.bestTime?.takeIf { it.isNotBlank() }?.let { put("bestTime", it) }
                if (m.tips.isNotEmpty()) put("tips", m.tips)
            }
        },
        "minPriceByDish" to items.filter { it.price != null }.associate { it.id to it.price!! },
    )

    private fun MyPlace.priceItems() = dishes.map {
        MenuItem(it.id, it.name, it.price, it.placePhotos, it.menuDescription, it.menuBestTime, it.menuTips)
    }

    private fun requirePhotos(photos: List<String>) = require(
        photos.size in MyPlaceRepository.MIN_DISH_PHOTOS..MyPlaceRepository.MAX_DISH_PHOTOS,
    ) { "Món cần từ ${MyPlaceRepository.MIN_DISH_PHOTOS} đến ${MyPlaceRepository.MAX_DISH_PHOTOS} ảnh" }

    override suspend fun updateInfo(
        placeId: String, name: String, address: String, location: LatLng?, category: String?, description: String?,
    ): Result<Unit> = attempt {
        require(name.trim().length >= 2) { "Tên quán cần ít nhất 2 ký tự" }
        require(address.isNotBlank()) { "Cần nhập địa chỉ" }
        if (location != null) {
            val regionId = place(placeId).get().awaitTask().getString("regionId") ?: ""
            placeTooClose(db, regionId, location, excludePlaceId = placeId)?.let { error(it) }
        }
        val data = mutableMapOf<String, Any>("name" to name.trim(), "address" to address.trim())
        description?.let { data["description"] = it.trim().takeIf(String::isNotEmpty)?.take(1000) ?: FieldValue.delete() }
        location?.let { data["location"] = GeoPoint(it.latitude, it.longitude) }
        category?.let { data["category"] = it }
        place(placeId).update(data).awaitTask()
        Unit
    }

    override suspend fun updatePhotos(placeId: String, photos: List<String>): Result<Unit> = attempt {
        require(photos.size in MyPlaceRepository.MIN_PHOTOS..MyPlaceRepository.MAX_PHOTOS) {
            "Quán cần từ ${MyPlaceRepository.MIN_PHOTOS} đến ${MyPlaceRepository.MAX_PHOTOS} ảnh"
        }
        place(placeId).update("photos", photos).awaitTask()
        Unit
    }

    override suspend fun updateHours(placeId: String, openTime: String?, closeTime: String?): Result<Unit> = attempt {
        require(openTime.isNullOrBlank() == closeTime.isNullOrBlank()) { "Chọn đủ giờ mở và giờ đóng cửa" }
        place(placeId).update(
            mapOf(
                "openTime" to (openTime?.takeIf { it.isNotBlank() } ?: FieldValue.delete()),
                "closeTime" to (closeTime?.takeIf { it.isNotBlank() } ?: FieldValue.delete()),
            ),
        ).awaitTask()
        Unit
    }

    /** Trường của dishes/{id} theo firestore.rules > isValidDish. */
    private fun dishData(place: MyPlace, draft: DishDraft, uid: String): Map<String, Any> = buildMap {
        put("regionId", place.regionId)
        put("name", draft.name.trim())
        put("unit", draft.unit.takeIf { it in setOf("tô", "cốc", "đĩa", "phần") } ?: "tô")
        put("verifiedPlaceCount", 0)
        put("status", "hidden")
        put("createdBy", uid)
        // Gửi (lại) cho Admin duyệt; set() ghi đè nên lý do từ chối cũ tự mất
        put("reviewStatus", "pending")
        put("createdAt", com.google.firebase.firestore.FieldValue.serverTimestamp())
        put("art", draft.art.takeIf { it in setOf("BUN_BO", "CHE", "COM_HEN") } ?: "BUN_BO")
        (draft.category ?: place.category)?.let { put("category", it) }
        draft.photos.filter { it.isNotBlank() }.take(MyPlaceRepository.MAX_DISH_PHOTOS).takeIf { it.isNotEmpty() }?.let {
            put("photos", it); put("imageUrl", it.first())
        }
        draft.description?.trim()?.takeIf { it.isNotEmpty() }?.let { put("description", it) }
        draft.bestTime?.trim()?.takeIf { it.isNotEmpty() }?.let { put("bestTime", it) }
        draft.tips.map { it.trim() }.filter { it.isNotEmpty() }.takeIf { it.isNotEmpty() }?.let { put("tips", it) }
    }

    override suspend fun addDish(place: MyPlace, draft: DishDraft, price: Long?, existingDishId: String?): Result<Unit> = attempt {
        val uid = auth.currentUser?.uid ?: error("Bạn cần đăng nhập")
        val clean = draft.name.trim()
        require(clean.length >= 2) { "Tên món cần ít nhất 2 ký tự" }
        require(price == null || price > 0) { "Giá phải lớn hơn 0" }
        requirePhotos(draft.photos)
        val dishId = existingDishId ?: "${place.regionId}-${Slugs.of(clean)}"
        require(place.dishes.none { it.id == dishId }) { "Quán đã có món này" }
        if (existingDishId == null) {
            val ref = db.collection(FirestorePaths.DISHES).document(dishId)
            // Món mới vào "Bản nháp": Admin kiểm tra ở Nội dung rồi bật Hiển thị
            if (!ref.get().awaitTask().exists()) ref.set(dishData(place, draft.copy(name = clean), uid)).awaitTask()
        }
        // Ảnh chủ quán tải lên luôn là ảnh món của quán mình (menu[].photos) – kể cả món mới
        // hoặc món trùng tên món có sẵn (trước đây ảnh bị mất).
        val placePhotos = draft.photos
        place(place.id).update(
            mapOf("dishIds" to FieldValue.arrayUnion(dishId)) + priceFields(place.priceItems() + MenuItem(dishId, clean, price, placePhotos)),
        ).awaitTask()
        Unit
    }

    override suspend fun updateDish(place: MyPlace, dishId: String, draft: DishDraft?, price: Long?): Result<Unit> = attempt {
        val uid = auth.currentUser?.uid ?: error("Bạn cần đăng nhập")
        require(price == null || price > 0) { "Giá phải lớn hơn 0" }
        val current = place.dishes.firstOrNull { it.id == dishId } ?: error("Quán không có món này")
        draft?.let { requirePhotos(it.photos) }
        if (draft != null && current.editable) {
            require(draft.name.trim().length >= 2) { "Tên món cần ít nhất 2 ký tự" }
            db.collection(FirestorePaths.DISHES).document(dishId).set(dishData(place, draft, uid)).awaitTask()
        }
        val name = if (current.editable && draft != null) draft.name.trim() else current.name
        // Ảnh sửa ở đây luôn là ảnh món của quán mình (menu[].photos)
        val placePhotos = draft?.photos ?: current.placePhotos
        val items = place.priceItems().map { if (it.id == dishId) it.copy(name = name, price = price, photos = placePhotos) else it }
        place(place.id).update(priceFields(items)).awaitTask()
        Unit
    }

    override suspend fun removeDish(place: MyPlace, dishId: String): Result<Unit> = attempt {
        require(place.dishes.size > 1) { "Quán cần ít nhất 1 món" }
        place(place.id).update(
            mapOf("dishIds" to FieldValue.arrayRemove(dishId)) + priceFields(place.priceItems().filter { it.id != dishId }),
        ).awaitTask()
        Unit
    }

    override fun getRegionDishes(regionId: String): Flow<List<Pair<String, String>>> =
        db.collection(FirestorePaths.DISHES).whereEqualTo("regionId", regionId).asFlow("món của vùng")
            .map { snap ->
                snap.documents.filter { it.getString("status") != "hidden" }
                    .map { it.id to (it.getString("name") ?: it.id) }.sortedBy { it.second }
            }

    override suspend fun getDishInfo(dishId: String): DishDraft? =
        runCatching { db.collection(FirestorePaths.DISHES).document(dishId).get().awaitTask() }.getOrNull()
            ?.takeIf { it.exists() }?.toDraft()
}
