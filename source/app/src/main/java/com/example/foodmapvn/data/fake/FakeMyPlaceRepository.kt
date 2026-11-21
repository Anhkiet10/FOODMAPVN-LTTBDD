package com.example.foodmapvn.data.fake

import com.example.foodmapvn.data.model.MyPlace
import com.example.foodmapvn.data.repository.MyPlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Chưa nối Firebase: chưa có quán nào. */
class FakeMyPlaceRepository : MyPlaceRepository {
    override fun getMyPlaces(): Flow<List<MyPlace>> = flowOf(emptyList())
    override suspend fun updatePhotos(placeId: String, photos: List<String>) = Result.success(Unit)
    override suspend fun updateHours(placeId: String, openTime: String?, closeTime: String?) = Result.success(Unit)
    override suspend fun addDish(place: MyPlace, draft: com.example.foodmapvn.data.model.DishDraft, price: Long?, existingDishId: String?) = Result.success(Unit)
    override suspend fun removeDish(place: MyPlace, dishId: String) = Result.success(Unit)
}
