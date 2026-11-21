package com.example.foodmapvn.data.repository

import com.example.foodmapvn.data.model.DishDraft
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.MyPlace
import kotlinx.coroutines.flow.Flow

/** "Quán của tôi" cho chủ quán đã được xác minh: sửa đầy đủ thông tin quán và món như người dùng nhìn thấy. */
interface MyPlaceRepository {
    fun getMyPlaces(): Flow<List<MyPlace>>

    /** Kháng cáo gửi Admin khi quán bị tạm ngưng / đóng cửa. */
    suspend fun sendAppeal(place: MyPlace, message: String): Result<Unit> = Result.failure(Exception("Chưa hỗ trợ"))

    /** Tên, địa chỉ, vị trí trên bản đồ, loại món (icon ghim). */
    suspend fun updateInfo(
        placeId: String, name: String, address: String, location: LatLng?, category: String?, description: String? = null,
    ): Result<Unit> = Result.success(Unit)

    /** Ảnh quán: bắt buộc 1, tối đa 5 (firestore.rules kiểm tra lại). */
    suspend fun updatePhotos(placeId: String, photos: List<String>): Result<Unit>

    suspend fun updateHours(placeId: String, openTime: String?, closeTime: String?): Result<Unit>

    /**
     * Thêm món vào quán kèm giá tại quán. [existingDishId] = món có sẵn của vùng (chỉ gắn vào quán);
     * null = món mới -> tạo món "bản nháp" với đủ thông tin [draft], chờ Admin duyệt rồi mới hiện cho khách.
     */
    suspend fun addDish(place: MyPlace, draft: DishDraft, price: Long?, existingDishId: String?): Result<Unit>

    /** Sửa giá tại quán; với món bản nháp do mình tạo thì sửa luôn thông tin món. */
    suspend fun updateDish(place: MyPlace, dishId: String, draft: DishDraft?, price: Long?): Result<Unit> = Result.success(Unit)

    suspend fun removeDish(place: MyPlace, dishId: String): Result<Unit>

    /** Món đang hiển thị của vùng (gợi ý khi chủ quán gõ tên món). */
    fun getRegionDishes(regionId: String): Flow<List<Pair<String, String>>> = kotlinx.coroutines.flow.flowOf(emptyList())

    /** Thông tin món có sẵn (xem trước khi gắn vào quán). */
    suspend fun getDishInfo(dishId: String): DishDraft? = null

    companion object {
        const val MIN_PHOTOS = 1
        const val MAX_PHOTOS = 5
        /** Ảnh món: cũng bắt buộc 1, tối đa 5. */
        const val MIN_DISH_PHOTOS = 1
        const val MAX_DISH_PHOTOS = 5
    }
}
