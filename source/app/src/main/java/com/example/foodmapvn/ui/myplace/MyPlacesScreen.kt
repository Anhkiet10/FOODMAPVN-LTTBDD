package com.example.foodmapvn.ui.myplace

import com.example.foodmapvn.ui.components.skeletonItems
import com.example.foodmapvn.ui.components.SkeletonListItem
import com.example.foodmapvn.ui.components.SkeletonAsyncImage
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.foodmapvn.R
import com.example.foodmapvn.data.model.FoodCategory
import com.example.foodmapvn.data.model.MyPlace
import com.example.foodmapvn.data.repository.MyPlaceRepository
import com.example.foodmapvn.ui.components.CategoryPin
import com.example.foodmapvn.ui.components.ClockTimeField
import com.example.foodmapvn.ui.components.ScreenHeader
import com.example.foodmapvn.ui.theme.Amber
import com.example.foodmapvn.ui.theme.AmberSoft
import com.example.foodmapvn.ui.theme.BrickRed
import com.example.foodmapvn.ui.theme.BrickRedSoft
import com.example.foodmapvn.ui.theme.DividerColor
import com.example.foodmapvn.ui.theme.FieldBorder
import com.example.foodmapvn.ui.theme.Ink
import com.example.foodmapvn.ui.theme.InkSecondary
import com.example.foodmapvn.ui.theme.InkTertiary
import com.example.foodmapvn.ui.theme.Sand
import com.example.foodmapvn.ui.theme.SandDark
import com.example.foodmapvn.ui.theme.SuccessGreen
import com.example.foodmapvn.ui.theme.SuccessGreenSoft
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

private fun money(v: Long) = NumberFormat.getInstance(Locale("vi", "VN")).format(v) + "đ"

