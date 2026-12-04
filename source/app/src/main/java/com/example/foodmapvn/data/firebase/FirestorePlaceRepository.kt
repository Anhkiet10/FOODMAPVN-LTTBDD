package com.example.foodmapvn.data.firebase

import com.example.foodmapvn.data.firebase.mapper.toDish
import com.example.foodmapvn.data.firebase.mapper.toPlaceSummary
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.PlaceDetail
import com.example.foodmapvn.data.model.ReviewItem
import com.example.foodmapvn.data.repository.PlaceRepository
import com.example.foodmapvn.domain.CheckInResult
import com.example.foodmapvn.domain.CheckInValidator
import com.example.foodmapvn.domain.ReviewInput
import com.example.foodmapvn.domain.TrustScoreCalculator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class FirestorePlaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val checkInValidator: CheckInValidator = CheckInValidator(),
    private val trustScoreCalculator: TrustScoreCalculator = TrustScoreCalculator(),
    private val priceWarningCalculator: com.example.foodmapvn.domain.PriceWarningCalculator =
        com.example.foodmapvn.domain.PriceWarningCalculator(),
) : PlaceRepository {

    private fun userDoc(uid: String) = db.collection(FirestorePaths.USERS).document(uid)

    override fun getPlaceDetail(placeId: String): Flow<PlaceDetail?> =
        auth.uidFlow().flatMapLatest { uid ->
            val placeFlow = db.collection(FirestorePaths.PLACES).document(placeId).asFlow()
            val savedFlow = if (uid == null) flowOf(false)
            else userDoc(uid).collection(FirestorePaths.SAVED_PLACES).document(placeId).asFlow()
                .map { it.exists() }

            combine(placeFlow, savedFlow) { doc, isSaved ->
                if (!doc.exists()) return@combine null
                val geo = doc.getGeoPoint("location") ?: GeoPoint(16.4655, 107.5905)
                val dishIds = (doc.get("dishIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                val photos = (doc.get("photos") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                val minPricesRaw = doc.get("minPriceByDish") as? Map<*, *>
                val minPrices = minPricesRaw?.entries?.associate {
                    (it.key as String) to ((it.value as? Number)?.toLong() ?: 0L)
                } ?: emptyMap()

                PlaceDetail(
                    id = doc.id,
                    name = doc.getString("name").orEmpty(),
                    address = doc.getString("address").orEmpty(),
                    location = LatLng(geo.latitude, geo.longitude),
                    openTime = doc.getString("openTime"),
                    closeTime = doc.getString("closeTime"),
                    trustScore = doc.getLong("trustScore")?.toInt() ?: 80,
                    isVerified = doc.getBoolean("isVerified") ?: false,
                    hasPriceWarning = doc.getBoolean("priceWarning") ?: false,
                    ratingAvg = doc.getDouble("ratingAvg") ?: 0.0,
                    reviewCount = doc.getLong("reviewCount")?.toInt() ?: 0,
                    checkInCount = doc.getLong("checkInCount")?.toInt() ?: 0,
                    imageUrl = photos.firstOrNull(),
                    photos = photos,
                    dishIds = dishIds,
                    minPriceByDish = minPrices,
                    isSaved = isSaved,
                    regionId = doc.getString("regionId") ?: "",
                    status = doc.getString("status") ?: "active",
                    description = doc.getString("description")?.takeIf { it.isNotBlank() },
                    dishPhotoByDish = (doc.get("menu") as? List<*>).orEmpty().mapNotNull { it as? Map<*, *> }
                        .mapNotNull { m ->
                            val id = m["dishId"]?.toString() ?: return@mapNotNull null
                            val photo = (m["photos"] as? List<*>)?.firstOrNull()?.toString() ?: return@mapNotNull null
                            id to photo
                        }.toMap(),
                    ownerId = doc.getString("suggestedBy"),
                    menuByDish = com.example.foodmapvn.data.firebase.mapper.parseMenu(doc.get("menu")),
                )
            }
        }

    override fun getPlaceReviews(placeId: String): Flow<List<ReviewItem>> =
        db.collection(FirestorePaths.REVIEWS)
            .whereEqualTo("placeId", placeId)
            .asFlow()
            .map { snapshot ->
                snapshot.documents
                    .filter { (it.getString("status") ?: "visible") == "visible" }
                    .sortedByDescending { it.getTimestamp("createdAt")?.toDate()?.time ?: 0L }
                    .map { doc ->
                        val photos = (doc.get("photos") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                        val ts = doc.getTimestamp("createdAt")
                        ReviewItem(
                            id = doc.id,
                            placeId = doc.getString("placeId") ?: "",
                            placeName = doc.getString("placeName") ?: "",
                            userId = doc.getString("userId") ?: "",
                            userName = doc.getString("userName") ?: "",
                            userAvatar = doc.getString("userAvatar"),
                            rating = doc.getLong("stars")?.toInt() ?: 5,
                            content = doc.getString("content"),
                            photos = photos,
                            createdAt = ts?.toDate()?.let {
                                java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(it)
                            } ?: "Mới đây",
                            createdAtMillis = ts?.toDate()?.time ?: System.currentTimeMillis(),
                            isCheckedIn = doc.getBoolean("hasCheckIn") ?: false,
                            isLocal = doc.getBoolean("isLocal") ?: false,
                            price = doc.getLong("price"),
                            helpfulCount = doc.getLong("helpfulCount")?.toInt() ?: 0,
                        )
                    }
            }

    override fun isPlaceSaved(placeId: String): Flow<Boolean> = auth.uidFlow().flatMapLatest { uid ->
        if (uid == null) flowOf(false)
        else userDoc(uid).collection(FirestorePaths.SAVED_PLACES).document(placeId).asFlow()
            .map { it.exists() }
    }

    override suspend fun toggleSavePlace(placeId: String) {
        val uid = auth.currentUser?.uid ?: return
        val ref = userDoc(uid).collection(FirestorePaths.SAVED_PLACES).document(placeId)
        val doc = ref.get().awaitTask()
        if (doc.exists()) {
            ref.delete().awaitTask()
        } else {
            val placeDoc = db.collection(FirestorePaths.PLACES).document(placeId).get().awaitTask()
            val name = placeDoc.getString("name") ?: "Quán"
            val photos = (placeDoc.get("photos") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            ref.set(
                mapOf(
                    "name" to name,
                    "dishName" to "Đặc sản",
                    "trustScore" to (placeDoc.getLong("trustScore")?.toInt() ?: 80),
                    "savedAt" to FieldValue.serverTimestamp(),
                    "imageUrl" to photos.firstOrNull(),
                )
            ).awaitTask()
        }
    }

    override suspend fun performCheckIn(
        placeId: String,
        userLat: Double,
        userLon: Double,
    ): Result<CheckInResult> = runCatching {
        val uid = auth.currentUser?.uid
            ?: error("Bạn cần đăng nhập để check-in")

        val placeDoc = db.collection(FirestorePaths.PLACES).document(placeId).get().awaitTask()
        if (!placeDoc.exists()) error("Quán không tồn tại")

        val geo = placeDoc.getGeoPoint("location")
            ?: error("Quán chưa có vị trí GPS")

        val regionId = placeDoc.getString("regionId") ?: ""

        val lastCheckInSnap = db.collection(FirestorePaths.CHECKINS)
            .whereEqualTo("userId", uid)
            .whereEqualTo("placeId", placeId)
            .get()
            .awaitTask()

        val lastCheckInMillis = lastCheckInSnap.documents
            .mapNotNull { it.getTimestamp("createdAt")?.toDate()?.time }
            .maxOrNull()

        val result = checkInValidator.validate(
            userLat = userLat,
            userLon = userLon,
            placeLat = geo.latitude,
            placeLon = geo.longitude,
            lastCheckInAtMillis = lastCheckInMillis,
        )

        if (result is CheckInResult.Valid) {
            val checkInRef = db.collection(FirestorePaths.CHECKINS).document()
            checkInRef.set(
                mapOf(
                    "userId" to uid,
                    "placeId" to placeId,
                    "regionId" to regionId,
                    "location" to GeoPoint(userLat, userLon),
                    "distanceM" to result.distanceMeters,
                    "valid" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).awaitTask()

            // Cập nhật checkInCount cho quán
            val currentCheckIns = (placeDoc.getLong("checkInCount") ?: 0L) + 1
            db.collection(FirestorePaths.PLACES).document(placeId)
                .update("checkInCount", currentCheckIns)
                .awaitTask()
            // Check-in mới làm thay đổi điểm uy tín (thành phần check-in) và có thể làm quán "đã xác thực"
            runCatching { recalculateTrust(placeId) }

            // Cập nhật stats của user an toàn
            userDoc(uid).set(
                mapOf("stats" to mapOf("checkInCount" to FieldValue.increment(1))),
                SetOptions.merge()
            ).awaitTask()

            // Tự động tích "Đã ăn" cho các món của quán có trong wishlist của user
            val dishIds = (placeDoc.get("dishIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            for (dishId in dishIds) {
                val wishRef = userDoc(uid).collection(FirestorePaths.WISHLIST).document(dishId)
                val wishDoc = wishRef.get().awaitTask()
                if (wishDoc.exists()) {
                    wishRef.update(
                        mapOf(
                            "eaten" to true,
                            "eatenAt" to FieldValue.serverTimestamp(),
                            "placeId" to placeId,
                            "placeName" to (placeDoc.getString("name") ?: ""),
                        )
                    ).awaitTask()
                }
            }
        }
        result
    }

    override suspend fun submitReview(
        placeId: String,
        rating: Int,
        content: String,
        price: Long?,
        photoUrls: List<String>,
    ): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid
            ?: error("Bạn cần đăng nhập để viết đánh giá")

        val placeDoc = db.collection(FirestorePaths.PLACES).document(placeId).get().awaitTask()
        if (!placeDoc.exists()) error("Quán không tồn tại")

        val userDocSnap = userDoc(uid).get().awaitTask()
        val userName = userDocSnap.getString("name") ?: auth.currentUser?.displayName ?: "Người dùng"
        val userAvatar = userDocSnap.getString("avatarUrl") ?: auth.currentUser?.photoUrl?.toString()
        val userBadge = userDocSnap.getString("localBadge") ?: ""

        val placeRegion = placeDoc.getString("regionId") ?: ""
        val isLocal = userBadge.contains(placeRegion, ignoreCase = true)

        // Lấy checkin gần nhất của user tại quán này (truy vấn đơn giản không cần index)
        val lastCheckInSnap = db.collection(FirestorePaths.CHECKINS)
            .whereEqualTo("userId", uid)
            .whereEqualTo("placeId", placeId)
            .get()
            .awaitTask()

        val lastCheckInMillis = lastCheckInSnap.documents
            .mapNotNull { it.getTimestamp("createdAt")?.toDate()?.time }
            .maxOrNull()

        val isCheckedIn = checkInValidator.reviewHasCheckIn(lastCheckInMillis, System.currentTimeMillis())

        val reviewDocId = "${placeId}_$uid"
        val reviewRef = db.collection(FirestorePaths.REVIEWS).document(reviewDocId)

        val reviewPayload = mutableMapOf<String, Any>(
            "placeId" to placeId,
            "placeName" to (placeDoc.getString("name") ?: ""),
            "userId" to uid,
            "userName" to userName,
            "stars" to rating,
            "hasCheckIn" to isCheckedIn,
            "isLocal" to isLocal,
            "helpfulCount" to 0,
            "status" to "visible",
            "createdAt" to FieldValue.serverTimestamp(),
        )

        if (content.isNotBlank()) {
            reviewPayload["content"] = content.trim()
        }
        if (price != null && price > 0) {
            reviewPayload["price"] = price
        }
        if (!userAvatar.isNullOrBlank()) {
            reviewPayload["userAvatar"] = userAvatar
        }
        if (photoUrls.isNotEmpty()) {
            reviewPayload["photos"] = photoUrls
        }

        reviewRef.set(reviewPayload).awaitTask()

        // Tính lại ratingAvg của quán
        val reviewsSnap = db.collection(FirestorePaths.REVIEWS)
            .whereEqualTo("placeId", placeId)
            .get()
            .awaitTask()

        val reviewsList = reviewsSnap.documents
            .filter { (it.getString("status") ?: "visible") == "visible" }
            .map { doc ->
                ReviewInput(
                    stars = doc.getLong("stars")?.toInt() ?: 5,
                    isLocal = doc.getBoolean("isLocal") ?: false,
                )
            }

        val weightedAvg = trustScoreCalculator.weightedAverageStars(reviewsList) ?: rating.toDouble()
        val roundedAvg = (weightedAvg * 10).toInt() / 10.0

        db.collection(FirestorePaths.PLACES).document(placeId).update(
            mapOf(
                "ratingAvg" to roundedAvg,
                "reviewCount" to reviewsList.size,
            )
        ).awaitTask()
        // Đánh giá mới làm thay đổi điểm uy tín (thành phần số sao)
        runCatching { recalculateTrust(placeId) }

        // Cập nhật reviewCount của user an toàn
        userDoc(uid).set(
            mapOf("stats" to mapOf("reviewCount" to FieldValue.increment(1))),
            SetOptions.merge()
        ).awaitTask()
    }

    /**
     * Tính lại điểm uy tín (BR-08) và trạng thái "đã xác thực" (BR-05) của quán từ dữ liệu thật:
     *   Uy tín = 100 × (0,5 × sao + 0,3 × check-in 90 ngày / 20 + 0,2 × giá hợp lý) − 5 × vi phạm
     * Gọi sau mỗi lần check-in hợp lệ và mỗi lần gửi đánh giá.
     */
    internal suspend fun recalculateTrust(placeId: String) {
        val placeRef = db.collection(FirestorePaths.PLACES).document(placeId)
        val place = placeRef.get().awaitTask()
        if (!place.exists()) return

        val reviewDocs = db.collection(FirestorePaths.REVIEWS).whereEqualTo("placeId", placeId).get().awaitTask()
            .documents
            .filter { (it.getString("status") ?: "visible") == "visible" }
        val reviews = reviewDocs
            .map { ReviewInput(stars = it.getLong("stars")?.toInt() ?: 5, isLocal = it.getBoolean("isLocal") ?: false) }

        // BR-07: giá người dùng trả (đánh giá + check-in) trong 90 ngày so với mặt bằng giá món chính.
        // Admin "Gỡ cảnh báo" -> chỉ tính giá gửi sau thời điểm gỡ (priceWarningClearedAt).
        val priceSince = maxOf(
            System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000,
            place.getTimestamp("priceWarningClearedAt")?.toDate()?.time ?: 0L,
        )
        val mainDish = (place.get("dishIds") as? List<*>)?.firstOrNull()?.toString()
        val bandHigh = mainDish?.let {
            runCatching { db.collection(FirestorePaths.DISHES).document(it).get().awaitTask().getLong("priceP75") }.getOrNull()
        }

        val since = System.currentTimeMillis() - 90L * 24 * 60 * 60 * 1000
        val checkIns = db.collection(FirestorePaths.CHECKINS).whereEqualTo("placeId", placeId).get().awaitTask()
            .documents
            .filter { it.getBoolean("valid") != false }
        val recent = checkIns.count { (it.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()) >= since }
        val users = checkIns.mapNotNull { it.getString("userId") }.distinct().size

        fun createdAfter(d: com.google.firebase.firestore.DocumentSnapshot, since: Long) =
            (d.getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()) >= since
        val prices = (reviewDocs + checkIns).filter { createdAfter(it, priceSince) }.mapNotNull { it.getLong("price") }.filter { it > 0 }
        val priceWarning = priceWarningCalculator.isWarning(prices, bandHigh)

        val score = trustScoreCalculator.calculate(
            reviews = reviews,
            validCheckIns90Days = recent,
            hasPriceWarning = priceWarning,
            confirmedViolations = (place.getLong("violations") ?: 0L).toInt(), // Admin xác nhận báo cáo quán (FirestoreAdminRepository)
        )
        placeRef.update(
            mapOf(
                "trustScore" to score,
                "isVerified" to trustScoreCalculator.isVerified(checkIns.size, users),
                "priceWarning" to priceWarning,
                "checkInCount" to checkIns.size,
            )
        ).awaitTask()
    }
}
