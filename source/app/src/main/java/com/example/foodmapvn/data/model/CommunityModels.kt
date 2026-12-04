package com.example.foodmapvn.data.model


// Trạng thái đề xuất quán
enum class SuggestionStatus { PENDING, APPROVED, REJECTED }

// Đề xuất quán gửi, hiển thị ở màn hình "Đề xuất của tôi" và  Admin. //
data class PlaceSuggestion(
    val id: String,
    val userId: String,
    val regionId: String,
    val dishId: String,
    val name: String,
    val address: String,
    val location: LatLng,
    val price: Long?,
    val openHours: String?,
    val photoUrl: String?,
    val status: SuggestionStatus,
    val rejectReason: String?,
    val createdAt: String?,
    /** Tên món người dùng tự nhập (món chưa có trong danh mục -> Admin tạo khi duyệt). */
    val dishName: String? = null,
    /** Tối đa 5 ảnh người dùng tải lên (photoUrl = ảnh đầu, giữ cho bản cũ). */
    val photos: List<String> = emptyList(),
    /** Loại món (FoodCategory.value) – icon ghim trên bản đồ. */
    val category: String? = null,
    /** Mô tả quán người đề xuất viết (khung "Ghi chú của người đề xuất" trong Figma). */
    val description: String? = null,
    /** Ảnh món chính (tối đa 5), tách riêng với ảnh quán [photos]; khi duyệt -> menu[].photos. */
    val dishPhotos: List<String> = emptyList(),
)

// Dữ liệu người dùng nhập vào khi gửi đề xuất new
data class NewSuggestion(
    val regionId: String,
    val dishId: String,
    /** Tên món người dùng nhập; luôn gửi kèm để Admin thấy đúng chữ người dùng gõ. */
    val dishName: String? = null,
    val photos: List<String> = emptyList(),
    /** Ảnh món chính (tách riêng với ảnh quán). */
    val dishPhotos: List<String> = emptyList(),
    val category: String? = null,
    val description: String? = null,
    val name: String,
    val address: String,
    val location: LatLng,
    val price: Long?,
    val openHours: String?,
    val photoUrl: String?,
)

// ===== Thông báo (UC-16) – Nhật, Tuần 2 =====
/** Loại thông báo – khớp danh sách cho phép trong firestore.rules > isValidNotification. */
enum class NotificationType {
    SUGGESTION_APPROVED, SUGGESTION_REJECTED, BADGE, HELPFUL, PRICE_WARNING,
    /** Món chủ quán thêm đã được Admin duyệt / bị từ chối. */
    DISH_APPROVED, DISH_REJECTED,
    /** Gửi chủ quán: quán bị tạm ngưng / đóng cửa / cảnh cáo, được mở lại, kháng cáo bị từ chối. */
    PLACE_SUSPENDED, PLACE_CLOSED, PLACE_WARNED, PLACE_REOPENED, APPEAL_REJECTED,
    /** Gửi chủ quán: Admin sửa thông tin / món / ảnh của quán, hoặc xoá quán. */
    PLACE_UPDATED, PLACE_DELETED,
    /** Hồ sơ doanh nghiệp được xác minh / bị từ chối / bị thu hồi xác minh / bị xoá. */
    BUSINESS_APPROVED, BUSINESS_REJECTED, BUSINESS_REVOKED;

    companion object {
        fun from(code: String?): NotificationType = entries.firstOrNull { it.name == code } ?: BADGE
    }
}

/** Một thông báo của người dùng: users/{uid}/notifications/{id} (UC-16). */
data class NotificationItem(
    val id: String,
    val type: NotificationType,
    val title: String,
    val body: String?,
    /** Mã tham chiếu: placeId (đề xuất được duyệt), suggestionId (bị từ chối)... */
    val refId: String?,
    val read: Boolean,
    /** "dd/MM/yyyy HH:mm"; null = đang chờ server ghi. */
    val createdAt: String?,
)

// ===== Quản trị (UC-17..UC-20) – Nhật, Tuần 3-4 =====
// ===== Mô hình dữ liệu cho khu vực Quản trị (Người 3 – Nhật) =====

