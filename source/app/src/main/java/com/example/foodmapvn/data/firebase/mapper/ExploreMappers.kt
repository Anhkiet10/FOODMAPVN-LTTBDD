package com.example.foodmapvn.data.firebase.mapper

import com.example.foodmapvn.data.model.FoodCategory
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.MenuInfo
import com.example.foodmapvn.data.model.PlaceSummary
import com.google.firebase.firestore.DocumentSnapshot

// Mapper của Người 1 cho Tìm kiếm / Bộ lọc. Đọc qua hàm an toàn (SafeFields.kt).

/** places/{placeId} -> PlaceSummary; thiếu toạ độ thì bỏ qua quán. */
fun DocumentSnapshot.toPlaceSummary(): PlaceSummary? {
    val point = geo("location") ?: return null
    // menu: [{dishId, name, price}] -> giá thấp nhất theo từng món
    val minPrice = mutableMapOf<String, Long>()
    val dishPhotos = mutableMapOf<String, String>()
    (get("menu") as? List<*>)?.forEach { item ->
        val map = item as? Map<*, *> ?: return@forEach
        val dishId = map["dishId"] as? String ?: return@forEach
        (map["photos"] as? List<*>)?.firstOrNull()?.toString()?.let { dishPhotos.putIfAbsent(dishId, it) }
        val price = (map["price"] as? Number)?.toLong() ?: return@forEach
        minPrice[dishId] = minOf(price, minPrice[dishId] ?: Long.MAX_VALUE)
    }
    // Chủ quán sửa giá ở "Quán của tôi" -> minPriceByDish (ưu tiên nếu có)
    (get("minPriceByDish") as? Map<*, *>)?.forEach { (k, v) ->
        val id = k?.toString() ?: return@forEach
        (v as? Number)?.toLong()?.let { minPrice[id] = it }
    }
    return PlaceSummary(
        id = id,
        name = str("name") ?: "",
        address = str("address") ?: "",
        location = LatLng(point.latitude, point.longitude),
        openTime = str("openTime"),
        closeTime = str("closeTime"),
        trustScore = int("trustScore"),
        isVerified = bool("isVerified") ?: false,
        priceWarning = bool("priceWarning") ?: false,
        ratingAvg = double("ratingAvg") ?: 0.0,
        dishIds = strings("dishIds"),
        minPriceByDish = minPrice,
        category = FoodCategory.from(str("category")),
        hasReviews = int("reviewCount") > 0,
        imageUrl = strings("photos").firstOrNull() ?: str("imageUrl"),
        dishPhotoByDish = dishPhotos,
        ownerId = str("suggestedBy"),
        menuByDish = parseMenu(get("menu")),
    )
}

/** places.menu[] -> MenuInfo theo dishId (đọc an toàn, bỏ dòng thiếu dishId). */
fun parseMenu(raw: Any?): Map<String, MenuInfo> =
    (raw as? List<*>).orEmpty().mapNotNull { it as? Map<*, *> }.mapNotNull { m ->
        val id = m["dishId"] as? String ?: return@mapNotNull null
        id to MenuInfo(
            dishId = id,
            name = (m["name"] as? String)?.takeIf { it.isNotBlank() },
            price = (m["price"] as? Number)?.toLong(),
            photos = (m["photos"] as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
            description = (m["description"] as? String)?.takeIf { it.isNotBlank() },
            bestTime = (m["bestTime"] as? String)?.takeIf { it.isNotBlank() },
            tips = (m["tips"] as? List<*>)?.mapNotNull { it as? String }.orEmpty(),
        )
    }.toMap()
