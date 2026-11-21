package com.example.foodmapvn.ui.myplace

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.foodmapvn.data.local.ImageCompressor
import com.example.foodmapvn.data.model.MyPlace
import com.example.foodmapvn.data.repository.ImageUploader
import com.example.foodmapvn.data.repository.MyPlaceRepository
import com.example.foodmapvn.di.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** "Quán của tôi": danh sách quán của chủ doanh nghiệp + sửa ảnh / giờ / món. */
@OptIn(ExperimentalCoroutinesApi::class)
class MyPlacesViewModel(
    private val repo: MyPlaceRepository,
    private val uploader: ImageUploader,
    private val compressor: ImageCompressor,
) : ViewModel() {

    /** null = đang tải. */
    val places: StateFlow<List<MyPlace>?> = repo.getMyPlaces().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val message = MutableStateFlow<String?>(null)
    val uploading = MutableStateFlow(false)
    fun clearMessage() { message.value = null }

    fun regionDishes(regionId: String): Flow<List<Pair<String, String>>> = repo.getRegionDishes(regionId)

    private fun act(ok: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            block().onSuccess { message.value = ok }.onFailure { message.value = it.message ?: "Đã có lỗi xảy ra" }
        }
    }

    /** Tải thêm ảnh (nén trước) rồi lưu cả danh sách; tối đa [MyPlaceRepository.MAX_PHOTOS]. */
    fun addPhotos(place: MyPlace, uris: List<Uri>) {
        val room = MyPlaceRepository.MAX_PHOTOS - place.photos.size
        if (room <= 0) { message.value = "Quán đã đủ ${MyPlaceRepository.MAX_PHOTOS} ảnh"; return }
        viewModelScope.launch {
            uploading.value = true
            val urls = mutableListOf<String>()
            for ((i, uri) in uris.take(room).withIndex()) {
                message.value = "Đang tải ảnh ${i + 1}/${uris.take(room).size}…"
                val small = compressor.compress(uri, maxSize = 1280).getOrNull() ?: uri
                uploader.upload(small)
                    .onSuccess { urls += it }
                    .onFailure { e -> message.value = "Lỗi ảnh ${i + 1}: ${e.message}"; uploading.value = false; return@launch }
            }
            val result = repo.updatePhotos(place.id, place.photos + urls)
            uploading.value = false
            message.value = result.fold(
                { if (uris.size > room) "Đã thêm ${urls.size} ảnh (tối đa ${MyPlaceRepository.MAX_PHOTOS})" else "Đã thêm ${urls.size} ảnh" },
                { it.message ?: "Không lưu được ảnh" },
            )
        }
    }

    fun removePhoto(place: MyPlace, url: String) {
        if (place.photos.size <= MyPlaceRepository.MIN_PHOTOS) {
            message.value = "Quán cần ít nhất ${MyPlaceRepository.MIN_PHOTOS} ảnh – thêm ảnh khác trước khi xoá ảnh này"
            return
        }
        act("Đã xoá ảnh") { repo.updatePhotos(place.id, place.photos - url) }
    }

    fun updateHours(place: MyPlace, open: String, close: String) =
        act("Đã cập nhật giờ mở cửa") { repo.updateHours(place.id, open.ifBlank { null }, close.ifBlank { null }) }

    fun addDish(place: MyPlace, draft: com.example.foodmapvn.data.model.DishDraft, price: Long?, existingDishId: String?) = act(
        if (existingDishId == null) "Đã thêm món mới – chờ Admin duyệt món rồi mới hiện cho khách" else "Đã thêm món",
    ) { repo.addDish(place, draft, price, existingDishId) }

    fun updateDish(place: MyPlace, dishId: String, draft: com.example.foodmapvn.data.model.DishDraft?, price: Long?) =
        act("Đã cập nhật món") { repo.updateDish(place, dishId, draft, price) }

    fun updateInfo(
        place: MyPlace, name: String, address: String, location: com.example.foodmapvn.data.model.LatLng?, category: String?, description: String?,
    ) = act("Đã cập nhật thông tin quán") { repo.updateInfo(place.id, name, address, location, category, description) }

    suspend fun dishInfo(dishId: String) = repo.getDishInfo(dishId)

    /** Tải 1 ảnh (ảnh món) – trả về URL. */
    suspend fun uploadOne(uri: Uri): Result<String> {
        val small = compressor.compress(uri, maxSize = 1280).getOrNull() ?: uri
        return uploader.upload(small)
    }

    /** Kháng cáo gửi Admin khi quán bị tạm ngưng / đóng cửa. */
    fun sendAppeal(place: MyPlace, message: String) =
        act("Đã gửi kháng cáo, Admin sẽ xem xét và báo lại cho bạn") { repo.sendAppeal(place, message) }

    fun removeDish(place: MyPlace, dishId: String) = act("Đã bỏ món khỏi quán") { repo.removeDish(place, dishId) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                MyPlacesViewModel(c.myPlaceRepository, c.imageUploader, c.imageCompressor)
            }
        }
    }
}
