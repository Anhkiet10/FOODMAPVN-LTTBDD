package com.example.foodmapvn.ui.suggestion

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.foodmapvn.data.model.Dish
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.data.model.NewSuggestion
import com.example.foodmapvn.data.model.PlacePin
import com.example.foodmapvn.data.model.Province
import com.example.foodmapvn.data.repository.AreaRepository
import com.example.foodmapvn.data.repository.DishRepository
import com.example.foodmapvn.data.repository.ImageUploader
import com.example.foodmapvn.data.repository.SuggestionRepository
import com.example.foodmapvn.di.appContainer
import com.example.foodmapvn.domain.BusinessRules
import com.example.foodmapvn.domain.GeoUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SuggestionStep { MAP, FORM }

data class SuggestionUiState(
    val step: SuggestionStep = SuggestionStep.MAP,
    val lat: Double = 16.4637,
    val lng: Double = 107.5909,
    /** Tăng mỗi khi cần đưa bản đồ về [lat]/[lng] (vd. vừa lấy được vị trí hiện tại). */
    val recenterKey: Int = 0,
    val locating: Boolean = false,
    val nearbyDuplicates: List<PlacePin> = emptyList(),
    /** Quán đã có cách ghim dưới 2 m (trùng vị trí) -> không cho đi tiếp. */
    val tooCloseName: String? = null,
    val description: String = "",
    val checkingNearby: Boolean = false,
    val dishes: List<Dish> = emptyList(),
    val region: Province? = null,
    val name: String = "",
    val address: String = "",
    val selectedDishId: String? = null,
    /** Tên món người dùng gõ; trùng tên món có sẵn của vùng thì dùng luôn món đó. */
    val dishText: String = "",
    val openTime: String = "",
    val closeTime: String = "",
    val priceText: String = "",
    val openHours: String = "",
    val photoUri: Uri? = null,
    /** Tối đa [MAX_PHOTOS] ảnh quán. */
    val photoUris: List<Uri> = emptyList(),
    /** Ảnh món chính, tách riêng với ảnh quán (tối đa [MAX_PHOTOS], ít nhất 1). */
    val dishPhotoUris: List<Uri> = emptyList(),
    /** Loại món (icon ghim trên bản đồ). */
    val category: com.example.foodmapvn.data.model.FoodCategory? = null,
    /** Đang tải ảnh thứ mấy / tổng số (để hiện "Đang tải ảnh 2/5"). */
    val uploadProgress: String? = null,
    val uploading: Boolean = false,
    val submitting: Boolean = false,
    val message: String? = null, // lỗi hoặc thành công
)

