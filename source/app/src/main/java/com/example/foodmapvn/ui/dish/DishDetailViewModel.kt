package com.example.foodmapvn.ui.dish

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.PlaceSort
import com.example.foodmapvn.data.repository.DishDetailRepository
import com.example.foodmapvn.data.repository.DishRepository
import com.example.foodmapvn.data.repository.LocationRepository
import com.example.foodmapvn.data.repository.SavedRepository
import com.example.foodmapvn.di.appContainer
import com.example.foodmapvn.data.model.PlaceSummary
import com.example.foodmapvn.domain.DishPhotos
import com.example.foodmapvn.domain.DishPlaceSorter
import com.example.foodmapvn.domain.ExploreFilter
import com.example.foodmapvn.domain.GeoUtils
import com.example.foodmapvn.ui.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * UC-08 Chi tiết đặc sản + UC-10 Lưu vào Món muốn ăn — Người 2.
 * Nhận dishId từ route "dish/{dishId}" (SavedStateHandle).
 */
class DishDetailViewModel(
    savedStateHandle: SavedStateHandle,
    dishDetailRepository: DishDetailRepository,
    dishRepository: DishRepository,
    private val savedRepository: SavedRepository,
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val dishId: String = checkNotNull(savedStateHandle[Routes.ARG_DISH_ID]) { "Thiếu dishId" }

    /** Quán đang xem khi mở món từ "Món của quán" (route dish/{id}?fromPlace={placeId}). */
    private val fromPlaceId: String? = savedStateHandle.get<String>(Routes.ARG_FROM_PLACE_ID)?.takeIf { it.isNotBlank() }

    // Mở từ một quán -> mặc định xếp theo khoảng cách tới quán đó
    private val sort = MutableStateFlow(if (fromPlaceId != null) PlaceSort.DISTANCE else PlaceSort.TRUST)
    private val myLocation = MutableStateFlow<LatLng?>(null)
    private val saving = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    private data class Data(
        val dish: com.example.foodmapvn.data.model.DishDetail?,
        val serving: List<PlaceSummary>,
        val all: List<PlaceSummary>,
        val saved: Boolean,
    )

    /** Dữ liệu từ Repository: món + quán bán món + mọi quán trong khu vực + đã lưu chưa. */
    private val data = combine(
        dishDetailRepository.getDish(dishId),
        dishDetailRepository.getPlacesServing(dishId).catch { emit(emptyList()) },
        dishRepository.getPlaces().catch { emit(emptyList()) },
        savedRepository.isDishSaved(dishId).catch { emit(false) },
    ) { dish, serving, all, saved -> Data(dish, serving, all, saved) }

    val uiState: StateFlow<DishDetailUiState> = combine(
        data, sort, myLocation, saving, message,
    ) { d, sortBy, me, isSaving, msg ->
        val now = nowMinutes()
        // Quán "của" món: quán vừa mở (Món của quán) hoặc quán bán món uy tín nhất (mở từ Khám phá...)
        val anchor = fromPlaceId?.let { id -> (d.serving + d.all).firstOrNull { it.id == id } }
        val home = anchor ?: DishPlaceSorter.sort(d.serving, dishId, me, now, PlaceSort.TRUST).firstOrNull()?.place
        // Mở từ quán -> đo từ quán đó ("Món ngon gần quán"); còn lại đo từ vị trí của bạn
        val origin = anchor?.location ?: me
        val candidates = (d.serving + d.all).distinctBy { it.id }
            .filter { it.id != home?.id }
            .filter { p -> origin == null || ExploreFilter.distanceMeters(p, origin)!! <= NEARBY_RADIUS_METERS }
            // Chỉ giữ 5 quán gần nhất (chưa có vị trí -> 5 quán uy tín nhất)
            .let { list ->
                if (origin != null) list.sortedBy { ExploreFilter.distanceMeters(it, origin) }.take(MAX_NEARBY_PLACES)
                else DishPlaceSorter.sort(list, dishId, null, now, PlaceSort.TRUST).map { it.place }.take(MAX_NEARBY_PLACES)
            }
        // Quán cũng bán món này lên đầu, giữ nguyên thứ tự sắp xếp trong từng nhóm
        val sorted = DishPlaceSorter.sort(candidates, dishId, origin, now, sortBy)
            .sortedBy { if (dishId in it.place.dishIds) 0 else 1 }
        // Mở từ một quán: tên / mô tả / mẹo / ảnh là của món ở quán đó (menu[]), không phải của đặc sản
        val menu = anchor?.menuByDish?.get(dishId)
        val shown = d.dish?.let { dish ->
            if (menu == null) dish else dish.copy(
                name = menu.name ?: dish.name,
                description = menu.description ?: dish.description,
                bestTime = menu.bestTime ?: dish.bestTime,
                tips = menu.tips.ifEmpty { dish.tips },
            )
        }
        DishDetailUiState(
            isLoading = false,
            notFound = d.dish == null,
            dish = shown,
            places = sorted,
            sort = sortBy,
            hasLocation = origin != null,
            nearPlaceName = anchor?.name,
            homePlaceId = home?.id,
            // Đặc sản không có ảnh: chỉ ảnh món của quán đang xem; mở chung -> hình minh hoạ
            shownPhotos = if (d.dish == null || anchor == null) emptyList() else DishPhotos.allAtPlace(
                menu?.photos.orEmpty(), d.dish.photos.ifEmpty { listOfNotNull(d.dish.imageUrl) }, d.dish.createdBy, anchor.ownerId,
            ),
            isSaved = d.saved,
            isSaving = isSaving,
            message = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DishDetailUiState(),
    )

    init {
        refreshLocation()
    }

    /** Lấy vị trí thật (nếu đã cấp quyền) để tính khoảng cách. */
    fun refreshLocation() {
        viewModelScope.launch { locationRepository.currentLocation()?.let { myLocation.value = it } }
    }

    fun onSortChange(value: PlaceSort) {
        sort.value = value
        if (value == PlaceSort.DISTANCE && myLocation.value == null) {
            refreshLocation()
            if (!locationRepository.hasPermission()) message.value = "Bật quyền vị trí để xếp theo khoảng cách"
        }
    }

    /** Lưu / bỏ lưu món (màn gọi qua LoginGate nên lúc này đã đăng nhập). */
    fun toggleSave() {
        val state = uiState.value
        val dish = state.dish ?: return
        if (saving.value) return
        saving.value = true
        viewModelScope.launch {
            val result = if (state.isSaved) {
                savedRepository.removeDish(dish.id)
            } else {
                // Gợi ý quán của món (hoặc quán bán món đứng đầu danh sách) cho tab Đã lưu
                val top = state.places.firstOrNull { it.place.id == state.homePlaceId }
                    ?: state.places.firstOrNull { dish.id in it.place.dishIds }
                savedRepository.saveDish(
                    dish = dish,
                    placeId = top?.place?.id,
                    placeName = top?.place?.name,
                    distanceHint = top?.distanceMeters?.let { GeoUtils.formatDistance(it) },
                )
            }
            message.value = result.fold(
                onSuccess = { if (state.isSaved) "Đã bỏ khỏi Món muốn ăn" else "Đã lưu vào Món muốn ăn" },
                onFailure = { "Không lưu được: ${it.message}" },
            )
            saving.value = false
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    private fun nowMinutes(): Int = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

    companion object {
        /** Bán kính danh sách quán gần (BR: 20 km). */
        const val NEARBY_RADIUS_METERS = 20_000.0

        /** Số quán tối đa hiện ở danh sách quán gần. */
        const val MAX_NEARBY_PLACES = 5

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                DishDetailViewModel(createSavedStateHandle(), c.dishDetailRepository, c.dishRepository, c.savedRepository, c.locationRepository)
            }
        }
    }
}
