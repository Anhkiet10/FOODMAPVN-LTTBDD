package com.example.foodmapvn.data.model

/** Ảnh minh hoạ tạm, vẽ bằng Canvas. Khi có ảnh thật thì thay bằng imageUrl. */
enum class FoodArtType { BUN_BO, CHE, COM_HEN }

/** Một món đặc sản hiển thị ở màn Khám phá. */
data class Dish(
    val id: String,
    val name: String,
    val verifiedPlaceCount: Int,
    val nearestDistance: String,
    val marketPrice: String? = null,
    val bestTime: String? = null,
    val priceRange: String,
    val priceUnit: String,
    val art: FoodArtType,
    val photoCount: Int = 5,
    val imageUrl: String? = null,
    /** Toàn bộ ảnh món (Khám phá: ảnh món của chính quán trên thẻ, vuốt ngang); trống = chỉ [imageUrl]. */
    val photos: List<String> = emptyList(),
    /** Giá thấp của mặt bằng giá (priceP25, đồng) — dùng cho bộ lọc giá; null = chưa có giá. */
    val priceLow: Long? = null,
    /** Loại món (icon trên bản đồ, bộ lọc). */
    val category: FoodCategory = FoodCategory.OTHER,
    /** Khám phá: thẻ "món của một quán" (mỗi quán bán món là một thẻ); null = đặc sản chưa có quán. */
    val placeId: String? = null,
    val placeName: String? = null,
    /** Giá món tại quán này (menu, đồng). */
    val placePrice: Long? = null,
    /** Chủ quán đã tạo món (dishes.createdBy); null = món chung do Admin tạo. */
    val createdBy: String? = null,
)

/** Món trong danh sách "Món muốn ăn". */
data class SavedDish(
    val id: String,
    val name: String,
    val placeName: String?,
    val distance: String?,
    val isEaten: Boolean,
    val art: FoodArtType,
    val imageUrl: String? = null,
)

/** Quán người dùng đã lưu. */
data class SavedPlace(
    val id: String,
    val name: String,
    val dishName: String,
    val distance: String,
    val trustScore: Int,
    val art: FoodArtType,
    val imageUrl: String? = null,
)

data class RouteSuggestion(
    val placeCount: Int,
    val totalDistance: String,
    val note: String,
)

data class UserProfile(
    val name: String,
    val memberSince: String,
    val localBadge: String?,
    val checkInCount: Int,
    val reviewCount: Int,
    val suggestedPlaceCount: Int,
    /** Ảnh đại diện (URL Cloudinary); null = hiện chữ cái đầu của tên. */
    val avatarUrl: String? = null,
) {
    /** Chữ cái đại diện: lấy chữ đầu của tên (từ cuối cùng). */
    val avatarInitial: String
        get() = name.trim().split(" ").lastOrNull()?.firstOrNull()?.uppercase() ?: "?"
}

enum class BadgeStatus { ACHIEVED, IN_PROGRESS, LOCKED }

data class RegionBadge(
    val region: String,
    val status: BadgeStatus,
    val description: String,
    val progress: Float,
)

data class ReviewSummary(
    val id: String,
    val placeName: String,
    val rating: Int,
    val isCheckedIn: Boolean,
    val price: String,
    /** Quán được đánh giá (mở Chi tiết quán khi bấm). */
    val placeId: String = "",
)

/** Thông tin tổng quan của vùng đang xem (ô tìm kiếm ở màn Khám phá). */
data class RegionSummary(
    val name: String,
    val dishCount: Int,
    val placeCount: Int,
    val isOpenNow: Boolean,
    val quickFilters: List<String>,
    /** Admin ẩn vùng (regions.status == "hidden"): không hiện trong danh sách chọn vùng. */
    val hidden: Boolean = false,
) {
    companion object {
        /** Tỉnh chưa có dữ liệu đặc sản. */
        fun empty(name: String) = RegionSummary(name, 0, 0, isOpenNow = false, quickFilters = emptyList())
    }
}

/** Người dùng đã đăng nhập (từ Firebase Auth). */
data class AuthUser(
    val uid: String,
    val email: String?,
    val displayName: String?,
)

data class LatLng(val latitude: Double, val longitude: Double)

/** Ghim quán trên bản đồ. */
data class PlacePin(
    val id: String,
    val name: String,
    val location: LatLng,
    val trustScore: Int,
    val hasPriceWarning: Boolean,
)
