package com.example.foodmapvn.data.model

/**
 * Quán ở dạng rút gọn cho Tìm kiếm và Bộ lọc nâng cao (Người 1).
 * Chi tiết đầy đủ của quán là việc của Người 2 (PlaceModels.kt).
 */
data class PlaceSummary(
    val id: String,
    val name: String,
    val address: String,
    val location: LatLng,
    /** "HH:mm"; null = chưa có giờ mở cửa. */
    val openTime: String?,
    val closeTime: String?,
    val trustScore: Int,
    val isVerified: Boolean,
    val priceWarning: Boolean,
    val ratingAvg: Double,
    /** Các món quán có bán (dishes/{dishId}). */
    val dishIds: List<String>,
    /** Giá thấp nhất trong menu theo từng món (đồng). */
    val minPriceByDish: Map<String, Long> = emptyMap(),
    /** Loại món chính của quán -> icon ghim trên bản đồ (Admin chọn). */
    val category: FoodCategory = FoodCategory.OTHER,
    /** false = chưa có đánh giá nào (reviewCount = 0): ghim viền xám nhạt, không hiện điểm uy tín. */
    val hasReviews: Boolean = true,
    /** Ảnh đại diện của quán (places.photos[0]); null = chưa có ảnh. */
    val imageUrl: String? = null,
    /** Ảnh món chụp tại quán (menu[].photos[0]) theo từng món. */
    val dishPhotoByDish: Map<String, String> = emptyMap(),
    /** Chủ quán (places.suggestedBy); null = quán Admin tạo. */
    val ownerId: String? = null,
    /** Món của quán (menu[]): tên, giá, ảnh, mô tả… riêng của quán này, theo dishId. */
    val menuByDish: Map<String, MenuInfo> = emptyMap(),
)

/**
 * Một món trong thực đơn của một quán (places.menu[]): thông tin riêng của quán này.
 * Đặc sản (dishes/{id}) chỉ còn là tên chung để gom các quán; ảnh / tên hiển thị / mô tả nằm ở đây.
 */
data class MenuInfo(
    val dishId: String,
    /** Tên món tại quán (đổi tên ở quán này không ảnh hưởng quán khác). */
    val name: String?,
    val price: Long?,
    val photos: List<String> = emptyList(),
    val description: String? = null,
    val bestTime: String? = null,
    val tips: List<String> = emptyList(),
)