/** Hồ sơ › "Quán của tôi": quán từ đề xuất đã được duyệt; bấm một quán để xem đủ thông tin và sửa. */
@Composable
fun MyPlacesRoute(
    onBack: () -> Unit,
    onViewAsCustomer: (placeId: String) -> Unit,
    onNewSuggestion: () -> Unit,
    viewModel: MyPlacesViewModel = viewModel(factory = MyPlacesViewModel.Factory),
) {
    val places by viewModel.places.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() } }
    val open = places?.firstOrNull { it.id == openId }
    BackHandler(enabled = openId != null) { openId = null }

    Scaffold(containerColor = Color.White, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (open != null) {
                ScreenHeader(open.name, onBack = { openId = null })
                MyPlaceDetail(open, viewModel, onViewAsCustomer)
            } else {
                ScreenHeader("Quán của tôi", onBack)
                val list = places
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when {
                        list == null -> skeletonItems(count = 3) { SkeletonListItem(thumbnailSize = 64.dp, lines = 3) }
                        list.isEmpty() -> item {
                            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Bạn chưa có quán nào", fontWeight = FontWeight.Bold, color = Ink)
                                Text(
                                    "Quán xuất hiện ở đây sau khi đề xuất của bạn được Admin duyệt.",
                                    color = InkSecondary, textAlign = TextAlign.Center, fontSize = 14.sp,
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = onNewSuggestion, colors = ButtonDefaults.buttonColors(containerColor = BrickRed)) { Text("+ Đề xuất quán mới") }
                            }
                        }
                        else -> items(list, key = { it.id }) { p -> MyPlaceCard(p) { openId = p.id } }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val (label, bg, fg) = when (status) {
        "hidden" -> Triple("Tạm ngưng", AmberSoft, Amber)
        "closed" -> Triple("Đóng cửa", BrickRedSoft, BrickRed)
        else -> Triple("Hoạt động", SuccessGreenSoft, SuccessGreen)
    }
    Box(Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp)) {
        Text(label, color = fg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MyPlaceCard(p: MyPlace, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Sand)
            .border(1.dp, DividerColor, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(SandDark), contentAlignment = Alignment.Center) {
            val photo = p.photos.firstOrNull()
            if (photo != null) SkeletonAsyncImage(photo, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Icon(painterResource(R.drawable.ic_add), null, tint = InkTertiary)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.name, fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(p.address, color = InkSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${p.dishes.size} món · ${p.photos.size}/${MyPlaceRepository.MAX_PHOTOS} ảnh · uy tín ${p.trustScore}", color = InkTertiary, fontSize = 12.sp)
        }
        StatusPill(p.status)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MyPlaceDetail(p: MyPlace, vm: MyPlacesViewModel, onViewAsCustomer: (String) -> Unit) {
    val uploading by vm.uploading.collectAsStateWithLifecycle()
    val regionDishes by remember(p.regionId) { vm.regionDishes(p.regionId) }.collectAsState(initial = emptyList())
    var addingDish by remember { mutableStateOf(false) }
    var editingInfo by remember { mutableStateOf(false) }
    var editingDish by remember { mutableStateOf<com.example.foodmapvn.data.model.MyPlaceDish?>(null) }
    var editingHours by remember { mutableStateOf(false) }
    var removingDish by remember { mutableStateOf<String?>(null) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        if (uris.isNotEmpty()) vm.addPhotos(p, uris)
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Thông tin quán (như trang Chi tiết quán khách thấy) + nút Sửa
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).border(1.dp, DividerColor, RoundedCornerShape(14.dp)).padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    p.category?.let { CategoryPin(FoodCategory.from(it), size = 40) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp)
                        Text(p.address, color = InkSecondary, fontSize = 14.sp)
                        Text(
                            (p.category?.let { FoodCategory.from(it).label } ?: "Chưa chọn loại món") +
                                (p.location?.let { " · %.5f, %.5f".format(Locale.US, it.latitude, it.longitude) } ?: ""),
                            color = InkTertiary, fontSize = 12.sp,
                        )
                    }
                    StatusPill(p.status)
                }
                Spacer(Modifier.height(8.dp))
                p.description?.takeIf { it.isNotBlank() }?.let {
                    Text(it, fontSize = 14.sp, color = Ink, modifier = Modifier.padding(top = 8.dp))
                }
                OutlinedButton(
                    onClick = { editingInfo = true }, modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.5.dp, BrickRed), shape = RoundedCornerShape(12.dp),
                ) { Text("Sửa thông tin quán (tên, địa chỉ, mô tả, vị trí, loại món)", color = BrickRed, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            }
            if (p.status != "active") {
                StatusAndAppeal(p, onSend = { msg -> vm.sendAppeal(p, msg) })
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Stat("Uy tín", p.trustScore.toString(), Modifier.weight(1f))
                Stat("Sao TB", if (p.ratingAvg > 0) "★ %.1f".format(Locale.US, p.ratingAvg) else "—", Modifier.weight(1f))
                Stat("Đánh giá", p.reviewCount.toString(), Modifier.weight(1f))
                Stat("Check-in", p.checkInCount.toString(), Modifier.weight(1f))
            }
            if (p.isVerified || p.priceWarning) {
                Spacer(Modifier.height(6.dp))
                Text(
                    listOfNotNull(if (p.isVerified) "✓ Đã xác thực" else null, if (p.priceWarning) "⚠ Đang bị cảnh báo giá" else null).joinToString(" · "),
                    fontSize = 13.sp, color = if (p.priceWarning) BrickRed else SuccessGreen,
                )
            }
        }

        // Ảnh quán: 1–5
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ảnh quán (${p.photos.size}/${MyPlaceRepository.MAX_PHOTOS})", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp, modifier = Modifier.weight(1f))
                if (uploading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            }
            Text("Bắt buộc ít nhất ${MyPlaceRepository.MIN_PHOTOS} ảnh, tối đa ${MyPlaceRepository.MAX_PHOTOS} ảnh.", fontSize = 12.sp, color = InkTertiary)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                p.photos.forEach { url ->
                    Box(Modifier.size(100.dp).clip(RoundedCornerShape(12.dp)).background(SandDark)) {
                        SkeletonAsyncImage(url, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        if (p.photos.size > MyPlaceRepository.MIN_PHOTOS) {
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(4.dp).size(26.dp).clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f)).clickable(enabled = !uploading) { vm.removePhoto(p, url) },
                                contentAlignment = Alignment.Center,
                            ) { Icon(painterResource(R.drawable.ic_close), "Xoá ảnh", tint = Color.White, modifier = Modifier.size(16.dp)) }
                        }
                    }
                }
                if (p.photos.size < MyPlaceRepository.MAX_PHOTOS) {
                    Box(
                        Modifier.size(100.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                            .clickable(enabled = !uploading) { pick.launch("image/*") },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(painterResource(R.drawable.ic_add), null, tint = Ink)
                            Text("Thêm ảnh", fontSize = 12.sp, color = Ink)
                        }
                    }
                }
            }
        }

        // Giờ mở cửa
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Sand).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Giờ mở cửa", fontSize = 13.sp, color = InkSecondary)
                    Text(
                        if (p.openTime != null && p.closeTime != null) "${p.openTime} – ${p.closeTime}" else "Chưa có",
                        fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink,
                    )
                }
                TextButton(onClick = { editingHours = true }) { Text("Sửa", color = BrickRed, fontWeight = FontWeight.Bold) }
            }
        }

        // Món của quán
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Món của quán (${p.dishes.size})", fontWeight = FontWeight.Bold, color = Ink, fontSize = 17.sp, modifier = Modifier.weight(1f))
                Button(
                    onClick = { addingDish = true }, shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) { Text("+ Thêm món") }
            }
        }
        items(p.dishes, key = { "d_" + it.id }) { d ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).border(1.dp, DividerColor, RoundedCornerShape(14.dp))
                    .clickable { editingDish = d }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                com.example.foodmapvn.ui.components.FoodImage(
                    d.shownPhotos.firstOrNull(), artOf(d.info.art), Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)),
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(d.name, fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                    Text(
                        listOfNotNull(
                            d.price?.let { money(it) },
                            when {
                                d.rejectReason != null -> "Bị từ chối: ${d.rejectReason} (bấm để sửa và gửi lại)"
                                d.pending -> "Chờ Admin duyệt món"
                                else -> null
                            },
                        ).joinToString(" · ").ifBlank { "Chưa có giá" },
                        fontSize = 13.sp, color = if (d.rejectReason != null) BrickRed else if (d.pending) Amber else InkSecondary,
                    )
                }
                if (p.dishes.size > 1) {
                    TextButton(onClick = { removingDish = d.id }) { Text("Bỏ", color = BrickRed) }
                }
            }
        }
        item {
            HorizontalDivider(color = DividerColor)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onViewAsCustomer(p.id) }, modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.5.dp, InkSecondary), shape = RoundedCornerShape(14.dp),
            ) { Text("Xem quán như khách", color = InkSecondary, fontWeight = FontWeight.Bold) }
        }
    }

    if (addingDish) {
        DishEditor(p, null, regionDishes, vm, onDismiss = { addingDish = false }) { draft, price, existing ->
            addingDish = false; vm.addDish(p, draft, price, existing)
        }
    }
    editingDish?.let { d ->
        DishEditor(p, d, regionDishes, vm, onDismiss = { editingDish = null }) { draft, price, _ ->
            editingDish = null; vm.updateDish(p, d.id, draft, price)
        }
    }
    if (editingInfo) {
        PlaceInfoEditor(p, onDismiss = { editingInfo = false }) { name, address, location, category, description ->
            editingInfo = false; vm.updateInfo(p, name, address, location, category, description)
        }
    }
    if (editingHours) {
        var open by remember { mutableStateOf(p.openTime.orEmpty()) }
        var close by remember { mutableStateOf(p.closeTime.orEmpty()) }
        AlertDialog(
            onDismissRequest = { editingHours = false },
            containerColor = Color.White,
            title = { Text("Giờ mở cửa") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClockTimeField("Giờ mở", open, { open = it }, Modifier.weight(1f))
                    ClockTimeField("Giờ đóng", close, { close = it }, Modifier.weight(1f))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { editingHours = false; vm.updateHours(p, open, close) },
                    enabled = open.isBlank() == close.isBlank(),
                ) { Text("Lưu", color = BrickRed) }
            },
            dismissButton = { TextButton(onClick = { editingHours = false }) { Text("Hủy", color = InkSecondary) } },
        )
    }
    removingDish?.let { id ->
        val name = p.dishes.firstOrNull { it.id == id }?.name ?: ""
        AlertDialog(
            onDismissRequest = { removingDish = null },
            containerColor = Color.White,
            title = { Text("Bỏ món \"$name\" khỏi quán?") },
            confirmButton = { TextButton(onClick = { removingDish = null; vm.removeDish(p, id) }) { Text("Bỏ món", color = BrickRed) } },
            dismissButton = { TextButton(onClick = { removingDish = null }) { Text("Hủy", color = InkSecondary) } },
        )
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(Sand).padding(10.dp)) {
        Text(label, fontSize = 12.sp, color = InkSecondary, maxLines = 1)
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1)
    }
}

