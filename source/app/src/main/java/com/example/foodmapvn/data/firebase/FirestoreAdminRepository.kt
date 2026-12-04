package com.example.foodmapvn.data.firebase

import com.example.foodmapvn.data.repository.MyPlaceRepository
import com.example.foodmapvn.data.firebase.mapper.toAdminDish
import com.example.foodmapvn.data.firebase.mapper.toAdminRegion
import com.example.foodmapvn.data.firebase.mapper.toAdminUser
import com.example.foodmapvn.data.firebase.mapper.toPlaceSuggestion
import com.example.foodmapvn.data.model.AdminBusiness
import com.example.foodmapvn.data.model.AdminCheckIn
import com.example.foodmapvn.data.model.AdminDish
import com.example.foodmapvn.data.model.BusinessStatus
import com.example.foodmapvn.data.model.BusinessType
import com.example.foodmapvn.data.model.NewPlaceInput
import com.example.foodmapvn.data.model.AdminPlace
import com.example.foodmapvn.data.model.AdminPlaceDetail
import com.example.foodmapvn.data.model.AdminReview
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.AdminPlaceInfo
import com.example.foodmapvn.data.model.AdminPlaceStatus
import com.example.foodmapvn.data.model.AdminRegion
import com.example.foodmapvn.data.model.AdminReport
import com.example.foodmapvn.data.model.AdminReportStatus
import com.example.foodmapvn.data.model.AdminStats
import com.example.foodmapvn.data.model.AdminSuggestion
import com.example.foodmapvn.data.model.AdminUser
import com.example.foodmapvn.data.model.AdminPendingDish
import com.example.foodmapvn.data.model.AdminMenuItem
import com.example.foodmapvn.data.model.AppealStatus
import com.example.foodmapvn.data.model.PlaceAppeal
import com.example.foodmapvn.data.firebase.mapper.toAppeal
import com.example.foodmapvn.data.model.DishReviewStatus
import com.example.foodmapvn.data.model.FoodArtType
import com.example.foodmapvn.data.model.SuggestionStatus
import com.example.foodmapvn.data.repository.AdminRepository
import com.example.foodmapvn.data.repository.ReportReason
import com.example.foodmapvn.domain.BusinessRules
import com.example.foodmapvn.domain.GeoUtils
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.WriteBatch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Admin trên Firestore. Mọi lệnh ghi đều phải qua firestore.rules > isAdmin()
 * (tài khoản có users/{uid}.role == "admin"); nếu không sẽ báo PERMISSION_DENIED.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreAdminRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val rules: BusinessRules = BusinessRules(),
    /** Tính lại uy tín / số check-in / cảnh báo giá của quán (FirestorePlaceRepository.recalculateTrust). */
    private val recalculatePlace: suspend (String) -> Unit = {},
    private val priceCalculator: com.example.foodmapvn.domain.PriceWarningCalculator = com.example.foodmapvn.domain.PriceWarningCalculator(rules),
) : AdminRepository {

    // ---------- tiện ích ----------
    private fun adminUid(): String = auth.currentUser?.uid ?: error("Bạn cần đăng nhập bằng tài khoản Admin")

    private fun DocumentSnapshot.ts(field: String): Timestamp? = try { getTimestamp(field) } catch (e: Exception) { null }

    private fun date(ts: Timestamp?): String? =
        ts?.toDate()?.let { SimpleDateFormat("dd/MM/yyyy", Locale.US).format(it) }

    private fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private suspend fun attempt(block: suspend () -> Unit): Result<Unit> = try {
        block(); Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        val msg = when {
            e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Không có quyền: tài khoản chưa có role admin hoặc Rules chưa được Publish bản mới"
            e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
                "Không có kết nối mạng"
            else -> e.message ?: "Đã có lỗi xảy ra"
        }
        Result.failure(Exception(msg, e))
    }

    private suspend fun docs(collection: String): List<DocumentSnapshot> = runCatching {
        db.collection(collection).get().awaitTask().documents
    }.getOrDefault(emptyList())

    private suspend fun nameMap(collection: String): Map<String, String> =
        docs(collection).associate { it.id to (it.getString("name") ?: it.id) }

    private suspend fun doc(collection: String, id: String): DocumentSnapshot? =
        if (id.isBlank()) null else runCatching { db.collection(collection).document(id).get().awaitTask() }.getOrNull()

    private fun art(d: DocumentSnapshot?): FoodArtType =
        d?.getString("art")?.let { runCatching { FoodArtType.valueOf(it) }.getOrNull() } ?: FoodArtType.BUN_BO

    private fun DocumentSnapshot.statInt(vararg keys: String): Int {
        val stats = get("stats") as? Map<*, *> ?: return 0
        return keys.firstNotNullOfOrNull { (stats[it] as? Number)?.toInt() } ?: 0
    }

    // ---------- UC-20 Tổng quan ----------
    override fun getAdminName(): Flow<String> {
        val uid = auth.currentUser?.uid ?: return flowOf("Admin")
        return db.collection(FirestorePaths.USERS).document(uid).asFlow()
            .map { it.getString("name")?.takeIf(String::isNotBlank) ?: "Admin" }
            .catch { emit("Admin") }
    }

    override fun getStats(): Flow<AdminStats> = getStats(null)

    override fun getStats(regionId: String?): Flow<AdminStats> {
        val twoWeeksAgo = Timestamp(Date(System.currentTimeMillis() - 14L * 24 * 3600 * 1000))
        val flows = listOf(
            db.collection(FirestorePaths.SUGGESTIONS).whereEqualTo("status", "pending").asFlow(),
            db.collection(FirestorePaths.REPORTS).whereEqualTo("status", "pending").asFlow(),
            db.collection(FirestorePaths.PLACES).asFlow(),
            db.collection(FirestorePaths.REVIEWS).whereGreaterThan("createdAt", twoWeeksAgo).asFlow(),
            db.collection(FirestorePaths.REGIONS).asFlow(),
            db.collection(FirestorePaths.DISHES).asFlow(),
            db.collection(FirestorePaths.USERS).asFlow(),
            db.collection(FirestorePaths.APPEALS).whereEqualTo("status", "pending").asFlow(),
        )
        return combine(flows) { s ->
            val today = startOfToday()
            val weekAgo = System.currentTimeMillis() - 7L * 24 * 3600 * 1000
            fun inRegion(d: DocumentSnapshot) = regionId == null || d.getString("regionId") == regionId
            val places = s[2].documents.filter(::inRegion)
            val placeIds = places.map { it.id }.toSet()
            val suggestions = s[0].documents.filter(::inRegion)
            val warned = places.filter { it.getBoolean("priceWarning") == true }
            val reviews = s[3].documents
                .filter { regionId == null || it.getString("placeId") in placeIds }
                .filter { (it.getString("status") ?: "visible") == "visible" }
            val reviewMillis = reviews.mapNotNull { it.ts("createdAt")?.toDate()?.time }
            AdminStats(
                pendingSuggestions = suggestions.size,
                suggestionsToday = suggestions.count { (it.ts("createdAt")?.toDate()?.time ?: 0L) >= today },
                newReports = s[1].size(),
                reportsToday = s[1].documents.count { (it.ts("createdAt")?.toDate()?.time ?: 0L) >= today },
                warnedPlaces = warned.size,
                warnedRegions = warned.mapNotNull { it.getString("regionId") }.distinct().size,
                reviewsThisWeek = reviewMillis.count { it >= weekAgo },
                reviewsLastWeek = reviewMillis.count { it < weekAgo },
                regionCount = if (regionId == null) s[4].size() else 1,
                dishCount = s[5].documents.count(::inRegion),
                userCount = s[6].size(),
                placeCount = places.count { (it.getString("status") ?: "active") == "active" },
                suspendedPlaces = places.count { it.getString("status") == "hidden" },
                closedPlaces = places.count { it.getString("status") == "closed" },
                pendingDishes = s[5].documents.filter(::inRegion).count(::isPendingOwnerDish),
                pendingAppeals = s[7].documents.count(::inRegion),
            )
        }.catch { emit(AdminStats()) }
    }

    // ---------- Duyệt món chủ quán thêm ----------
    /** Món chủ quán thêm (có createdBy), còn ẩn, chưa được duyệt / từ chối. */
    private fun isPendingOwnerDish(d: DocumentSnapshot): Boolean =
        d.getString("status") == "hidden" && !d.getString("createdBy").isNullOrBlank() &&
            DishReviewStatus.from(d.getString("reviewStatus")) == DishReviewStatus.PENDING

    override fun getOwnerDishes(status: DishReviewStatus): Flow<List<AdminPendingDish>> =
        db.collection(FirestorePaths.DISHES).whereEqualTo("status", if (status == DishReviewStatus.APPROVED) "active" else "hidden")
            .asFlow("món chờ duyệt")
            .map { snap ->
                val regions = nameMap(FirestorePaths.REGIONS)
                val users = mutableMapOf<String, DocumentSnapshot?>()
                snap.documents
                    .filter { !it.getString("createdBy").isNullOrBlank() }
                    .filter { d ->
                        when (status) {
                            DishReviewStatus.PENDING -> isPendingOwnerDish(d)
                            else -> d.getString("reviewStatus") == status.code
                        }
                    }
                    .map { d ->
                        val owner = d.getString("createdBy").orEmpty()
                        val user = users.getOrPut(owner) { doc(FirestorePaths.USERS, owner) }
                        // Quán có món này trong menu (ưu tiên quán của chính chủ quán)
                        val places = runCatching {
                            db.collection(FirestorePaths.PLACES).whereArrayContains("dishIds", d.id).get().awaitTask().documents
                        }.getOrDefault(emptyList())
                        val place = places.firstOrNull { it.getString("suggestedBy") == owner } ?: places.firstOrNull()
                        val item = (place?.get("menu") as? List<*>).orEmpty().mapNotNull { it as? Map<*, *> }
                            .firstOrNull { it["dishId"] == d.id }
                        val regionId = d.getString("regionId").orEmpty()
                        val menuPhotos = (item?.get("photos") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
                        AdminPendingDish(
                            dish = d.toAdminDish().let { it.copy(photos = menuPhotos.ifEmpty { it.photos }) },
                            regionId = regionId,
                            regionName = regions[regionId] ?: "—",
                            ownerUid = owner,
                            ownerName = user?.getString("name") ?: "—",
                            placeId = place?.id,
                            placeName = place?.getString("name"),
                            placeAddress = place?.getString("address"),
                            price = (item?.get("price") as? Number)?.toLong(),
                            tips = (d.get("tips") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty(),
                            createdAtMillis = (d.ts("createdAt") ?: d.ts("reviewedAt"))?.toDate()?.time,
                            status = if (status == DishReviewStatus.PENDING) DishReviewStatus.PENDING else status,
                            rejectReason = d.getString("rejectReason"),
                        )
                    }
                    .sortedWith(
                        if (status == DishReviewStatus.PENDING) compareBy<AdminPendingDish> { it.createdAtMillis ?: Long.MAX_VALUE } // cũ nhất trước
                        else compareByDescending<AdminPendingDish> { it.createdAtMillis ?: 0L },
                    )
            }
            .catch { emit(emptyList()) }

    override suspend fun approveDish(item: AdminPendingDish): Result<Unit> = attempt {
        val admin = adminUid()
        val d = item.dish
        require(d.photos.isNotEmpty()) { "Món cần ít nhất 1 ảnh trước khi duyệt (bấm Sửa để thêm)" }
        db.batch().apply {
            update(
                db.collection(FirestorePaths.DISHES).document(d.id),
                mapOf(
                    "status" to "active", "reviewStatus" to DishReviewStatus.APPROVED.code,
                    "reviewedAt" to FieldValue.serverTimestamp(), "reviewedBy" to admin,
                    "rejectReason" to FieldValue.delete(),
                ),
            )
            set(
                notification(item.ownerUid),
                mapOf(
                    "type" to "DISH_APPROVED", "title" to "Món mới đã được duyệt",
                    "body" to "Món \"${d.name}\"" + (item.placeName?.let { " ở quán \"$it\"" } ?: "") + " đã hiển thị cho mọi người.",
                    "read" to false, "createdAt" to FieldValue.serverTimestamp(),
                ) + (item.placeId?.let { mapOf("refId" to it) } ?: emptyMap()),
            )
        }.commit().awaitTask()
        runCatching { db.collection(FirestorePaths.REGIONS).document(item.regionId).update("dishCount", FieldValue.increment(1)).awaitTask() }
    }

    override suspend fun rejectDish(item: AdminPendingDish, reason: String): Result<Unit> = attempt {
        val why = reason.trim()
        require(why.isNotEmpty()) { "Cần nhập lý do từ chối" }
        val d = item.dish
        db.batch().apply {
            update(
                db.collection(FirestorePaths.DISHES).document(d.id),
                mapOf(
                    "reviewStatus" to DishReviewStatus.REJECTED.code, "rejectReason" to why,
                    "reviewedAt" to FieldValue.serverTimestamp(), "reviewedBy" to adminUid(),
                ),
            )
            set(
                notification(item.ownerUid),
                mapOf(
                    "type" to "DISH_REJECTED", "title" to "Món mới bị từ chối",
                    "body" to "Món \"${d.name}\": $why. Sửa lại món trong \"Quán của tôi\" để gửi duyệt lại.",
                    "read" to false, "createdAt" to FieldValue.serverTimestamp(),
                ) + (item.placeId?.let { mapOf("refId" to it) } ?: emptyMap()),
            )
        }.commit().awaitTask()
    }

    // ---------- UC-17 Duyệt quán ----------
    override fun getSuggestions(status: SuggestionStatus): Flow<List<AdminSuggestion>> =
        db.collection(FirestorePaths.SUGGESTIONS).whereEqualTo("status", status.name.lowercase()).asFlow("đề xuất quán")
            .map { snap ->
                val dishes = docs(FirestorePaths.DISHES).associateBy { it.id }
                val regions = nameMap(FirestorePaths.REGIONS)
                val users = mutableMapOf<String, DocumentSnapshot?>()
                // BR-11: chỉ kiểm tra quán trùng cho đề xuất đang chờ
                val placesByRegion = mutableMapOf<String, List<DocumentSnapshot>>()
                snap.documents
                    .sortedWith(
                        if (status == SuggestionStatus.PENDING) compareBy<DocumentSnapshot> { it.ts("createdAt")?.seconds ?: Long.MAX_VALUE } // cũ nhất trước
                        else compareByDescending<DocumentSnapshot> { it.ts("reviewedAt")?.seconds ?: it.ts("createdAt")?.seconds ?: 0L },
                    )
                    .mapNotNull { d ->
                        val s = d.toPlaceSuggestion() ?: return@mapNotNull null
                        val user = users.getOrPut(s.userId) { doc(FirestorePaths.USERS, s.userId) }
                        val nearby = if (status != SuggestionStatus.PENDING) emptyList() else {
                            val places = placesByRegion.getOrPut(s.regionId) {
                                runCatching {
                                    db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", s.regionId).get().awaitTask().documents
                                }.getOrDefault(emptyList())
                            }
                            places.mapNotNull { p ->
                                val g = p.getGeoPoint("location") ?: return@mapNotNull null
                                val m = GeoUtils.distanceMeters(s.location.latitude, s.location.longitude, g.latitude, g.longitude)
                                if (m <= rules.duplicatePlaceRadiusMeters) (p.getString("name") ?: "—") to m.toInt() else null
                            }
                        }
                        AdminSuggestion(
                            suggestion = s,
                            dishName = dishes[s.dishId]?.getString("name") ?: s.dishName?.let { "$it (món mới)" } ?: "—",
                            regionName = regions[s.regionId] ?: "—",
                            proposerName = user?.getString("name") ?: "—",
                            dishArt = art(dishes[s.dishId]),
                            proposerCheckIns = user?.statInt("checkInCount", "checkIns") ?: 0,
                            createdAtMillis = d.ts("createdAt")?.toDate()?.time,
                            nearbyPlaces = nearby,
                        )
                    }
            }.catch { emit(emptyList()) }

    private fun notification(userId: String) =
        db.collection(FirestorePaths.USERS).document(userId).collection(FirestorePaths.NOTIFICATIONS).document()

    override suspend fun updateSuggestion(
        id: String, name: String, address: String, price: Long?, openHours: String?, location: LatLng?,
        dishId: String?, dishName: String?, category: String?, description: String?,
    ): Result<Unit> = attempt {
        require(name.isNotBlank()) { "Cần nhập tên quán" }
        require(address.isNotBlank()) { "Cần nhập địa chỉ" }
        val data = mutableMapOf<String, Any>(
            "name" to name.trim(), "address" to address.trim(),
            "price" to (price ?: FieldValue.delete()),
            "openHours" to (openHours?.trim()?.takeIf { it.isNotEmpty() } ?: FieldValue.delete()),
        )
        location?.let { data["location"] = GeoPoint(it.latitude, it.longitude) }
        dishId?.takeIf { it.isNotBlank() }?.let { data["dishId"] = it }
        dishName?.trim()?.takeIf { it.isNotEmpty() }?.let { data["dishName"] = it }
        category?.let { data["category"] = it }
        description?.let { data["description"] = it.trim().takeIf(String::isNotEmpty)?.take(1000) ?: FieldValue.delete() }
        db.collection(FirestorePaths.SUGGESTIONS).document(id).update(data).awaitTask()
    }

    /** Trường cần ghi khi Admin sửa quán (kèm vị trí chọn trên bản đồ nếu có). */
    private fun placeInfoData(info: AdminPlaceInfo): Map<String, Any> = buildMap {
        put("name", info.name.trim())
        put("address", info.address.trim())
        put("openTime", info.openTime?.trim()?.takeIf(String::isNotEmpty) ?: FieldValue.delete())
        put("closeTime", info.closeTime?.trim()?.takeIf(String::isNotEmpty) ?: FieldValue.delete())
        info.location?.let { put("location", GeoPoint(it.latitude, it.longitude)) }
        info.category?.let { put("category", it) }
        info.description?.let { put("description", it.trim().takeIf(String::isNotEmpty)?.take(1000) ?: FieldValue.delete()) }
    }

    /** Quán không được trùng vị trí (cách nhau ≥ 2 m): chỉ kiểm tra khi có đổi vị trí. */
    private suspend fun checkLocation(placeId: String, location: LatLng?) {
        location ?: return
        val regionId = doc(FirestorePaths.PLACES, placeId)?.getString("regionId") ?: return
        placeTooClose(db, regionId, location, excludePlaceId = placeId, rules = rules)?.let { error(it) }
    }

    override suspend fun approveSuggestion(item: AdminSuggestion): Result<Unit> = attempt {
        val s = item.suggestion
        val admin = adminUid()
        placeTooClose(db, s.regionId, s.location, rules = rules)?.let { error(it) }
        val placeRef = db.collection(FirestorePaths.PLACES).document()
        // Đủ trường bắt buộc của isValidPlace (firestore.rules)
        val place = hashMapOf<String, Any?>(
            "regionId" to s.regionId, "name" to s.name, "address" to s.address,
            "location" to GeoPoint(s.location.latitude, s.location.longitude),
            "status" to "active", "trustScore" to 50, "isVerified" to false, "priceWarning" to false,
            "reviewCount" to 0, "checkInCount" to 0, "dishIds" to listOf(s.dishId),
            "createdAt" to FieldValue.serverTimestamp(), "suggestedBy" to s.userId,
        )
        s.openHours?.split("-", "–")?.map { it.trim() }?.takeIf { it.size == 2 && it.all { t -> t.isNotEmpty() } }
            ?.let { place["openTime"] = it[0]; place["closeTime"] = it[1] }
        val suggestionPhotos = s.photos.ifEmpty { listOfNotNull(s.photoUrl) }.take(5)
        if (suggestionPhotos.isNotEmpty()) place["photos"] = suggestionPhotos
        // Món chính trong thực đơn: giá + ảnh món chính chủ quán tải lúc đề xuất (tách riêng với ảnh quán),
        // để Khám phá có ảnh món ngay. Ảnh quán không dùng làm ảnh món (quy tắc DishPhotos).
        val dishPhotos = s.dishPhotos.filter { it.isNotBlank() }
        fun menuItem(name: String?): Map<String, Any>? {
            if (s.price == null && dishPhotos.isEmpty()) return null
            return buildMap {
                put("dishId", s.dishId)
                name?.let { put("name", it) }
                s.price?.let { put("price", it) }
                if (dishPhotos.isNotEmpty()) put("photos", dishPhotos.take(MyPlaceRepository.MAX_DISH_PHOTOS))
            }
        }
        s.category?.let { place["category"] = it }
        s.description?.takeIf { it.isNotBlank() }?.let { place["description"] = it }
        menuItem(item.dishName)?.let { place["menu"] = listOf(it) }

        // Món người dùng tự nhập chưa có trong danh mục -> tạo món mới của vùng (hiển thị ngay)
        val dishRef = db.collection(FirestorePaths.DISHES).document(s.dishId)
        val newDish = !(runCatching { dishRef.get().awaitTask().exists() }.getOrDefault(true))
        if (newDish) {
            val name = s.dishName?.trim()?.takeIf { it.isNotEmpty() } ?: error("Đề xuất thiếu tên món")
            dishRef.set(
                mapOf("regionId" to s.regionId, "name" to name, "unit" to "tô", "verifiedPlaceCount" to 0, "status" to "active") +
                    (s.category?.let { mapOf("category" to it) } ?: emptyMap()),
            ).awaitTask()
            runCatching { db.collection(FirestorePaths.REGIONS).document(s.regionId).update("dishCount", FieldValue.increment(1)).awaitTask() }
            menuItem(name)?.let { place["menu"] = listOf(it) } ?: place.remove("menu")
        }
        db.batch().apply {
            set(placeRef, place)
            update(
                db.collection(FirestorePaths.SUGGESTIONS).document(s.id),
                mapOf(
                    "status" to "approved", "reviewedAt" to FieldValue.serverTimestamp(),
                    "reviewedBy" to admin, "placeId" to placeRef.id,
                ),
            )
            set(
                notification(s.userId),
                mapOf(
                    "type" to "SUGGESTION_APPROVED", "title" to "Đề xuất quán đã được duyệt",
                    "body" to "Quán \"${s.name}\" đã được thêm lên bản đồ.", "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(), "refId" to placeRef.id,
                ),
            )
        }.commit().awaitTask()
        // Tăng bộ đếm quán của vùng (lỗi ở bước phụ này không làm hỏng việc duyệt)
        runCatching { db.collection(FirestorePaths.REGIONS).document(s.regionId).update("placeCount", FieldValue.increment(1)).awaitTask() }
    }

    override suspend fun rejectSuggestion(item: AdminSuggestion, reason: String): Result<Unit> = attempt {
        val why = reason.trim()
        require(why.isNotEmpty()) { "Cần nhập lý do từ chối" }
        val s = item.suggestion
        db.batch().apply {
            update(
                db.collection(FirestorePaths.SUGGESTIONS).document(s.id),
                mapOf(
                    "status" to "rejected", "rejectReason" to why,
                    "reviewedAt" to FieldValue.serverTimestamp(), "reviewedBy" to adminUid(),
                ),
            )
            set(
                notification(s.userId),
                mapOf(
                    "type" to "SUGGESTION_REJECTED", "title" to "Đề xuất quán bị từ chối",
                    "body" to "Quán \"${s.name}\": $why", "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(), "refId" to s.id,
                ),
            )
        }.commit().awaitTask()
    }

    // ---------- UC-19 Báo cáo ----------
    override fun getReports(status: AdminReportStatus): Flow<List<AdminReport>> =
        db.collection(FirestorePaths.REPORTS).whereEqualTo("status", status.code).asFlow("báo cáo")
            .map { snap ->
                val regions = nameMap(FirestorePaths.REGIONS)
                val dishNames = nameMap(FirestorePaths.DISHES)
                val users = nameMap(FirestorePaths.USERS)
                val counts = snap.documents.groupingBy { it.getString("targetId") ?: "" }.eachCount()
                snap.documents
                    .sortedByDescending { it.ts("createdAt")?.seconds ?: Long.MAX_VALUE }
                    .map { toReport(it, regions, dishNames, users, counts) }
            }.catch { emit(emptyList()) }

    private suspend fun toReport(
        d: DocumentSnapshot,
        regions: Map<String, String>,
        dishNames: Map<String, String>,
        users: Map<String, String>,
        counts: Map<String, Int>,
    ): AdminReport {
        val type = d.getString("targetType") ?: "PLACE"
        val target = d.getString("targetId") ?: ""
        var quote = d.getString("description")
        val placeId: String?
        val title: String
        if (type == "REVIEW") {
            val review = doc(FirestorePaths.REVIEWS, target)
            placeId = review?.getString("placeId")
            review?.getString("content")?.takeIf { it.isNotBlank() }?.let { quote = it }
            val place = placeId?.let { doc(FirestorePaths.PLACES, it) }
            val dish = (place?.get("dishIds") as? List<*>)?.firstOrNull()?.let { dishNames[it.toString()] }
            title = listOfNotNull(review?.getString("placeName") ?: place?.getString("name") ?: "Đánh giá đã xoá", dish).joinToString(" · ")
        } else {
            placeId = target
            val place = doc(FirestorePaths.PLACES, target)
            title = listOfNotNull(place?.getString("name") ?: "Quán đã xoá", place?.getString("regionId")?.let { regions[it] }).joinToString(" · ")
        }
        return AdminReport(
            id = d.id, targetType = type, targetId = target, title = title, quote = quote,
            reasonCode = d.getString("reason") ?: "OTHER",
            reporterName = users[d.getString("reporterId") ?: ""] ?: "—",
            status = AdminReportStatus.from(d.getString("status")),
            createdAt = date(d.ts("createdAt")),
            createdAtMillis = d.ts("createdAt")?.toDate()?.time,
            sameTargetCount = counts[target] ?: 1,
            placeId = placeId,
            result = d.getString("result"),
        )
    }

    private fun closeReport(batch: WriteBatch, report: AdminReport, status: String, result: String) {
        batch.update(
            db.collection(FirestorePaths.REPORTS).document(report.id),
            mapOf("status" to status, "handledBy" to adminUid(), "result" to result),
        )
    }

    /**
     * BR-08 "−5 × vi phạm": báo cáo quán được Admin xác nhận -> tăng violations và trừ điểm uy tín ngay.
     * FirestorePlaceRepository.recalculateTrust đọc lại violations ở lần tính sau.
     */
    private suspend fun penalize(batch: WriteBatch, placeId: String?) {
        if (placeId.isNullOrBlank()) return
        val place = doc(FirestorePaths.PLACES, placeId) ?: return
        if (!place.exists()) return
        val score = (place.getLong("trustScore") ?: 50L).toInt()
        batch.update(
            place.reference,
            mapOf(
                "violations" to FieldValue.increment(1),
                "trustScore" to (score - rules.trustPenaltyPerViolation).coerceIn(0, 100),
            ),
        )
    }

    override suspend fun dismissReport(report: AdminReport): Result<Unit> = attempt {
        db.batch().also { closeReport(it, report, "dismissed", "Bỏ qua") }.commit().awaitTask()
    }

    override suspend fun hideReportedReview(report: AdminReport): Result<Unit> = attempt {
        db.batch().also {
            it.update(db.collection(FirestorePaths.REVIEWS).document(report.targetId), "status", "hidden")
            closeReport(it, report, "resolved", "Đã ẩn đánh giá")
        }.commit().awaitTask()
    }

    override suspend fun markPlaceClosed(report: AdminReport): Result<Unit> = attempt {
        val reason = "Bị người dùng báo cáo: ${report.reasonLabel}" + (report.quote?.takeIf { it.isNotBlank() }?.let { " – \"$it\"" } ?: "")
        val place = doc(FirestorePaths.PLACES, report.targetId)
        db.batch().also {
            it.update(
                db.collection(FirestorePaths.PLACES).document(report.targetId),
                mapOf("status" to "closed", "statusReason" to reason, "statusChangedAt" to FieldValue.serverTimestamp()),
            )
            closeReport(it, report, "resolved", "Đã đánh dấu đóng cửa")
            notifyOwner(it, place, "PLACE_CLOSED", "Quán bị đánh dấu đóng cửa", reason)
        }.commit().awaitTask()
    }

    override suspend fun applyStatusFromReport(report: AdminReport, status: AdminPlaceStatus, reason: String?): Result<Unit> = attempt {
        val placeId = report.placeId ?: report.targetId
        setPlaceStatus(placeId, status, reason).getOrThrow()
        db.batch().also { b ->
            closeReport(b, report, "resolved", if (status == AdminPlaceStatus.CLOSED) "Đã đánh dấu đóng cửa" else "Đã tạm ngưng quán")
        }.commit().awaitTask()
    }

    override suspend fun resolveReport(report: AdminReport): Result<Unit> = attempt {
        val place = if (report.targetType == "PLACE") doc(FirestorePaths.PLACES, report.targetId) else null
        db.batch().also {
            if (report.targetType == "PLACE") penalize(it, report.targetId)
            closeReport(it, report, "resolved", if (report.targetType == "PLACE") "Đã cảnh cáo quán" else "Đã xử lý")
            notifyOwner(
                it, place, "PLACE_WARNED", "Quán bị cảnh cáo",
                "Báo cáo \"${report.reasonLabel}\" đã được xác nhận, quán bị trừ ${rules.trustPenaltyPerViolation} điểm uy tín.",
            )
        }.commit().awaitTask()
    }

    /**
     * Gửi thông báo cho chủ quán (places.suggestedBy). Quán không có chủ (Admin tạo) thì bỏ qua.
     * refId = id quán để mở "Quán của tôi" / chi tiết quán.
     */
    private fun notifyOwner(batch: WriteBatch, place: DocumentSnapshot?, type: String, title: String, body: String) {
        val p = place?.takeIf { it.exists() } ?: return
        val owner = p.getString("suggestedBy")?.takeIf { it.isNotBlank() } ?: return
        val name = p.getString("name") ?: "Quán của bạn"
        batch.set(
            notification(owner),
            mapOf(
                "type" to type, "title" to "$title: $name", "body" to body, "read" to false,
                "createdAt" to FieldValue.serverTimestamp(), "refId" to p.id,
            ),
        )
    }

    /**
     * Admin vừa sửa / xoá quán -> báo chủ quán ngay (ghi riêng, sau khi thao tác chính đã thành công).
     * Bỏ qua khi quán không có chủ hoặc chính Admin là chủ quán. Lỗi gửi thông báo không làm hỏng thao tác chính.
     */
    private suspend fun notifyOwnerChanged(place: DocumentSnapshot?, type: String, title: String, body: String) {
        val owner = place?.takeIf { it.exists() }?.getString("suggestedBy")?.takeIf { it.isNotBlank() } ?: return
        if (owner == auth.currentUser?.uid) return
        runCatching {
            db.batch().also { notifyOwner(it, place, type, title, body) }.commit().awaitTask()
        }
    }

    /** Mô tả các trường thông tin quán Admin đã đổi, vd. "tên quán, giờ mở cửa". */
    private fun changedInfoFields(old: DocumentSnapshot?, info: AdminPlaceInfo): String {
        old ?: return "thông tin quán"
        val changed = buildList {
            if ((old.getString("name") ?: "").trim() != info.name.trim()) add("tên quán")
            if ((old.getString("address") ?: "").trim() != info.address.trim()) add("địa chỉ")
            if ((old.getString("openTime") ?: "") != (info.openTime?.trim() ?: "") ||
                (old.getString("closeTime") ?: "") != (info.closeTime?.trim() ?: "")
            ) add("giờ mở cửa")
            info.location?.let { l ->
                val g = old.getGeoPoint("location")
                if (g == null || com.example.foodmapvn.domain.GeoUtils.distanceMeters(g.latitude, g.longitude, l.latitude, l.longitude) > 1.0) add("vị trí trên bản đồ")
            }
            info.category?.let { if (it != old.getString("category")) add("loại món") }
            info.description?.let { if (it.trim() != (old.getString("description") ?: "").trim()) add("mô tả") }
        }
        return changed.joinToString(", ").ifEmpty { "thông tin quán" }
    }

    // ---------- Kháng cáo của chủ quán ----------
    override fun getAppeals(status: AppealStatus): Flow<List<PlaceAppeal>> =
        db.collection(FirestorePaths.APPEALS).whereEqualTo("status", status.code).asFlow("kháng cáo")
            .map { snap ->
                snap.documents.mapNotNull { it.toAppeal() }.sortedWith(
                    if (status == AppealStatus.PENDING) compareBy<PlaceAppeal> { it.createdAtMillis ?: Long.MAX_VALUE }
                    else compareByDescending<PlaceAppeal> { it.createdAtMillis ?: 0L },
                )
            }
            .catch { emit(emptyList()) }

    override suspend fun acceptAppeal(appeal: PlaceAppeal, note: String?): Result<Unit> = attempt {
        val place = doc(FirestorePaths.PLACES, appeal.placeId)
        require(place?.exists() == true) { "Quán không còn tồn tại" }
        val extra = note?.trim()?.takeIf { it.isNotEmpty() }
        db.batch().also {
            it.update(
                db.collection(FirestorePaths.PLACES).document(appeal.placeId),
                mapOf("status" to "active", "statusReason" to FieldValue.delete(), "statusChangedAt" to FieldValue.serverTimestamp()),
            )
            it.update(
                db.collection(FirestorePaths.APPEALS).document(appeal.id),
                buildMap<String, Any> {
                    put("status", AppealStatus.ACCEPTED.code); put("reviewedAt", FieldValue.serverTimestamp()); put("reviewedBy", adminUid())
                    extra?.let { n -> put("adminNote", n) }
                },
            )
            notifyOwner(
                it, place, "PLACE_REOPENED", "Kháng cáo được chấp nhận",
                "Quán đã hoạt động lại và hiện cho khách." + (extra?.let { n -> " Ghi chú của Admin: $n" } ?: ""),
            )
        }.commit().awaitTask()
    }

    override suspend fun rejectAppeal(appeal: PlaceAppeal, reason: String): Result<Unit> = attempt {
        val why = reason.trim()
        require(why.isNotEmpty()) { "Cần nhập lý do" }
        val place = doc(FirestorePaths.PLACES, appeal.placeId)
        db.batch().also {
            it.update(
                db.collection(FirestorePaths.APPEALS).document(appeal.id),
                mapOf(
                    "status" to AppealStatus.REJECTED.code, "rejectReason" to why,
                    "reviewedAt" to FieldValue.serverTimestamp(), "reviewedBy" to adminUid(),
                ),
            )
            notifyOwner(it, place, "APPEAL_REJECTED", "Kháng cáo bị từ chối", "Admin giữ nguyên quyết định: $why")
        }.commit().awaitTask()
    }

    override suspend fun getPlaceInfo(placeId: String): AdminPlaceInfo? =
        doc(FirestorePaths.PLACES, placeId)?.takeIf { it.exists() }?.let {
            AdminPlaceInfo(
                name = it.getString("name") ?: "",
                address = it.getString("address") ?: "",
                openTime = it.getString("openTime"),
                closeTime = it.getString("closeTime"),
                location = it.getGeoPoint("location")?.let { g -> LatLng(g.latitude, g.longitude) },
                description = it.getString("description"),
            )
        }

    override suspend fun fixPlaceInfo(report: AdminReport, info: AdminPlaceInfo): Result<Unit> = attempt {
        val placeId = report.placeId ?: report.targetId
        require(info.name.isNotBlank()) { "Cần nhập tên quán" }
        require(info.address.isNotBlank()) { "Cần nhập địa chỉ" }
        checkLocation(placeId, info.location)
        val old = doc(FirestorePaths.PLACES, placeId)
        val fields = changedInfoFields(old, info)
        db.batch().also {
            it.update(db.collection(FirestorePaths.PLACES).document(placeId), placeInfoData(info))
            penalize(it, placeId)
            closeReport(it, report, "resolved", "Đã sửa thông tin quán")
        }.commit().awaitTask()
        notifyOwnerChanged(old, "PLACE_UPDATED", "Admin đã sửa thông tin quán", "Sửa theo báo cáo của người dùng: $fields. Kiểm tra lại trong \"Quán của tôi\".")
    }

    // ---------- UC-18 Đặc sản & vùng ----------
    override fun getRegions(): Flow<List<AdminRegion>> =
        db.collection(FirestorePaths.REGIONS).asFlow("vùng").map { snap ->
            snap.documents.map { it.toAdminRegion() }.sortedBy { it.name }
        }.catch { emit(emptyList()) }

    override fun getDishes(regionId: String): Flow<List<AdminDish>> =
        combine(
            db.collection(FirestorePaths.DISHES).whereEqualTo("regionId", regionId).asFlow("món của vùng"),
            db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", regionId).asFlow("quán của vùng"),
        ) { snap, placeSnap ->
            // Quán đang hoạt động của vùng: đếm số quán thật bán từng món (ảnh: chỉ ảnh cài cho món, không mượn)
            val places = placeSnap.documents.filter { (it.getString("status") ?: "active") == "active" }
            snap.documents.map { d ->
                val dish = d.toAdminDish()
                val serving = places.filter { p -> (p.get("dishIds") as? List<*>)?.contains(d.id) == true }
                dish.copy(placeCount = serving.size, imageUrl = dish.imageUrl ?: dish.photos.firstOrNull())
            }.sortedBy { it.name }
        }.catch { emit(emptyList()) }

    override suspend fun setDishVisible(dishId: String, visible: Boolean): Result<Unit> = attempt {
        db.collection(FirestorePaths.DISHES).document(dishId)
            .update("status", if (visible) "active" else "hidden").awaitTask()
    }

    override suspend fun addDish(regionId: String, name: String, unit: String): Result<Unit> = addDish(regionId, name, unit, emptyList())

    override suspend fun addDish(regionId: String, name: String, unit: String, photos: List<String>): Result<Unit> = attempt {
        val n = name.trim()
        require(n.isNotEmpty()) { "Cần nhập tên món" }
        // Món mới vào "Bản nháp" (hidden) để Admin bổ sung rồi mới hiển thị cho người dùng
        db.collection(FirestorePaths.DISHES).document().set(
            mapOf(
                "regionId" to regionId, "name" to n, "unit" to unit,
                "verifiedPlaceCount" to 0, "status" to "hidden",
            ) + (photos.takeIf { it.isNotEmpty() }?.take(5)?.let { mapOf("photos" to it, "imageUrl" to it.first()) } ?: emptyMap()),
        ).awaitTask()
        runCatching { db.collection(FirestorePaths.REGIONS).document(regionId).update("dishCount", FieldValue.increment(1)).awaitTask() }
    }

    override suspend fun updateDish(
        dishId: String, name: String, unit: String, description: String?,
        bestTime: String?, art: String?, imageUrl: String?, photos: List<String>?,
    ): Result<Unit> = attempt {
        require(name.isNotBlank()) { "Cần nhập tên món" }
        photos?.let { require(it.size <= 5) { "Tối đa 5 ảnh" } }
        fun opt(v: String?): Any = v?.trim()?.takeIf(String::isNotEmpty) ?: FieldValue.delete()
        db.collection(FirestorePaths.DISHES).document(dishId).update(
            mapOf(
                "name" to name.trim(), "unit" to unit,
                "description" to opt(description),
                "bestTime" to opt(bestTime),
                // Rules chỉ cho 3 hình minh hoạ BUN_BO / CHE / COM_HEN
                "art" to (art?.takeIf { it in setOf("BUN_BO", "CHE", "COM_HEN") } ?: FieldValue.delete()),
            ) + (
                // Đặc sản không còn ảnh: chỉ ghi ảnh khi có truyền vào (dữ liệu cũ giữ nguyên)
                if (photos == null) emptyMap() else mapOf(
                    "imageUrl" to opt(photos.firstOrNull() ?: imageUrl),
                    "photos" to (photos.takeIf { it.isNotEmpty() }?.take(5) ?: FieldValue.delete()),
                )
            ),
        ).awaitTask()
    }

    override suspend fun deleteDish(dishId: String, regionId: String): Result<Unit> = attempt {
        db.collection(FirestorePaths.DISHES).document(dishId).delete().awaitTask()
        runCatching { db.collection(FirestorePaths.REGIONS).document(regionId).update("dishCount", FieldValue.increment(-1)).awaitTask() }
    }

    // ---------- Vùng ----------
    override suspend fun initRegion(id: String, name: String, center: LatLng): Result<Unit> = attempt {
        val dishCount = runCatching { db.collection(FirestorePaths.DISHES).whereEqualTo("regionId", id).get().awaitTask().size() }.getOrDefault(0)
        val placeCount = runCatching {
            db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", id).get().awaitTask().documents
                .count { (it.getString("status") ?: "active") == "active" }
        }.getOrDefault(0)
        db.collection(FirestorePaths.REGIONS).document(id).set(
            mapOf(
                "name" to name, "center" to GeoPoint(center.latitude, center.longitude),
                "dishCount" to dishCount, "placeCount" to placeCount, "status" to "active",
            ),
        ).awaitTask()
    }

    override suspend fun setRegionHidden(id: String, hidden: Boolean): Result<Unit> = attempt {
        db.collection(FirestorePaths.REGIONS).document(id).update("status", if (hidden) "hidden" else "active").awaitTask()
    }

    /** Đếm lại số món đang hiển thị và số quán đang hoạt động của vùng (bộ đếm có thể lệch sau khi thêm / xoá). */
    override suspend fun syncRegionCounts(id: String): Result<Unit> = attempt {
        val dishes = db.collection(FirestorePaths.DISHES).whereEqualTo("regionId", id).get().awaitTask().documents
            .count { it.getString("status") != "hidden" }
        val places = db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", id).get().awaitTask().documents
            .count { (it.getString("status") ?: "active") == "active" }
        db.collection(FirestorePaths.REGIONS).document(id).update(mapOf("dishCount" to dishes, "placeCount" to places)).awaitTask()
    }

    // ---------- BR-07 ----------
    override suspend fun clearPriceWarning(placeId: String): Result<Unit> = attempt {
        db.collection(FirestorePaths.PLACES).document(placeId).update(
            mapOf("priceWarning" to false, "priceWarningClearedAt" to FieldValue.serverTimestamp()),
        ).awaitTask()
        runCatching { recalculatePlace(placeId) }
        notifyOwnerChanged(doc(FirestorePaths.PLACES, placeId), "PLACE_UPDATED", "Admin đã gỡ cảnh báo giá", "Quán không còn nhãn cảnh báo giá cao.")
    }

    // ---------- Check-in ----------
    private suspend fun toCheckIns(docs: List<DocumentSnapshot>): List<AdminCheckIn> {
        val users = mutableMapOf<String, String>()
        val places = mutableMapOf<String, String>()
        return docs.sortedByDescending { it.ts("createdAt")?.seconds ?: 0L }.map { c ->
            val uid = c.getString("userId") ?: ""
            val pid = c.getString("placeId") ?: ""
            AdminCheckIn(
                id = c.id,
                userId = uid,
                userName = users.getOrPut(uid) { doc(FirestorePaths.USERS, uid)?.getString("name") ?: "—" },
                placeId = pid,
                placeName = places.getOrPut(pid) { doc(FirestorePaths.PLACES, pid)?.getString("name") ?: "Quán đã xoá" },
                distanceM = (c.getDouble("distanceM") ?: c.getLong("distanceM")?.toDouble() ?: 0.0).toInt(),
                valid = c.getBoolean("valid") != false,
                createdAt = c.ts("createdAt")?.toDate()?.let { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(it) },
                price = c.getLong("price"),
            )
        }
    }

    override fun getPlaceCheckIns(placeId: String): Flow<List<AdminCheckIn>> =
        db.collection(FirestorePaths.CHECKINS).whereEqualTo("placeId", placeId).asFlow("check-in của quán")
            .map { toCheckIns(it.documents) }

    override fun getUserCheckIns(uid: String): Flow<List<AdminCheckIn>> =
        db.collection(FirestorePaths.CHECKINS).whereEqualTo("userId", uid).asFlow("check-in của người dùng")
            .map { toCheckIns(it.documents) }

    /** Huỷ (valid = false) hoặc khôi phục check-in rồi tính lại số check-in, uy tín, "đã xác thực" của quán. */
    override suspend fun setCheckInValid(checkIn: AdminCheckIn, valid: Boolean): Result<Unit> = attempt {
        db.collection(FirestorePaths.CHECKINS).document(checkIn.id).update(
            mapOf(
                "valid" to valid,
                "reviewedBy" to adminUid(),
                "reviewedAt" to FieldValue.serverTimestamp(),
            ),
        ).awaitTask()
        runCatching { recalculatePlace(checkIn.placeId) }
    }

    // ---------- Quản lý quán ----------
    override fun getPlaces(regionId: String): Flow<List<AdminPlace>> =
        db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", regionId).asFlow("quán của vùng").map { snap ->
            snap.documents.map { it.toAdminPlace() }.sortedWith(compareBy<AdminPlace> { it.status.ordinal }.thenBy { it.name })
        }

    override fun getAllPlaces(): Flow<List<AdminPlace>> =
        db.collection(FirestorePaths.PLACES).asFlow("danh sách quán").map { snap ->
            snap.documents.map { it.toAdminPlace() }.sortedWith(compareBy<AdminPlace> { it.status.ordinal }.thenBy { it.name })
        }

    private fun DocumentSnapshot.toAdminPlace(): AdminPlace {
        val d = this
        return AdminPlace(
                    id = d.id,
                    name = d.getString("name") ?: d.id,
                    address = d.getString("address") ?: "",
                    status = AdminPlaceStatus.from(d.getString("status")),
                    trustScore = (d.getLong("trustScore") ?: 0L).toInt(),
                    reviewCount = (d.getLong("reviewCount") ?: 0L).toInt(),
                    violations = (d.getLong("violations") ?: 0L).toInt(),
                    priceWarning = d.getBoolean("priceWarning") ?: false,
                    imageUrl = (d.get("photos") as? List<*>)?.firstOrNull()?.toString(),
                    regionId = d.getString("regionId") ?: "",
                    dishIds = (d.get("dishIds") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty(),
                )
    }

    override suspend fun setPlaceStatus(placeId: String, status: AdminPlaceStatus): Result<Unit> = setPlaceStatus(placeId, status, null)

    override suspend fun setPlaceStatus(placeId: String, status: AdminPlaceStatus, reason: String?): Result<Unit> = attempt {
        val place = doc(FirestorePaths.PLACES, placeId)
        val why = reason?.trim()?.takeIf { it.isNotEmpty() }
        db.batch().also {
            it.update(
                db.collection(FirestorePaths.PLACES).document(placeId),
                mapOf(
                    "status" to status.code,
                    "statusReason" to (if (status == AdminPlaceStatus.ACTIVE) FieldValue.delete() else (why ?: FieldValue.delete())),
                    "statusChangedAt" to FieldValue.serverTimestamp(),
                ),
            )
            // Báo chủ quán; trạng thái không đổi thì thôi
            if (place?.getString("status") != status.code) {
                val tail = " Nếu thấy chưa đúng, bạn có thể gửi kháng cáo trong \"Quán của tôi\"."
                when (status) {
                    AdminPlaceStatus.SUSPENDED -> notifyOwner(
                        it, place, "PLACE_SUSPENDED", "Quán bị tạm ngưng",
                        "Quán tạm thời không hiện cho khách." + (why?.let { w -> " Lý do: $w." } ?: "") + tail,
                    )
                    AdminPlaceStatus.CLOSED -> notifyOwner(
                        it, place, "PLACE_CLOSED", "Quán bị đánh dấu đóng cửa",
                        "Quán không còn hiện cho khách." + (why?.let { w -> " Lý do: $w." } ?: "") + tail,
                    )
                    AdminPlaceStatus.ACTIVE -> notifyOwner(it, place, "PLACE_REOPENED", "Quán đã hoạt động lại", "Admin đã mở lại quán, quán hiện cho khách như bình thường.")
                }
            }
        }.commit().awaitTask()
    }

    /** Xoá hẳn quán (Rules: chỉ Admin). Đánh giá / check-in cũ vẫn còn nhưng không còn hiện ở đâu. */
    override suspend fun deletePlace(placeId: String, regionId: String): Result<Unit> = attempt {
        // Đọc quán trước khi xoá để còn biết chủ quán và tên quán
        val old = doc(FirestorePaths.PLACES, placeId)
        db.collection(FirestorePaths.PLACES).document(placeId).delete().awaitTask()
        notifyOwnerChanged(old, "PLACE_DELETED", "Quán đã bị xoá", "Admin đã xoá quán khỏi FoodMapVN. Liên hệ quản trị viên nếu bạn cần biết thêm lý do.")
        runCatching {
            db.collection(FirestorePaths.REGIONS).document(regionId).update("placeCount", FieldValue.increment(-1)).awaitTask()
        }
    }

    override fun getPlaceDetail(placeId: String): Flow<AdminPlaceDetail?> =
        combine(
            db.collection(FirestorePaths.PLACES).document(placeId).asFlow(),
            db.collection(FirestorePaths.REPORTS).whereEqualTo("targetId", placeId).asFlow("báo cáo của quán"),
        ) { d, reports ->
            if (!d.exists()) return@combine null
            val regionId = d.getString("regionId") ?: ""
            val dishIds = (d.get("dishIds") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty()
            val dishDocs = dishIds.associateWith { doc(FirestorePaths.DISHES, it) }
            val dishNames = dishIds.mapNotNull { dishDocs[it]?.getString("name") }
            val menuInfo = com.example.foodmapvn.data.firebase.mapper.parseMenu(d.get("menu"))
            val minPrices = (d.get("minPriceByDish") as? Map<*, *>).orEmpty()
            val owner = d.getString("suggestedBy")
            val g = d.getGeoPoint("location")
            // BR-07: giá người dùng trả trong 90 ngày (sau lần Admin gỡ cảnh báo gần nhất)
            val since = maxOf(
                System.currentTimeMillis() - 90L * 24 * 3600 * 1000,
                d.ts("priceWarningClearedAt")?.toDate()?.time ?: 0L,
            )
            val bandHigh = dishIds.firstOrNull()?.let { doc(FirestorePaths.DISHES, it)?.getLong("priceP75") }
            val prices = runCatching {
                db.collection(FirestorePaths.REVIEWS).whereEqualTo("placeId", placeId).get().awaitTask().documents
            }.getOrDefault(emptyList())
                .filter { (it.getString("status") ?: "visible") == "visible" && (it.ts("createdAt")?.toDate()?.time ?: 0L) >= since }
                .mapNotNull { it.getLong("price") }.filter { it > 0 }
            AdminPlaceDetail(
                id = d.id,
                name = d.getString("name") ?: "",
                address = d.getString("address") ?: "",
                regionId = regionId,
                regionName = doc(FirestorePaths.REGIONS, regionId)?.getString("name") ?: regionId,
                location = LatLng(g?.latitude ?: 16.4655, g?.longitude ?: 107.5905),
                openTime = d.getString("openTime"),
                closeTime = d.getString("closeTime"),
                status = AdminPlaceStatus.from(d.getString("status")),
                trustScore = (d.getLong("trustScore") ?: 0L).toInt(),
                ratingAvg = d.getDouble("ratingAvg") ?: 0.0,
                reviewCount = (d.getLong("reviewCount") ?: 0L).toInt(),
                checkInCount = (d.getLong("checkInCount") ?: 0L).toInt(),
                isVerified = d.getBoolean("isVerified") ?: false,
                priceWarning = d.getBoolean("priceWarning") ?: false,
                violations = (d.getLong("violations") ?: 0L).toInt(),
                photos = (d.get("photos") as? List<*>)?.mapNotNull { it?.toString() }.orEmpty(),
                dishNames = dishNames,
                createdAt = date(d.ts("createdAt")),
                suggestedByName = d.getString("suggestedBy")?.let { doc(FirestorePaths.USERS, it)?.getString("name") },
                pendingReports = reports.documents.count { it.getString("status") == "pending" },
                category = d.getString("category"),
                description = d.getString("description"),
                priceMedian = priceCalculator.median(prices),
                priceLimit = priceCalculator.limit(bandHigh),
                priceSamples = prices.size,
                menu = dishIds.distinct().map { id ->
                    val m = menuInfo[id]
                    val dd = dishDocs[id]
                    val specialty = dd?.getString("name") ?: id
                    // Dữ liệu cũ: ảnh món do chủ quán tạo nằm ở dishes/{id}
                    val ownPhotos = (dd?.get("photos") as? List<*>)?.mapNotNull { it as? String }.orEmpty()
                    AdminMenuItem(
                        dishId = id,
                        specialtyName = specialty,
                        name = m?.name ?: specialty,
                        price = m?.price ?: (minPrices[id] as? Number)?.toLong(),
                        photos = com.example.foodmapvn.domain.DishPhotos.allAtPlace(m?.photos.orEmpty(), ownPhotos, dd?.getString("createdBy"), owner),
                        description = m?.description,
                        bestTime = m?.bestTime,
                        tips = m?.tips.orEmpty(),
                    )
                },
            )
        }

    // ---------- Món của quán (menu[]) ----------
    private fun menuMap(m: AdminMenuItem): Map<String, Any> = buildMap {
        put("dishId", m.dishId)
        put("name", m.name.trim().ifBlank { m.specialtyName })
        m.price?.let { put("price", it) }
        if (m.photos.isNotEmpty()) put("photos", m.photos.take(5))
        m.description?.trim()?.takeIf { it.isNotEmpty() }?.let { put("description", it) }
        m.bestTime?.trim()?.takeIf { it.isNotEmpty() }?.let { put("bestTime", it) }
        m.tips.map { it.trim() }.filter { it.isNotEmpty() }.takeIf { it.isNotEmpty() }?.let { put("tips", it) }
    }

    /** Ghi lại toàn bộ menu + minPriceByDish (+ dishIds) của quán từ danh sách món. */
    private suspend fun writeMenu(placeId: String, items: List<AdminMenuItem>) {
        db.collection(FirestorePaths.PLACES).document(placeId).update(
            mapOf(
                "dishIds" to items.map { it.dishId }.distinct(),
                "menu" to items.map(::menuMap),
                "minPriceByDish" to items.filter { it.price != null }.associate { it.dishId to it.price!! },
            ),
        ).awaitTask()
    }

    private suspend fun currentMenu(placeId: String): List<AdminMenuItem> =
        getPlaceDetail(placeId).first()?.menu ?: error("Không tìm thấy quán")

    private fun checkMenuItem(item: AdminMenuItem) {
        require(item.name.trim().length >= 2) { "Tên món cần ít nhất 2 ký tự" }
        require(item.price == null || item.price > 0) { "Giá phải lớn hơn 0" }
        require(item.photos.size <= 5) { "Tối đa 5 ảnh món" }
    }

    override suspend fun saveMenuItem(placeId: String, item: AdminMenuItem): Result<Unit> = attempt {
        checkMenuItem(item)
        val items = currentMenu(placeId)
        require(items.any { it.dishId == item.dishId }) { "Quán không còn món này" }
        writeMenu(placeId, items.map { if (it.dishId == item.dishId) item else it })
        notifyOwnerChanged(doc(FirestorePaths.PLACES, placeId), "PLACE_UPDATED", "Admin đã sửa món của quán", "Món \"${item.name.trim()}\" vừa được Admin chỉnh sửa (tên, giá, ảnh hoặc mô tả).")
    }

    override suspend fun addMenuItem(placeId: String, regionId: String, specialtyName: String, item: AdminMenuItem): Result<Unit> = attempt {
        val spec = specialtyName.trim()
        require(spec.length >= 2) { "Cần nhập tên đặc sản" }
        checkMenuItem(item.copy(name = item.name.ifBlank { spec }))
        // Đặc sản có sẵn của vùng (trùng tên) thì dùng lại, chưa có thì Admin tạo luôn (đang hiển thị)
        val existing = db.collection(FirestorePaths.DISHES).whereEqualTo("regionId", regionId).get().awaitTask().documents
            .firstOrNull { (it.getString("name") ?: "").trim().equals(spec, ignoreCase = true) }
        val dishId = existing?.id ?: "$regionId-${com.example.foodmapvn.domain.Slugs.of(spec)}".also { id ->
            val ref = db.collection(FirestorePaths.DISHES).document(id)
            if (!ref.get().awaitTask().exists()) {
                ref.set(mapOf("regionId" to regionId, "name" to spec, "unit" to "tô", "verifiedPlaceCount" to 0, "status" to "active")).awaitTask()
                runCatching { db.collection(FirestorePaths.REGIONS).document(regionId).update("dishCount", FieldValue.increment(1)).awaitTask() }
            }
        }
        val items = currentMenu(placeId)
        require(items.none { it.dishId == dishId }) { "Quán đã có món \"$spec\"" }
        writeMenu(placeId, items + item.copy(dishId = dishId, specialtyName = existing?.getString("name") ?: spec, name = item.name.ifBlank { spec }))
        notifyOwnerChanged(doc(FirestorePaths.PLACES, placeId), "PLACE_UPDATED", "Admin đã thêm món cho quán", "Món \"${item.name.ifBlank { spec }.trim()}\" vừa được thêm vào thực đơn của quán.")
    }

    override suspend fun removeMenuItem(placeId: String, dishId: String): Result<Unit> = attempt {
        val items = currentMenu(placeId)
        require(items.size > 1) { "Quán cần ít nhất 1 món" }
        val removed = items.firstOrNull { it.dishId == dishId }
        writeMenu(placeId, items.filter { it.dishId != dishId })
        notifyOwnerChanged(doc(FirestorePaths.PLACES, placeId), "PLACE_UPDATED", "Admin đã bỏ món khỏi quán", "Món \"${removed?.name ?: "đã chọn"}\" đã bị Admin bỏ khỏi thực đơn của quán.")
    }

    override fun getPlaceReviews(placeId: String): Flow<List<AdminReview>> =
        db.collection(FirestorePaths.REVIEWS).whereEqualTo("placeId", placeId).asFlow("đánh giá của quán").map { snap ->
            snap.documents
                .sortedByDescending { it.ts("createdAt")?.seconds ?: 0L }
                .map { r ->
                    AdminReview(
                        id = r.id,
                        userName = r.getString("userName") ?: "—",
                        stars = (r.getLong("stars") ?: 0L).toInt(),
                        content = r.getString("content"),
                        hidden = r.getString("status") == "hidden",
                        createdAt = date(r.ts("createdAt")),
                    )
                }
        }

    override suspend fun setReviewHidden(reviewId: String, hidden: Boolean): Result<Unit> = attempt {
        db.collection(FirestorePaths.REVIEWS).document(reviewId).update("status", if (hidden) "hidden" else "visible").awaitTask()
    }

    override suspend fun addPlacePhoto(placeId: String, url: String): Result<Unit> = attempt {
        val current = (doc(FirestorePaths.PLACES, placeId)?.get("photos") as? List<*>).orEmpty()
        require(current.size < 5) { "Quán đã đủ 5 ảnh – xoá bớt ảnh trước" }
        db.collection(FirestorePaths.PLACES).document(placeId).update("photos", FieldValue.arrayUnion(url)).awaitTask()
        notifyOwnerChanged(doc(FirestorePaths.PLACES, placeId), "PLACE_UPDATED", "Admin đã thêm ảnh quán", "Quán có thêm 1 ảnh do Admin tải lên.")
    }

    override suspend fun removePlacePhoto(placeId: String, url: String): Result<Unit> = attempt {
        val current = (doc(FirestorePaths.PLACES, placeId)?.get("photos") as? List<*>).orEmpty()
        require(current.size > 1) { "Quán cần ít nhất 1 ảnh – thêm ảnh khác trước khi xoá ảnh này" }
        db.collection(FirestorePaths.PLACES).document(placeId).update("photos", FieldValue.arrayRemove(url)).awaitTask()
        notifyOwnerChanged(doc(FirestorePaths.PLACES, placeId), "PLACE_UPDATED", "Admin đã xoá ảnh quán", "1 ảnh của quán đã bị Admin gỡ (ảnh không phù hợp hoặc sai quán).")
    }

    override suspend fun updatePlaceInfo(placeId: String, info: AdminPlaceInfo): Result<Unit> = attempt {
        require(info.name.isNotBlank()) { "Cần nhập tên quán" }
        require(info.address.isNotBlank()) { "Cần nhập địa chỉ" }
        checkLocation(placeId, info.location)
        val old = doc(FirestorePaths.PLACES, placeId)
        val fields = changedInfoFields(old, info)
        db.collection(FirestorePaths.PLACES).document(placeId).update(placeInfoData(info)).awaitTask()
        notifyOwnerChanged(old, "PLACE_UPDATED", "Admin đã sửa thông tin quán", "Đã thay đổi: $fields. Kiểm tra lại trong \"Quán của tôi\".")
    }

    // ---------- Tạo quán mới ----------
    override suspend fun findNearbyPlaces(regionId: String, location: LatLng): List<Pair<String, Int>> =
        runCatching {
            db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", regionId).get().awaitTask().documents
        }.getOrDefault(emptyList()).mapNotNull { p ->
            val g = p.getGeoPoint("location") ?: return@mapNotNull null
            val m = GeoUtils.distanceMeters(location.latitude, location.longitude, g.latitude, g.longitude)
            if (m <= rules.duplicatePlaceRadiusMeters) (p.getString("name") ?: "—") to m.toInt() else null
        }

    override suspend fun createPlace(input: NewPlaceInput): Result<String> = try {
        require(input.name.trim().length >= 2) { "Tên quán cần ít nhất 2 ký tự" }
        require(input.address.isNotBlank()) { "Cần nhập địa chỉ" }
        require(input.regionId.isNotBlank()) { "Cần chọn vùng" }
        require(input.dishIds.isNotEmpty()) { "Cần chọn ít nhất 1 món quán bán" }
        placeTooClose(db, input.regionId, input.location, rules = rules)?.let { error(it) }
        // Món chính Admin tự nhập chưa có -> tạo món mới của vùng trước (Rules kiểm tra khoá ngoại vùng)
        input.newDishName?.trim()?.takeIf { it.isNotEmpty() }?.let { dishName ->
            val dishRef = db.collection(FirestorePaths.DISHES).document(input.dishIds.first())
            if (!dishRef.get().awaitTask().exists()) {
                dishRef.set(
                    mapOf(
                        "regionId" to input.regionId, "name" to dishName, "unit" to "tô",
                        "verifiedPlaceCount" to 0, "status" to "active",
                    ) + (input.category?.let { mapOf("category" to it) } ?: emptyMap()),
                ).awaitTask()
                runCatching { db.collection(FirestorePaths.REGIONS).document(input.regionId).update("dishCount", FieldValue.increment(1)).awaitTask() }
            }
        }
        val ref = db.collection(FirestorePaths.PLACES).document()
        // Đủ trường bắt buộc của isValidPlace (firestore.rules)
        val place = hashMapOf<String, Any>(
            "regionId" to input.regionId, "name" to input.name.trim(), "address" to input.address.trim(),
            "location" to GeoPoint(input.location.latitude, input.location.longitude),
            "status" to "active", "trustScore" to 50, "isVerified" to false, "priceWarning" to false,
            "reviewCount" to 0, "checkInCount" to 0, "dishIds" to input.dishIds,
            "createdAt" to FieldValue.serverTimestamp(),
        )
        input.openTime?.trim()?.takeIf(String::isNotEmpty)?.let { place["openTime"] = it }
        input.closeTime?.trim()?.takeIf(String::isNotEmpty)?.let { place["closeTime"] = it }
        input.category?.let { place["category"] = it }
        input.description?.trim()?.takeIf { it.isNotEmpty() }?.let { place["description"] = it.take(1000) }
        input.price?.let { price ->
            val dishName = doc(FirestorePaths.DISHES, input.dishIds.first())?.getString("name") ?: input.newDishName ?: ""
            place["menu"] = listOf(mapOf("dishId" to input.dishIds.first(), "name" to dishName, "price" to price))
        }
        ref.set(place).awaitTask()
        runCatching {
            db.collection(FirestorePaths.REGIONS).document(input.regionId).update("placeCount", FieldValue.increment(1)).awaitTask()
        }
        Result.success(ref.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(
            if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
                Exception("Không có quyền tạo quán: kiểm tra role admin / Publish Rules mới", e)
            else e,
        )
    }

    // ---------- UC-22 Doanh nghiệp ----------
    override fun getBusinesses(): Flow<List<AdminBusiness>> =
        db.collection(FirestorePaths.BUSINESSES).asFlow("doanh nghiệp").map { snap ->
            val suggestions = docs(FirestorePaths.SUGGESTIONS).groupBy { it.getString("userId") ?: "" }
            snap.documents.map { b ->
                val owner = b.getString("ownerId") ?: b.id
                val user = doc(FirestorePaths.USERS, owner)
                val mine = suggestions[owner].orEmpty()
                AdminBusiness(
                    ownerId = owner,
                    name = b.getString("name") ?: "",
                    type = BusinessType.from(b.getString("type")),
                    status = BusinessStatus.from(b.getString("status")),
                    rejectReason = b.getString("rejectReason"),
                    createdAt = date(b.ts("createdAt")),
                    createdAtMillis = b.ts("createdAt")?.toDate()?.time,
                    reviewedAt = date(b.ts("reviewedAt")),
                    ownerName = user?.getString("name") ?: "—",
                    ownerContact = user?.getString("email") ?: user?.getString("phone") ?: "",
                    suggestionCount = mine.size,
                    approvedSuggestionCount = mine.count { it.getString("status") == "approved" },
                )
            }.sortedWith(compareBy<AdminBusiness> { it.status.ordinal }.thenBy { it.createdAtMillis ?: Long.MAX_VALUE })
        }

    override suspend fun deleteBusiness(ownerId: String): Result<Unit> = attempt {
        val name = doc(FirestorePaths.BUSINESSES, ownerId)?.getString("name")?.takeIf { it.isNotBlank() } ?: "Doanh nghiệp của bạn"
        db.batch().apply {
            delete(db.collection(FirestorePaths.BUSINESSES).document(ownerId))
            set(
                notification(ownerId),
                mapOf(
                    "type" to "BUSINESS_REVOKED", "title" to "Hồ sơ doanh nghiệp đã bị xoá",
                    "body" to "Admin đã xoá hồ sơ \"$name\". Bạn có thể đăng ký doanh nghiệp lại trong Hồ sơ.",
                    "read" to false, "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
        }.commit().awaitTask()
    }

    // ---------- Dọn dữ liệu thử ----------
    /** Ghi nhiều thao tác theo lô ≤ 400 (giới hạn 500 của Firestore). */
    /**
     * Ghi theo lô; một lô bị Rules từ chối (vì có document cũ không đúng định dạng Rules) thì ghi lại
     * từng thao tác một, bỏ qua thao tác lỗi. Trả về số thao tác không ghi được.
     */
    private suspend fun writeInBatches(ops: List<(WriteBatch) -> Unit>): Int {
        var failed = 0
        ops.chunked(100).forEach { chunk ->
            val ok = runCatching { db.batch().also { b -> chunk.forEach { it(b) } }.commit().awaitTask() }.isSuccess
            if (!ok) chunk.forEach { op ->
                val single = runCatching { db.batch().also(op).commit().awaitTask() }
                if (single.isFailure) {
                    failed++
                    android.util.Log.w("FoodMapAdmin", "Dọn dữ liệu: bỏ qua 1 thao tác", single.exceptionOrNull())
                }
            }
        }
        return failed
    }

    override suspend fun cleanupSampleData(): Result<String> = try {
        adminUid()
        val ops = mutableListOf<(WriteBatch) -> Unit>()
        val clean = com.example.foodmapvn.domain.SampleNames

        // 1. Tên quán + địa chỉ "Quán tưởng tượng để demo – …"
        val places = docs(FirestorePaths.PLACES).filter { clean.hasSample(it.getString("name")) || clean.hasSampleAddress(it.getString("address")) }
        places.forEach { d ->
            val data = mutableMapOf<String, Any>()
            d.getString("name")?.takeIf(clean::hasSample)?.let { data["name"] = clean.clean(it) }
            d.getString("address")?.takeIf(clean::hasSampleAddress)?.let { data["address"] = clean.cleanAddress(it) }
            ops += { b -> b.update(d.reference, data) }
        }

        // 2. Tên quán chép trong đánh giá
        val reviews = docs(FirestorePaths.REVIEWS)
        reviews.filter { clean.hasSample(it.getString("placeName")) }
            .forEach { d -> ops += { b -> b.update(d.reference, "placeName", clean.clean(d.getString("placeName")!!)) } }

        // 3. Đề xuất quán: xoá hết (người dùng tạo lại trong app)
        val suggestions = docs(FirestorePaths.SUGGESTIONS)
        suggestions.forEach { d -> ops += { b -> b.delete(d.reference) } }

        // 4. Từng người dùng: tên trong món muốn ăn / quán đã lưu + số liệu thật
        val checkIns = docs(FirestorePaths.CHECKINS).filter { it.getBoolean("valid") != false }
        val users = docs(FirestorePaths.USERS)
        var copies = 0
        for (u in users) {
            for (sub in listOf(FirestorePaths.WISHLIST to "placeName", FirestorePaths.SAVED_PLACES to "name")) {
                val subDocs = runCatching { u.reference.collection(sub.first).get().awaitTask().documents }.getOrDefault(emptyList())
                subDocs.filter { clean.hasSample(it.getString(sub.second)) }.forEach { d ->
                    copies++
                    ops += { b -> b.update(d.reference, sub.second, clean.clean(d.getString(sub.second)!!)) }
                }
            }
            val mine = checkIns.filter { it.getString("userId") == u.id }
            // BR-09: huy hiệu từ check-in thật
            val badgeRegion = mine.groupBy { it.getString("regionId") ?: "" }.filterKeys { it.isNotBlank() }
                .filter { (_, l) -> l.size >= rules.localBadgeCheckIns && l.mapNotNull { it.getString("placeId") }.distinct().size >= rules.localBadgeMinPlaces }
                .maxByOrNull { it.value.size }?.key
            val badge = badgeRegion?.let { id ->
                "Người địa phương · " + (com.example.foodmapvn.data.local.VietnamProvinces.all.firstOrNull { it.id == id }?.name ?: id)
            }
            val stats = mapOf(
                "checkIns" to mine.size,
                "reviews" to reviews.count { it.getString("userId") == u.id && (it.getString("status") ?: "visible") == "visible" },
                "suggestions" to 0,
            )
            ops += { b -> b.update(u.reference, mapOf("stats" to stats, "localBadge" to badge)) }
        }
        val failed = writeInBatches(ops)
        Result.success(
            "Đã sửa tên / địa chỉ ${places.size} quán, sửa $copies bản sao tên, xoá ${suggestions.size} đề xuất, " +
                "cập nhật số liệu thật cho ${users.size} tài khoản" +
                if (failed > 0) ". Bỏ qua $failed bản ghi cũ sai định dạng (xem Logcat \"FoodMapAdmin\")" else "",
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(
            if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED)
                Exception("Không có quyền dọn dữ liệu: kiểm tra role admin / Publish Rules mới", e)
            else e,
        )
    }

    // ---------- UC-19 Người dùng ----------
    override fun getUsers(): Flow<List<AdminUser>> =
        db.collection(FirestorePaths.USERS).asFlow("người dùng").flatMapLatest { users ->
            // Gắn số báo cáo đang chờ nhắm vào đánh giá của từng người (lọc "Bị báo cáo")
            db.collection(FirestorePaths.REPORTS).whereEqualTo("status", "pending").asFlow()
                .map { reports ->
                    val byUser = mutableMapOf<String, MutableList<String>>()
                    reports.documents.filter { it.getString("targetType") == "REVIEW" }.forEach { r ->
                        val owner = doc(FirestorePaths.REVIEWS, r.getString("targetId") ?: "")?.getString("userId")
                        if (owner != null) byUser.getOrPut(owner) { mutableListOf() } += (r.getString("reason") ?: "OTHER")
                    }
                    users.documents.map { d ->
                        val reasons = byUser[d.id].orEmpty()
                        val top = reasons.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key
                        d.toAdminUser().copy(
                            reportCount = reasons.size,
                            reportReason = top?.let { ReportReason.fromCode(it).shortLabel.lowercase() },
                            checkIns = d.statInt("checkInCount", "checkIns"),
                            reviews = d.statInt("reviewCount", "reviews"),
                            joinedAt = date(d.ts("createdAt")),
                        )
                    }.sortedWith(compareByDescending<AdminUser> { it.reportCount }.thenBy { it.name })
                }
                .catch { emit(users.documents.map { it.toAdminUser() }.sortedBy { it.name }) }
        }.catch { emit(emptyList()) }

    override suspend fun setUserLocked(uid: String, locked: Boolean): Result<Unit> = attempt {
        require(uid != auth.currentUser?.uid) { "Không thể tự khoá tài khoản của mình" }
        db.collection(FirestorePaths.USERS).document(uid)
            .update("status", if (locked) "locked" else "active").awaitTask()
    }
}
