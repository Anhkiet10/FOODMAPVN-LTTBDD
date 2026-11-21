package com.example.foodmapvn.data.repository

import com.example.foodmapvn.data.model.AdminBusiness
import com.example.foodmapvn.data.model.AdminCheckIn
import com.example.foodmapvn.data.model.AdminDish
import com.example.foodmapvn.data.model.NewPlaceInput
import com.example.foodmapvn.data.model.AdminPlace
import com.example.foodmapvn.data.model.AdminPlaceDetail
import com.example.foodmapvn.data.model.AdminReview
import com.example.foodmapvn.data.model.AdminPlaceInfo
import com.example.foodmapvn.data.model.AdminPlaceStatus
import com.example.foodmapvn.data.model.AdminRegion
import com.example.foodmapvn.data.model.AdminReport
import com.example.foodmapvn.data.model.AdminReportStatus
import com.example.foodmapvn.data.model.AdminStats
import com.example.foodmapvn.data.model.AdminSuggestion
import com.example.foodmapvn.data.model.AdminUser
import com.example.foodmapvn.data.model.SuggestionStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 *  (Người 3 – Nhật): Tổng quan, Duyệt quán, Báo cáo, Đặc sản & vùng, Người dùng.
 *  các thao tác ghi đều cần users/{uid}.role == "admin" (xem firebase/firestore.rules).
 */
interface AdminRepository {
    // UC-20 Tổng quan
    fun getStats(): Flow<AdminStats>
    /** Lọc theo vùng (nút "Tất cả ▾" ở Tổng quan); null = mọi vùng. */
    fun getStats(regionId: String?): Flow<AdminStats> = getStats()
    /** Tên Admin đang đăng nhập ("Xin chào, Nhật"). */
    fun getAdminName(): Flow<String> = flowOf("Admin")

    // UC-17 Duyệt quán đề xuất
    fun getSuggestions(status: SuggestionStatus): Flow<List<AdminSuggestion>>
    /** Duyệt: tạo quán (places), đổi đề xuất sang approved, gửi thông báo cho người đề xuất. */
    suspend fun approveSuggestion(item: AdminSuggestion): Result<Unit>
    /** Từ chối (bắt buộc lý do), gửi thông báo cho người đề xuất. */
    suspend fun rejectSuggestion(item: AdminSuggestion, reason: String): Result<Unit>
    /** Nút "Sửa" ở Chi tiết đề xuất: chỉnh thông tin trước khi duyệt. */
    suspend fun updateSuggestion(
        id: String, name: String, address: String, price: Long?, openHours: String?,
        location: com.example.foodmapvn.data.model.LatLng? = null,
        dishId: String? = null, dishName: String? = null, category: String? = null,
        description: String? = null,
    ): Result<Unit> = Result.success(Unit)

    // Duyệt món chủ quán thêm (dishes: status hidden + createdBy)
    fun getOwnerDishes(status: com.example.foodmapvn.data.model.DishReviewStatus): Flow<List<com.example.foodmapvn.data.model.AdminPendingDish>> = flowOf(emptyList())
    /** Duyệt: hiện món cho người dùng, gửi thông báo cho chủ quán. */
    suspend fun approveDish(item: com.example.foodmapvn.data.model.AdminPendingDish): Result<Unit> = Result.success(Unit)
    /** Từ chối (bắt buộc lý do): món vẫn ẩn, chủ quán sửa lại thì tự gửi duyệt lại. */
    suspend fun rejectDish(item: com.example.foodmapvn.data.model.AdminPendingDish, reason: String): Result<Unit> = Result.success(Unit)

    // UC-18 Báo cáo vi phạm
    fun getReports(status: AdminReportStatus): Flow<List<AdminReport>>
    suspend fun dismissReport(report: AdminReport): Result<Unit>
    /** Ẩn đánh giá bị báo cáo rồi đóng báo cáo. */
    suspend fun hideReportedReview(report: AdminReport): Result<Unit>
    /** Đánh dấu quán đóng cửa rồi đóng báo cáo. */
    suspend fun markPlaceClosed(report: AdminReport): Result<Unit>
    /** Từ báo cáo: tạm ngưng / đóng quán kèm lý do, đóng báo cáo, báo chủ quán. */
    suspend fun applyStatusFromReport(report: AdminReport, status: AdminPlaceStatus, reason: String?): Result<Unit> = markPlaceClosed(report)
    /** Đóng báo cáo là "đã xử lý" (Admin đã sửa thông tin quán). */
    suspend fun resolveReport(report: AdminReport): Result<Unit>
    /** "Sửa thông tin": cập nhật quán bị báo sai rồi đóng báo cáo. */
    suspend fun fixPlaceInfo(report: AdminReport, info: AdminPlaceInfo): Result<Unit> = resolveReport(report)
    suspend fun getPlaceInfo(placeId: String): AdminPlaceInfo? = null

    // UC-19 Đặc sản & vùng
    fun getRegions(): Flow<List<AdminRegion>>
    fun getDishes(regionId: String): Flow<List<AdminDish>>
    suspend fun setDishVisible(dishId: String, visible: Boolean): Result<Unit>
    suspend fun addDish(regionId: String, name: String, unit: String): Result<Unit>
    /** Thêm món kèm ảnh (bắt buộc 1–5 ảnh). */
    suspend fun addDish(regionId: String, name: String, unit: String, photos: List<String>): Result<Unit> = addDish(regionId, name, unit)
    suspend fun updateDish(
        dishId: String, name: String, unit: String, description: String?,
        bestTime: String? = null, art: String? = null, imageUrl: String? = null,
        photos: List<String>? = null,
    ): Result<Unit> = Result.success(Unit)
    suspend fun deleteDish(dishId: String, regionId: String): Result<Unit> = Result.success(Unit)

