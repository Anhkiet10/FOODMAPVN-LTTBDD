package com.example.foodmapvn.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.foodmapvn.R
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.domain.GeoUtils
import com.example.foodmapvn.ui.map.MapStyles
import com.example.foodmapvn.ui.theme.Amber
import com.example.foodmapvn.ui.theme.BrickRed
import com.example.foodmapvn.ui.theme.FieldBorder
import com.example.foodmapvn.ui.theme.Ink
import com.example.foodmapvn.ui.theme.InkSecondary
import com.example.foodmapvn.ui.theme.InkTertiary
import com.example.foodmapvn.ui.theme.Sand
import com.example.foodmapvn.ui.theme.SuccessGreen
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng as MapLatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style

// Bản đồ chọn vị trí quán dùng chung: Admin (thêm / sửa quán, sửa đề xuất) và chủ quán (Quán của tôi)
private val PickerBg = Color(0xFFF5F1EC)
private val PickerCard = Color.White

/** MapView được báo đủ vòng đời (start/resume/pause/stop/destroy) như MapScreen. */
@Composable
fun rememberLifecycleMapView(): MapView {
    val context = LocalContext.current
    val mapView = remember { MapView(context).apply { onCreate(null) } }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        // Mở trong hộp thoại khi màn đã RESUMED: tự bật cho kịp
        val current = lifecycleOwner.lifecycle.currentState
        if (current.isAtLeast(Lifecycle.State.STARTED)) mapView.onStart()
        if (current.isAtLeast(Lifecycle.State.RESUMED)) mapView.onResume()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val now = lifecycleOwner.lifecycle.currentState
            if (now.isAtLeast(Lifecycle.State.RESUMED)) mapView.onPause()
            if (now.isAtLeast(Lifecycle.State.STARTED)) mapView.onStop()
            mapView.onDestroy()
        }
    }
    return mapView
}

/** Tra ngược toạ độ -> địa chỉ bằng Geocoder của Android (cần mạng); null nếu không có. */
suspend fun reverseGeocode(context: android.content.Context, lat: Double, lng: Double): String? =
    withContext(Dispatchers.IO) {
        if (!android.location.Geocoder.isPresent()) return@withContext null
        runCatching {
            @Suppress("DEPRECATION")
            android.location.Geocoder(context, Locale.forLanguageTag("vi-VN"))
                .getFromLocation(lat, lng, 1)?.firstOrNull()?.getAddressLine(0)
        }.getOrNull()
    }

/**
 * Màn chọn vị trí quán trên bản đồ (toàn màn hình): kéo bản đồ để ghim ở giữa trùng vị trí quán,
 * bấm "Xác nhận vị trí" -> trả về toạ độ + địa chỉ tra ngược (nếu có) để điền sẵn ô Địa chỉ.
 */
