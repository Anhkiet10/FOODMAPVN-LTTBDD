package com.example.foodmapvn.data.firebase.mapper

import com.example.foodmapvn.data.model.AdminDish
import com.example.foodmapvn.data.model.AdminRegion
import com.example.foodmapvn.data.model.AdminUser
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.NotificationItem
import com.example.foodmapvn.data.model.NotificationType
import com.example.foodmapvn.data.model.PlaceSuggestion
import com.example.foodmapvn.data.model.SuggestionStatus
import com.google.firebase.firestore.DocumentSnapshot
import java.text.SimpleDateFormat
import java.util.Locale


// null nếu document thiếu vị trí (dữ liệu hỏng) -> danh sách tự bỏ qua
fun DocumentSnapshot.toPlaceSuggestion(): PlaceSuggestion? {
    val point = geo("location") ?: return null
    return PlaceSuggestion(
        id = id,
        userId = str("userId") ?: "",
        regionId = str("regionId") ?: "",
        dishId = str("dishId") ?: "",
        name = str("name") ?: "",
        address = str("address") ?: "",
        location = LatLng(point.latitude, point.longitude),
        price = long("price"),
        openHours = str("openHours"),
        photoUrl = str("photoUrl"),
        status = when (str("status")) {
            "approved" -> SuggestionStatus.APPROVED
            "rejected" -> SuggestionStatus.REJECTED
            else -> SuggestionStatus.PENDING
        },
        rejectReason = str("rejectReason"),
        dishName = str("dishName"),
        photos = strings("photos").ifEmpty { listOfNotNull(str("photoUrl")) },
        dishPhotos = strings("dishPhotos"),
        category = str("category"),
        description = str("description"),
        createdAt = time("createdAt")?.toDate()
            ?.let { SimpleDateFormat("dd/MM/yyyy", Locale.US).format(it) } ?: "",
    )
}

// ----- Thông báo: users/{uid}/notifications/{id} -----
fun DocumentSnapshot.toNotificationItem(): NotificationItem = NotificationItem(
    id = id,
    type = NotificationType.from(str("type")),
    title = str("title") ?: "",
    body = str("body"),
    refId = str("refId"),
    read = bool("read") ?: false,
    createdAt = time("createdAt")?.toDate()
        ?.let { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.US).format(it) },
)

// ----- Admin: vùng, món, người dùng -----
fun DocumentSnapshot.toAdminRegion(): AdminRegion =
    AdminRegion(
        id, str("name") ?: id, int("dishCount"), int("placeCount"),
        center = geo("center")?.let { LatLng(it.latitude, it.longitude) },
        hidden = str("status") == "hidden",
    )

fun DocumentSnapshot.toAdminDish(): AdminDish {
    val lo = int("priceP25") / 1000
    val hi = int("priceP75") / 1000
    return AdminDish(
        id = id, name = str("name") ?: id,
        priceText = if (hi > 0) "$lo – ${hi}k" else "—",
        placeCount = int("verifiedPlaceCount"),
        visible = str("status") != "hidden",
        art = str("art")?.let { runCatching { com.example.foodmapvn.data.model.FoodArtType.valueOf(it) }.getOrNull() }
            ?: com.example.foodmapvn.data.model.FoodArtType.BUN_BO,
        imageUrl = str("imageUrl"),
        unit = str("unit") ?: "tô",
        description = str("description"),
        category = str("category"),
        bestTime = str("bestTime"),
        photos = strings("photos").ifEmpty { listOfNotNull(str("imageUrl")) },
    )
}

fun DocumentSnapshot.toAdminUser(): AdminUser = AdminUser(
    uid = id, name = str("name") ?: "—",
    email = str("email") ?: str("phone") ?: "",
    isAdmin = str("role") == "admin",
    locked = str("status") == "locked",
    avatarUrl = str("avatarUrl"),
    authProvider = str("authProvider"),
)
/** appeals/{id} -> kháng cáo của chủ quán; null nếu thiếu quán / chủ quán. */
fun DocumentSnapshot.toAppeal(): com.example.foodmapvn.data.model.PlaceAppeal? {
    val placeId = str("placeId") ?: return null
    val ownerId = str("ownerId") ?: return null
    return com.example.foodmapvn.data.model.PlaceAppeal(
        id = id,
        placeId = placeId,
        placeName = str("placeName") ?: "—",
        regionId = str("regionId").orEmpty(),
        ownerId = ownerId,
        ownerName = str("ownerName") ?: "Chủ quán",
        placeStatus = str("placeStatus") ?: "hidden",
        statusReason = str("statusReason"),
        message = str("message").orEmpty(),
        status = com.example.foodmapvn.data.model.AppealStatus.from(str("status")),
        rejectReason = str("rejectReason"),
        createdAtMillis = runCatching { getTimestamp("createdAt")?.toDate()?.time }.getOrNull(),
    )
}
