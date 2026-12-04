package com.example.foodmapvn.ui.dish

import com.example.foodmapvn.data.model.DishDetail
import com.example.foodmapvn.data.model.DishPlace
import com.example.foodmapvn.data.model.PlaceSort

/** Trạng thái màn Chi tiết đặc sản (UC-08, UC-10) — Người 2. */
data class DishDetailUiState(
    val isLoading: Boolean = true,
    /** Không có món này (sai ID hoặc món đã bị ẩn). */
    val notFound: Boolean = false,
    val dish: DishDetail? = null,
    /** Các quán trong bán kính 20 km (trừ quán của món), quán cũng bán món này đứng trước; trong mỗi nhóm xếp theo [sort]. */
    val places: List<DishPlace> = emptyList(),
    val sort: PlaceSort = PlaceSort.TRUST,
    /** Đã có vị trí thật -> hiện khoảng cách, sắp "Gần nhất" được. */
    val hasLocation: Boolean = false,
    /** Món đã có trong "Món muốn ăn". */
    val isSaved: Boolean = false,
    val isSaving: Boolean = false,
    /** Thông báo ngắn (Snackbar), vd. "Đã lưu vào Món muốn ăn". */
    val message: String? = null,
    /**
     * Mở từ "Món của quán" ở Chi tiết quán: tên quán đó. Khi có, danh sách là các quán KHÁC bán món này,
     * xếp theo khoảng cách tới quán đó ("Món ngon gần quán").
     */
    val nearPlaceName: String? = null,
    /** Quán "của" món đang xem (quán vừa mở, hoặc quán bán món uy tín nhất) — không nằm trong [places]. */
    val homePlaceId: String? = null,
    /**
     * Ảnh hiển thị ở đầu trang: mở từ một quán -> ảnh món của chính quán đó; mở chung -> ảnh cài cho món.
     * Rỗng = hình minh hoạ (không mượn ảnh quán / món khác).
     */
    val shownPhotos: List<String> = emptyList(),
)