private fun artOf(code: String): com.example.foodmapvn.data.model.FoodArtType =
    runCatching { com.example.foodmapvn.data.model.FoodArtType.valueOf(code) }.getOrDefault(com.example.foodmapvn.data.model.FoodArtType.BUN_BO)

private val Units = listOf("tô", "cốc", "đĩa", "phần")
private val Arts = listOf("BUN_BO" to "Tô bún", "CHE" to "Chén chè", "COM_HEN" to "Đĩa cơm")

/**
 * Thêm / sửa món của quán với đủ thông tin như màn Chi tiết đặc sản khách thấy:
 * ảnh, tên, mô tả, mẹo ăn, thời điểm ăn ngon, đơn vị, loại món, hình minh hoạ + giá tại quán.
 * Món có sẵn của vùng: chỉ xem trước thông tin và nhập giá tại quán (thông tin món do Admin quản lý).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DishEditor(
    p: MyPlace,
    editing: com.example.foodmapvn.data.model.MyPlaceDish?,
    regionDishes: List<Pair<String, String>>,
    vm: MyPlacesViewModel,
    onDismiss: () -> Unit,
    onSave: (draft: com.example.foodmapvn.data.model.DishDraft, price: Long?, existingDishId: String?) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val start = editing?.info ?: com.example.foodmapvn.data.model.DishDraft("", category = p.category)
    var name by remember { mutableStateOf(start.name) }
    // Món mới / món bản nháp của mình: ảnh của món. Món có sẵn: ảnh món chụp tại quán của bạn.
    var photos by remember {
        mutableStateOf(if (editing != null && !editing.editable) editing.shownPhotos else start.photos)
    }
    var description by remember { mutableStateOf(start.description.orEmpty()) }
    var tips by remember { mutableStateOf(start.tips.joinToString("\n")) }
    var bestTime by remember { mutableStateOf(start.bestTime.orEmpty()) }
    var unit by remember { mutableStateOf(start.unit) }
    var category by remember { mutableStateOf(start.category?.let { FoodCategory.from(it) }) }
    var art by remember { mutableStateOf(start.art) }
    var price by remember { mutableStateOf(editing?.price?.toString().orEmpty()) }
    var uploading by remember { mutableStateOf(false) }

    val already = p.dishes.map { it.id }.toSet()
    // Thêm mới: gõ trùng món có sẵn -> dùng món đó (chỉ nhập giá)
    val match = if (editing != null) null else regionDishes.firstOrNull { it.second.trim().equals(name.trim(), true) }
    var matchInfo by remember { mutableStateOf<com.example.foodmapvn.data.model.DishDraft?>(null) }
    LaunchedEffect(match?.first) { matchInfo = match?.first?.let { vm.dishInfo(it) } }
    // Được sửa thông tin món: món mới, hoặc món bản nháp do chính mình tạo
    val fullEdit = (editing == null && match == null) || editing?.editable == true
    val hints = if (editing != null || name.isBlank() || match != null) emptyList()
    else regionDishes.filter { it.second.contains(name.trim(), true) && it.first !in already }.take(6)

    val maxPhotos = MyPlaceRepository.MAX_DISH_PHOTOS
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        val room = maxPhotos - photos.size
        if (uris.isNotEmpty() && room > 0) {
            uploading = true
            scope.launch {
                for (uri in uris.take(room)) {
                    vm.uploadOne(uri).onSuccess { photos = photos + it }.onFailure {
                        android.widget.Toast.makeText(context, "Không tải được ảnh: ${it.message}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
                if (uris.size > room) android.widget.Toast.makeText(context, "Chỉ được tối đa $maxPhotos ảnh", android.widget.Toast.LENGTH_SHORT).show()
                uploading = false
            }
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(Modifier.fillMaxSize().background(Color.White)) {
            ScreenHeader(
                when {
                    editing == null -> "Thêm món"
                    editing.editable -> "Sửa món"
                    else -> "Ảnh & giá món tại quán"
                },
                onBack = onDismiss,
            )
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Tên món
                item {
                    if (editing == null || fullEdit) {
                        OutlinedTextField(
                            name, { name = it }, label = { Text("Tên món *") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                            supportingText = {
                                Text(
                                    when {
                                        editing != null -> "Món bản nháp của bạn – sửa được đến khi Admin duyệt"
                                        name.isBlank() -> "Nhập tên món quán bán"
                                        match != null && match.first in already -> "Quán đã có món này"
                                        match != null -> "✓ Trùng món có sẵn của vùng – thêm ảnh món tại quán và giá"
                                        else -> "Món mới – nhập đủ thông tin bên dưới, Admin duyệt rồi mới hiện cho khách"
                                    },
                                )
                            },
                        )
                    } else {
                        Text(name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text("Thông tin chung của món do Admin quản lý; bạn sửa ảnh món tại quán và giá.", fontSize = 13.sp, color = InkTertiary)
                    }
                    if (hints.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            hints.forEach { (_, n) ->
                                Box(
                                    Modifier.clip(RoundedCornerShape(50)).border(1.dp, FieldBorder, RoundedCornerShape(50))
                                        .clickable { name = n }.padding(horizontal = 12.dp, vertical = 6.dp),
                                ) { Text(n, fontSize = 13.sp, color = Ink) }
                            }
                        }
                    }
                }
                // Ảnh món: bắt buộc 1, tối đa 5 (cả món mới lẫn món có sẵn)
                item {
                    com.example.foodmapvn.ui.components.PhotoStrip(
                        title = if (fullEdit) "Ảnh món" else "Ảnh món tại quán của bạn",
                        photos = photos, min = MyPlaceRepository.MIN_DISH_PHOTOS, max = maxPhotos, uploading = uploading,
                        onAddClick = { pickImage.launch("image/*") },
                        onRemove = { url -> photos = photos - url },
                    )
                }
                if (!fullEdit) {
                    // Xem trước món có sẵn đúng như khách thấy
                    val info = if (editing != null) editing.info else matchInfo
                    if (info != null) item { DishPreview(info) }
                } else {
                    item {
                        OutlinedTextField(description, { description = it }, label = { Text("Mô tả món") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(
                            tips, { tips = it }, label = { Text("Mẹo ăn (mỗi dòng một mẹo)") }, minLines = 2, modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Ăn kèm rau sống\nNên ăn lúc còn nóng") },
                        )
                    }
                    item {
                        OutlinedTextField(bestTime, { bestTime = it }, label = { Text("Thời điểm ăn ngon (vd. Buổi sáng 6–9h)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Text("Đơn vị tính", fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(6.dp))
                        ChoiceRow(Units.map { it to it }, unit) { unit = it }
                    }
                    item {
                        Text("Loại món (icon trên bản đồ)", fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(6.dp))
                        com.example.foodmapvn.ui.components.CategoryPicker(category, { category = it })
                    }
                    item {
                        Text("Hình minh hoạ (khi chưa có ảnh)", fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(6.dp))
                        ChoiceRow(Arts, art) { art = it }
                    }
                }
                item {
                    OutlinedTextField(
                        price, { v -> price = v.filter(Char::isDigit).take(8) },
                        label = { Text("Giá tại quán (đồng / $unit)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        supportingText = { Text("Khách thấy \"từ …đ\" ở trang quán và trang món") },
                    )
                }
            }
            Box(Modifier.fillMaxWidth().padding(16.dp)) {
                Button(
                    onClick = {
                        onSave(
                            com.example.foodmapvn.data.model.DishDraft(
                                name = name.trim(), photos = photos, description = description,
                                tips = tips.lines().map { it.trim() }.filter { it.isNotEmpty() },
                                bestTime = bestTime, unit = unit, category = category?.value, art = art,
                            ),
                            price.toLongOrNull(),
                            match?.first,
                        )
                    },
                    enabled = !uploading && name.trim().length >= 2 && !(match != null && match.first in already) &&
                        photos.size >= MyPlaceRepository.MIN_DISH_PHOTOS,
                    modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                ) { Text(if (editing == null) "Thêm món vào quán" else "Lưu", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun ChoiceRow(options: List<Pair<String, String>>, selected: String, onPick: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (value, label) ->
            val on = value == selected
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(if (on) BrickRed else Sand)
                    .clickable { onPick(value) }.padding(horizontal = 14.dp, vertical = 7.dp),
            ) { Text(label, color = if (on) Color.White else Ink, fontSize = 13.sp) }
        }
    }
}

/** Món có sẵn: xem trước như màn Chi tiết đặc sản. */
@Composable
private fun DishPreview(d: com.example.foodmapvn.data.model.DishDraft) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Sand).padding(12.dp)) {
        Row {
            com.example.foodmapvn.ui.components.FoodImage(d.imageUrl, artOf(d.art), Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(d.name, fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                d.category?.let { Text(FoodCategory.from(it).label + " · " + d.unit, fontSize = 13.sp, color = InkSecondary) }
                d.bestTime?.let { Text("Ngon nhất: $it", fontSize = 13.sp, color = InkSecondary) }
            }
        }
        d.description?.takeIf { it.isNotBlank() }?.let { Text(it, fontSize = 14.sp, color = Ink, modifier = Modifier.padding(top = 8.dp)) }
        if (d.tips.isNotEmpty()) Text(d.tips.joinToString("\n") { "• $it" }, fontSize = 13.sp, color = InkSecondary, modifier = Modifier.padding(top = 6.dp))
    }
}