@Composable
fun LocationPickerDialog(
    initial: LatLng,
    onDismiss: () -> Unit,
    /** true: mở bản đồ ở vị trí hiện tại của máy (thêm quán mới); false: ở vị trí cũ của quán (sửa). */
    startAtMyLocation: Boolean = false,
    onConfirm: (LatLng, String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Vị trí thật của máy (trên máy ảo: Extended controls › Location)
    val locationRepository = remember { (context.applicationContext as com.example.foodmapvn.FoodMapApplication).container.locationRepository }
    var center by remember { mutableStateOf(initial) }
    var address by remember { mutableStateOf<String?>(null) }
    var confirming by remember { mutableStateOf(false) }
    var locating by remember { mutableStateOf(false) }
    var mapRef by remember { mutableStateOf<org.maplibre.android.maps.MapLibreMap?>(null) }
    val goToMyLocation: () -> Unit = {
        scope.launch {
            locating = true
            val me = if (locationRepository.hasPermission()) locationRepository.currentLocation() else null
            locating = false
            if (me == null) {
                android.widget.Toast.makeText(
                    context,
                    if (!locationRepository.hasPermission()) "App chưa được cấp quyền vị trí (Cài đặt › Ứng dụng › FoodMapVN › Quyền)"
                    else "Chưa lấy được vị trí hiện tại – kiểm tra GPS / vị trí giả lập của máy ảo",
                    android.widget.Toast.LENGTH_LONG,
                ).show()
            } else if (me.latitude !in 8.0..23.5 || me.longitude !in 102.0..110.0) {
                // Máy ảo chưa đặt vị trí thường trả về trụ sở Google ở Mỹ -> báo rõ thay vì nhảy sang Mỹ
                android.widget.Toast.makeText(
                    context,
                    "Vị trí máy đang ở ngoài Việt Nam (%.4f, %.4f). Trên máy ảo: ⋯ › Location › đặt điểm ở Việt Nam › Set location".format(Locale.US, me.latitude, me.longitude),
                    android.widget.Toast.LENGTH_LONG,
                ).show()
            } else {
                mapRef?.animateCamera(CameraUpdateFactory.newLatLngZoom(MapLatLng(me.latitude, me.longitude), 17.0))
            }
        }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val mapView = rememberLifecycleMapView()
        LaunchedEffect(mapView) {
            mapView.getMapAsync { m ->
                m.uiSettings.isLogoEnabled = false
                m.setStyle(Style.Builder().fromUri(MapStyles.DEFAULT)) {
                    m.moveCamera(CameraUpdateFactory.newLatLngZoom(MapLatLng(initial.latitude, initial.longitude), 17.0))
                    m.addOnCameraIdleListener {
                        m.cameraPosition.target?.let { t -> center = LatLng(t.latitude, t.longitude) }
                    }
                    mapRef = m
                    if (startAtMyLocation) goToMyLocation()
                }
            }
        }
        // Đọc địa chỉ của điểm đang ghim (chậm 0,6 s sau khi ngừng kéo)
        LaunchedEffect(center) {
            address = null
            kotlinx.coroutines.delay(600)
            address = reverseGeocode(context, center.latitude, center.longitude)
        }
        Box(Modifier.fillMaxSize().background(PickerBg)) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
            Icon(
                painterResource(R.drawable.ic_place), "Ghim", tint = BrickRed,
                modifier = Modifier.align(Alignment.Center).size(52.dp).padding(bottom = 24.dp),
            )
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackCircleButton(onDismiss, Modifier.size(48.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    "Kéo bản đồ để đặt ghim đúng vị trí quán",
                    color = Color.White, fontSize = 14.sp,
                    modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(16.dp),
                horizontalAlignment = Alignment.End,
            ) {
                // Nút "Vị trí của tôi" như tab Bản đồ
                Box(
                    Modifier.size(52.dp).clip(CircleShape).background(PickerCard).border(1.dp, FieldBorder, CircleShape)
                        .clickable(enabled = !locating, onClick = goToMyLocation),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_my_location), "Vị trí của tôi", tint = if (locating) InkTertiary else BrickRed)
                }
                Spacer(Modifier.height(12.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(PickerCard).padding(16.dp),
            ) {
                Text("Vị trí đã chọn", fontSize = 13.sp, color = InkSecondary)
                Text(address ?: "Đang đọc địa chỉ…", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("%.6f, %.6f".format(Locale.US, center.latitude, center.longitude), fontSize = 13.sp, color = InkTertiary)
                val moved = GeoUtils.distanceMeters(initial.latitude, initial.longitude, center.latitude, center.longitude)
                if (moved >= 1) Text("Dời %.0f m so với vị trí cũ".format(Locale.US, moved), fontSize = 13.sp, color = Amber)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        confirming = true
                        scope.launch {
                            val addr = address ?: reverseGeocode(context, center.latitude, center.longitude)
                            onConfirm(center, addr)
                        }
                    },
                    enabled = !confirming,
                    modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                ) { Text("Xác nhận vị trí", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            }
            }
        }
    }
}

/** Dòng "Vị trí trên bản đồ" trong các hộp sửa quán / sửa đề xuất. */
@Composable
fun LocationField(location: LatLng?, changed: Boolean, onPick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Sand).padding(12.dp),
    ) {
        Text("Vị trí trên bản đồ", fontSize = 13.sp, color = InkSecondary)
        Text(
            location?.let { "%.5f, %.5f".format(Locale.US, it.latitude, it.longitude) } ?: "Chưa có toạ độ",
            fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Ink,
        )
        if (changed) Text("Đã chọn vị trí mới – bấm Lưu để cập nhật", fontSize = 12.sp, color = SuccessGreen)
        Spacer(Modifier.height(6.dp))
        OutlinedButton(onClick = onPick, border = BorderStroke(1.5.dp, BrickRed), shape = RoundedCornerShape(12.dp)) {
            Icon(painterResource(R.drawable.ic_place), null, tint = BrickRed, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Chọn trên bản đồ", color = BrickRed, fontWeight = FontWeight.Bold)
        }
    }
}