/** Số liệu màn "Admin tổng quan" (UC-20). */
data class AdminStats(
    val pendingSuggestions: Int = 0,
    val newReports: Int = 0,
    val warnedPlaces: Int = 0,
    val reviewsThisWeek: Int = 0,
    val regionCount: Int = 0,
    val dishCount: Int = 0,
    val userCount: Int = 0,
    /** Đề xuất gửi trong hôm nay ("+3 hôm nay"). */
    val suggestionsToday: Int = 0,
    /** Báo cáo gửi trong hôm nay. */
    val reportsToday: Int = 0,
    /** Số vùng có quán bị cảnh báo giá ("Trên 3 vùng"). */
    val warnedRegions: Int = 0,
    /** Đánh giá của 7 ngày trước đó, để so "+20% so tuần trước". */
    val reviewsLastWeek: Int = 0,
    val placeCount: Int = 0,
    val suspendedPlaces: Int = 0,
    val closedPlaces: Int = 0,
    /** Món chủ quán thêm đang chờ duyệt. */
    val pendingDishes: Int = 0,
    /** Kháng cáo của chủ quán đang chờ xử lý. */
    val pendingAppeals: Int = 0,
)

enum class AppealStatus(val code: String, val label: String) {
    PENDING("pending", "Chờ xử lý"), ACCEPTED("accepted", "Đã mở lại quán"), REJECTED("rejected", "Giữ nguyên");

    companion object {
        fun from(code: String?): AppealStatus = entries.firstOrNull { it.code == code } ?: PENDING
    }
}

/** Kháng cáo của chủ quán gửi Admin khi quán bị tạm ngưng / đóng cửa (appeals/{id}). */
data class PlaceAppeal(
    val id: String,
    val placeId: String,
    val placeName: String,
    val regionId: String,
    val ownerId: String,
    val ownerName: String,
    /** Trạng thái quán lúc gửi: hidden (tạm ngưng) | closed (đóng cửa). */
    val placeStatus: String,
    /** Lý do Admin đưa ra khi tạm ngưng / đóng quán. */
    val statusReason: String?,
    /** Nội dung kháng cáo của chủ quán. */
    val message: String,
    val status: AppealStatus,
    /** Admin giữ nguyên quyết định: lý do. */
    val rejectReason: String? = null,
    val createdAtMillis: Long? = null,
)

/** Trạng thái duyệt món do chủ quán thêm (dishes.reviewStatus). */
enum class DishReviewStatus(val code: String, val label: String) {
    PENDING("pending", "Chờ duyệt"), APPROVED("approved", "Đã duyệt"), REJECTED("rejected", "Từ chối");

    companion object {
        fun from(code: String?): DishReviewStatus = entries.firstOrNull { it.code == code } ?: PENDING
    }
}

/** Món chủ quán thêm cho quán của mình, chờ Admin duyệt (dishes: status = hidden, có createdBy). */
data class AdminPendingDish(
    val dish: AdminDish,
    val regionId: String,
    val regionName: String,
    val ownerUid: String,
    val ownerName: String,
    val placeId: String? = null,
    val placeName: String? = null,
    val placeAddress: String? = null,
    /** Giá món tại quán (menu[].price). */
    val price: Long? = null,
    val tips: List<String> = emptyList(),
    val createdAtMillis: Long? = null,
    val status: DishReviewStatus = DishReviewStatus.PENDING,
    val rejectReason: String? = null,
)

/** Một đề xuất quán kèm tên món, vùng, người đề xuất để hiển thị (UC-17). */
data class AdminSuggestion(
    val suggestion: PlaceSuggestion,
    val dishName: String,
    val regionName: String,
    val proposerName: String,
    /** Hình minh hoạ món (khi đề xuất chưa có ảnh). */
    val dishArt: FoodArtType = FoodArtType.BUN_BO,
    /** Số check-in của người đề xuất ("Minh Thư · 8 check-in"). */
    val proposerCheckIns: Int = 0,
    /** Thời điểm gửi (ms) để hiện "2 giờ trước". */
    val createdAtMillis: Long? = null,
    /** BR-11: quán đang có trong bán kính 15 m (tên + khoảng cách mét). */
    val nearbyPlaces: List<Pair<String, Int>> = emptyList(),
)

/** Trạng thái báo cáo – khớp reports.status trong firestore.rules. */
enum class AdminReportStatus(val code: String) {
    PENDING("pending"), RESOLVED("resolved"), DISMISSED("dismissed");