    // Vùng (FR-28): khởi tạo tỉnh chưa có dữ liệu, ẩn / hiện, đồng bộ số món / quán
    suspend fun initRegion(id: String, name: String, center: com.example.foodmapvn.data.model.LatLng): Result<Unit> = Result.success(Unit)
    suspend fun setRegionHidden(id: String, hidden: Boolean): Result<Unit> = Result.success(Unit)
    suspend fun syncRegionCounts(id: String): Result<Unit> = Result.success(Unit)

    // BR-07: Admin gỡ cảnh báo giá (chỉ tính lại giá gửi sau thời điểm gỡ)
    suspend fun clearPriceWarning(placeId: String): Result<Unit> = Result.success(Unit)

    // Check-in: xem theo quán / người dùng, huỷ hoặc khôi phục
    fun getPlaceCheckIns(placeId: String): Flow<List<AdminCheckIn>> = flowOf(emptyList())
    fun getUserCheckIns(uid: String): Flow<List<AdminCheckIn>> = flowOf(emptyList())
    suspend fun setCheckInValid(checkIn: AdminCheckIn, valid: Boolean): Result<Unit> = Result.success(Unit)

    // Quán của vùng: đổi trạng thái (Hoạt động / Tạm ngưng / Đóng cửa) hoặc xoá
    fun getPlaces(regionId: String): Flow<List<AdminPlace>> = flowOf(emptyList())
    /** Mọi quán (lối tắt "Quản lý quán" ở Tổng quan). */
    fun getAllPlaces(): Flow<List<AdminPlace>> = flowOf(emptyList())
    suspend fun setPlaceStatus(placeId: String, status: AdminPlaceStatus): Result<Unit> = Result.success(Unit)
    /** Đổi trạng thái kèm lý do; gửi thông báo cho chủ quán (places.suggestedBy). */
    suspend fun setPlaceStatus(placeId: String, status: AdminPlaceStatus, reason: String?): Result<Unit> = setPlaceStatus(placeId, status)

    // Kháng cáo của chủ quán (appeals)
    fun getAppeals(status: com.example.foodmapvn.data.model.AppealStatus): Flow<List<com.example.foodmapvn.data.model.PlaceAppeal>> = flowOf(emptyList())
    /** Chấp nhận: mở lại quán, báo chủ quán. */
    suspend fun acceptAppeal(appeal: com.example.foodmapvn.data.model.PlaceAppeal, note: String?): Result<Unit> = Result.success(Unit)
    /** Giữ nguyên quyết định (bắt buộc lý do), báo chủ quán. */
    suspend fun rejectAppeal(appeal: com.example.foodmapvn.data.model.PlaceAppeal, reason: String): Result<Unit> = Result.success(Unit)
    suspend fun deletePlace(placeId: String, regionId: String): Result<Unit> = Result.success(Unit)
    fun getPlaceDetail(placeId: String): Flow<AdminPlaceDetail?> = flowOf(null)
    fun getPlaceReviews(placeId: String): Flow<List<AdminReview>> = flowOf(emptyList())
    suspend fun setReviewHidden(reviewId: String, hidden: Boolean): Result<Unit> = Result.success(Unit)
    /** Sửa tên / địa chỉ / giờ mở cửa quán (không gắn với báo cáo). */
    suspend fun updatePlaceInfo(placeId: String, info: AdminPlaceInfo): Result<Unit> = Result.success(Unit)
    /** Món của quán: sửa (tên tại quán, giá, ảnh, mô tả…), thêm (đặc sản có sẵn hoặc tạo mới), bỏ. */
    suspend fun saveMenuItem(placeId: String, item: com.example.foodmapvn.data.model.AdminMenuItem): Result<Unit> = Result.success(Unit)
    suspend fun addMenuItem(placeId: String, regionId: String, specialtyName: String, item: com.example.foodmapvn.data.model.AdminMenuItem): Result<Unit> = Result.success(Unit)
    suspend fun removeMenuItem(placeId: String, dishId: String): Result<Unit> = Result.success(Unit)

    /** Ảnh quán (1–5): thêm / bỏ một ảnh. */
    suspend fun addPlacePhoto(placeId: String, url: String): Result<Unit> = Result.success(Unit)
    suspend fun removePlacePhoto(placeId: String, url: String): Result<Unit> = Result.success(Unit)

    // Tạo quán mới (Admin nhập trực tiếp, không qua đề xuất)
    suspend fun createPlace(input: NewPlaceInput): Result<String> = Result.failure(Exception("Chưa hỗ trợ"))
    /** BR-11: quán đã có trong bán kính 15 m (tên + khoảng cách mét). */
    suspend fun findNearbyPlaces(regionId: String, location: com.example.foodmapvn.data.model.LatLng): List<Pair<String, Int>> = emptyList()

    // Doanh nghiệp (UC-22): mọi hồ sơ + thông tin chủ tài khoản
    fun getBusinesses(): Flow<List<AdminBusiness>> = flowOf(emptyList())
    suspend fun deleteBusiness(ownerId: String): Result<Unit> = Result.success(Unit)

    /**
     * Dọn dữ liệu thử: bỏ chữ "Mẫu" khỏi tên quán (và bản sao tên trong đánh giá / món muốn ăn / quán đã lưu),
     * xoá mọi đề xuất quán, ghi lại số check-in / đánh giá / đề xuất thật vào users/{uid}.stats.
     * Trả về câu tóm tắt kết quả.
     */
    suspend fun cleanupSampleData(): Result<String> = Result.success("Không có gì để dọn")

    // Người dùng
    fun getUsers(): Flow<List<AdminUser>>
    suspend fun setUserLocked(uid: String, locked: Boolean): Result<Unit>
}