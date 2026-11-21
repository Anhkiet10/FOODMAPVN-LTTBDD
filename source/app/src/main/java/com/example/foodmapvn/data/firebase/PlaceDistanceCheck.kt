package com.example.foodmapvn.data.firebase

import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.domain.BusinessRules
import com.example.foodmapvn.domain.GeoUtils
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Quán không được trùng vị trí: trả về câu lỗi nếu đã có quán khác (trong cùng vùng) cách [location]
 * dưới [BusinessRules.minPlaceDistanceMeters]; null = hợp lệ. [excludePlaceId] = chính quán đang sửa.
 */
internal suspend fun placeTooClose(
    db: FirebaseFirestore,
    regionId: String,
    location: LatLng,
    excludePlaceId: String? = null,
    rules: BusinessRules = BusinessRules(),
): String? {
    val docs = runCatching {
        db.collection(FirestorePaths.PLACES).whereEqualTo("regionId", regionId).get().awaitTask().documents
    }.getOrDefault(emptyList())
    val hit = docs.asSequence()
        .filter { it.id != excludePlaceId }
        .mapNotNull { d ->
            val g = d.getGeoPoint("location") ?: return@mapNotNull null
            val m = GeoUtils.distanceMeters(location.latitude, location.longitude, g.latitude, g.longitude)
            if (m < rules.minPlaceDistanceMeters) (d.getString("name") ?: d.id) to m else null
        }
        .minByOrNull { it.second }
        ?: return null
    return "Vị trí trùng quán \"${hit.first}\" (cách %.1f m). Hai quán phải cách nhau ít nhất %.0f m – hãy dời ghim."
        .format(java.util.Locale.US, hit.second, rules.minPlaceDistanceMeters)
}
