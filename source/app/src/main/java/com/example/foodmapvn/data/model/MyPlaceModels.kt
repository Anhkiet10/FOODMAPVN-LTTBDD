package com.example.foodmapvn.data.model

/**
 * Thông tin một món đúng như màn Chi tiết đặc sản hiển thị cho người dùng
 * (tên, ảnh, mô tả, mẹo ăn, thời điểm ăn ngon, đơn vị, loại món, hình minh hoạ).
 */
data class DishDraft(
    val name: String,
    /** Ảnh món: bắt buộc 1, tối đa 5 (ảnh đầu = ảnh đại diện). */
    val photos: List<String> = emptyList(),
    val description: String? = null,
    val tips: List<String> = emptyList(),
    val bestTime: String? = null,
    /** tô / cốc / đĩa / phần (firestore.rules > isValidDish). */
    val unit: String = "tô",
    val category: String? = null,
    /** BUN_BO / CHE / COM_HEN – hình khi món chưa có ảnh. */
    val art: String = "BUN_BO",
) {
    val imageUrl: String? get() = photos.firstOrNull()
}

/** Một món trong "Quán của tôi". */
data class MyPlaceDish(
    val id: String,
    val name: String,
    /** Giá món tại quán này (menu / minPriceByDish). */
    val price: Long?,
    /** Món mới chủ quán thêm, đang chờ Admin duyệt (dishes.status = hidden). */
    val pending: Boolean,
    /** Chủ quán tạo món này và món còn là bản nháp -> được sửa đầy đủ thông tin. */
    val editable: Boolean = false,
    val info: DishDraft = DishDraft(name),
    /** Ảnh món chụp tại quán này (menu[].photos) – dùng cho món có sẵn của vùng. */
    val placePhotos: List<String> = emptyList(),
    /** Admin từ chối món (còn ẩn): lý do; sửa lại món là tự gửi duyệt lại. */
    val rejectReason: String? = null,
    /** Mô tả / thời điểm / mẹo riêng của món ở quán này (menu[]), giữ nguyên khi ghi lại thực đơn. */
    val menuDescription: String? = null,
    val menuBestTime: String? = null,
    val menuTips: List<String> = emptyList(),
) {
    /** Ảnh hiển thị: ảnh tại quán, không có thì ảnh chung của món. */
    val shownPhotos: List<String> get() = placePhotos.ifEmpty { info.photos }
}

/** Quán của chủ doanh nghiệp (places.suggestedBy == uid): quán từ đề xuất đã được Admin duyệt. */
data class MyPlace(
    val id: String,
    val name: String,
    val address: String,
    val regionId: String,
    /** active | hidden | closed */
    val status: String,
    val trustScore: Int,
    val ratingAvg: Double,
    val reviewCount: Int,
    val checkInCount: Int,
    val isVerified: Boolean,
    val priceWarning: Boolean,
    val openTime: String?,
    val closeTime: String?,
    val photos: List<String>,
    val category: String?,
    val dishes: List<MyPlaceDish>,
    val location: LatLng? = null,
    val description: String? = null,
    /** Lý do Admin tạm ngưng / đóng quán (places.statusReason). */
    val statusReason: String? = null,
    /** Kháng cáo gần nhất của chủ quán cho quán này. */
    val appeal: com.example.foodmapvn.data.model.PlaceAppeal? = null,
)