    companion object {
        fun from(value: String?) = entries.firstOrNull { it.code == value } ?: PENDING
    }
}

/** Một báo cáo vi phạm (UC-18). [reasonCode] = WRONG_PRICE / BAD_CONTENT / NOT_EXIST / OTHER. */
data class AdminReport(
    val id: String,
    val targetType: String,   // "PLACE" | "REVIEW"
    val targetId: String,
    val title: String,        // "Tên quán · Món" (đánh giá) hoặc "Tên quán · Vùng" (quán)
    val quote: String?,       // nội dung đánh giá / mô tả của người báo cáo
    val reasonCode: String,
    val reporterName: String,
    val status: AdminReportStatus,
    val createdAt: String?,
    val createdAtMillis: Long? = null,
    /** Số báo cáo đang chờ cho cùng nội dung ("3 báo cáo cùng nội dung"). */
    val sameTargetCount: Int = 1,
    /** Báo cáo quán: id quán; báo cáo đánh giá: id quán của đánh giá (để sửa thông tin quán). */
    val placeId: String? = null,
    /** Kết quả xử lý (tab Đã ẩn / Bỏ qua). */
    val result: String? = null,
) {
    /** Nhãn ngắn như Figma ("Đánh giá giả", "Quán đóng cửa", "Thông tin sai"). */
    val reasonLabel: String
        get() = com.example.foodmapvn.data.repository.ReportReason.fromCode(reasonCode).shortLabel
}

/** Admin sửa đề xuất trước khi duyệt (món chính tự nhập như người dùng, loại món, vị trí…). */
data class SuggestionEdit(
    val name: String,
    val address: String,
    val price: Long?,
    val openHours: String?,
    val location: LatLng?,
    /** Món có sẵn -> id món; món mới -> "{vùng}-{tên-không-dấu}" kèm [dishName]. */
    val dishId: String?,
    val dishName: String?,
    val category: String?,
    val description: String? = null,
)

/** Thông tin quán Admin sửa khi xử lý báo cáo "Thông tin sai". */
data class AdminPlaceInfo(
    val name: String,
    val address: String,
    val openTime: String?,
    val closeTime: String?,
    /** Vị trí chọn trên bản đồ; null = giữ nguyên. */
    val location: LatLng? = null,
    /** Loại món (icon ghim); null = giữ nguyên. */
    val category: String? = null,
    /** Mô tả quán; null = giữ nguyên, "" = xoá. */
    val description: String? = null,
)

data class AdminRegion(
    val id: String,
    val name: String,
    val dishCount: Int,
    val placeCount: Int,
    /** Tâm vùng: điểm mở bản đồ khi Admin thêm quán mới. */
    val center: LatLng? = null,
    /** regions.status == "hidden": người dùng không thấy vùng này. */
    val hidden: Boolean = false,
    /** false = tỉnh trong danh sách 34 tỉnh nhưng chưa có document regions/{id}. */
    val exists: Boolean = true,
)

/** Một lần check-in (Admin xem / huỷ check-in không hợp lệ). */
data class AdminCheckIn(
    val id: String,
    val userId: String,
    val userName: String,
    val placeId: String,
    val placeName: String,
    val distanceM: Int,
    val valid: Boolean,
    val createdAt: String?,
    val price: Long? = null,
)

/** Hồ sơ doanh nghiệp kèm thông tin chủ tài khoản – màn "Quản lý doanh nghiệp". */
data class AdminBusiness(
    val ownerId: String,
    val name: String,
    val type: BusinessType,
    val status: BusinessStatus,
    val rejectReason: String?,
    val createdAt: String?,
    val createdAtMillis: Long?,
    val reviewedAt: String?,
    val ownerName: String,
    val ownerContact: String,
    /** Số đề xuất quán đã gửi / đã được duyệt. */
    val suggestionCount: Int,
    val approvedSuggestionCount: Int,
)

/** Dữ liệu Admin nhập khi tạo quán mới. */
data class NewPlaceInput(
    val regionId: String,
    val name: String,
    val address: String,
    val location: LatLng,
    val dishIds: List<String>,
    /** Một trong 9 loại (FoodCategory.value) – quyết định icon ghim trên bản đồ. */
    val category: String?,
    val openTime: String?,
    val closeTime: String?,
    /** Giá tham khảo của món chính (đ). */
    val price: Long?,
    /** Món chính Admin tự nhập chưa có trong danh mục: tạo món dishIds[0] với tên này. */
    val newDishName: String? = null,
    val description: String? = null,
)

