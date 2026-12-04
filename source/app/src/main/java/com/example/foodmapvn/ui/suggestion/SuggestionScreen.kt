package com.example.foodmapvn.ui.suggestion

import com.example.foodmapvn.ui.components.SkeletonAsyncImage
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.foodmapvn.R
import com.example.foodmapvn.data.model.Dish
import com.example.foodmapvn.data.model.PlacePin
import com.example.foodmapvn.ui.map.MapStyles
import com.example.foodmapvn.ui.theme.Amber
import com.example.foodmapvn.ui.theme.BrickRed
import com.example.foodmapvn.ui.theme.Sand
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng as MapLatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

/** Nhật – UC-14: Đề xuất quán 2 bước. */
@Composable
fun SuggestionNewRoute(
    onBack: () -> Unit,
    onFinished: () -> Unit = onBack,
    vm: SuggestionViewModel = viewModel(factory = SuggestionViewModel.Factory),
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val msg = state.message ?: return@LaunchedEffect
        snackbar.showSnackbar(msg)
        vm.clearMessage()
        if (msg.startsWith("Đã gửi")) onFinished()
    }

    when (state.step) {
        SuggestionStep.MAP -> Step1Map(
            lat = state.lat,
            lng = state.lng,
            nearby = state.nearbyDuplicates,
            checking = state.checkingNearby,
            onPinMoved = vm::onPinMoved,
            onContinue = vm::goToForm,
            onBack = onBack,
            snackbar = snackbar,
            recenterKey = state.recenterKey,
            tooCloseName = state.tooCloseName,
            locating = state.locating,
            onMyLocation = vm::goToMyLocation,
        )
        SuggestionStep.FORM -> Step2Form(
            state = state,
            onName = vm::setName,
            onAddress = vm::setAddress,
            onDish = vm::setDishId,
            onDishText = vm::setDishText,
            onPrice = vm::setPriceText,
            onOpenTime = vm::setOpenTime,
            onCloseTime = vm::setCloseTime,
            onPhoto = vm::setPhoto,
            onAddPhotos = vm::addPhotos,
            onRemovePhoto = vm::removePhoto,
            onAddDishPhotos = vm::addDishPhotos,
            onRemoveDishPhoto = vm::removeDishPhoto,
            onCategory = vm::setCategory,
            onDescription = vm::setDescription,
            onSubmit = vm::submit,
            onBack = vm::backToMap,
            snackbar = snackbar,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Step1Map(
    lat: Double,
    lng: Double,
    nearby: List<PlacePin>,
    checking: Boolean,
    onPinMoved: (Double, Double) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState,
    recenterKey: Int = 0,
    tooCloseName: String? = null,
    locating: Boolean = false,
    onMyLocation: () -> Unit = {},
) {
    val context = LocalContext.current
    val mapView = remember { MapView(context).apply { onCreate(null) } }
    val lifecycle = LocalLifecycleOwner.current
    DisposableEffect(lifecycle) {
        val obs = LifecycleEventObserver { _, e ->
            when (e) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycle.lifecycle.addObserver(obs)
        onDispose { lifecycle.lifecycle.removeObserver(obs) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đề xuất quán · Bước 1") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Sand),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp),
            ) {
                when {
                    tooCloseName != null -> Text(
                        "⛔ Trùng vị trí quán \"$tooCloseName\" (dưới 2 m) – dời ghim ra xa hơn",
                        color = Color(0xFFC62828),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    nearby.isNotEmpty() -> Text(
                        "⚠ Có thể trùng: ${nearby.joinToString { it.name }} (≤ 15 m)",
                        color = Amber,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    checking -> Text("Đang kiểm tra quán gần…", style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "Tọa độ: ${"%.5f".format(lat)}, ${"%.5f".format(lng)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onContinue,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                ) { Text("Tiếp tục") }
            }
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            AndroidView(
                factory = {
                    mapView.apply {
                        getMapAsync { map ->
                            map.setStyle(Style.Builder().fromUri(MapStyles.DEFAULT)) {
                                map.moveCamera(
                                    CameraUpdateFactory.newLatLngZoom(MapLatLng(lat, lng), 16.0),
                                )
                                map.addOnCameraIdleListener {
                                    val c = map.cameraPosition.target ?: return@addOnCameraIdleListener
                                    onPinMoved(c.latitude, c.longitude)
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
            LaunchedEffect(recenterKey) {
                if (recenterKey > 0) mapView.getMapAsync { m ->
                    m.animateCamera(CameraUpdateFactory.newLatLngZoom(MapLatLng(lat, lng), 16.0))
                }
            }
            // Nút "Vị trí của tôi"
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .size(48.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color.White)
                    .clickable(enabled = !locating, onClick = onMyLocation),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painterResource(R.drawable.ic_my_location), contentDescription = "Vị trí của tôi",
                    tint = if (locating) Color.Gray else BrickRed,
                )
            }
            Icon(
                painterResource(R.drawable.ic_place),
                contentDescription = "Ghim",
                tint = BrickRed,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(40.dp)
                    .padding(bottom = 20.dp),
            )
            Text(
                "Kéo bản đồ để đặt ghim",
                color = Color.White,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun Step2Form(
    state: SuggestionUiState,
    onName: (String) -> Unit,
    onAddress: (String) -> Unit,
    onDish: (String) -> Unit,
    onDishText: (String) -> Unit,
    onPrice: (String) -> Unit,
    onOpenTime: (String) -> Unit,
    onCloseTime: (String) -> Unit,
    onPhoto: (Uri?) -> Unit,
    onAddPhotos: (List<Uri>) -> Unit = {},
    onRemovePhoto: (Uri) -> Unit = {},
    onAddDishPhotos: (List<Uri>) -> Unit = {},
    onRemoveDishPhoto: (Uri) -> Unit = {},
    onCategory: (com.example.foodmapvn.data.model.FoodCategory) -> Unit = {},
    onDescription: (String) -> Unit = {},
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    snackbar: SnackbarHostState,
) {
    // Chọn nhiều ảnh một lần (tối đa 5 tính cả ảnh đã chọn): ảnh quán và ảnh món chính chọn riêng
    val pickPlace = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { onAddPhotos(it) }
    val pickDish = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { onAddDishPhotos(it) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đề xuất quán · Bước 2") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Sand),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Vùng: ${state.region?.name ?: "—"} · ${"%.5f".format(state.lat)}, ${"%.5f".format(state.lng)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(state.name, onName, label = { Text("Tên quán *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(state.address, onAddress, label = { Text("Địa chỉ *") }, modifier = Modifier.fillMaxWidth())
            // Món chính: người dùng tự nhập; gõ trùng món có sẵn của vùng thì nối vào món đó
            OutlinedTextField(
                state.dishText, onDishText,
                label = { Text("Món chính *") },
                placeholder = { Text("Vd. Bò nướng lá lốt") },
                supportingText = {
                    Text(
                        if (state.dishText.isBlank()) "Nhập tên món quán bán chính"
                        else if (state.selectedDishId != null) "✓ Trùng món có sẵn của vùng"
                        else "Món mới – Admin sẽ thêm vào danh mục khi duyệt",
                    )
                },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
            )
            val q = state.dishText.trim()
            val hints = if (q.length < 1 || state.selectedDishId != null) emptyList()
            else state.dishes.filter { it.name.contains(q, ignoreCase = true) }.take(6)
            if (hints.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    hints.forEach { d: Dish ->
                        FilterChip(selected = false, onClick = { onDish(d.id) }, label = { Text(d.name) })
                    }
                }
            }
            OutlinedTextField(state.priceText, onPrice, label = { Text("Giá (đồng)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(
                state.description, onDescription,
                label = { Text("Mô tả quán") },
                placeholder = { Text("Vd. Quán gia đình, nước dùng hầm xương, người địa phương hay ăn sáng") },
                supportingText = { Text("${state.description.length}/1000 · hiện ở trang quán sau khi được duyệt") },
                minLines = 3, modifier = Modifier.fillMaxWidth(),
            )
            // Giờ mở cửa: chọn bằng đồng hồ, 2 ô riêng
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                com.example.foodmapvn.ui.components.ClockTimeField("Giờ mở cửa", state.openTime, onOpenTime, Modifier.weight(1f))
                com.example.foodmapvn.ui.components.ClockTimeField("Giờ đóng cửa", state.closeTime, onCloseTime, Modifier.weight(1f))
            }

            Text("Loại món * (icon trên bản đồ)", fontWeight = FontWeight.SemiBold)
            com.example.foodmapvn.ui.components.CategoryPicker(state.category, onCategory)

            PhotoPickerGrid(
                title = "Ảnh quán * (${state.photoUris.size}/${SuggestionViewModel.MAX_PHOTOS}, ít nhất 1 ảnh) · mặt tiền, không gian",
                uris = state.photoUris,
                enabled = !state.uploading,
                uploading = state.uploading,
                onAdd = { pickPlace.launch("image/*") },
                onRemove = onRemovePhoto,
            )
            PhotoPickerGrid(
                title = "Ảnh món chính * (${state.dishPhotoUris.size}/${SuggestionViewModel.MAX_PHOTOS}, ít nhất 1 ảnh)" +
                    state.dishText.trim().takeIf { it.isNotEmpty() }?.let { " · $it" }.orEmpty(),
                uris = state.dishPhotoUris,
                enabled = !state.uploading,
                uploading = state.uploading,
                onAdd = { pickDish.launch("image/*") },
                onRemove = onRemoveDishPhoto,
            )

            Button(
                onClick = onSubmit,
                enabled = !state.submitting && !state.uploading,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
            ) {
                if (state.submitting || state.uploading) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.size(8.dp))
                    Text(if (state.uploading) "Đang tải ảnh ${state.uploadProgress ?: ""}…" else "Đang gửi…")
                } else Text("Gửi đề xuất")
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                Text("Quay lại bản đồ")
            }
        }
    }
}

/** Lưới chọn ảnh (tối đa [SuggestionViewModel.MAX_PHOTOS]): ô ảnh có nút bỏ + ô "Thêm". */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PhotoPickerGrid(
    title: String,
    uris: List<Uri>,
    enabled: Boolean,
    uploading: Boolean,
    onAdd: () -> Unit,
    onRemove: (Uri) -> Unit,
) {
    Text(title, fontWeight = FontWeight.SemiBold)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        uris.forEach { uri ->
            Box(Modifier.size(96.dp).clip(RoundedCornerShape(12.dp))) {
                SkeletonAsyncImage(uri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(26.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(enabled = enabled) { onRemove(uri) },
                    contentAlignment = Alignment.Center,
                ) { Icon(painterResource(R.drawable.ic_close), "Bỏ ảnh", tint = Color.White, modifier = Modifier.size(16.dp)) }
            }
        }
        if (uris.size < SuggestionViewModel.MAX_PHOTOS) {
            Box(
                Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .clickable(enabled = enabled) { onAdd() },
                contentAlignment = Alignment.Center,
            ) {
                if (uploading) CircularProgressIndicator(Modifier.size(28.dp))
                else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(painterResource(R.drawable.ic_add), null)
                    Text("Thêm", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