/** Sửa thông tin quán như khách thấy ở Chi tiết quán: tên, địa chỉ, vị trí trên bản đồ, loại món (icon ghim). */
@Composable
private fun PlaceInfoEditor(
    p: MyPlace,
    onDismiss: () -> Unit,
    onSave: (name: String, address: String, location: com.example.foodmapvn.data.model.LatLng?, category: String?, description: String) -> Unit,
) {
    var name by remember { mutableStateOf(p.name) }
    var description by remember { mutableStateOf(p.description.orEmpty()) }
    var address by remember { mutableStateOf(p.address) }
    var picked by remember { mutableStateOf<com.example.foodmapvn.data.model.LatLng?>(null) }
    var picking by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(p.category?.let { FoodCategory.from(it) }) }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(Modifier.fillMaxSize().background(Color.White)) {
            ScreenHeader("Sửa thông tin quán", onBack = onDismiss)
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item { OutlinedTextField(name, { name = it }, label = { Text("Tên quán *") }, singleLine = true, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(address, { address = it }, label = { Text("Địa chỉ *") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    OutlinedTextField(
                        description, { description = it.take(1000) },
                        label = { Text("Mô tả quán") },
                        placeholder = { Text("Giới thiệu quán: món ngon, không gian, giờ đông khách…") },
                        supportingText = { Text("${description.length}/1000 · hiện dưới tên quán ở trang quán") },
                        minLines = 4, modifier = Modifier.fillMaxWidth(),
                    )
                }
                item { com.example.foodmapvn.ui.components.LocationField(picked ?: p.location, picked != null) { picking = true } }
                item {
                    Text("Loại món (icon trên bản đồ)", fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.height(6.dp))
                    com.example.foodmapvn.ui.components.CategoryPicker(category, { category = it })
                }
                item {
                    Text(
                        "Ảnh, giờ mở cửa và món sửa ngay ở trang quán. Trạng thái và điểm uy tín do hệ thống / Admin quản lý.",
                        fontSize = 12.sp, color = InkTertiary,
                    )
                }
            }
            Box(Modifier.fillMaxWidth().padding(16.dp)) {
                Button(
                    onClick = { onSave(name, address, picked, category?.value, description) },
                    enabled = name.trim().length >= 2 && address.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                ) { Text("Lưu", fontWeight = FontWeight.Bold) }
            }
        }
    }
    if (picking) {
        com.example.foodmapvn.ui.components.LocationPickerDialog(
            picked ?: p.location ?: com.example.foodmapvn.data.model.LatLng(16.4637, 107.5909),
            onDismiss = { picking = false },
        ) { loc, addr ->
            picking = false; picked = loc
            if (!addr.isNullOrBlank()) address = addr
        }
    }
}