data class AdminDish(
    val id: String,
    val name: String,
    val priceText: String,
    val placeCount: Int,
    val visible: Boolean,
    val art: FoodArtType = FoodArtType.BUN_BO,
    val imageUrl: String? = null,
    val unit: String = "tô",
    val description: String? = null,
    val category: String? = null,
    val bestTime: String? = null,
    /** Ảnh món (1–5); ảnh đầu = imageUrl. */
    val photos: List<String> = emptyList(),
)

/** Trạng thái quán Admin quản lý – khớp places.status trong firestore.rules. */
enum class AdminPlaceStatus(val code: String, val label: String) {
    ACTIVE("active", "Hoạt động"),
    SUSPENDED("hidden", "Tạm ngưng"),
    CLOSED("closed", "Đóng cửa");

    companion object {
        fun from(code: String?) = entries.firstOrNull { it.code == code } ?: ACTIVE
    }
}

/** Một quán trong tab Nội dung › vùng › Quán. */
data class AdminPlace(
    val id: String,
    val name: String,
    val address: String,
    val status: AdminPlaceStatus,
    val trustScore: Int,
    val reviewCount: Int,
    val violations: Int,
    val priceWarning: Boolean,
    val imageUrl: String?,
    val regionId: String = "",
    /** Các đặc sản quán bán (places.dishIds). */
    val dishIds: List<String> = emptyList(),
)

/** Chi tiết quán cho Admin (màn riêng, không dùng chung với Chi tiết quán của người dùng). */
data class AdminPlaceDetail(
    val id: String,
    val name: String,
    val address: String,
    val regionId: String,
    val regionName: String,
    val location: LatLng,
    val openTime: String?,
    val closeTime: String?,
    val status: AdminPlaceStatus,
    val trustScore: Int,
    val ratingAvg: Double,
    val reviewCount: Int,
    val checkInCount: Int,
    val isVerified: Boolean,
    val priceWarning: Boolean,
    val violations: Int,
    val photos: List<String>,
    val dishNames: List<String>,
    val createdAt: String?,
    val suggestedByName: String?,
    /** Báo cáo đang chờ nhắm vào quán này. */
    val pendingReports: Int,
    /** BR-07: giá trung vị người dùng trả, ngưỡng cảnh báo (P75 × 1,2) và số mẫu giá. */
    val category: String? = null,
    val description: String? = null,
    val priceMedian: Long? = null,
    val priceLimit: Long? = null,
    val priceSamples: Int = 0,
    /** Món của quán (menu[]) – Admin sửa như chủ quán sửa món của mình. */
    val menu: List<AdminMenuItem> = emptyList(),
)

/** Một món trong thực đơn của quán (places.menu[]): thông tin riêng của quán, không ảnh hưởng quán khác. */
data class AdminMenuItem(
    val dishId: String,
    /** Tên đặc sản chung (dishes/{id}.name). */
    val specialtyName: String,
    /** Tên món tại quán này. */
    val name: String,
    val price: Long? = null,
    val photos: List<String> = emptyList(),
    val description: String? = null,
    val bestTime: String? = null,
    val tips: List<String> = emptyList(),
)

/** Một đánh giá của quán, Admin ẩn / hiện được. */
data class AdminReview(
    val id: String,
    val userName: String,
    val stars: Int,
    val content: String?,
    val hidden: Boolean,
    val createdAt: String?,
)

data class AdminUser(
    val uid: String,
    val name: String,
    val email: String,
    val isAdmin: Boolean,
    val locked: Boolean,
    /** Số báo cáo đang chờ nhắm vào đánh giá của người này (lọc "Bị báo cáo"). */
    val reportCount: Int = 0,
    /** Lý do báo cáo nhiều nhất ("spam đánh giá"). */
    val reportReason: String? = null,
    val avatarUrl: String? = null,
    val checkIns: Int = 0,
    val reviews: Int = 0,
    val joinedAt: String? = null,
    val authProvider: String? = null,
)