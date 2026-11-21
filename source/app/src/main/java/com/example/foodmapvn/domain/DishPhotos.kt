package com.example.foodmapvn.domain

/**
 * Quy tắc ảnh: ảnh cài cho cái gì thì chỉ dùng cho cái đó, không mượn.
 * - Ảnh quán (places.photos) chỉ dùng cho quán, không dùng làm ảnh món.
 * - Đặc sản (dishes) không có ảnh: ở chỗ nói về món chung (không gắn quán) hiện hình minh hoạ.
 * - Món tại một quán: ảnh chủ quán đó chụp món (menu[].photos của chính quán). Riêng quán đã tạo ra món
 *   (dishes.createdBy == places.suggestedBy) thì ảnh món chung cũng là ảnh của quán đó.
 *   Không có -> hình minh hoạ (null), không lấy ảnh quán khác / món khác.
 */
object DishPhotos {
    /** Toàn bộ ảnh món của quán (menu[].photos); dữ liệu cũ của quán tạo ra món thì ảnh trong dishes. */
    fun allAtPlace(menuPhotos: List<String>, dishOwnPhotos: List<String>, dishCreatedBy: String?, placeOwnerId: String?): List<String> =
        menuPhotos.ifEmpty { dishOwnPhotos.takeIf { !dishCreatedBy.isNullOrBlank() && dishCreatedBy == placeOwnerId }.orEmpty() }

    fun atPlace(menuPhoto: String?, dishOwnPhoto: String?, dishCreatedBy: String?, placeOwnerId: String?): String? =
        menuPhoto ?: dishOwnPhoto.takeIf { !dishCreatedBy.isNullOrBlank() && dishCreatedBy == placeOwnerId }
}