class SuggestionViewModel(
    private val suggestions: SuggestionRepository,
    private val dishes: DishRepository,
    private val area: AreaRepository,
    private val uploader: ImageUploader,
    private val rules: BusinessRules,
    private val location: com.example.foodmapvn.data.repository.LocationRepository? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(SuggestionUiState())
    val state: StateFlow<SuggestionUiState> = _state.asStateFlow()
    private var nearbyJob: Job? = null

    private var gotMyLocation = false

    init {
        viewModelScope.launch {
            area.selectedArea.collect { p ->
                if (p == null) return@collect
                // Tâm vùng chỉ là điểm tạm; đã có vị trí hiện tại thì giữ nguyên vị trí đó
                _state.update {
                    if (gotMyLocation) it.copy(region = p)
                    else it.copy(region = p, lat = p.center.latitude, lng = p.center.longitude, recenterKey = it.recenterKey + 1)
                }
                if (!gotMyLocation) checkNearby(p.center.latitude, p.center.longitude)
            }
        }
        // Mở màn Đề xuất: luôn đặt ghim ở vị trí hiện tại của người dùng
        goToMyLocation()
        viewModelScope.launch {
            dishes.getDishes().collect { list -> _state.update { it.copy(dishes = list) } }
        }
    }

    /** Lấy vị trí hiện tại rồi đưa bản đồ + ghim về đó. */
    fun goToMyLocation() {
        val repo = location ?: return
        viewModelScope.launch {
            if (!repo.hasPermission()) {
                _state.update { it.copy(message = "Bật quyền vị trí cho app để ghim tự về vị trí hiện tại") }
                return@launch
            }
            _state.update { it.copy(locating = true) }
            val me = repo.currentLocation()
            if (me == null) {
                _state.update { it.copy(locating = false, message = "Chưa lấy được vị trí hiện tại, hãy kéo bản đồ để đặt ghim") }
                return@launch
            }
            gotMyLocation = true
            _state.update { it.copy(lat = me.latitude, lng = me.longitude, recenterKey = it.recenterKey + 1, locating = false) }
            checkNearby(me.latitude, me.longitude)
        }
    }

    fun onPinMoved(lat: Double, lng: Double) {
        _state.update { it.copy(lat = lat, lng = lng, message = null) }
        checkNearby(lat, lng)
    }

    private fun checkNearby(lat: Double, lng: Double) {
        nearbyJob?.cancel()
        nearbyJob = viewModelScope.launch {
            _state.update { it.copy(checkingNearby = true) }
            delay(300)
            val r = rules.duplicatePlaceRadiusMeters
            val near = runCatching {
                dishes.getPlacePins().first().filter {
                    GeoUtils.distanceMeters(lat, lng, it.location.latitude, it.location.longitude) <= r
                }
            }.getOrDefault(emptyList())
            val tooClose = near.firstOrNull {
                GeoUtils.distanceMeters(lat, lng, it.location.latitude, it.location.longitude) < rules.minPlaceDistanceMeters
            }
            _state.update { it.copy(nearbyDuplicates = near, tooCloseName = tooClose?.name, checkingNearby = false) }
        }
    }

    /** "Bò nướng Lạc Cảnh" -> "bo-nuong-lac-canh" (id món: chữ thường, không dấu, gạch nối). */
    private fun slug(text: String): String =
        java.text.Normalizer.normalize(text.trim().lowercase().replace("đ", "d"), java.text.Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "mon-moi" }

    fun goToForm() = _state.update {
        val name = it.tooCloseName
        if (name != null) it.copy(message = "Ghim đang trùng vị trí quán \"$name\". Hai quán phải cách nhau ít nhất ${rules.minPlaceDistanceMeters.toInt()} m – hãy dời ghim.")
        else it.copy(step = SuggestionStep.FORM, message = null)
    }
    fun setDescription(v: String) = _state.update { it.copy(description = v.take(1000)) }
    fun backToMap() = _state.update { it.copy(step = SuggestionStep.MAP, message = null) }

    fun setName(v: String) = _state.update { it.copy(name = v) }
    fun setAddress(v: String) = _state.update { it.copy(address = v) }
    fun setDishId(id: String) = _state.update { st ->
        st.copy(selectedDishId = id, dishText = st.dishes.firstOrNull { it.id == id }?.name ?: st.dishText)
    }
    fun setDishText(v: String) = _state.update { st ->
        val match = st.dishes.firstOrNull { it.name.trim().equals(v.trim(), ignoreCase = true) }
        st.copy(dishText = v, selectedDishId = match?.id)
    }
    fun setOpenTime(v: String) = _state.update { it.copy(openTime = v) }
    fun setCloseTime(v: String) = _state.update { it.copy(closeTime = v) }
    fun setPriceText(v: String) = _state.update { it.copy(priceText = v.filter(Char::isDigit)) }
    fun setOpenHours(v: String) = _state.update { it.copy(openHours = v) }
    fun setPhoto(uri: Uri?) = _state.update { it.copy(photoUri = uri) }
    fun addPhotos(uris: List<Uri>) = _state.update { st ->
        val all = (st.photoUris + uris).distinct()
        st.copy(
            photoUris = all.take(MAX_PHOTOS),
            message = if (all.size > MAX_PHOTOS) "Chỉ được tối đa $MAX_PHOTOS ảnh" else st.message,
        )
    }
    fun removePhoto(uri: Uri) = _state.update { it.copy(photoUris = it.photoUris - uri) }
    fun addDishPhotos(uris: List<Uri>) = _state.update { st ->
        val all = (st.dishPhotoUris + uris).distinct()
        st.copy(
            dishPhotoUris = all.take(MAX_PHOTOS),
            message = if (all.size > MAX_PHOTOS) "Ảnh món chỉ được tối đa $MAX_PHOTOS ảnh" else st.message,
        )
    }
    fun removeDishPhoto(uri: Uri) = _state.update { it.copy(dishPhotoUris = it.dishPhotoUris - uri) }
    fun setCategory(c: com.example.foodmapvn.data.model.FoodCategory) = _state.update { it.copy(category = c) }
    fun clearMessage() = _state.update { it.copy(message = null) }

    fun submit() {
        val s = _state.value
        val err = when {
            s.region?.id.isNullOrBlank() -> "Chưa chọn vùng"
            s.name.isBlank() -> "Nhập tên quán"
            s.address.isBlank() -> "Nhập địa chỉ"
            s.dishText.isBlank() -> "Nhập món chính"
            s.category == null -> "Chọn loại món (icon trên bản đồ)"
            s.photoUris.isEmpty() && s.photoUri == null -> "Tải lên ít nhất 1 ảnh quán"
            s.dishPhotoUris.isEmpty() -> "Tải lên ít nhất 1 ảnh món chính"
            s.dishText.trim().length < 2 -> "Tên món cần ít nhất 2 ký tự"
            s.openTime.isNotBlank() != s.closeTime.isNotBlank() -> "Chọn đủ giờ mở và giờ đóng cửa"
            else -> null
        }
        if (err != null) {
            _state.update { it.copy(message = err) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(submitting = true, message = null) }
            // Tải lần lượt từng ảnh: ảnh quán rồi ảnh món chính (mỗi loại tối đa 5); lỗi ảnh nào thì dừng và báo ảnh đó
            val photoUrls = mutableListOf<String>()
            val dishPhotoUrls = mutableListOf<String>()
            val uris = s.photoUris.ifEmpty { listOfNotNull(s.photoUri) }.take(MAX_PHOTOS)
            val dishUris = s.dishPhotoUris.take(MAX_PHOTOS)
            val all = uris.map { it to photoUrls } + dishUris.map { it to dishPhotoUrls }
            if (all.isNotEmpty()) _state.update { it.copy(uploading = true) }
            for ((i, pair) in all.withIndex()) {
                val (uri, target) = pair
                _state.update { it.copy(uploadProgress = "${i + 1}/${all.size}") }
                val up = uploader.upload(uri)
                up.onFailure { e ->
                    val which = if (target === photoUrls) "ảnh quán ${i + 1}" else "ảnh món ${i + 1 - uris.size}"
                    _state.update { it.copy(submitting = false, uploading = false, uploadProgress = null, message = "Lỗi $which: ${e.message}") }
                    return@launch
                }
                up.getOrNull()?.let(target::add)
            }
            _state.update { it.copy(uploading = false, uploadProgress = null) }
            val photoUrl = photoUrls.firstOrNull()

            val input = NewSuggestion(
                regionId = s.region!!.id,
                // Món có sẵn -> id món; món mới -> id tạm "{vùng}-{tên-không-dấu}" (Admin tạo món khi duyệt)
                dishId = s.selectedDishId ?: "${s.region!!.id}-${slug(s.dishText)}",
                dishName = s.dishText.trim(),
                name = s.name.trim(),
                address = s.address.trim(),
                location = LatLng(s.lat, s.lng),
                price = s.priceText.toLongOrNull(),
                openHours = if (s.openTime.isNotBlank() && s.closeTime.isNotBlank()) "${s.openTime} - ${s.closeTime}" else null,
                photoUrl = photoUrl,
                photos = photoUrls,
                dishPhotos = dishPhotoUrls,
                category = s.category?.value,
                description = s.description.ifBlank { null },
            )
            val result = suggestions.submit(input)
            _state.update {
                it.copy(
                    submitting = false,
                    message = result.fold(
                        onSuccess = { "Đã gửi đề xuất (chờ duyệt)" },
                        onFailure = { e -> e.message ?: "Gửi thất bại" },
                    ),
                )
            }
        }
    }

    companion object {
        const val MAX_PHOTOS = 5

        val Factory = viewModelFactory {
            initializer {
                val c = appContainer()
                SuggestionViewModel(
                    c.suggestionRepository, c.dishRepository, c.areaRepository,
                    c.imageUploader, c.businessRules, c.locationRepository,
                )
            }
        }
    }
}