package com.example.foodmapvn.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.foodmapvn.data.firebase.FirestoreSeeder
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
import com.example.foodmapvn.data.model.Business
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.SuggestionStatus
import com.example.foodmapvn.data.repository.AdminRepository
import com.example.foodmapvn.data.repository.AuthRepository
import com.example.foodmapvn.data.repository.BusinessRepository
import com.example.foodmapvn.di.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.example.foodmapvn.data.firebase.FirestoreErrors
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Trạng thái + thao tác cho khu vực Admin (UC-17..UC-20, UC-22).
 * ViewModel của AndroidX như các màn khác: giữ dữ liệu khi xoay màn hình, tự huỷ khi rời route ADMIN.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    private val adminRepository: AdminRepository,
    private val businessRepository: BusinessRepository,
    private val authRepository: AuthRepository,
    private val seeder: FirestoreSeeder? = null,
    private val imageUploader: com.example.foodmapvn.data.repository.ImageUploader? = null,
    private val imageCompressor: com.example.foodmapvn.data.local.ImageCompressor? = null,
) : ViewModel() {
    private val scope = viewModelScope
    private val keep = SharingStarted.WhileSubscribed(5_000)

    // ----- Trạng thái đang tải (hiện Skeleton Animation thay cho "Không có...") -----
    /** Bật cờ khi bắt đầu đọc, tắt khi có dữ liệu đầu tiên hoặc khi luồng kết thúc / lỗi. */
    private fun <T> Flow<T>.trackLoading(flag: MutableStateFlow<Boolean>): Flow<T> =
        onStart { flag.value = true }.onEach { flag.value = false }.onCompletion { flag.value = false }

    val statsLoading = MutableStateFlow(true)
    val suggestionsLoading = MutableStateFlow(true)
    val pendingBusinessesLoading = MutableStateFlow(true)
    val ownerDishesLoading = MutableStateFlow(true)
    val reportsLoading = MutableStateFlow(true)
    val appealsLoading = MutableStateFlow(true)
    val regionsLoading = MutableStateFlow(true)
    val regionContentLoading = MutableStateFlow(true)
    val regionPlacesLoading = MutableStateFlow(true)
    val allPlacesLoading = MutableStateFlow(true)
    val businessesLoading = MutableStateFlow(true)
    val usersLoading = MutableStateFlow(true)

    /** Thông báo ngắn (thành công / lỗi) hiển thị bằng Snackbar. */
    val message = MutableStateFlow<String?>(null)
    fun clearMessage() { message.value = null }

    init {
        // Lỗi đọc Firestore (thiếu quyền, Rules chưa Publish…) trước đây bị nuốt -> danh sách trống như "dữ liệu giả".
        scope.launch {
            var last: String? = null
            FirestoreErrors.events.collect { if (it != last) { last = it; message.value = it } }
        }
    }

    val adminName: StateFlow<String> = adminRepository.getAdminName().stateIn(scope, keep, "")

    // ----- Tổng quan (lọc theo vùng bằng nút "Tất cả ▾") -----
    val statsRegionId = MutableStateFlow<String?>(null)
    val stats: StateFlow<AdminStats> = statsRegionId
        .flatMapLatest { adminRepository.getStats(it).trackLoading(statsLoading) }
        .stateIn(scope, keep, AdminStats())
    fun selectStatsRegion(id: String?) { statsRegionId.value = id }

    // ----- Duyệt quán + doanh nghiệp -----
    val suggestionTab = MutableStateFlow(SuggestionStatus.PENDING)
    val suggestions: StateFlow<List<AdminSuggestion>> = suggestionTab
        .flatMapLatest { adminRepository.getSuggestions(it).trackLoading(suggestionsLoading) }
        .stateIn(scope, keep, emptyList())
    /** Luôn có danh sách chờ để tìm kiếm ở Tổng quan và đếm số ở tab. */
    val pendingSuggestions: StateFlow<List<AdminSuggestion>> =
        adminRepository.getSuggestions(SuggestionStatus.PENDING).stateIn(scope, keep, emptyList())
    /** Đăng ký doanh nghiệp người dùng gửi (businesses where status == pending) – UC-22. */
    val pendingBusinesses: StateFlow<List<Business>> = businessRepository.getPendingBusinesses()
        .trackLoading(pendingBusinessesLoading)
        .catch { e -> message.value = "Không đọc được danh sách doanh nghiệp: ${e.message}"; emit(emptyList()) }
        .stateIn(scope, keep, emptyList())

    // ----- Duyệt món chủ quán thêm -----
    val dishReviewTab = MutableStateFlow(com.example.foodmapvn.data.model.DishReviewStatus.PENDING)
    val ownerDishes: StateFlow<List<com.example.foodmapvn.data.model.AdminPendingDish>> = dishReviewTab
        .flatMapLatest { adminRepository.getOwnerDishes(it).trackLoading(ownerDishesLoading) }
        .stateIn(scope, keep, emptyList())
    fun selectDishReviewTab(s: com.example.foodmapvn.data.model.DishReviewStatus) { dishReviewTab.value = s }
    fun approveDish(item: com.example.foodmapvn.data.model.AdminPendingDish) =
        act("Đã duyệt món \"${item.dish.name}\"") { adminRepository.approveDish(item) }
    fun rejectDish(item: com.example.foodmapvn.data.model.AdminPendingDish, reason: String) =
        act("Đã từ chối món \"${item.dish.name}\"") { adminRepository.rejectDish(item, reason) }

    // ----- Báo cáo -----
    val reportTab = MutableStateFlow(AdminReportStatus.PENDING)
    val reports: StateFlow<List<AdminReport>> = reportTab
        .flatMapLatest { adminRepository.getReports(it).trackLoading(reportsLoading) }
        .stateIn(scope, keep, emptyList())

    // ----- Đặc sản & vùng -----
    val regions: StateFlow<List<AdminRegion>> = adminRepository.getRegions().trackLoading(regionsLoading).stateIn(scope, keep, emptyList())
    val selectedRegionId = MutableStateFlow<String?>(null)
    val dishes: StateFlow<List<AdminDish>> = selectedRegionId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else adminRepository.getDishes(id).trackLoading(regionContentLoading) }
        .stateIn(scope, keep, emptyList())

    val places: StateFlow<List<AdminPlace>> = selectedRegionId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else adminRepository.getPlaces(id).trackLoading(regionPlacesLoading) }
        .stateIn(scope, keep, emptyList())

    /** Tạm ngưng / đóng quán: hỏi lý do trước (gửi kèm thông báo cho chủ quán). Mở lại thì làm ngay. */
    data class StatusRequest(
        val placeId: String,
        val placeName: String,
        val status: AdminPlaceStatus,
        val report: AdminReport? = null,
        val suggestedReason: String = "",
    )
    val statusRequest = MutableStateFlow<StatusRequest?>(null)

    fun setPlaceStatus(p: AdminPlace, status: AdminPlaceStatus) {
        if (status == AdminPlaceStatus.ACTIVE) applyStatus(p.id, p.name, status, null)
        else statusRequest.value = StatusRequest(p.id, p.name, status)
    }

    /** Từ thẻ báo cáo quán: tạm ngưng / đóng quán, gợi ý sẵn lý do theo báo cáo. */
    fun requestStatusFromReport(r: AdminReport, status: AdminPlaceStatus) {
        val placeId = r.placeId ?: r.targetId
        statusRequest.value = StatusRequest(
            placeId, r.title.substringBefore(" · "), status, r,
            "Bị người dùng báo cáo: ${r.reasonLabel}" + (r.quote?.takeIf { it.isNotBlank() }?.let { " – \"$it\"" } ?: ""),
        )
    }

    fun cancelStatusRequest() { statusRequest.value = null }

    fun confirmStatusRequest(reason: String) {
        val req = statusRequest.value ?: return
        statusRequest.value = null
        val why = reason.trim().ifBlank { null }
        if (req.report != null) {
            act(statusDone(req.placeName, req.status) + ", đã báo chủ quán") { adminRepository.applyStatusFromReport(req.report, req.status, why) }
        } else {
            applyStatus(req.placeId, req.placeName, req.status, why)
        }
    }

    private fun statusDone(name: String, status: AdminPlaceStatus) = when (status) {
        AdminPlaceStatus.ACTIVE -> "Đã mở lại \"$name\""
        AdminPlaceStatus.SUSPENDED -> "Đã tạm ngưng \"$name\" (ẩn khỏi app)"
        AdminPlaceStatus.CLOSED -> "Đã đánh dấu \"$name\" đóng cửa"
    }

    private fun applyStatus(id: String, name: String, status: AdminPlaceStatus, reason: String?) =
        act(statusDone(name, status)) { adminRepository.setPlaceStatus(id, status, reason) }

    // ----- Kháng cáo của chủ quán -----
    val appealTab = MutableStateFlow(com.example.foodmapvn.data.model.AppealStatus.PENDING)
    val appeals: StateFlow<List<com.example.foodmapvn.data.model.PlaceAppeal>> = appealTab
        .flatMapLatest { adminRepository.getAppeals(it).trackLoading(appealsLoading) }
        .stateIn(scope, keep, emptyList())
    fun selectAppealTab(s: com.example.foodmapvn.data.model.AppealStatus) { appealTab.value = s }
    fun acceptAppeal(a: com.example.foodmapvn.data.model.PlaceAppeal, note: String?) =
        act("Đã mở lại \"${a.placeName}\" và báo chủ quán") { adminRepository.acceptAppeal(a, note) }
    fun rejectAppeal(a: com.example.foodmapvn.data.model.PlaceAppeal, reason: String) =
        act("Đã giữ nguyên quyết định và báo chủ quán") { adminRepository.rejectAppeal(a, reason) }

    // ----- Chi tiết quán (màn riêng của Admin) -----
    val openPlaceId = MutableStateFlow<String?>(null)
    val placeDetail: StateFlow<AdminPlaceDetail?> = openPlaceId
        .flatMapLatest { id -> if (id == null) flowOf(null) else adminRepository.getPlaceDetail(id) }
        .stateIn(scope, keep, null)
    val placeReviews: StateFlow<List<AdminReview>> = openPlaceId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else adminRepository.getPlaceReviews(id) }
        .stateIn(scope, keep, emptyList())
    fun openPlace(id: String?) { openPlaceId.value = id }

    fun setPlaceStatus(id: String, name: String, status: AdminPlaceStatus) =
        setPlaceStatus(AdminPlace(id, name, "", status, 0, 0, 0, false, null), status)

    // ----- Món của quán (menu[]) -----
    fun saveMenuItem(placeId: String, item: com.example.foodmapvn.data.model.AdminMenuItem) =
        act("Đã lưu món \"${item.name}\"") { adminRepository.saveMenuItem(placeId, item) }
    fun addMenuItem(placeId: String, regionId: String, specialty: String, item: com.example.foodmapvn.data.model.AdminMenuItem) =
        act("Đã thêm món vào quán") { adminRepository.addMenuItem(placeId, regionId, specialty, item) }
    fun removeMenuItem(placeId: String, item: com.example.foodmapvn.data.model.AdminMenuItem) =
        act("Đã bỏ \"${item.name}\" khỏi quán") { adminRepository.removeMenuItem(placeId, item.dishId) }

    fun addPlacePhoto(id: String, url: String) = act("Đã thêm ảnh quán") { adminRepository.addPlacePhoto(id, url) }
    fun removePlacePhoto(id: String, url: String) = act("Đã xoá ảnh quán") { adminRepository.removePlacePhoto(id, url) }

    fun savePlaceInfo(id: String, info: AdminPlaceInfo) = act("Đã cập nhật thông tin quán") { adminRepository.updatePlaceInfo(id, info) }
    fun setReviewHidden(r: AdminReview, hidden: Boolean) =
        act(if (hidden) "Đã ẩn đánh giá" else "Đã hiện lại đánh giá") { adminRepository.setReviewHidden(r.id, hidden) }

    fun deletePlace(id: String, name: String, regionId: String) =
        act("Đã xoá quán \"$name\"") { adminRepository.deletePlace(id, regionId) }

    /** Lối tắt "Quản lý quán": mọi quán, lọc theo vùng / trạng thái trên màn hình. */
    val allPlaces: StateFlow<List<AdminPlace>> = adminRepository.getAllPlaces().trackLoading(allPlacesLoading).stateIn(scope, keep, emptyList())

    fun deletePlace(p: AdminPlace) {
        val region = p.regionId.ifBlank { selectedRegionId.value ?: "" }.ifBlank { return }
        act("Đã xoá quán \"${p.name}\"") { adminRepository.deletePlace(p.id, region) }
    }

    // ----- Tạo quán mới -----
    fun dishesOf(regionId: String): kotlinx.coroutines.flow.Flow<List<AdminDish>> = adminRepository.getDishes(regionId)
    suspend fun nearbyPlaces(regionId: String, location: LatLng): List<Pair<String, Int>> =
        adminRepository.findNearbyPlaces(regionId, location)

    /** Tạo xong -> mở luôn Chi tiết quán của Admin để kiểm tra. */
    fun createPlace(input: NewPlaceInput, onCreated: (String) -> Unit) {
        scope.launch {
            adminRepository.createPlace(input)
                .onSuccess { id -> message.value = "Đã thêm quán \"${input.name.trim()}\""; onCreated(id) }
                .onFailure { message.value = it.message ?: "Không tạo được quán" }
        }
    }

    // ----- Doanh nghiệp (UC-22) -----
    val businesses: StateFlow<List<AdminBusiness>> = adminRepository.getBusinesses().trackLoading(businessesLoading).stateIn(scope, keep, emptyList())
    fun revokeBusiness(b: AdminBusiness, reason: String) =
        act("Đã thu hồi xác minh \"${b.name}\"") { businessRepository.review(b.ownerId, false, "Thu hồi xác minh: $reason") }
    fun deleteBusiness(b: AdminBusiness) = act("Đã xoá hồ sơ \"${b.name}\"") { adminRepository.deleteBusiness(b.ownerId) }

    // ----- Vùng: đủ 34 tỉnh / thành, kể cả tỉnh chưa có document regions/{id} -----
    val regionRows: StateFlow<List<AdminRegion>> = regions.map { docs ->
        val byId = docs.associateBy { it.id }
        val provinces = com.example.foodmapvn.data.local.VietnamProvinces.all
        provinces.map { p ->
            byId[p.id]?.copy(center = byId[p.id]?.center ?: p.center)
                ?: AdminRegion(p.id, p.name, 0, 0, center = p.center, exists = false)
        } + docs.filter { d -> provinces.none { it.id == d.id } }
    }.stateIn(scope, keep, emptyList())

    fun initRegion(r: AdminRegion) {
        val center = r.center ?: return
        act("Đã khởi tạo vùng ${r.name}") { adminRepository.initRegion(r.id, r.name, center) }
    }
    fun setRegionHidden(r: AdminRegion, hidden: Boolean) =
        act(if (hidden) "Đã ẩn vùng ${r.name} khỏi app" else "Đã hiện lại vùng ${r.name}") { adminRepository.setRegionHidden(r.id, hidden) }
    fun syncRegion(r: AdminRegion) = act("Đã đồng bộ số món / quán của ${r.name}") { adminRepository.syncRegionCounts(r.id) }

    // ----- BR-07 -----
    fun clearPriceWarning(placeId: String) = act("Đã gỡ cảnh báo giá") { adminRepository.clearPriceWarning(placeId) }

    // ----- Check-in -----
    val placeCheckIns: StateFlow<List<AdminCheckIn>> = openPlaceId
        .flatMapLatest { id -> if (id == null) flowOf(emptyList()) else adminRepository.getPlaceCheckIns(id) }
        .stateIn(scope, keep, emptyList())
    fun userCheckIns(uid: String): kotlinx.coroutines.flow.Flow<List<AdminCheckIn>> = adminRepository.getUserCheckIns(uid)
    fun setCheckInValid(c: AdminCheckIn, valid: Boolean) =
        act(if (valid) "Đã khôi phục check-in" else "Đã huỷ check-in, điểm uy tín quán được tính lại") { adminRepository.setCheckInValid(c, valid) }

    // ----- Món: ảnh, chi tiết, xoá -----
    val canUploadImage: Boolean = imageUploader != null
    /** Nén rồi tải ảnh lên Cloudinary (unsigned preset), trả về URL. */
    suspend fun uploadImage(uri: android.net.Uri): Result<String> {
        val uploader = imageUploader ?: return Result.failure(Exception("Chưa cấu hình tải ảnh"))
        val small = imageCompressor?.compress(uri, maxSize = 1280)?.getOrNull() ?: uri
        return uploader.upload(small)
    }
    /** Sửa đặc sản: tên, đơn vị, mô tả, thời điểm, hình minh hoạ (đặc sản không có ảnh). */
    fun editDishFull(d: AdminDish, name: String, unit: String, description: String?, bestTime: String?, art: String?) =
        act("Đã cập nhật đặc sản") { adminRepository.updateDish(d.id, name, unit, description, bestTime, art, null, null) }
    fun deleteDish(d: AdminDish) {
        val region = selectedRegionId.value ?: return
        act("Đã xoá món \"${d.name}\"") { adminRepository.deleteDish(d.id, region) }
    }

    // ----- Người dùng -----
    val users: StateFlow<List<AdminUser>> = adminRepository.getUsers().trackLoading(usersLoading).stateIn(scope, keep, emptyList())
    val reportedUserCount: StateFlow<Int> = users.map { list -> list.count { it.reportCount > 0 } }.stateIn(scope, keep, 0)


    fun selectSuggestionTab(s: SuggestionStatus) { suggestionTab.value = s }
    fun selectReportTab(s: AdminReportStatus) { reportTab.value = s }
    fun selectRegion(id: String?) { selectedRegionId.value = id }

    private fun act(ok: String, block: suspend () -> Result<Unit>) {
        scope.launch {
            block().onSuccess { message.value = ok }
                .onFailure { message.value = it.message ?: "Đã có lỗi xảy ra" }
        }
    }

    fun approve(item: AdminSuggestion) = act("Đã duyệt \"${item.suggestion.name}\"") { adminRepository.approveSuggestion(item) }
    fun reject(item: AdminSuggestion, reason: String) = act("Đã từ chối đề xuất") { adminRepository.rejectSuggestion(item, reason) }
    fun editSuggestion(item: AdminSuggestion, e: com.example.foodmapvn.data.model.SuggestionEdit) = act("Đã cập nhật đề xuất") {
        adminRepository.updateSuggestion(item.suggestion.id, e.name, e.address, e.price, e.openHours, e.location, e.dishId, e.dishName, e.category, e.description)
    }

    fun reviewBusiness(ownerId: String, approve: Boolean, reason: String? = null) =
        act(if (approve) "Đã xác minh doanh nghiệp" else "Đã từ chối doanh nghiệp") {
            businessRepository.review(ownerId, approve, reason)
        }

    fun dismiss(r: AdminReport) = act("Đã bỏ qua báo cáo") { adminRepository.dismissReport(r) }
    fun hideReview(r: AdminReport) = act("Đã ẩn đánh giá") { adminRepository.hideReportedReview(r) }
    fun markClosed(r: AdminReport) = act("Đã đánh dấu quán đóng cửa") { adminRepository.markPlaceClosed(r) }
    fun resolve(r: AdminReport) = act("Đã cảnh cáo quán (trừ điểm uy tín)") { adminRepository.resolveReport(r) }
    fun fixPlace(r: AdminReport, info: AdminPlaceInfo) = act("Đã sửa thông tin quán") { adminRepository.fixPlaceInfo(r, info) }
    suspend fun loadPlaceInfo(placeId: String): AdminPlaceInfo? = adminRepository.getPlaceInfo(placeId)

    fun setDishVisible(d: AdminDish, visible: Boolean) =
        act(if (visible) "Đã hiển thị món" else "Đã chuyển món về bản nháp") { adminRepository.setDishVisible(d.id, visible) }

    fun addDish(name: String, unit: String, photos: List<String> = emptyList()) {
        val region = selectedRegionId.value ?: return
        act("Đã thêm món vào bản nháp") { adminRepository.addDish(region, name, unit, photos) }
    }

    fun editDish(d: AdminDish, name: String, unit: String, description: String?) =
        act("Đã cập nhật món") { adminRepository.updateDish(d.id, name, unit, description) }

    fun setUserLocked(u: AdminUser, locked: Boolean) =
        act(if (locked) "Đã khóa tài khoản" else "Đã mở khóa tài khoản") { adminRepository.setUserLocked(u.uid, locked) }

    // ----- Tài khoản Admin (chuyển từ màn Hồ sơ sang) -----
    val canSeed: Boolean = seeder != null
    fun seedSampleData() {
        val s = seeder ?: return
        scope.launch {
            message.value = "Đang nạp dữ liệu mẫu…"
            message.value = s.seed().fold(
                onSuccess = {
                    val removed = s.lastRemovedCount
                    "Đã nạp $it document lên Firestore" + if (removed > 0) ", xoá $removed quán mẫu cũ" else ""
                },
                onFailure = { "Nạp dữ liệu mẫu lỗi: ${it.message}" },
            )
        }
    }

    /** Debug: gắn ảnh minh hoạ (Wikimedia Commons) cho đặc sản và quán ở TP.HCM. */
    val canAddIllustrations: Boolean =
        seeder != null && imageUploader is com.example.foodmapvn.data.cloudinary.CloudinaryImageUploader
    val addingIllustrations = MutableStateFlow(false)
    fun addHcmIllustrationPhotos() {
        val up = imageUploader as? com.example.foodmapvn.data.cloudinary.CloudinaryImageUploader ?: return
        if (addingIllustrations.value) return
        addingIllustrations.value = true
        scope.launch {
            val tool = com.example.foodmapvn.data.firebase.HcmIllustrationPhotos(
                com.google.firebase.firestore.FirebaseFirestore.getInstance(), up,
            )
            message.value = "Đang gắn ảnh minh hoạ TP.HCM…"
            message.value = tool.attachAll { /* tiến độ: ghi log, không làm phiền snackbar */ android.util.Log.d("FoodMap", it) }
                .fold(onSuccess = { it }, onFailure = { "Gắn ảnh lỗi: ${it.message}" })
            addingIllustrations.value = false
        }
    }

    val cleaning = MutableStateFlow(false)
    /** Dọn dữ liệu thử (tên "Mẫu", đề xuất cũ, số liệu hồ sơ giả). */
    fun cleanupSampleData() {
        if (cleaning.value) return
        scope.launch {
            cleaning.value = true
            message.value = "Đang dọn dữ liệu thử…"
            adminRepository.cleanupSampleData()
                .onSuccess { message.value = it }
                .onFailure { message.value = it.message ?: "Dọn dữ liệu lỗi" }
            cleaning.value = false
        }
    }

    fun signOut() = authRepository.signOut()

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                AdminViewModel(c.adminRepository, c.businessRepository, c.authRepository, c.seeder, c.imageUploader, c.imageCompressor)
            }
        }
    }
}