/** Quán bị Admin tạm ngưng / đóng cửa: lý do + kháng cáo (gửi, trạng thái, trả lời của Admin). */
@Composable
private fun StatusAndAppeal(p: MyPlace, onSend: (String) -> Unit) {
    var writing by remember(p.id) { mutableStateOf(false) }
    val appeal = p.appeal
    Column(
        Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BrickRedSoft).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            if (p.status == "closed") "Admin đã đánh dấu quán đóng cửa – quán không còn hiện cho khách."
            else "Quán đang tạm ngưng theo quyết định của Admin – quán không hiện cho khách.",
            color = BrickRed, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        )
        p.statusReason?.takeIf { it.isNotBlank() }?.let { Text("Lý do: $it", color = Ink, fontSize = 13.sp) }
        when (appeal?.status) {
            com.example.foodmapvn.data.model.AppealStatus.PENDING -> {
                Text("Đã gửi kháng cáo – đang chờ Admin xử lý.", color = Amber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text("\"${appeal.message}\"", color = InkSecondary, fontSize = 13.sp)
            }
            com.example.foodmapvn.data.model.AppealStatus.REJECTED ->
                Text("Kháng cáo trước bị từ chối: ${appeal.rejectReason ?: "—"}", color = InkSecondary, fontSize = 13.sp)
            else -> Unit
        }
        if (appeal?.status != com.example.foodmapvn.data.model.AppealStatus.PENDING) {
            Button(
                onClick = { writing = true }, colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(),
            ) { Text(if (appeal?.status == com.example.foodmapvn.data.model.AppealStatus.REJECTED) "Gửi kháng cáo mới" else "Gửi kháng cáo cho Admin") }
        }
    }
    if (writing) {
        var text by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { writing = false },
            title = { Text("Kháng cáo") },
            text = {
                Column {
                    Text(
                        "Giải thích vì sao quyết định chưa đúng hoặc bạn đã khắc phục gì (ít nhất 10 ký tự). Admin sẽ xem và trả lời qua thông báo.",
                        fontSize = 13.sp, color = InkSecondary,
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = text, onValueChange = { text = it.take(1000) }, minLines = 4,
                        label = { Text("Nội dung kháng cáo") },
                        supportingText = { Text("${text.trim().length}/1000") },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { writing = false; onSend(text) }, enabled = text.trim().length >= 10) {
                    Text("Gửi", color = BrickRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = { writing = false }) { Text("Huỷ") } },
        )
    }
}
