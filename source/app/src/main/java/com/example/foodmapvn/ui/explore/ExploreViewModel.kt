package com.example.foodmapvn.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.repository.DishRepository
import com.example.foodmapvn.data.repository.LocationRepository
import com.example.foodmapvn.di.appContainer
import com.example.foodmapvn.data.model.PlaceSort
import com.example.foodmapvn.domain.DishPhotos
import com.example.foodmapvn.domain.DishPlaceSorter
import com.example.foodmapvn.domain.ExploreFilter
import com.example.foodmapvn.domain.ExploreFilters
import com.example.foodmapvn.domain.GeoUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Khám phá: đặc sản của khu vực đang chọn.
 * - Lọc nhanh theo tên món (chip) + Bộ lọc nâng cao (UC-05): giá, khoảng cách, uy tín, đang mở cửa, ẩn quán cảnh báo giá.
 * - "Gần nhất" tính từ vị trí thật tới quán thỏa bộ lọc gần nhất; chưa có vị trí thì dùng nearestHint.
 */
class ExploreViewModel(
    dishRepository: DishRepository,
    private val locationRepository: LocationRepository,
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(ExploreUiState.ALL)
    private val filters = MutableStateFlow(ExploreFilters())
    private val myLocation = MutableStateFlow<LatLng?>(null)

    private val data = combine(
        dishRepository.getRegionSummary(),
        dishRepository.getDishes(),
        dishRepository.getPlaces().catch { emit(emptyList()) },
    ) { region, dishes, places -> Triple(region, dishes, places) }

    val uiState: StateFlow<ExploreUiState> = combine(
        data, selectedFilter, filters, myLocation,
    ) { (region, dishes, places), selected, advanced, me ->
        lastPlaces = places
        // Đổi sang tỉnh khác mà bộ lọc cũ không còn -> về "Tất cả"
        val quick = if (selected in region.quickFilters) selected else ExploreUiState.ALL
        val byName = if (quick == ExploreUiState.ALL) dishes else dishes.filter { it.name.contains(quick, ignoreCase = true) }
        val now = nowMinutes()
        // Mỗi quán bán món là một thẻ: 3 quán phá lấu -> 3 thẻ (tên quán, khoảng cách, giá, ảnh của chính quán đó).
        // Đặc sản chưa có quán nào bán vẫn có 1 thẻ.
        val entries = byName.distinctBy { it.id }.flatMap { dish ->
            val passing = places.distinctBy { it.id }
                .filter { dish.id in it.dishIds && ExploreFilter.placePasses(it, advanced, me, now, dish.id, dish.priceLow) }
            when {
                passing.isNotEmpty() -> DishPlaceSorter.sort(passing, dish.id, me, now, PlaceSort.TRUST).map { dp ->
                    val p = dp.place
                    val menu = p.menuByDish[dish.id]
                    val photosHere = DishPhotos.allAtPlace(menu?.photos.orEmpty(), listOfNotNull(dish.imageUrl), dish.createdBy, p.ownerId)
                    dish.copy(
                        name = menu?.name ?: dish.name,
                        placeId = p.id,
                        placeName = p.name,
                        placePrice = p.minPriceByDish[dish.id],
                        nearestDistance = dp.distanceMeters?.let { GeoUtils.formatDistance(it) } ?: "",
                        // Ảnh món của chính quán này (không lấy ảnh quán, không lấy ảnh quán khác)
                        imageUrl = DishPhotos.atPlace(p.dishPhotoByDish[dish.id], dish.imageUrl, dish.createdBy, p.ownerId),
                        photoCount = photosHere.size.coerceAtLeast(1),
                        // Tất cả ảnh món của chính quán này -> thẻ vuốt ngang được
                        photos = photosHere,
                        verifiedPlaceCount = if (p.isVerified) 1 else 0,
                    ) to dp.distanceMeters
                }
                // Đặc sản chưa có quán: chỉ tên, không ảnh
                advanced.isEmpty -> listOf(dish.copy(imageUrl = null, photoCount = 1, photos = emptyList()) to (null as Double?))
                else -> emptyList()
            }
        }
        // Có vị trí -> quán gần nhất lên trước; chưa có vị trí giữ thứ tự món / uy tín quán
        val ordered = if (me != null) entries.sortedBy { it.second ?: Double.MAX_VALUE } else entries
        ExploreUiState(
            regionName = region.name,
            dishCount = region.dishCount,
            placeCount = region.placeCount,
            isOpenNow = region.isOpenNow,
            filters = listOf(ExploreUiState.ALL) + region.quickFilters,
            selectedFilter = quick,
            advancedFilters = advanced,
            hasLocation = me != null,
            dishes = ordered.map { it.first },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExploreUiState(isLoading = true),
    )

    init {
        refreshLocation()
    }

    /** Lấy vị trí thật (nếu đã cấp quyền) để tính "gần nhất" và lọc khoảng cách. */
    fun refreshLocation() {
        viewModelScope.launch { locationRepository.currentLocation()?.let { myLocation.value = it } }
    }

    fun onFilterSelected(filter: String) {
        selectedFilter.value = filter
    }

    fun onAdvancedFiltersChange(value: ExploreFilters) {
        filters.value = value
    }

    @Volatile
    private var lastPlaces: List<com.example.foodmapvn.data.model.PlaceSummary> = emptyList()

    /** Số quán thỏa bộ lọc đang chỉnh (nút "Xem N quán" trong bảng Bộ lọc). */
    fun countPlaces(filters: ExploreFilters): Int =
        lastPlaces.count { ExploreFilter.placePasses(it, filters, myLocation.value, nowMinutes()) }

    /**
     * Nút "Xem quán" ở thẻ món: quán bán món này đứng đầu theo uy tín (cùng thứ tự với Chi tiết đặc sản),
     * chỉ xét quán thỏa bộ lọc đang bật. null = chưa có quán nào.
     */
    fun topPlaceFor(dishId: String): String? {
        val filters = this.filters.value
        val me = myLocation.value
        val now = nowMinutes()
        val candidates = lastPlaces.filter { dishId in it.dishIds && ExploreFilter.placePasses(it, filters, me, now, dishId) }
        return com.example.foodmapvn.domain.DishPlaceSorter
            .sort(candidates, dishId, me, now, com.example.foodmapvn.data.model.PlaceSort.TRUST)
            .firstOrNull()?.place?.id
    }

    private fun nowMinutes(): Int = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                ExploreViewModel(c.dishRepository, c.locationRepository)
            }
        }
    }
}
