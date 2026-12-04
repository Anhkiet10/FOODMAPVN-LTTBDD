package com.example.foodmapvn.ui.admin

import com.example.foodmapvn.ui.components.SkeletonBox
import com.example.foodmapvn.ui.components.SkeletonDetail
import com.example.foodmapvn.ui.components.SkeletonLine
import com.example.foodmapvn.ui.components.SkeletonListItem
import com.example.foodmapvn.ui.components.skeletonItems
import com.example.foodmapvn.ui.components.SkeletonAsyncImage
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.foodmapvn.data.model.LatLng
import com.example.foodmapvn.domain.GeoUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.foodmapvn.ui.map.MapStyles
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng as MapLatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.foodmapvn.R
import com.example.foodmapvn.data.model.AdminDish
import com.example.foodmapvn.data.model.AdminPlace
import com.example.foodmapvn.data.model.AdminPlaceDetail
import com.example.foodmapvn.data.model.AdminPlaceInfo
import com.example.foodmapvn.data.model.AdminReview
import com.example.foodmapvn.data.model.AdminPlaceStatus
import com.example.foodmapvn.data.model.AdminRegion
import com.example.foodmapvn.data.model.AdminReport
import com.example.foodmapvn.data.model.AdminReportStatus
import com.example.foodmapvn.data.model.AdminStats
import com.example.foodmapvn.data.model.AdminSuggestion
import com.example.foodmapvn.data.model.AdminUser
import com.example.foodmapvn.data.model.AdminPendingDish
import com.example.foodmapvn.data.model.AdminMenuItem
import com.example.foodmapvn.data.model.DishReviewStatus
import com.example.foodmapvn.data.model.AppealStatus
import com.example.foodmapvn.data.model.PlaceAppeal
import com.example.foodmapvn.data.model.AdminBusiness
import com.example.foodmapvn.data.model.AdminCheckIn
import androidx.compose.foundation.verticalScroll
import com.example.foodmapvn.data.model.Business
import com.example.foodmapvn.data.model.BusinessStatus
import com.example.foodmapvn.data.model.FoodCategory
import com.example.foodmapvn.data.model.NewPlaceInput
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.collectAsState
import com.example.foodmapvn.data.model.FoodArtType
import com.example.foodmapvn.data.model.SuggestionStatus
import com.example.foodmapvn.ui.components.BackCircleButton
import com.example.foodmapvn.ui.components.LocationField
import com.example.foodmapvn.ui.components.LocationPickerDialog
import com.example.foodmapvn.ui.components.rememberLifecycleMapView
import com.example.foodmapvn.ui.components.FoodImage
import com.example.foodmapvn.ui.theme.Amber
import com.example.foodmapvn.ui.theme.AmberSoft
import com.example.foodmapvn.ui.theme.AvatarSoft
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
import kotlin.math.roundToInt

// Màu riêng của khu Admin theo Figma (nền be nhạt, thẻ trắng viền mảnh, đỏ cảnh báo)
private val Bg = Color(0xFFF5F1EC)
private val CardBg = Color.White
private val Danger = Color(0xFFC62828)
private val DangerSoft = Color(0xFFFBE4E2)
private const val TAB_OVERVIEW = 0
private const val TAB_REVIEW = 1
private const val TAB_REPORTS = 2
private const val TAB_CONTENT = 3
private const val TAB_USERS = 4

/** Hành động chung của tài khoản Admin (menu ở ô tròn chữ cái góc phải). */
private class AdminAccount(
    val initial: String,
    val canSeed: Boolean,
    val onSeed: () -> Unit,
    val canAddIllustrations: Boolean = false,
    val onAddIllustrations: () -> Unit = {},
    val onCleanup: () -> Unit,
    val onOpenUserApp: () -> Unit,
    val onSignOut: () -> Unit,
)

/**
 * Khu Quản trị (Admin) theo Figma: 5 tab Tổng quan / Duyệt quán / Báo cáo / Nội dung / Người dùng.
 * Tài khoản role = admin được đưa thẳng vào đây sau khi đăng nhập (FoodMapApp).
 */
@Composable
fun AdminRoute(
    onOpenUserApp: () -> Unit,
    onSignedOut: () -> Unit,
    onPlaceClick: (placeId: String) -> Unit = {},
    viewModel: AdminViewModel = viewModel(factory = AdminViewModel.Factory),
) {
    val vm = viewModel
    val name by vm.adminName.collectAsStateWithLifecycle()
    val account = AdminAccount(
        initial = name.trim().split(" ").lastOrNull()?.take(1)?.uppercase().orEmpty().ifBlank { "A" },
        canSeed = vm.canSeed,
        onSeed = vm::seedSampleData,
        canAddIllustrations = vm.canAddIllustrations,
        onAddIllustrations = vm::addHcmIllustrationPhotos,
        onCleanup = vm::cleanupSampleData,
        onOpenUserApp = onOpenUserApp,
        onSignOut = { vm.signOut(); onSignedOut() },
    )

    var tab by rememberSaveable { mutableIntStateOf(TAB_OVERVIEW) }
    var detailId by rememberSaveable { mutableStateOf<String?>(null) }
    var reviewSegment by rememberSaveable { mutableIntStateOf(0) }
    var dishReviewId by rememberSaveable { mutableStateOf<String?>(null) }
    var showAppeals by rememberSaveable { mutableStateOf(false) }
    val statusRequest by vm.statusRequest.collectAsStateWithLifecycle()
    var userQuery by rememberSaveable { mutableStateOf("") }

    val stats by vm.stats.collectAsStateWithLifecycle()
    val suggestions by vm.suggestions.collectAsStateWithLifecycle()
    val pending by vm.pendingSuggestions.collectAsStateWithLifecycle()
    val businesses by vm.pendingBusinesses.collectAsStateWithLifecycle()
    val openPlaceId by vm.openPlaceId.collectAsStateWithLifecycle()
    var showPlaces by rememberSaveable { mutableStateOf(false) }
    var showBusinesses by rememberSaveable { mutableStateOf(false) }
    var placesWarningOnly by rememberSaveable { mutableStateOf(false) }
    var creatingPlace by rememberSaveable { mutableStateOf(false) }
    var createRegion by rememberSaveable { mutableStateOf<String?>(null) }
    val openCreatePlace: (String?) -> Unit = { createRegion = it; creatingPlace = true }
    val regionId by vm.selectedRegionId.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); vm.clearMessage() }
    }

    val detail = detailId?.let { id -> (suggestions + pending).firstOrNull { it.suggestion.id == id } }
    val ownerDishes by vm.ownerDishes.collectAsStateWithLifecycle()
    val dishReview = dishReviewId?.let { id -> ownerDishes.firstOrNull { it.dish.id == id } }
    val detailDishes by remember(detail?.suggestion?.regionId) {
        detail?.suggestion?.regionId?.let(vm::dishesOf) ?: kotlinx.coroutines.flow.flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    // Ở Tổng quan thì nút Back thoát app như màn chính; các màn con quay về cấp trên
    BackHandler(enabled = openPlaceId != null || creatingPlace || showBusinesses || showPlaces || detail != null || dishReview != null || (tab == TAB_CONTENT && regionId != null) || tab != TAB_OVERVIEW) {
        when {
            openPlaceId != null -> vm.openPlace(null)
            creatingPlace -> creatingPlace = false
            showBusinesses -> showBusinesses = false
            showPlaces -> showPlaces = false
            detail != null -> detailId = null
            dishReview != null -> dishReviewId = null
            tab == TAB_CONTENT && regionId != null -> vm.selectRegion(null)
            else -> tab = TAB_OVERVIEW
        }
    }

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (detail == null && dishReview == null && openPlaceId == null && !showPlaces && !showBusinesses && !creatingPlace) {
                AdminBottomBar(tab, stats.pendingSuggestions + businesses.size + stats.pendingDishes, stats.newReports + stats.pendingAppeals) { tab = it; detailId = null; dishReviewId = null }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (openPlaceId != null) {
                AdminPlaceDetailScreen(vm, onBack = { vm.openPlace(null) }, onViewAsUser = onPlaceClick)
            } else if (creatingPlace) {
                CreatePlaceScreen(vm, createRegion, onBack = { creatingPlace = false }) { id -> creatingPlace = false; vm.openPlace(id) }
            } else if (showBusinesses) {
                BusinessesScreen(vm, onBack = { showBusinesses = false })
            } else if (showPlaces) {
                AllPlacesScreen(vm, placesWarningOnly, onBack = { showPlaces = false }, onCreate = openCreatePlace)
            } else if (detail != null) {
                SuggestionDetail(
                    item = detail,
                    onBack = { detailId = null },
                    onApprove = { vm.approve(detail); detailId = null },
                    onReject = { reason -> vm.reject(detail, reason); detailId = null },
                    regionDishes = detailDishes,
                    onEdit = { e -> vm.editSuggestion(detail, e) },
                )
            } else if (dishReview != null) {
                DishReviewDetail(
                    vm = vm,
                    item = dishReview,
                    onBack = { dishReviewId = null },
                    onApprove = { vm.approveDish(dishReview); dishReviewId = null },
                    onReject = { reason -> vm.rejectDish(dishReview, reason); dishReviewId = null },
                    onOpenPlace = { vm.openPlace(it) },
                )
            } else when (tab) {
                TAB_OVERVIEW -> OverviewTab(
                    vm, account, stats, pending, businesses.size,
                    onGo = { tab = it },
                    onOpenBusinesses = { reviewSegment = 3; tab = TAB_REVIEW },
                    onOpenDishes = { reviewSegment = 4; tab = TAB_REVIEW },
                    onOpenAppeals = { showAppeals = true; tab = TAB_REPORTS },
                    onOpenPlaces = { placesWarningOnly = false; showPlaces = true },
                    onOpenAllBusinesses = { showBusinesses = true },
                    onOpenWarnedPlaces = { placesWarningOnly = true; showPlaces = true },
                    onOpenSuggestion = { detailId = it.suggestion.id },
                    onOpenRegion = { vm.selectRegion(it); tab = TAB_CONTENT },
                    onSearchUser = { userQuery = it; tab = TAB_USERS },
                )
                TAB_REVIEW -> ReviewTab(
                    vm, account, reviewSegment, { reviewSegment = it }, { showBusinesses = true },
                    onOpenDish = { dishReviewId = it.dish.id },
                ) { detailId = it.suggestion.id }
                TAB_REPORTS -> ReportsTab(vm, account, showAppeals, { showAppeals = it }, vm::openPlace)
                TAB_CONTENT -> ContentTab(vm, account, vm::openPlace, openCreatePlace)
                else -> UsersTab(vm, account, userQuery) { userQuery = it }
            }
            statusRequest?.let { req ->
                StatusReasonDialog(req, onDismiss = vm::cancelStatusRequest, onConfirm = vm::confirmStatusRequest)
            }
        }
    }
}

/** Hỏi lý do khi tạm ngưng / đóng quán – lý do gửi kèm thông báo cho chủ quán. */
@Composable
private fun StatusReasonDialog(req: AdminViewModel.StatusRequest, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var reason by remember(req) { mutableStateOf(req.suggestedReason) }
    val closing = req.status == AdminPlaceStatus.CLOSED
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text(if (closing) "Đánh dấu đóng cửa \"${req.placeName}\"?" else "Tạm ngưng \"${req.placeName}\"?") },
        text = {
            Column {
                Text(
                    "Quán sẽ không hiện cho khách. Chủ quán (nếu có) nhận thông báo kèm lý do và có thể gửi kháng cáo.",
                    fontSize = 14.sp, color = InkSecondary,
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = reason, onValueChange = { reason = it.take(300) }, label = { Text("Lý do (gửi cho chủ quán)") }, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(reason) }, enabled = reason.isNotBlank()) {
                Text(if (closing) "Đóng cửa" else "Tạm ngưng", color = Danger, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
}

// ============================ Khung chung ============================

@Composable
private fun AdminBottomBar(selected: Int, pending: Int, reports: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        R.drawable.ic_home to "Tổng quan",
        R.drawable.ic_check_box to "Duyệt",
        R.drawable.ic_flag to "Báo cáo",
        R.drawable.ic_grid to "Nội dung",
        R.drawable.ic_person to "Người dùng",
    )
    Column {
        HorizontalDivider(color = DividerColor)
        NavigationBar(containerColor = CardBg, tonalElevation = 0.dp) {
            items.forEachIndexed { i, (icon, label) ->
                val badge = when (i) { TAB_REVIEW -> pending; TAB_REPORTS -> reports; else -> 0 }
                NavigationBarItem(
                    selected = selected == i,
                    onClick = { onSelect(i) },
                    icon = {
                        BadgedBox(badge = { if (badge > 0) Badge(containerColor = BrickRed, contentColor = Color.White) { Text(badge.toString()) } }) {
                            Icon(painterResource(icon), contentDescription = label, modifier = Modifier.size(26.dp))
                        }
                    },
                    label = {
                        Text(label, fontSize = 11.sp, maxLines = 1, fontWeight = if (selected == i) FontWeight.Bold else FontWeight.Normal)
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrickRed, selectedTextColor = BrickRed,
                        unselectedIconColor = InkSecondary, unselectedTextColor = InkSecondary,
                        indicatorColor = Color.Transparent,
                    ),
                )
            }
        }
    }
}

/** Tiêu đề lớn bên trái + ô tròn chữ cái (menu tài khoản) bên phải, như Figma. */
@Composable
private fun TitleBar(title: String, account: AdminAccount, hello: String? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            if (hello != null) Text(hello, fontSize = 15.sp, color = InkSecondary)
            Text(title, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
        AccountAvatar(account)
    }
}

@Composable
private fun AccountAvatar(account: AdminAccount) {
    var open by remember { mutableStateOf(false) }
    var confirmCleanup by remember { mutableStateOf(false) }
    if (confirmCleanup) {
        AlertDialog(
            onDismissRequest = { confirmCleanup = false },
            containerColor = CardBg,
            title = { Text("Dọn dữ liệu thử?") },
            text = {
                Text(
                    "• Bỏ chữ \"Mẫu\" khỏi tên quán (cả trong đánh giá, món muốn ăn, quán đã lưu) và chữ \"Quán tưởng tượng để demo\" khỏi địa chỉ\n" +
                        "• XOÁ VĨNH VIỄN mọi đề xuất quán hiện có\n" +
                        "• Ghi lại số check-in / đánh giá / đề xuất thật vào hồ sơ mọi tài khoản\n\n" +
                        "Việc xoá đề xuất không hoàn tác được.",
                )
            },
            confirmButton = { TextButton(onClick = { confirmCleanup = false; account.onCleanup() }) { Text("Dọn", color = Danger) } },
            dismissButton = { TextButton(onClick = { confirmCleanup = false }) { Text("Hủy", color = InkSecondary) } },
        )
    }
    Box {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(AvatarSoft).clickable { open = true },
            contentAlignment = Alignment.Center,
        ) { Text(account.initial, color = BrickRed, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("Xem ứng dụng người dùng") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_home), null) },
                onClick = { open = false; account.onOpenUserApp() },
            )
            if (account.canSeed) {
                DropdownMenuItem(
                    text = { Text("Nạp dữ liệu mẫu (debug)") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_add), null) },
                    onClick = { open = false; account.onSeed() },
                )
            }
            if (account.canAddIllustrations) {
                DropdownMenuItem(
                    text = { Text("Gắn ảnh minh hoạ TP.HCM (debug)") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_add), null) },
                    onClick = { open = false; account.onAddIllustrations() },
                )
            }
            DropdownMenuItem(
                text = { Text("Dọn dữ liệu thử") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_remove), null) },
                onClick = { open = false; confirmCleanup = true },
            )
            DropdownMenuItem(
                text = { Text("Đăng xuất", color = BrickRed) },
                leadingIcon = { Icon(painterResource(R.drawable.ic_logout), null, tint = BrickRed) },
                onClick = { open = false; account.onSignOut() },
            )
        }
    }
}

@Composable
private fun Panel(modifier: Modifier = Modifier, padding: Dp = 16.dp, content: @Composable () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(18.dp)).background(CardBg)
            .border(1.dp, DividerColor, RoundedCornerShape(18.dp)).padding(padding),
    ) { content() }
}

@Composable
private fun Pill(text: String, bg: Color, fg: Color) {
    Box(Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 12.dp, vertical = 5.dp)) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = fg, maxLines = 1)
    }
}

/** Chip lọc dạng viên thuốc (Báo cáo, Người dùng). */
@Composable
private fun ChipPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(50))
            .background(if (selected) BrickRed else CardBg)
            .border(1.dp, if (selected) BrickRed else FieldBorder, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 9.dp),
    ) {
        // maxLines + softWrap = false: không bị xuống dòng khi máy dùng font hệ thống to/khác (vd. "Giữ nguyên")
        Text(text, fontSize = 15.sp, color = if (selected) Color.White else Ink, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1, softWrap = false)
    }
}

/** Tab gạch chân (Duyệt quán). */
@Composable
private fun Segments(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Column {
        val scroll = labels.size > 4
        Row(
            Modifier.fillMaxWidth()
                .then(if (scroll) Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()) else Modifier)
                .padding(horizontal = if (scroll) 8.dp else 16.dp),
        ) {
            labels.forEachIndexed { i, label ->
                Column(
                    (if (scroll) Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max).padding(horizontal = 10.dp) else Modifier.weight(1f))
                        .clickable { onSelect(i) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        label, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 10.dp),
                        fontWeight = if (i == selected) FontWeight.Bold else FontWeight.Normal,
                        color = if (i == selected) BrickRed else InkSecondary,
                    )
                    Box(
                        Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
                            .background(if (i == selected) BrickRed else Color.Transparent),
                    )
                }
            }
        }
        HorizontalDivider(color = DividerColor)
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value, onValueChange = onChange, singleLine = true,
        placeholder = { Text(placeholder, color = InkTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null, tint = InkSecondary) },
        trailingIcon = if (value.isNotEmpty()) {
            { Icon(painterResource(R.drawable.ic_close), "Xoá", tint = InkTertiary, modifier = Modifier.clickable { onChange("") }) }
        } else null,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CardBg, unfocusedContainerColor = CardBg,
            unfocusedBorderColor = FieldBorder, focusedBorderColor = BrickRed, cursorColor = BrickRed,
        ),
        modifier = modifier,
    )
}

@Composable
private fun Thumb(url: String?, art: FoodArtType, size: Dp = 64.dp) {
    FoodImage(imageUrl = url, fallbackArt = art, modifier = Modifier.size(size).clip(RoundedCornerShape(14.dp)))
}

/** Skeleton Animation cho các danh sách của khu quản trị trong lúc chờ Firestore. */
private fun LazyListScope.adminSkeleton(count: Int = 4) =
    skeletonItems(count) { SkeletonListItem(thumbnailSize = 52.dp, lines = 3) }

@Composable
private fun EmptyHint(text: String) {
    Text(text, color = InkTertiary, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(32.dp))
}

private fun money(v: Long?): String =
    v?.let { NumberFormat.getInstance(Locale("vi", "VN")).format(it) + "đ" } ?: "—"

/** "2 giờ trước", "hôm qua", "2 ngày trước" như Figma. */
private fun ago(millis: Long?, fallback: String?): String {
    if (millis == null) return fallback.orEmpty()
    val diff = System.currentTimeMillis() - millis
    val min = diff / 60_000
    return when {
        min < 1 -> "vừa xong"
        min < 60 -> "$min phút trước"
        min < 24 * 60 -> "${min / 60} giờ trước"
        min < 48 * 60 -> "hôm qua"
        min < 7 * 24 * 60 -> "${min / (24 * 60)} ngày trước"
        else -> fallback.orEmpty()
    }
}

/** Hộp nhập lý do từ chối (bắt buộc – firestore.rules > isValidSuggestion / isValidBusiness). */
@Composable
private fun RejectDialog(title: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text(title) },
        text = {
            OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Lý do từ chối (bắt buộc)") }, minLines = 2)
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(reason.trim()) }, enabled = reason.isNotBlank()) { Text("Từ chối", color = Danger) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
}

// ============================ 1. Tổng quan (UC-20) ============================

@Composable
private fun OverviewTab(
    vm: AdminViewModel,
    account: AdminAccount,
    s: AdminStats,
    pending: List<AdminSuggestion>,
    pendingBusinessCount: Int,
    onGo: (Int) -> Unit,
    onOpenBusinesses: () -> Unit,
    onOpenDishes: () -> Unit,
    onOpenAppeals: () -> Unit = {},
    onOpenPlaces: () -> Unit,
    onOpenAllBusinesses: () -> Unit,
    onOpenWarnedPlaces: () -> Unit,
    onOpenSuggestion: (AdminSuggestion) -> Unit,
    onOpenRegion: (String) -> Unit,
    onSearchUser: (String) -> Unit,
) {
    val name by vm.adminName.collectAsStateWithLifecycle()
    val regions by vm.regions.collectAsStateWithLifecycle()
    val users by vm.users.collectAsStateWithLifecycle()
    val statsRegion by vm.statsRegionId.collectAsStateWithLifecycle()
    val statsLoading by vm.statsLoading.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { TitleBar("Quản trị", account, hello = "Xin chào, ${name.ifBlank { "Admin" }}") }
        item {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                SearchField(query, { query = it }, "Tìm quán, món, người dùng...", Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                RegionPicker(regions, statsRegion, vm::selectStatsRegion)
            }
            Spacer(Modifier.height(16.dp))
        }
        if (query.isNotBlank()) {
            val q = query.trim()
            val sug = pending.filter { listOf(it.suggestion.name, it.dishName, it.proposerName, it.regionName).any { f -> f.contains(q, true) } }
            val reg = regions.filter { it.name.contains(q, true) }
            val usr = users.filter { it.name.contains(q, true) || it.email.contains(q, true) }
            if (sug.isEmpty() && reg.isEmpty() && usr.isEmpty()) item { EmptyHint("Không tìm thấy kết quả cho \"$q\"") }
            if (sug.isNotEmpty()) {
                item { SectionTitle("Quán chờ duyệt (${sug.size})") }
                items(sug, key = { "s_" + it.suggestion.id }) { item ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) { SuggestionRow(item) { onOpenSuggestion(item) } }
                }
            }
            if (reg.isNotEmpty()) {
                item { SectionTitle("Vùng & đặc sản (${reg.size})") }
                items(reg, key = { "r_" + it.id }) { r ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        Shortcut(R.drawable.ic_bowl, SuccessGreen, SuccessGreenSoft, r.name, "${r.dishCount} món · ${r.placeCount} quán", 0, BrickRed) { onOpenRegion(r.id) }
                    }
                }
            }
            if (usr.isNotEmpty()) {
                item { SectionTitle("Người dùng (${usr.size})") }
                items(usr.take(5), key = { "u_" + it.uid }) { u ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        Shortcut(R.drawable.ic_person, InkSecondary, SandDark, u.name, u.email, 0, BrickRed) { onSearchUser(u.name) }
                    }
                }
            }
            return@LazyColumn
        }
        if (statsLoading) {
            item {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(2) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            repeat(2) { SkeletonBox(Modifier.weight(1f).height(104.dp), RoundedCornerShape(16.dp)) }
                        }
                    }
                }
            }
            item { SectionTitle("Lối tắt") }
            skeletonItems(count = 5, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                SkeletonListItem(thumbnailSize = 44.dp)
            }
            return@LazyColumn
        }
        item {
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    "Đề xuất chờ duyệt", s.pendingSuggestions.toString(), Ink,
                    if (s.suggestionsToday > 0) "+${s.suggestionsToday} hôm nay" else "Không có mới hôm nay",
                    if (s.suggestionsToday > 0) SuccessGreen else InkSecondary, Modifier.weight(1f),
                ) { onGo(TAB_REVIEW) }
                StatCard(
                    "Báo cáo mới", s.newReports.toString(), Amber,
                    if (s.reportsToday > 0) "${s.reportsToday} gửi hôm nay" else "Chưa xử lý", InkSecondary, Modifier.weight(1f),
                ) { onGo(TAB_REPORTS) }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(
                    "Quán bị cảnh báo giá", s.warnedPlaces.toString(), Danger,
                    "Trên ${s.warnedRegions} vùng", InkSecondary, Modifier.weight(1f),
                ) { onOpenWarnedPlaces() }
                val (sub, color) = weekChange(s.reviewsThisWeek, s.reviewsLastWeek)
                StatCard("Đánh giá tuần này", s.reviewsThisWeek.toString(), SuccessGreen, sub, color, Modifier.weight(1f))
            }
        }
        item { SectionTitle("Lối tắt") }
        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Shortcut(R.drawable.ic_store, BrickRed, BrickRedSoft, "Duyệt quán đề xuất", "${s.pendingSuggestions} quán đang chờ", s.pendingSuggestions, BrickRed) { onGo(TAB_REVIEW) }
                Shortcut(
                    R.drawable.ic_bowl, Amber, AmberSoft, "Duyệt món của chủ quán",
                    if (s.pendingDishes > 0) "${s.pendingDishes} món đang chờ" else "Không có món chờ duyệt", s.pendingDishes, BrickRed, onOpenDishes,
                )
                val allBusinesses by vm.businesses.collectAsStateWithLifecycle()
                Shortcut(
                    R.drawable.ic_shield_check, SuccessGreen, SuccessGreenSoft, "Quản lý doanh nghiệp",
                    "$pendingBusinessCount chờ xác minh · ${allBusinesses.count { it.status == BusinessStatus.APPROVED }} đã xác minh",
                    pendingBusinessCount, BrickRed, onOpenAllBusinesses,
                )
                Shortcut(R.drawable.ic_flag, Amber, AmberSoft, "Xử lý báo cáo", "${s.newReports} báo cáo mới", s.newReports, Amber) { onGo(TAB_REPORTS) }
                Shortcut(
                    R.drawable.ic_store, Danger, DangerSoft, "Kháng cáo của chủ quán",
                    if (s.pendingAppeals > 0) "${s.pendingAppeals} kháng cáo chờ xử lý" else "Không có kháng cáo mới", s.pendingAppeals, Danger, onOpenAppeals,
                )
                Shortcut(
                    R.drawable.ic_place, BrickRed, BrickRedSoft, "Quản lý quán",
                    "${s.placeCount} hoạt động · ${s.suspendedPlaces} tạm ngưng · ${s.closedPlaces} đóng cửa", 0, BrickRed, onOpenPlaces,
                )
                Shortcut(R.drawable.ic_bowl, SuccessGreen, SuccessGreenSoft, "Vùng & đặc sản", "${s.regionCount} vùng · ${s.dishCount} món", 0, BrickRed) { onGo(TAB_CONTENT) }
                Shortcut(R.drawable.ic_person, InkSecondary, SandDark, "Người dùng", "%,d tài khoản".format(Locale.GERMANY, s.userCount), 0, BrickRed) { onGo(TAB_USERS) }
            }
        }
    }
}

private fun weekChange(now: Int, before: Int): Pair<String, Color> = when {
    before == 0 && now == 0 -> "Chưa có đánh giá" to InkSecondary
    before == 0 -> "Tuần trước: 0" to SuccessGreen
    else -> {
        val pct = ((now - before) * 100.0 / before).roundToInt()
        if (pct >= 0) "+$pct% so tuần trước" to SuccessGreen else "$pct% so tuần trước" to Danger
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 22.dp, bottom = 12.dp))
}

@Composable
private fun RegionPicker(regions: List<AdminRegion>, selected: String?, onSelect: (String?) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val label = regions.firstOrNull { it.id == selected }?.name ?: "Tất cả"
    Box {
        Row(
            Modifier.height(56.dp).clip(RoundedCornerShape(16.dp)).background(BrickRed).clickable { open = true }.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_place), null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
            Icon(painterResource(R.drawable.ic_expand_more), null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(text = { Text("Tất cả vùng") }, onClick = { open = false; onSelect(null) })
            regions.forEach { r -> DropdownMenuItem(text = { Text(r.name) }, onClick = { open = false; onSelect(r.id) }) }
        }
    }
}

@Composable
private fun StatCard(
    label: String, value: String, valueColor: Color, sub: String, subColor: Color,
    modifier: Modifier, onClick: (() -> Unit)? = null,
) {
    Panel(modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier), padding = 14.dp) {
        Column {
            Text(label, fontSize = 14.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = valueColor)
            if (sub.isNotEmpty()) Text(sub, fontSize = 13.sp, color = subColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun Shortcut(
    @DrawableRes icon: Int, tint: Color, tileBg: Color,
    title: String, sub: String, badge: Int, badgeColor: Color, onClick: () -> Unit,
) {
    Panel(Modifier.fillMaxWidth().clickable(onClick = onClick), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(tileBg), contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), null, tint = tint, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(sub, fontSize = 14.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (badge > 0) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(badgeColor).padding(horizontal = 14.dp, vertical = 4.dp)) {
                    Text(badge.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            } else {
                Icon(painterResource(R.drawable.ic_chevron_right), null, tint = InkSecondary)
            }
        }
    }
}

// ============================ 2. Duyệt quán (UC-17) + Duyệt doanh nghiệp (UC-22) ============================

@Composable
private fun ReviewTab(
    vm: AdminViewModel,
    account: AdminAccount,
    segment: Int,
    onSegment: (Int) -> Unit,
    onManageBusinesses: () -> Unit,
    onOpenDish: (AdminPendingDish) -> Unit = {},
    onOpen: (AdminSuggestion) -> Unit,
) {
    val list by vm.suggestions.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    val businesses by vm.pendingBusinesses.collectAsStateWithLifecycle()
    val statuses = listOf(SuggestionStatus.PENDING, SuggestionStatus.APPROVED, SuggestionStatus.REJECTED)
    LaunchedEffect(segment) { if (segment < 3) vm.selectSuggestionTab(statuses[segment]) }
    var rejectingBusiness by remember { mutableStateOf<Business?>(null) }
    val ownerDishes by vm.ownerDishes.collectAsStateWithLifecycle()
    val listLoading by vm.suggestionsLoading.collectAsStateWithLifecycle()
    val businessesLoading by vm.pendingBusinessesLoading.collectAsStateWithLifecycle()
    val dishesLoading by vm.ownerDishesLoading.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        TitleBar("Duyệt", account)
        Segments(
            listOf("Chờ duyệt (${stats.pendingSuggestions})", "Đã duyệt", "Từ chối", "Doanh nghiệp (${businesses.size})", "Món (${stats.pendingDishes})"),
            segment, onSegment,
        )
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (segment == 4) {
                item {
                    val dishTab by vm.dishReviewTab.collectAsStateWithLifecycle()
                    Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DishReviewStatus.entries.forEach { st -> ChipPill(st.label, dishTab == st) { vm.selectDishReviewTab(st) } }
                    }
                }
                item {
                    Text(
                        "Món chủ quán thêm cho quán của mình. Duyệt để món hiện cho mọi người; từ chối thì chủ quán sửa lại và gửi duyệt lại.",
                        fontSize = 13.sp, color = InkTertiary,
                    )
                }
                if (dishesLoading) adminSkeleton()
                else if (ownerDishes.isEmpty()) item { EmptyHint("Không có món nào") }
                items(if (dishesLoading) emptyList() else ownerDishes, key = { "d_" + it.dish.id }) { d -> OwnerDishRow(d) { onOpenDish(d) } }
            } else if (segment == 3) {
                item {
                    TextButton(onClick = onManageBusinesses) {
                        Text("Quản lý tất cả doanh nghiệp (đã xác minh, bị từ chối) ›", color = BrickRed, fontWeight = FontWeight.Bold)
                    }
                }
                if (businessesLoading) adminSkeleton()
                else if (businesses.isEmpty()) item { EmptyHint("Không có doanh nghiệp nào đang chờ xác minh") }
                items(if (businessesLoading) emptyList() else businesses, key = { "b_" + it.ownerId }) { b ->
                    BusinessCard(b, onApprove = { vm.reviewBusiness(b.ownerId, true) }, onReject = { rejectingBusiness = b })
                }
            } else {
                val visible = if (segment == 0) list.filter { it.suggestion.status == SuggestionStatus.PENDING } else list
                // Nhắc có doanh nghiệp đang chờ ngay ở tab đầu để Admin không bỏ sót
                if (segment == 0 && businesses.isNotEmpty()) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AmberSoft)
                                .clickable { onSegment(3) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(painterResource(R.drawable.ic_store), null, tint = Amber)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${businesses.size} doanh nghiệp đang chờ xác minh",
                                color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f),
                            )
                            Icon(painterResource(R.drawable.ic_chevron_right), null, tint = Amber)
                        }
                    }
                }
                if (segment == 0 && stats.pendingDishes > 0) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AmberSoft)
                                .clickable { vm.selectDishReviewTab(DishReviewStatus.PENDING); onSegment(4) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(painterResource(R.drawable.ic_bowl), null, tint = Amber)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${stats.pendingDishes} món của chủ quán đang chờ duyệt",
                                color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f),
                            )
                            Icon(painterResource(R.drawable.ic_chevron_right), null, tint = Amber)
                        }
                    }
                }
                if (listLoading) adminSkeleton()
                else if (visible.isEmpty()) item { EmptyHint("Chưa có đề xuất nào") }
                items(if (listLoading) emptyList() else visible, key = { it.suggestion.id }) { item -> SuggestionRow(item) { onOpen(item) } }
            }
        }
    }
    rejectingBusiness?.let { b ->
        RejectDialog("Từ chối doanh nghiệp", { rejectingBusiness = null }) { reason ->
            vm.reviewBusiness(b.ownerId, false, reason); rejectingBusiness = null
        }
    }
}

@Composable
private fun BusinessCard(b: Business, onApprove: () -> Unit, onReject: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(BrickRedSoft), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_store), null, tint = BrickRed, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(b.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("${b.type.label} · gửi ${b.createdAt ?: "—"}", fontSize = 14.sp, color = InkSecondary)
                }
                Pill("Chờ duyệt", AmberSoft, Amber)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f), border = BorderStroke(1.5.dp, Danger)) { Text("Từ chối", color = Danger, fontWeight = FontWeight.Bold) }
                Button(onClick = onApprove, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) { Text("Xác minh", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
private fun SuggestionRow(item: AdminSuggestion, onClick: () -> Unit) {
    val s = item.suggestion
    Panel(Modifier.fillMaxWidth().clickable(onClick = onClick), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Thumb(s.photoUrl, item.dishArt, 76.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(s.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    StatusPill(s.status)
                }
                Text("${item.dishName} · ${item.regionName} · ${money(s.price)}", fontSize = 15.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "Đề xuất bởi ${item.proposerName} · ${ago(item.createdAtMillis, s.createdAt)}",
                    fontSize = 13.sp, color = InkTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun DishReviewPill(status: DishReviewStatus) = when (status) {
    DishReviewStatus.PENDING -> Pill("Chờ duyệt", AmberSoft, Amber)
    DishReviewStatus.APPROVED -> Pill("Đã duyệt", SuccessGreenSoft, SuccessGreen)
    DishReviewStatus.REJECTED -> Pill("Từ chối", DangerSoft, Danger)
}

/** Một món chủ quán gửi: ảnh, tên, quán, giá, người gửi. */
@Composable
private fun OwnerDishRow(item: AdminPendingDish, onClick: () -> Unit) {
    val d = item.dish
    Panel(Modifier.fillMaxWidth().clickable(onClick = onClick), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Thumb(d.photos.firstOrNull() ?: d.imageUrl, d.art, 76.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(d.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    DishReviewPill(item.status)
                }
                Text(
                    "${item.placeName ?: "Chưa gắn quán"} · ${item.regionName} · ${money(item.price)}",
                    fontSize = 15.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "Chủ quán ${item.ownerName} · ${ago(item.createdAtMillis, null).ifBlank { "—" }}",
                    fontSize = 13.sp, color = InkTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Chi tiết món chủ quán gửi: ảnh, thông tin, mô tả, mẹo; Từ chối / Sửa / Duyệt. */
@Composable
private fun DishReviewDetail(
    vm: AdminViewModel,
    item: AdminPendingDish,
    onBack: () -> Unit,
    onApprove: () -> Unit,
    onReject: (String) -> Unit,
    onOpenPlace: (String) -> Unit,
) {
    val d = item.dish
    var rejecting by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            BackCircleButton(onBack, Modifier.size(48.dp))
            Spacer(Modifier.width(14.dp))
            Text("Chi tiết món", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            DishReviewPill(item.status)
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Chỉ ảnh chủ quán tải lên, không chèn hình minh hoạ
            val photos = d.photos.ifEmpty { listOfNotNull(d.imageUrl) }
            item {
                if (photos.isEmpty()) {
                    Text("Chủ quán chưa tải ảnh nào — cần ít nhất 1 ảnh mới duyệt được", fontSize = 14.sp, color = Danger)
                } else {
                    Text("Ảnh chủ quán tải lên (${photos.size})", fontSize = 14.sp, color = InkSecondary)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(photos) { url ->
                            SkeletonAsyncImage(
                                model = url, contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.size(132.dp).clip(RoundedCornerShape(16.dp)).background(SandDark),
                            )
                        }
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth(), padding = 0.dp) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        val rows = buildList {
                            add("Tên món" to d.name)
                            add("Đơn vị" to d.unit)
                            add("Loại món" to (d.category?.let { FoodCategory.from(it).label } ?: "Chưa chọn"))
                            add("Giá tại quán" to (item.price?.let { money(it) + " / " + d.unit } ?: "Chưa có giá"))
                            add("Thời điểm ăn ngon" to (d.bestTime ?: "—"))
                            add("Quán" to (item.placeName ?: "Chưa gắn quán"))
                            item.placeAddress?.let { add("Địa chỉ quán" to it) }
                            add("Vùng" to item.regionName)
                            add("Chủ quán" to item.ownerName)
                            if (item.status == DishReviewStatus.REJECTED) add("Lý do từ chối" to (item.rejectReason ?: "—"))
                        }
                        rows.forEachIndexed { i, (k, v) ->
                            InfoRow(k, v)
                            if (i < rows.lastIndex) HorizontalDivider(color = DividerColor)
                        }
                    }
                }
            }
            d.description?.takeIf { it.isNotBlank() }?.let { note -> item { NoteBox("Mô tả của chủ quán", note) } }
            if (item.tips.isNotEmpty()) {
                item { NoteBox("Mẹo ăn ngon", item.tips.joinToString("\n") { "• $it" }) }
            }
            item.placeId?.let { pid ->
                item {
                    TextButton(onClick = { onOpenPlace(pid) }) {
                        Text("Xem quán \"${item.placeName ?: ""}\" ›", color = BrickRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (item.status != DishReviewStatus.APPROVED) {
            Row(
                Modifier.fillMaxWidth().background(CardBg).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (item.status == DishReviewStatus.PENDING) {
                    OutlinedButton(
                        onClick = { rejecting = true }, modifier = Modifier.weight(1f).height(56.dp),
                        border = BorderStroke(2.dp, Danger), shape = RoundedCornerShape(16.dp),
                    ) { Text("Từ chối", color = Danger, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                }
                OutlinedButton(
                    onClick = { editing = true }, modifier = Modifier.weight(0.85f).height(56.dp),
                    border = BorderStroke(2.dp, InkSecondary), shape = RoundedCornerShape(16.dp),
                ) { Text("Sửa", color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                Button(
                    onClick = onApprove, modifier = Modifier.weight(1.2f).height(56.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                ) { Text("Duyệt", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            }
        }
    }
    if (rejecting) RejectDialog("Từ chối món", { rejecting = false }) { reason -> rejecting = false; onReject(reason) }
    if (editing) {
        EditDishDialog(d, vm, onDismiss = { editing = false }) { name, unit, desc, best, art ->
            editing = false
            vm.editDishFull(d, name, unit, desc, best, art)
        }
    }
}

@Composable
private fun StatusPill(status: SuggestionStatus) = when (status) {
    SuggestionStatus.PENDING -> Pill("Chờ duyệt", AmberSoft, Amber)
    SuggestionStatus.APPROVED -> Pill("Đã duyệt", SuccessGreenSoft, SuccessGreen)
    SuggestionStatus.REJECTED -> Pill("Từ chối", DangerSoft, Danger)
}

/** Chi tiết đề xuất: bản đồ vị trí, ảnh, bảng thông tin, cảnh báo trùng (BR-11), Từ chối / Sửa / Duyệt. */
@Composable
private fun SuggestionDetail(
    item: AdminSuggestion,
    onBack: () -> Unit,
    onApprove: () -> Unit,
    onReject: (String) -> Unit,
    regionDishes: List<AdminDish>,
    onEdit: (com.example.foodmapvn.data.model.SuggestionEdit) -> Unit,
) {
    val s = item.suggestion
    var rejecting by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackCircleButton(onBack, Modifier.size(48.dp))
            Spacer(Modifier.width(14.dp))
            Text("Chi tiết đề xuất", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
            StatusPill(s.status)
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { MiniMap(item.regionName, s.location.latitude, s.location.longitude) }
            // Chỉ hiện ảnh người đề xuất tải lên (mỗi loại tối đa 5), không chèn hình minh hoạ; ảnh quán và ảnh món tách riêng
            val photos = s.photos.ifEmpty { listOfNotNull(s.photoUrl) }
            item {
                if (photos.isEmpty() && s.dishPhotos.isEmpty()) {
                    Text("Người đề xuất chưa tải ảnh nào", fontSize = 14.sp, color = InkTertiary)
                } else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (photos.isNotEmpty()) {
                        Text("Ảnh quán (${photos.size})", fontSize = 14.sp, color = InkSecondary)
                        SuggestionPhotoRow(photos)
                    }
                    if (s.dishPhotos.isNotEmpty()) {
                        Text("Ảnh món chính · ${item.dishName} (${s.dishPhotos.size})", fontSize = 14.sp, color = InkSecondary)
                        SuggestionPhotoRow(s.dishPhotos)
                    }
                }
            }
            item {
                Panel(Modifier.fillMaxWidth(), padding = 0.dp) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        val rows = buildList {
                            add("Tên quán" to s.name)
                            add("Món chính" to item.dishName)
                            add("Loại món (icon)" to (s.category?.let { FoodCategory.from(it).label } ?: "Chưa chọn"))
                            add("Giá tham khảo" to (money(s.price) + " / tô"))
                            add("Giờ mở cửa" to (s.openHours ?: "—"))
                            add("Địa chỉ" to s.address)
                            add("Người đề xuất" to "${item.proposerName} · ${item.proposerCheckIns} check-in")
                            if (s.status == SuggestionStatus.REJECTED) add("Lý do từ chối" to (s.rejectReason ?: "—"))
                        }
                        rows.forEachIndexed { i, (k, v) ->
                            InfoRow(k, v)
                            if (i < rows.lastIndex) HorizontalDivider(color = DividerColor)
                        }
                    }
                }
            }
            s.description?.takeIf { it.isNotBlank() }?.let { note ->
                item { NoteBox("Mô tả của người đề xuất", note) }
            }
            if (item.nearbyPlaces.isNotEmpty()) {
                item {
                    NoteBox(
                        "Có quán trùng gần đó (≤ 15 m)",
                        item.nearbyPlaces.joinToString("\n") { (n, m) -> "• $n · cách $m m" } +
                            "\nKiểm tra kỹ trước khi duyệt để tránh tạo quán trùng.",
                    )
                }
            }
        }
        if (s.status == SuggestionStatus.PENDING) {
            Row(
                Modifier.fillMaxWidth().background(CardBg).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = { rejecting = true }, modifier = Modifier.weight(1f).height(56.dp),
                    border = BorderStroke(2.dp, Danger), shape = RoundedCornerShape(16.dp),
                ) { Text("Từ chối", color = Danger, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                OutlinedButton(
                    onClick = { editing = true }, modifier = Modifier.weight(0.85f).height(56.dp),
                    border = BorderStroke(2.dp, InkSecondary), shape = RoundedCornerShape(16.dp),
                ) { Text("Sửa", color = InkSecondary, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                Button(
                    onClick = onApprove, modifier = Modifier.weight(1.2f).height(56.dp), shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                ) { Text("Duyệt", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
            }
        }
    }
    if (rejecting) RejectDialog("Từ chối đề xuất", { rejecting = false }) { reason -> rejecting = false; onReject(reason) }
    if (editing) {
        EditSuggestionDialog(item, regionDishes, onDismiss = { editing = false }) { e -> editing = false; onEdit(e) }
    }
}

@Composable
private fun NoteBox(title: String, body: String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(AmberSoft).padding(16.dp)) {
        Text(title, fontWeight = FontWeight.Bold, color = Amber, fontSize = 15.sp)
        Spacer(Modifier.height(4.dp))
        Text(body, color = Ink, fontSize = 15.sp)
    }
}

/** Bản đồ thật (MapLibre + OpenFreeMap, cùng kiểu bản đồ với tab Bản đồ của người dùng) tại vị trí đề xuất. */
@Composable
private fun MiniMap(regionName: String, lat: Double, lng: Double) {
    val mapView = rememberLifecycleMapView()
    var loadFailed by remember { mutableStateOf(false) }
    LaunchedEffect(mapView) {
        mapView.addOnDidFailLoadingMapListener { loadFailed = true }
        mapView.getMapAsync { m ->
            // Nằm trong danh sách cuộn nên chỉ để xem, không kéo/zoom
            m.uiSettings.setAllGesturesEnabled(false)
            m.uiSettings.isAttributionEnabled = true
            m.uiSettings.isLogoEnabled = false
            m.setStyle(Style.Builder().fromUri(MapStyles.DEFAULT)) {
                m.moveCamera(CameraUpdateFactory.newLatLngZoom(MapLatLng(lat, lng), 16.5))
            }
        }
    }
    LaunchedEffect(lat, lng) {
        mapView.getMapAsync { m -> m.moveCamera(CameraUpdateFactory.newLatLngZoom(MapLatLng(lat, lng), 16.5)) }
    }

    Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(18.dp)).background(Color(0xFFEFEFE6))) {
        AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
        if (loadFailed) {
            Text(
                "Không tải được bản đồ (kiểm tra mạng)", fontSize = 13.sp, color = InkSecondary,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 12.dp),
            )
        }
        // Ghim ở giữa = vị trí người đề xuất đã chọn
        Icon(
            painterResource(R.drawable.ic_place), null, tint = BrickRed,
            modifier = Modifier.align(Alignment.Center).size(46.dp).padding(bottom = 10.dp),
        )
        Box(
            Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(50)).background(CardBg)
                .padding(horizontal = 14.dp, vertical = 5.dp),
        ) { Text(regionName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink) }
        Text(
            "%.5f, %.5f".format(Locale.US, lat, lng), fontSize = 12.sp, color = InkSecondary,
            modifier = Modifier.align(Alignment.BottomStart).padding(10.dp).clip(RoundedCornerShape(8.dp))
                .background(CardBg.copy(alpha = 0.85f)).padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 15.sp, color = InkSecondary, modifier = Modifier.weight(0.4f))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f))
    }
}

@Composable
private fun EditSuggestionDialog(
    item: AdminSuggestion,
    regionDishes: List<AdminDish>,
    onDismiss: () -> Unit,
    onSave: (com.example.foodmapvn.data.model.SuggestionEdit) -> Unit,
) {
    val s = item.suggestion
    var dishText by remember { mutableStateOf(regionDishes.firstOrNull { it.id == s.dishId }?.name ?: s.dishName ?: "") }
    var category by remember { mutableStateOf(s.category?.let { FoodCategory.from(it) }) }
    var description by remember { mutableStateOf(s.description.orEmpty()) }
    var name by remember { mutableStateOf(s.name) }
    var address by remember { mutableStateOf(s.address) }
    var price by remember { mutableStateOf(s.price?.toString().orEmpty()) }
    var hours by remember { mutableStateOf(s.openHours.orEmpty()) }
    var picked by remember { mutableStateOf<LatLng?>(null) }
    var picking by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text("Sửa đề xuất") },
        text = {
            Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Tên quán") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("Địa chỉ") })
                OutlinedTextField(
                    price, { v -> price = v.filter(Char::isDigit).take(8) }, label = { Text("Giá tham khảo (đ)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(hours, { hours = it }, label = { Text("Giờ mở cửa (vd. 06:00 - 13:00)") }, singleLine = true)
                DishInput(dishText, regionDishes) { dishText = it }
                OutlinedTextField(description, { description = it.take(1000) }, label = { Text("Mô tả quán") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                FormLabel("Loại món (icon trên bản đồ)")
                com.example.foodmapvn.ui.components.CategoryPicker(category, { category = it })
                LocationField(picked ?: s.location, picked != null) { picking = true }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val match = regionDishes.firstOrNull { it.name.trim().equals(dishText.trim(), true) }
                    onSave(
                        com.example.foodmapvn.data.model.SuggestionEdit(
                            name, address, price.toLongOrNull(), hours, picked,
                            dishId = match?.id ?: "${s.regionId}-${com.example.foodmapvn.domain.Slugs.of(dishText)}",
                            dishName = dishText.trim(),
                            category = category?.value,
                            description = description,
                        ),
                    )
                },
                enabled = name.isNotBlank() && address.isNotBlank() && dishText.trim().length >= 2,
            ) {
                Text("Lưu", color = BrickRed)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
    if (picking) {
        LocationPickerDialog(picked ?: s.location, onDismiss = { picking = false }) { loc, addr ->
            picking = false; picked = loc
            if (!addr.isNullOrBlank()) address = addr
        }
    }
}

// ============================ 3. Báo cáo (UC-19) ============================

@Composable
private fun ReportsTab(
    vm: AdminViewModel,
    account: AdminAccount,
    showAppeals: Boolean,
    onShowAppeals: (Boolean) -> Unit,
    onPlaceClick: (String?) -> Unit,
) {
    val tab by vm.reportTab.collectAsStateWithLifecycle()
    val list by vm.reports.collectAsStateWithLifecycle()
    val listLoading by vm.reportsLoading.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    var fixing by remember { mutableStateOf<AdminReport?>(null) }
    val tabs = listOf(
        AdminReportStatus.PENDING to "Chưa xử lý (${stats.newReports})",
        AdminReportStatus.RESOLVED to "Đã ẩn",
        AdminReportStatus.DISMISSED to "Bỏ qua",
    )
    Column(Modifier.fillMaxSize()) {
        TitleBar("Báo cáo", account)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(tabs) { (status, label) -> ChipPill(label, !showAppeals && tab == status) { onShowAppeals(false); vm.selectReportTab(status) } }
            item { ChipPill("Kháng cáo (${stats.pendingAppeals})", showAppeals) { onShowAppeals(true) } }
        }
        if (showAppeals) {
            AppealsList(vm, onPlaceClick)
            return@Column
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (listLoading) adminSkeleton()
            else if (list.isEmpty()) item { EmptyHint("Không có báo cáo nào") }
            items(if (listLoading) emptyList() else list, key = { it.id }) { r ->
                ReportCard(r, vm, showActions = tab == AdminReportStatus.PENDING, onFix = { fixing = r }, onPlaceClick = onPlaceClick)
            }
        }
    }
    fixing?.let { r -> EditPlaceDialog(r, vm, onDismiss = { fixing = null }) { info -> fixing = null; vm.fixPlace(r, info) } }
}

@Composable
private fun ReportCard(r: AdminReport, vm: AdminViewModel, showActions: Boolean, onFix: () -> Unit, onPlaceClick: (String?) -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(r.reasonLabel, DangerSoft, Danger)
                Spacer(Modifier.weight(1f))
                Text(ago(r.createdAtMillis, r.createdAt), fontSize = 14.sp, color = InkTertiary)
            }
            Spacer(Modifier.height(10.dp))
            Text(
                r.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink,
                modifier = Modifier.clickable(enabled = r.placeId != null) { r.placeId?.let(onPlaceClick) },
            )
            if (!r.quote.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Bg).padding(14.dp)) {
                    Text("\"${r.quote}\"", fontSize = 15.sp, color = Ink)
                }
            }
            Spacer(Modifier.height(8.dp))
            val extra = if (r.sameTargetCount > 1) " · ${r.sameTargetCount} báo cáo cùng nội dung" else ""
            Text("Báo bởi ${r.reporterName}$extra", fontSize = 14.sp, color = InkSecondary)
            if (!showActions && !r.result.isNullOrBlank()) {
                Text("Kết quả: ${r.result}", fontSize = 14.sp, color = SuccessGreen, modifier = Modifier.padding(top = 4.dp))
            }
            if (showActions) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { vm.dismiss(r) }, modifier = Modifier.weight(1f).height(48.dp),
                        border = BorderStroke(2.dp, InkSecondary), shape = RoundedCornerShape(16.dp),
                    ) { Text("Bỏ qua", color = InkSecondary, fontWeight = FontWeight.Bold) }
                    val (label, action) = when {
                        r.targetType == "REVIEW" -> "Ẩn đánh giá" to { vm.hideReview(r) }
                        r.reasonCode == "NOT_EXIST" -> "Đánh dấu đóng cửa" to { vm.markClosed(r) }
                        r.reasonCode == "WRONG_PRICE" -> "Sửa thông tin" to onFix
                        else -> "Cảnh cáo quán" to { vm.resolve(r) }
                    }
                    Button(
                        onClick = { action() }, modifier = Modifier.weight(1.6f).height(48.dp), shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                    ) { Text(label, maxLines = 1, fontWeight = FontWeight.Bold) }
                }
                // Báo cáo quán: tạm ngưng / đóng quán kèm lý do, chủ quán nhận thông báo và có thể kháng cáo
                if (r.targetType == "PLACE") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { vm.requestStatusFromReport(r, AdminPlaceStatus.SUSPENDED) }) {
                            Text("Tạm ngưng quán", color = Amber, fontWeight = FontWeight.Bold)
                        }
                        if (r.reasonCode != "NOT_EXIST") {
                            TextButton(onClick = { vm.requestStatusFromReport(r, AdminPlaceStatus.CLOSED) }) {
                                Text("Đóng cửa quán", color = Danger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Kháng cáo của chủ quán: chờ xử lý / đã mở lại / giữ nguyên. */
@Composable
private fun AppealsList(vm: AdminViewModel, onPlaceClick: (String?) -> Unit) {
    val appealTab by vm.appealTab.collectAsStateWithLifecycle()
    val list by vm.appeals.collectAsStateWithLifecycle()
    val listLoading by vm.appealsLoading.collectAsStateWithLifecycle()
    var rejecting by remember { mutableStateOf<PlaceAppeal?>(null) }
    var accepting by remember { mutableStateOf<PlaceAppeal?>(null) }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppealStatus.entries.forEach { st -> ChipPill(st.label, appealTab == st) { vm.selectAppealTab(st) } }
            }
        }
        if (listLoading) adminSkeleton()
        else if (list.isEmpty()) item { EmptyHint("Không có kháng cáo nào") }
        items(if (listLoading) emptyList() else list, key = { "ap_" + it.id }) { a ->
            AppealCard(a, onPlaceClick = { onPlaceClick(a.placeId) }, onAccept = { accepting = a }, onReject = { rejecting = a })
        }
    }
    rejecting?.let { a ->
        RejectDialog("Giữ nguyên quyết định", { rejecting = null }) { reason -> rejecting = null; vm.rejectAppeal(a, reason) }
    }
    accepting?.let { a ->
        var note by remember(a) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { accepting = null },
            containerColor = CardBg,
            title = { Text("Mở lại \"${a.placeName}\"?") },
            text = {
                Column {
                    Text("Quán hoạt động lại và hiện cho khách. Chủ quán nhận thông báo.", fontSize = 14.sp, color = InkSecondary)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(value = note, onValueChange = { note = it.take(300) }, label = { Text("Ghi chú cho chủ quán (không bắt buộc)") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = { accepting = null; vm.acceptAppeal(a, note) }) { Text("Mở lại quán", color = SuccessGreen, fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { accepting = null }) { Text("Hủy", color = InkSecondary) } },
        )
    }
}

@Composable
private fun AppealCard(a: PlaceAppeal, onPlaceClick: () -> Unit, onAccept: () -> Unit, onReject: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (a.placeStatus == "closed") Pill("Đóng cửa", DangerSoft, Danger) else Pill("Tạm ngưng", AmberSoft, Amber)
                Spacer(Modifier.width(8.dp))
                when (a.status) {
                    AppealStatus.PENDING -> Pill("Chờ xử lý", AmberSoft, Amber)
                    AppealStatus.ACCEPTED -> Pill("Đã mở lại", SuccessGreenSoft, SuccessGreen)
                    AppealStatus.REJECTED -> Pill("Giữ nguyên", SandDark, InkSecondary)
                }
                Spacer(Modifier.weight(1f))
                Text(ago(a.createdAtMillis, null), fontSize = 14.sp, color = InkTertiary)
            }
            Spacer(Modifier.height(10.dp))
            Text(a.placeName, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.clickable(onClick = onPlaceClick))
            Text("Chủ quán ${a.ownerName}", fontSize = 14.sp, color = InkSecondary)
            a.statusReason?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(8.dp))
                Text("Lý do Admin đưa ra: $it", fontSize = 14.sp, color = InkSecondary)
            }
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Bg).padding(14.dp)) {
                Text("\"${a.message}\"", fontSize = 15.sp, color = Ink)
            }
            if (a.status == AppealStatus.REJECTED && !a.rejectReason.isNullOrBlank()) {
                Text("Trả lời: ${a.rejectReason}", fontSize = 14.sp, color = InkSecondary, modifier = Modifier.padding(top = 6.dp))
            }
            if (a.status == AppealStatus.PENDING) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onReject, modifier = Modifier.weight(1f).height(48.dp),
                        border = BorderStroke(2.dp, InkSecondary), shape = RoundedCornerShape(16.dp),
                    ) { Text("Giữ nguyên", color = InkSecondary, fontWeight = FontWeight.Bold) }
                    Button(
                        onClick = onAccept, modifier = Modifier.weight(1.4f).height(48.dp), shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    ) { Text("Mở lại quán", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

/** "Sửa thông tin" quán bị báo sai (tên, địa chỉ, giờ mở cửa). */
@Composable
private fun EditPlaceDialog(r: AdminReport, vm: AdminViewModel, onDismiss: () -> Unit, onSave: (AdminPlaceInfo) -> Unit) {
    var loaded by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var open by remember { mutableStateOf("") }
    var close by remember { mutableStateOf("") }
    var location by remember { mutableStateOf<LatLng?>(null) }
    var picked by remember { mutableStateOf<LatLng?>(null) }
    var picking by remember { mutableStateOf(false) }
    LaunchedEffect(r.id) {
        vm.loadPlaceInfo(r.placeId ?: r.targetId)?.let {
            name = it.name; address = it.address; open = it.openTime.orEmpty(); close = it.closeTime.orEmpty()
            location = it.location
        }
        loaded = true
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text("Sửa thông tin quán") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!r.quote.isNullOrBlank()) Text("Báo cáo: \"${r.quote}\"", fontSize = 13.sp, color = InkSecondary)
                if (!loaded) SkeletonLine(0.6f, 12.dp)
                OutlinedTextField(name, { name = it }, label = { Text("Tên quán") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("Địa chỉ") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(open, { open = it }, label = { Text("Mở cửa") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(close, { close = it }, label = { Text("Đóng cửa") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                LocationField(picked ?: location, picked != null) { picking = true }
                Text("Lưu sẽ đóng báo cáo và trừ 5 điểm uy tín của quán (BR-08).", fontSize = 12.sp, color = InkTertiary)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(AdminPlaceInfo(name, address, open.ifBlank { null }, close.ifBlank { null }, picked)) },
                enabled = loaded && name.isNotBlank() && address.isNotBlank(),
            ) { Text("Lưu", color = BrickRed) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
    if (picking) {
        LocationPickerDialog(picked ?: location ?: LatLng(16.4637, 107.5909), onDismiss = { picking = false }) { loc, addr ->
            picking = false; picked = loc
            if (!addr.isNullOrBlank()) address = addr
        }
    }
}

// ============================ 4. Đặc sản & vùng (UC-18) ============================

@Composable
private fun ContentTab(vm: AdminViewModel, account: AdminAccount, onPlaceClick: (String?) -> Unit, onCreatePlace: (String?) -> Unit) {
    val regionId by vm.selectedRegionId.collectAsStateWithLifecycle()
    val regions by vm.regions.collectAsStateWithLifecycle()
    val dishes by vm.dishes.collectAsStateWithLifecycle()
    val places by vm.places.collectAsStateWithLifecycle()
    val regionsLoading by vm.regionsLoading.collectAsStateWithLifecycle()
    val dishesLoading by vm.regionContentLoading.collectAsStateWithLifecycle()
    val placesLoading by vm.regionPlacesLoading.collectAsStateWithLifecycle()
    val region = regions.firstOrNull { it.id == regionId }
    var adding by remember { mutableStateOf(false) }
    var editingDish by remember { mutableStateOf<AdminDish?>(null) }
    var deletingDish by remember { mutableStateOf<AdminDish?>(null) }
    var deleting by remember { mutableStateOf<AdminPlace?>(null) }
    var regionQuery by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable(regionId) { mutableStateOf("") }
    var segment by rememberSaveable(regionId) { mutableIntStateOf(0) }          // 0 Đặc sản, 1 Quán
    var placeFilter by rememberSaveable(regionId) { mutableStateOf<AdminPlaceStatus?>(null) }
    var specialtyId by rememberSaveable(regionId) { mutableStateOf<String?>(null) }
    val specialty = specialtyId?.let { id -> dishes.firstOrNull { it.id == id } }
    BackHandler(enabled = specialty != null) { specialtyId = null }

    if (region == null) {
        // FR-28 Quản lý vùng: đủ 34 tỉnh / thành; khởi tạo tỉnh chưa có dữ liệu, ẩn / hiện, đồng bộ số đếm
        val rows by vm.regionRows.collectAsStateWithLifecycle()
        var regionFilter by rememberSaveable { mutableIntStateOf(0) }   // 0 tất cả, 1 đang hiện, 2 đã ẩn, 3 chưa khởi tạo
        val shown = rows.filter {
            (regionQuery.isBlank() || it.name.contains(regionQuery.trim(), true)) && when (regionFilter) {
                1 -> it.exists && !it.hidden
                2 -> it.hidden
                3 -> !it.exists
                else -> true
            }
        }
        Column(Modifier.fillMaxSize()) {
            TitleBar("Nội dung", account)
            SearchField(regionQuery, { regionQuery = it }, "Tìm vùng...", Modifier.fillMaxWidth().padding(horizontal = 16.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val labels = listOf(
                    "Tất cả (${rows.size})",
                    "Đang hiện (${rows.count { it.exists && !it.hidden }})",
                    "Đã ẩn (${rows.count { it.hidden }})",
                    "Chưa khởi tạo (${rows.count { !it.exists }})",
                )
                items(labels.size) { i -> ChipPill(labels[i], regionFilter == i) { regionFilter = i } }
            }
            LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (regionsLoading) adminSkeleton(6)
                else if (shown.isEmpty()) item { EmptyHint("Không có vùng phù hợp") }
                items(if (regionsLoading) emptyList() else shown, key = { it.id }) { r ->
                    RegionRow(
                        r,
                        onOpen = { if (r.exists) vm.selectRegion(r.id) else vm.initRegion(r) },
                        onInit = { vm.initRegion(r) },
                        onHidden = { vm.setRegionHidden(r, it) },
                        onSync = { vm.syncRegion(r) },
                    )
                }
            }
        }
    } else if (specialty != null) {
        SpecialtyPlaces(
            specialty, region.name, places.filter { specialty.id in it.dishIds },
            onBack = { specialtyId = null }, onOpenPlace = { onPlaceClick(it) },
        )
    } else {
        val q = query.trim()
        val shownDishes = dishes.filter { q.isBlank() || it.name.contains(q, true) }
        val shownPlaces = places.filter {
            (q.isBlank() || it.name.contains(q, true) || it.address.contains(q, true)) && (placeFilter == null || it.status == placeFilter)
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    BackCircleButton({ vm.selectRegion(null) }, Modifier.size(48.dp))
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Vùng › ${region.name}", fontSize = 15.sp, color = InkSecondary)
                        Text("Đặc sản ${region.name}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                    if (region.hidden) Pill("Đã ẩn", DangerSoft, Danger)
                }
            }
            item {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Số món", dishes.size.toString(), Ink, "", InkSecondary, Modifier.weight(1f)) { segment = 0 }
                    StatCard("Số quán", places.size.toString(), Ink, "", InkSecondary, Modifier.weight(1f)) { segment = 1 }
                }
                Spacer(Modifier.height(10.dp))
                Segments(listOf("Đặc sản (${dishes.size})", "Quán (${places.size})"), segment) { segment = it }
                Spacer(Modifier.height(14.dp))
                SearchField(
                    query, { query = it }, if (segment == 0) "Tìm món trong vùng..." else "Tìm quán theo tên, địa chỉ...",
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                Spacer(Modifier.height(10.dp))
            }
            if (segment == 0) {
                if (dishesLoading) adminSkeleton()
                else if (shownDishes.isEmpty()) item { EmptyHint(if (dishes.isEmpty()) "Vùng này chưa có món" else "Không có món phù hợp") }
                items(if (dishesLoading) emptyList() else shownDishes, key = { it.id }) { d ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        DishRow(d, onOpen = { specialtyId = d.id }, onToggle = { vm.setDishVisible(d, it) }, onEdit = { editingDish = d }, onDelete = { deletingDish = d })
                    }
                }
                item {
                    Button(
                        onClick = { adding = true },
                        modifier = Modifier.fillMaxWidth().padding(16.dp).height(60.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                    ) { Text("+ Thêm đặc sản", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                }
            } else {
                item {
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { ChipPill("Tất cả", placeFilter == null) { placeFilter = null } }
                        items(AdminPlaceStatus.entries) { st ->
                            ChipPill("${st.label} (${places.count { it.status == st }})", placeFilter == st) { placeFilter = st }
                        }
                    }
                }
                item {
                    Button(
                        onClick = { onCreatePlace(region.id) },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
                    ) { Text("+ Thêm quán vào ${region.name}", fontSize = 17.sp, fontWeight = FontWeight.Bold) }
                }
                if (placesLoading) adminSkeleton()
                else if (shownPlaces.isEmpty()) item { EmptyHint("Không có quán phù hợp") }
                items(if (placesLoading) emptyList() else shownPlaces, key = { "p_" + it.id }) { p ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        PlaceRow(
                            p,
                            onOpen = { onPlaceClick(p.id) },
                            onStatus = { vm.setPlaceStatus(p, it) },
                            onDelete = { deleting = p },
                        )
                    }
                }
            }
        }
    }
    if (adding) AddDishDialog(vm, { adding = false }) { name, unit -> adding = false; vm.addDish(name, unit) }
    editingDish?.let { d ->
        EditDishDialog(d, vm, onDismiss = { editingDish = null }) { n, u, desc, best, art ->
            editingDish = null; vm.editDishFull(d, n, u, desc, best, art)
        }
    }
    deletingDish?.let { d ->
        AlertDialog(
            onDismissRequest = { deletingDish = null },
            containerColor = CardBg,
            title = { Text("Xoá món \"${d.name}\"?") },
            text = { Text("Món sẽ bị xoá vĩnh viễn. Nếu chỉ muốn tạm ẩn, hãy chọn \"Chuyển về bản nháp\".") },
            confirmButton = { TextButton(onClick = { deletingDish = null; vm.deleteDish(d) }) { Text("Xoá", color = Danger) } },
            dismissButton = { TextButton(onClick = { deletingDish = null }) { Text("Hủy", color = InkSecondary) } },
        )
    }
    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = CardBg,
            title = { Text("Xoá quán \"${p.name}\"?") },
            text = {
                Text(
                    "Quán sẽ bị xoá vĩnh viễn khỏi hệ thống, không khôi phục được. " +
                        "Nếu chỉ muốn ẩn tạm thời, hãy chọn \"Tạm ngưng\".",
                )
            },
            confirmButton = { TextButton(onClick = { deleting = null; vm.deletePlace(p) }) { Text("Xoá", color = Danger) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Hủy", color = InkSecondary) } },
        )
    }
}

@Composable
private fun PlaceRow(p: AdminPlace, onOpen: () -> Unit, onStatus: (AdminPlaceStatus) -> Unit, onDelete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Panel(Modifier.fillMaxWidth().clickable(onClick = onOpen), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Thumb(p.imageUrl, FoodArtType.BUN_BO, 64.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(p.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(p.address, fontSize = 14.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val extra = buildList {
                    add("Uy tín ${p.trustScore}")
                    add("${p.reviewCount} đánh giá")
                    if (p.violations > 0) add("${p.violations} vi phạm")
                    if (p.priceWarning) add("cảnh báo giá")
                }.joinToString(" · ")
                Text(extra, fontSize = 13.sp, color = if (p.violations > 0 || p.priceWarning) Danger else InkTertiary, maxLines = 1)
            }
            when (p.status) {
                AdminPlaceStatus.ACTIVE -> Pill("Hoạt động", SuccessGreenSoft, SuccessGreen)
                AdminPlaceStatus.SUSPENDED -> Pill("Tạm ngưng", AmberSoft, Amber)
                AdminPlaceStatus.CLOSED -> Pill("Đóng cửa", DangerSoft, Danger)
            }
            Box {
                Icon(
                    painterResource(R.drawable.ic_more_vert), "Tuỳ chọn", tint = InkSecondary,
                    modifier = Modifier.padding(start = 4.dp).size(32.dp).clip(CircleShape).clickable { menu = true }.padding(4.dp),
                )
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Xem chi tiết") }, onClick = { menu = false; onOpen() })
                    if (p.status != AdminPlaceStatus.ACTIVE) {
                        DropdownMenuItem(text = { Text("Mở lại (hoạt động)", color = SuccessGreen) }, onClick = { menu = false; onStatus(AdminPlaceStatus.ACTIVE) })
                    }
                    if (p.status != AdminPlaceStatus.SUSPENDED) {
                        DropdownMenuItem(text = { Text("Khoá / tạm ngưng (ẩn khỏi app)") }, onClick = { menu = false; onStatus(AdminPlaceStatus.SUSPENDED) })
                    }
                    if (p.status != AdminPlaceStatus.CLOSED) {
                        DropdownMenuItem(text = { Text("Đánh dấu đóng cửa") }, onClick = { menu = false; onStatus(AdminPlaceStatus.CLOSED) })
                    }
                    DropdownMenuItem(text = { Text("Xoá quán", color = Danger) }, onClick = { menu = false; onDelete() })
                }
            }
        }
    }
}

/** Bấm một đặc sản: mọi quán trong vùng có bán đặc sản đó; bấm quán -> Chi tiết quán của Admin. */
@Composable
private fun SpecialtyPlaces(
    d: AdminDish,
    regionName: String,
    places: List<AdminPlace>,
    onBack: () -> Unit,
    onOpenPlace: (String) -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                BackCircleButton(onBack, Modifier.size(48.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Đặc sản › $regionName", fontSize = 15.sp, color = InkSecondary)
                    Text(d.name, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Text("${places.size} quán có bán", fontSize = 15.sp, color = InkSecondary)
                }
            }
        }
        if (places.isEmpty()) item { EmptyHint("Chưa có quán nào bán đặc sản này") }
        items(places, key = { "sp_" + it.id }) { p ->
            Panel(Modifier.padding(horizontal = 16.dp, vertical = 6.dp).fillMaxWidth().clickable { onOpenPlace(p.id) }, padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Thumb(p.imageUrl, FoodArtType.BUN_BO, 56.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(p.address, fontSize = 14.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    PlaceStatusPill(p.status)
                }
            }
        }
    }
}

@Composable
private fun DishRow(d: AdminDish, onOpen: () -> Unit, onToggle: (Boolean) -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    // Đặc sản chỉ hiện tên; bấm để xem các quán có bán
    Panel(Modifier.fillMaxWidth().clickable(onClick = onOpen), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(d.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (!d.visible) Pill("Bản nháp", SandDark, InkSecondary)
            Box {
                Icon(
                    painterResource(R.drawable.ic_more_vert), "Tuỳ chọn", tint = InkSecondary,
                    modifier = Modifier.padding(start = 4.dp).size(32.dp).clip(CircleShape).clickable { menu = true }.padding(4.dp),
                )
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Sửa tên / thông tin đặc sản") }, onClick = { menu = false; onEdit() })
                    DropdownMenuItem(
                        text = { Text(if (d.visible) "Chuyển về bản nháp (ẩn)" else "Hiển thị cho người dùng") },
                        onClick = { menu = false; onToggle(!d.visible) },
                    )
                    DropdownMenuItem(text = { Text("Xoá món", color = Danger) }, onClick = { menu = false; onDelete() })
                }
            }
        }
    }
}

/** Đơn vị tính – khớp danh sách cho phép trong firestore.rules > isValidDish. */
private val DishUnits = listOf("tô", "cốc", "đĩa", "phần")

@Composable
private fun UnitChips(unit: String, onPick: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        DishUnits.forEach { u ->
            val on = unit == u
            Box(
                Modifier.clip(RoundedCornerShape(50)).background(if (on) BrickRed else Sand)
                    .clickable { onPick(u) }.padding(horizontal = 14.dp, vertical = 7.dp),
            ) { Text(u, color = if (on) Color.White else Ink, fontSize = 14.sp) }
        }
    }
}

@Composable
private fun AddDishDialog(vm: AdminViewModel, onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("tô") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text("Thêm đặc sản") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên món") }, singleLine = true)
                Text("Đơn vị tính", fontSize = 13.sp, color = InkSecondary)
                UnitChips(unit) { unit = it }
                Text(
                    "Đặc sản chỉ là tên chung để gom các quán. Ảnh, giá… sửa ở từng quán (Chi tiết quán › Món của quán). " +
                        "Đặc sản mới nằm ở Bản nháp; bấm ⋮ → Hiển thị khi sẵn sàng.",
                    fontSize = 12.sp, color = InkTertiary,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, unit) }, enabled = name.isNotBlank()) {
                Text("Thêm", color = BrickRed)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
}

/** Chọn nhiều ảnh, tải lần lượt lên Cloudinary rồi trả từng URL qua [onUploaded] (tối đa [room] ảnh). */
@Composable
private fun rememberPhotoPicker(
    vm: AdminViewModel,
    room: () -> Int,
    onUploading: (Boolean) -> Unit,
    onUploaded: (String) -> Unit,
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val launcher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetMultipleContents(),
    ) { uris ->
        val r = room()
        if (uris.isEmpty() || r <= 0) return@rememberLauncherForActivityResult
        onUploading(true)
        scope.launch {
            for (uri in uris.take(r)) {
                vm.uploadImage(uri).onSuccess(onUploaded).onFailure {
                    android.widget.Toast.makeText(context, "Không tải được ảnh: ${it.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
            if (uris.size > r) android.widget.Toast.makeText(context, "Chỉ được tối đa 5 ảnh", android.widget.Toast.LENGTH_SHORT).show()
            onUploading(false)
        }
    }
    return { launcher.launch("image/*") }
}

/** Hình minh hoạ khi món chưa có ảnh – khớp firestore.rules > isValidDish (art). */
private val DishArts = listOf(FoodArtType.BUN_BO to "Tô bún", FoodArtType.CHE to "Chén chè", FoodArtType.COM_HEN to "Đĩa cơm")

@Composable
private fun EditDishDialog(
    d: AdminDish,
    vm: AdminViewModel,
    onDismiss: () -> Unit,
    onSave: (name: String, unit: String, desc: String?, bestTime: String?, art: String?) -> Unit,
) {
    var name by remember { mutableStateOf(d.name) }
    var unit by remember { mutableStateOf(d.unit.takeIf { it in DishUnits } ?: "tô") }
    var desc by remember { mutableStateOf(d.description.orEmpty()) }
    var bestTime by remember { mutableStateOf(d.bestTime.orEmpty()) }
    var art by remember { mutableStateOf(d.art) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text("Sửa đặc sản") },
        text = {
            Column(
                Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Đặc sản không có ảnh (ảnh món nằm ở từng quán)
                OutlinedTextField(name, { name = it }, label = { Text("Tên đặc sản") }, singleLine = true)
                Text("Đơn vị tính", fontSize = 13.sp, color = InkSecondary)
                UnitChips(unit) { unit = it }
                OutlinedTextField(desc, { desc = it }, label = { Text("Mô tả") }, minLines = 2)
                OutlinedTextField(bestTime, { bestTime = it }, label = { Text("Thời điểm ăn ngon (vd. Buổi sáng)") }, singleLine = true)
                Text("Hình minh hoạ", fontSize = 13.sp, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DishArts.forEach { (a, label) ->
                        val on = art == a
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(if (on) BrickRed else Sand)
                                .clickable { art = a }.padding(horizontal = 12.dp, vertical = 7.dp),
                        ) { Text(label, color = if (on) Color.White else Ink, fontSize = 13.sp) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, unit, desc, bestTime, art.name) },
                enabled = name.isNotBlank(),
            ) { Text("Lưu", color = BrickRed) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
}

// ============================ 5. Người dùng (UC-19) ============================

private enum class UserFilter(val label: String) { ALL("Tất cả"), ACTIVE("Hoạt động"), REPORTED("Bị báo cáo"), LOCKED("Bị khóa") }

@Composable
private fun UsersTab(vm: AdminViewModel, account: AdminAccount, query: String, onQuery: (String) -> Unit) {
    val users by vm.users.collectAsStateWithLifecycle()
    val usersLoading by vm.usersLoading.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableStateOf(UserFilter.ALL) }
    var expanded by rememberSaveable { mutableStateOf<String?>(null) }
    var profile by remember { mutableStateOf<AdminUser?>(null) }
    val shown = users.filter { u ->
        (query.isBlank() || u.name.contains(query.trim(), true) || u.email.contains(query.trim(), true)) &&
            when (filter) {
                UserFilter.ALL -> true
                UserFilter.ACTIVE -> !u.locked
                UserFilter.REPORTED -> u.reportCount > 0
                UserFilter.LOCKED -> u.locked
            }
    }
    Column(Modifier.fillMaxSize()) {
        TitleBar("Người dùng", account)
        SearchField(query, onQuery, "Tìm theo tên hoặc email...", Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(UserFilter.entries) { f -> ChipPill(f.label, filter == f) { filter = f } }
        }
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (usersLoading) adminSkeleton(6)
            else if (shown.isEmpty()) item { EmptyHint("Không có người dùng phù hợp") }
            items(if (usersLoading) emptyList() else shown, key = { it.uid }) { u ->
                UserCard(
                    u,
                    showActions = !u.isAdmin && (u.reportCount > 0 || expanded == u.uid),
                    onClick = { expanded = if (expanded == u.uid) null else u.uid },
                    onProfile = { profile = u },
                    onToggleLock = { vm.setUserLocked(u, !u.locked) },
                )
            }
        }
    }
    var checkInsOf by remember { mutableStateOf<AdminUser?>(null) }
    profile?.let { u -> UserProfileDialog(u, onCheckIns = { profile = null; checkInsOf = u }) { profile = null } }
    checkInsOf?.let { u -> UserCheckInsDialog(vm, u) { checkInsOf = null } }
}

@Composable
private fun UserCard(u: AdminUser, showActions: Boolean, onClick: () -> Unit, onProfile: () -> Unit, onToggleLock: () -> Unit) {
    Panel(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(CircleShape).background(AvatarSoft), contentAlignment = Alignment.Center) {
                    Text(u.name.take(1).uppercase(), color = BrickRed, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(u.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(u.email.ifBlank { "—" }, fontSize = 15.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (u.reportCount > 0) {
                        Text(
                            "${u.reportCount} báo cáo" + (u.reportReason?.let { ": $it" } ?: ""),
                            fontSize = 14.sp, color = Amber,
                        )
                    }
                }
                when {
                    u.isAdmin -> Pill("Admin", SandDark, InkSecondary)
                    u.locked -> Pill("Bị khóa", DangerSoft, Danger)
                    u.reportCount > 0 -> Pill("Bị báo cáo", AmberSoft, Amber)
                    else -> Pill("Hoạt động", SuccessGreenSoft, SuccessGreen)
                }
            }
            if (showActions) {
                Spacer(Modifier.height(10.dp))
                Row(Modifier.padding(start = 66.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onProfile, modifier = Modifier.weight(1f).height(44.dp),
                        border = BorderStroke(2.dp, InkSecondary), shape = RoundedCornerShape(16.dp),
                    ) { Text("Xem hồ sơ", color = InkSecondary, fontWeight = FontWeight.Bold, maxLines = 1) }
                    Button(
                        onClick = onToggleLock, modifier = Modifier.weight(1.1f).height(44.dp), shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (u.locked) SuccessGreen else Danger),
                    ) { Text(if (u.locked) "Mở khóa" else "Khóa tài khoản", fontWeight = FontWeight.Bold, maxLines = 1) }
                }
            }
        }
    }
}

@Composable
private fun UserProfileDialog(u: AdminUser, onCheckIns: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text(u.name) },
        text = {
            Column {
                InfoRow("Email / SĐT", u.email.ifBlank { "—" })
                HorizontalDivider(color = DividerColor)
                InfoRow("Đăng nhập bằng", when (u.authProvider) {
                    "password" -> "Email"; "google.com" -> "Google"; "facebook.com" -> "Facebook"; "phone" -> "Số điện thoại"; else -> "—"
                })
                HorizontalDivider(color = DividerColor)
                InfoRow("Vai trò", if (u.isAdmin) "Admin" else "Người dùng")
                HorizontalDivider(color = DividerColor)
                InfoRow("Trạng thái", if (u.locked) "Bị khóa" else "Hoạt động")
                HorizontalDivider(color = DividerColor)
                InfoRow("Check-in / Đánh giá", "${u.checkIns} / ${u.reviews}")
                HorizontalDivider(color = DividerColor)
                InfoRow("Báo cáo đang chờ", u.reportCount.toString())
                HorizontalDivider(color = DividerColor)
                InfoRow("Ngày tham gia", u.joinedAt ?: "—")
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng", color = BrickRed) } },
        dismissButton = { TextButton(onClick = onCheckIns) { Text("Xem check-in", color = InkSecondary) } },
    )
}

/** Check-in của một người dùng: Admin huỷ check-in gian lận (sai vị trí, check-in hộ…). */
@Composable
private fun UserCheckInsDialog(vm: AdminViewModel, u: AdminUser, onDismiss: () -> Unit) {
    val list by remember(u.uid) { vm.userCheckIns(u.uid) }.collectAsState(initial = null)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                BackCircleButton(onDismiss, Modifier.size(48.dp))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Check-in của", fontSize = 14.sp, color = InkSecondary)
                    Text(u.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
            }
            val l = list
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when {
                    l == null -> adminSkeleton()
                    l.isEmpty() -> item { EmptyHint("Người này chưa check-in") }
                    else -> {
                        item { Text("${l.count { it.valid }} hợp lệ / ${l.size} lần", color = InkSecondary, fontSize = 14.sp) }
                        items(l, key = { "uc_" + it.id }) { c -> CheckInRow(c, showPlace = true) { vm.setCheckInValid(c, !c.valid) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckInRow(c: AdminCheckIn, showPlace: Boolean, onToggle: () -> Unit) {
    Panel(Modifier.fillMaxWidth(), padding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(if (c.valid) SuccessGreenSoft else DangerSoft),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(if (c.valid) R.drawable.ic_check else R.drawable.ic_close), null, tint = if (c.valid) SuccessGreen else Danger, modifier = Modifier.size(20.dp)) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(if (showPlace) c.placeName else c.userName, fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(c.createdAt, "cách quán ${c.distanceM} m", c.price?.let { money(it) }).joinToString(" · "),
                    fontSize = 13.sp, color = if (c.distanceM > 100) Danger else InkSecondary,
                )
            }
            TextButton(onClick = onToggle) {
                Text(if (c.valid) "Huỷ" else "Khôi phục", color = if (c.valid) Danger else SuccessGreen, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** BR-07: giá trung vị người dùng trả so với ngưỡng cảnh báo; Admin gỡ cảnh báo nếu giá đã hợp lý. */
@Composable
private fun PriceBlock(p: AdminPlaceDetail, onClear: () -> Unit) {
    Panel(Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Giá tại quán (BR-07)", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                if (p.priceWarning) Pill("Cảnh báo giá", DangerSoft, Danger) else Pill("Giá hợp lý", SuccessGreenSoft, SuccessGreen)
            }
            Spacer(Modifier.height(6.dp))
            InfoRow("Giá trung vị người dùng trả", p.priceMedian?.let { money(it) } ?: "Chưa có")
            HorizontalDivider(color = DividerColor)
            InfoRow("Ngưỡng cảnh báo (P75 + 20%)", p.priceLimit?.let { money(it) } ?: "Món chưa có mặt bằng giá")
            HorizontalDivider(color = DividerColor)
            InfoRow("Số mẫu giá (90 ngày)", p.priceSamples.toString())
            if (p.priceWarning) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onClear, modifier = Modifier.fillMaxWidth().height(46.dp),
                    border = BorderStroke(1.5.dp, SuccessGreen), shape = RoundedCornerShape(14.dp),
                ) { Text("Gỡ cảnh báo giá", color = SuccessGreen, fontWeight = FontWeight.Bold) }
                Text("Sau khi gỡ, app chỉ tính giá người dùng gửi từ thời điểm này.", fontSize = 12.sp, color = InkTertiary)
            }
        }
    }
}


// ============================ Chi tiết quán (riêng cho Admin) ============================

@Composable
private fun AdminPlaceDetailScreen(vm: AdminViewModel, onBack: () -> Unit, onViewAsUser: (String) -> Unit) {
    val place by vm.placeDetail.collectAsStateWithLifecycle()
    val reviews by vm.placeReviews.collectAsStateWithLifecycle()
    val checkIns by vm.placeCheckIns.collectAsStateWithLifecycle()
    var showAllCheckIns by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    val p = place

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            BackCircleButton(onBack, Modifier.size(48.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Chi tiết quán", fontSize = 14.sp, color = InkSecondary)
                if (p == null) SkeletonLine(0.6f, 24.dp, Modifier.padding(top = 4.dp))
                else Text(p.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (p != null) PlaceStatusPill(p.status)
        }
        if (p == null) {
            SkeletonDetail(heroHeight = 180.dp, listItems = 2)
            return@Column
        }
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { MiniMap(p.regionName, p.location.latitude, p.location.longitude) }
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Mô tả quán", fontSize = 13.sp, color = InkSecondary)
                        Text(p.description?.takeIf { it.isNotBlank() } ?: "Chưa có mô tả – bấm Sửa thông tin để thêm", fontSize = 15.sp,
                            color = if (p.description.isNullOrBlank()) InkTertiary else Ink)
                    }
                }
            }
            // Ảnh quán (1–5): Admin thêm / xoá trực tiếp, lưu ngay
            item {
                var uploading by remember { mutableStateOf(false) }
                val context = LocalContext.current
                val pick = rememberPhotoPicker(
                    vm, room = { 5 - p.photos.size },
                    onUploading = { uploading = it },
                    onUploaded = { url -> vm.addPlacePhoto(p.id, url) },
                )
                Panel(Modifier.fillMaxWidth()) {
                    com.example.foodmapvn.ui.components.PhotoStrip(
                        "Ảnh quán", p.photos, 1, 5, uploading,
                        onAddClick = {
                            if (!vm.canUploadImage) {
                                android.widget.Toast.makeText(context, "Chưa cấu hình tải ảnh", android.widget.Toast.LENGTH_SHORT).show()
                            } else if (p.photos.size >= 5) {
                                android.widget.Toast.makeText(context, "Quán đã đủ 5 ảnh – xoá bớt ảnh trước", android.widget.Toast.LENGTH_SHORT).show()
                            } else pick()
                        },
                        onRemove = { url ->
                            if (p.photos.size <= 1) {
                                android.widget.Toast.makeText(context, "Quán cần ít nhất 1 ảnh – thêm ảnh khác trước khi xoá", android.widget.Toast.LENGTH_SHORT).show()
                            } else vm.removePlacePhoto(p.id, url)
                        },
                        size = 96,
                    )
                }
            }
            // Món của quán: Admin sửa như chủ quán sửa món của mình (tên tại quán, giá, ảnh, mô tả, mẹo)
            item { PlaceMenuSection(vm, p.id, p.regionId, p.menu) }
            // Trạng thái: bấm một ô để đổi ngay
            item {
                Panel(Modifier.fillMaxWidth()) {
                    Column {
                        Text("Trạng thái quán", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminPlaceStatus.entries.forEach { st ->
                                val on = p.status == st
                                val fg = statusColors(st).first
                                Box(
                                    Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(14.dp))
                                        .background(if (on) fg else CardBg)
                                        .border(1.5.dp, if (on) fg else FieldBorder, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !on) { vm.setPlaceStatus(p.id, p.name, st) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(st.label, color = if (on) Color.White else fg, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            when (p.status) {
                                AdminPlaceStatus.ACTIVE -> "Đang hiện trên bản đồ, Khám phá và tìm kiếm."
                                AdminPlaceStatus.SUSPENDED -> "Đang bị khoá / tạm ngưng: ẩn khỏi app, người dùng không check-in hay đánh giá được."
                                AdminPlaceStatus.CLOSED -> "Đã đóng cửa: ẩn khỏi app; ai mở từ mục Đã lưu sẽ thấy báo đóng cửa."
                            },
                            fontSize = 13.sp, color = InkSecondary,
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("Uy tín", p.trustScore.toString(), if (p.trustScore >= 70) SuccessGreen else if (p.trustScore >= 40) Amber else Danger, Modifier.weight(1f))
                    MiniStat("Sao TB", if (p.ratingAvg > 0) "★ %.1f".format(Locale.US, p.ratingAvg) else "—", Amber, Modifier.weight(1f))
                    MiniStat("Check-in", p.checkInCount.toString(), Ink, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("Đánh giá", p.reviewCount.toString(), Ink, Modifier.weight(1f))
                    MiniStat("Vi phạm", p.violations.toString(), if (p.violations > 0) Danger else Ink, Modifier.weight(1f))
                    MiniStat("Báo cáo chờ", p.pendingReports.toString(), if (p.pendingReports > 0) Amber else Ink, Modifier.weight(1f))
                }
            }
            item {
                Panel(Modifier.fillMaxWidth(), padding = 0.dp) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        val rows = listOf(
                            "Địa chỉ" to p.address.ifBlank { "—" },
                            "Vùng" to p.regionName,
                            "Giờ mở cửa" to listOfNotNull(p.openTime, p.closeTime).joinToString(" – ").ifBlank { "—" },
                            "Món" to p.menu.joinToString(", ") { it.name }.ifBlank { "—" },
                            "Loại món (icon)" to (p.category?.let { FoodCategory.from(it).label } ?: "Chưa chọn"),
                            "Xác thực (BR-05)" to if (p.isVerified) "Đã xác thực" else "Chưa",
                            "Cảnh báo giá" to if (p.priceWarning) "Có" else "Không",
                            "Ngày tạo" to (p.createdAt ?: "—"),
                            "Người đề xuất" to (p.suggestedByName ?: "Dữ liệu hệ thống"),
                        )
                        rows.forEachIndexed { i, (k, v) ->
                            InfoRow(k, v)
                            if (i < rows.lastIndex) HorizontalDivider(color = DividerColor)
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { editing = true }, modifier = Modifier.weight(1f).height(50.dp),
                        border = BorderStroke(2.dp, BrickRed), shape = RoundedCornerShape(16.dp),
                    ) { Text("Sửa thông tin", color = BrickRed, fontWeight = FontWeight.Bold, maxLines = 1) }
                    OutlinedButton(
                        onClick = { onViewAsUser(p.id) }, modifier = Modifier.weight(1f).height(50.dp),
                        border = BorderStroke(2.dp, InkSecondary), shape = RoundedCornerShape(16.dp),
                    ) { Text("Xem như người dùng", color = InkSecondary, fontWeight = FontWeight.Bold, maxLines = 1, fontSize = 13.sp) }
                }
            }
            item { PriceBlock(p) { vm.clearPriceWarning(p.id) } }
            item {
                val valid = checkIns.count { it.valid }
                Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Check-in ($valid hợp lệ / ${checkIns.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.weight(1f))
                    if (checkIns.size > 5) {
                        TextButton(onClick = { showAllCheckIns = !showAllCheckIns }) {
                            Text(if (showAllCheckIns) "Thu gọn" else "Xem tất cả", color = BrickRed)
                        }
                    }
                }
            }
            if (checkIns.isEmpty()) item { EmptyHint("Chưa có check-in") }
            items(if (showAllCheckIns) checkIns else checkIns.take(5), key = { "ci_" + it.id }) { c ->
                CheckInRow(c, showPlace = false) { vm.setCheckInValid(c, !c.valid) }
            }
            item { Text("Đánh giá (${reviews.size})", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.padding(top = 6.dp)) }
            if (reviews.isEmpty()) item { EmptyHint("Quán chưa có đánh giá") }
            items(reviews, key = { "rv_" + it.id }) { r -> AdminReviewCard(r) { vm.setReviewHidden(r, !r.hidden) } }
            item {
                OutlinedButton(
                    onClick = { deleting = true }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(52.dp),
                    border = BorderStroke(2.dp, Danger), shape = RoundedCornerShape(16.dp),
                ) { Text("Xoá quán", color = Danger, fontWeight = FontWeight.Bold) }
            }
        }
    }

    if (editing && p != null) {
        PlaceInfoDialog(AdminPlaceInfo(p.name, p.address, p.openTime, p.closeTime, p.location, p.category, p.description), onDismiss = { editing = false }) { info ->
            editing = false; vm.savePlaceInfo(p.id, info)
        }
    }
    if (deleting && p != null) {
        AlertDialog(
            onDismissRequest = { deleting = false },
            containerColor = CardBg,
            title = { Text("Xoá quán \"${p.name}\"?") },
            text = { Text("Quán sẽ bị xoá vĩnh viễn, không khôi phục được. Nếu chỉ muốn ẩn tạm thời, hãy chọn \"Tạm ngưng\".") },
            confirmButton = {
                TextButton(onClick = { deleting = false; vm.deletePlace(p.id, p.name, p.regionId); onBack() }) { Text("Xoá", color = Danger) }
            },
            dismissButton = { TextButton(onClick = { deleting = false }) { Text("Hủy", color = InkSecondary) } },
        )
    }
}

private fun statusColors(st: AdminPlaceStatus): Pair<Color, Color> = when (st) {
    AdminPlaceStatus.ACTIVE -> SuccessGreen to SuccessGreenSoft
    AdminPlaceStatus.SUSPENDED -> Amber to AmberSoft
    AdminPlaceStatus.CLOSED -> Danger to DangerSoft
}

@Composable
private fun PlaceStatusPill(st: AdminPlaceStatus) {
    val (fg, bg) = statusColors(st)
    Pill(st.label, bg, fg)
}

@Composable
private fun MiniStat(label: String, value: String, color: Color, modifier: Modifier) {
    Panel(modifier, padding = 12.dp) {
        Column {
            Text(label, fontSize = 13.sp, color = InkSecondary, maxLines = 1)
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = color, maxLines = 1)
        }
    }
}

@Composable
private fun AdminReviewCard(r: AdminReview, onToggle: () -> Unit) {
    Panel(Modifier.fillMaxWidth(), padding = 14.dp) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(AvatarSoft), contentAlignment = Alignment.Center) {
                    Text(r.userName.take(1).uppercase(), color = BrickRed, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.userName, fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp)
                    Text("★".repeat(r.stars.coerceIn(0, 5)) + " · " + (r.createdAt ?: ""), color = Amber, fontSize = 13.sp)
                }
                if (r.hidden) Pill("Đã ẩn", DangerSoft, Danger)
            }
            if (!r.content.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(r.content, fontSize = 15.sp, color = if (r.hidden) InkTertiary else Ink)
            }
            TextButton(onClick = onToggle, modifier = Modifier.align(Alignment.End)) {
                Text(if (r.hidden) "Hiện lại" else "Ẩn đánh giá", color = if (r.hidden) SuccessGreen else Danger, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PlaceInfoDialog(initial: AdminPlaceInfo, onDismiss: () -> Unit, onSave: (AdminPlaceInfo) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var address by remember { mutableStateOf(initial.address) }
    var open by remember { mutableStateOf(initial.openTime.orEmpty()) }
    var close by remember { mutableStateOf(initial.closeTime.orEmpty()) }
    var picked by remember { mutableStateOf<LatLng?>(null) }
    var category by remember { mutableStateOf(initial.category?.let { FoodCategory.from(it) }) }
    var description by remember { mutableStateOf(initial.description.orEmpty()) }
    var picking by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text("Sửa thông tin quán") },
        text = {
            Column(Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Tên quán") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("Địa chỉ") })
                OutlinedTextField(description, { description = it.take(1000) }, label = { Text("Mô tả quán") }, minLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.example.foodmapvn.ui.components.ClockTimeField("Mở cửa", open, { open = it }, Modifier.weight(1f))
                    com.example.foodmapvn.ui.components.ClockTimeField("Đóng cửa", close, { close = it }, Modifier.weight(1f))
                }
                LocationField(picked ?: initial.location, picked != null) { picking = true }
                FormLabel("Loại món (icon trên bản đồ)")
                com.example.foodmapvn.ui.components.CategoryPicker(category, { category = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(AdminPlaceInfo(name, address, open.ifBlank { null }, close.ifBlank { null }, picked, category?.value, description)) },
                enabled = name.isNotBlank() && address.isNotBlank(),
            ) { Text("Lưu", color = BrickRed) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
    if (picking) {
        LocationPickerDialog(picked ?: initial.location ?: LatLng(16.4637, 107.5909), onDismiss = { picking = false }) { loc, addr ->
            picking = false; picked = loc
            if (!addr.isNullOrBlank()) address = addr
        }
    }
}


// ============================ Quản lý quán (lối tắt ở Tổng quan) ============================

@Composable
private fun AllPlacesScreen(vm: AdminViewModel, warningOnlyAtStart: Boolean, onBack: () -> Unit, onCreate: (String?) -> Unit) {
    val places by vm.allPlaces.collectAsStateWithLifecycle()
    val allPlacesLoading by vm.allPlacesLoading.collectAsStateWithLifecycle()
    val regions by vm.regions.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var regionId by rememberSaveable { mutableStateOf<String?>(null) }
    var status by rememberSaveable { mutableStateOf<AdminPlaceStatus?>(null) }
    var warningOnly by rememberSaveable { mutableStateOf(warningOnlyAtStart) }
    var deleting by remember { mutableStateOf<AdminPlace?>(null) }
    val regionName = regions.associate { it.id to it.name }
    val inRegion = places.filter { regionId == null || it.regionId == regionId }
    val q = query.trim()
    val shown = inRegion.filter {
        (status == null || it.status == status) && (!warningOnly || it.priceWarning) &&
            (q.isBlank() || it.name.contains(q, true) || it.address.contains(q, true))
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                BackCircleButton(onBack, Modifier.size(48.dp))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Tổng quan › Quán", fontSize = 15.sp, color = InkSecondary)
                    Text("Quản lý quán", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                AddButton("+ Thêm quán") { onCreate(regionId) }
            }
        }
        item {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                SearchField(query, { query = it }, "Tìm quán theo tên, địa chỉ...", Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                RegionPicker(regions, regionId) { regionId = it }
            }
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { ChipPill("Tất cả (${inRegion.size})", status == null && !warningOnly) { status = null; warningOnly = false } }
                item { ChipPill("Cảnh báo giá (${inRegion.count { it.priceWarning }})", warningOnly) { warningOnly = !warningOnly } }
                items(AdminPlaceStatus.entries) { st ->
                    ChipPill("${st.label} (${inRegion.count { it.status == st }})", status == st) { status = if (status == st) null else st }
                }
            }
        }
        if (allPlacesLoading) adminSkeleton(6)
        else if (shown.isEmpty()) item { EmptyHint(if (places.isEmpty()) "Chưa có quán nào" else "Không có quán phù hợp") }
        items(if (allPlacesLoading) emptyList() else shown, key = { "ap_" + it.id }) { p ->
            Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                if (regionId == null) {
                    Text(regionName[p.regionId] ?: p.regionId, fontSize = 12.sp, color = InkTertiary, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
                }
                PlaceRow(
                    p,
                    onOpen = { vm.openPlace(p.id) },
                    onStatus = { vm.setPlaceStatus(p, it) },
                    onDelete = { deleting = p },
                )
            }
        }
    }
    deleting?.let { p ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = CardBg,
            title = { Text("Xoá quán \"${p.name}\"?") },
            text = { Text("Quán sẽ bị xoá vĩnh viễn, không khôi phục được. Nếu chỉ muốn ẩn tạm thời, hãy chọn \"Tạm ngưng\".") },
            confirmButton = { TextButton(onClick = { deleting = null; vm.deletePlace(p) }) { Text("Xoá", color = Danger) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Hủy", color = InkSecondary) } },
        )
    }
}


@Composable
private fun AddButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick, shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) { Text(text, fontWeight = FontWeight.Bold) }
}

// ============================ Thêm quán mới ============================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreatePlaceScreen(vm: AdminViewModel, initialRegionId: String?, onBack: () -> Unit, onCreated: (String) -> Unit) {
    val regions by vm.regions.collectAsStateWithLifecycle()
    var regionId by rememberSaveable { mutableStateOf(initialRegionId) }
    val region = regions.firstOrNull { it.id == regionId }
    val dishes by remember(regionId) { regionId?.let(vm::dishesOf) ?: kotlinx.coroutines.flow.flowOf(emptyList()) }
        .collectAsState(initial = emptyList())
    var name by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableStateOf("") }
    var close by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var location by remember { mutableStateOf<LatLng?>(null) }
    var picking by remember { mutableStateOf(false) }
    var dishIds by remember(regionId) { mutableStateOf(listOf<String>()) }   // món khác (ngoài món chính)
    var mainDish by rememberSaveable(regionId) { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var nearby by remember { mutableStateOf<List<Pair<String, Int>>>(emptyList()) }
    var saving by remember { mutableStateOf(false) }
    var regionMenu by remember { mutableStateOf(false) }

    // BR-11: kiểm tra quán trùng mỗi khi chọn lại vị trí
    LaunchedEffect(location, regionId) {
        val l = location; val r = regionId
        nearby = if (l != null && r != null) vm.nearbyPlaces(r, l) else emptyList()
    }
    val mainMatch = dishes.firstOrNull { it.name.trim().equals(mainDish.trim(), true) }
    // Món chính khớp món có sẵn -> lấy loại món của món đó làm gợi ý
    LaunchedEffect(mainMatch?.id) { if (category == null) mainMatch?.category?.let { category = it } }
    val valid = region != null && name.trim().length >= 2 && address.isNotBlank() && location != null &&
        mainDish.trim().length >= 2 && category != null

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            BackCircleButton(onBack, Modifier.size(48.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Quản lý quán", fontSize = 15.sp, color = InkSecondary)
                Text("Thêm quán mới", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                FormLabel("Vùng *")
                Box {
                    Row(
                        Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(16.dp)).background(CardBg)
                            .border(1.dp, FieldBorder, RoundedCornerShape(16.dp)).clickable { regionMenu = true }.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(painterResource(R.drawable.ic_place), null, tint = BrickRed)
                        Spacer(Modifier.width(8.dp))
                        Text(region?.name ?: "Chọn vùng", color = if (region == null) InkTertiary else Ink, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        Icon(painterResource(R.drawable.ic_expand_more), null, tint = InkSecondary)
                    }
                    DropdownMenu(expanded = regionMenu, onDismissRequest = { regionMenu = false }) {
                        regions.forEach { r ->
                            DropdownMenuItem(text = { Text(r.name) }, onClick = { regionMenu = false; regionId = r.id; category = null })
                        }
                    }
                }
            }
            item {
                FormLabel("Thông tin quán *")
                OutlinedTextField(name, { name = it }, label = { Text("Tên quán") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(address, { address = it }, label = { Text("Địa chỉ") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(description, { description = it.take(1000) }, label = { Text("Mô tả quán") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
            item {
                LocationField(location, location != null) { picking = true }
                if (location == null) Text("Bắt buộc: chọn vị trí trên bản đồ để quán hiện đúng chỗ.", fontSize = 12.sp, color = InkTertiary)
            }
            if (nearby.isNotEmpty()) {
                item {
                    NoteBox(
                        "Có quán trùng gần đó (≤ 15 m)",
                        nearby.joinToString("\n") { (n, m) -> "• $n · cách $m m" } + "\nKiểm tra lại để tránh tạo quán trùng (BR-11).",
                    )
                }
            }
            item {
                // Món chính: tự nhập như bên người dùng (trùng món có sẵn thì dùng món đó, không thì tạo món mới)
                if (region == null) Text("Chọn vùng trước.", fontSize = 13.sp, color = InkTertiary)
                else DishInput(mainDish, dishes) { mainDish = it }
            }
            val others = dishes.filter { !it.name.trim().equals(mainDish.trim(), true) }
            if (others.isNotEmpty()) {
                item {
                    FormLabel("Món khác quán bán (không bắt buộc)")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        others.forEach { d ->
                            val on = d.id in dishIds
                            Box(
                                Modifier.clip(RoundedCornerShape(50)).background(if (on) BrickRed else CardBg)
                                    .border(1.dp, if (on) BrickRed else FieldBorder, RoundedCornerShape(50))
                                    .clickable { dishIds = if (on) dishIds - d.id else dishIds + d.id }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) { Text(d.name, color = if (on) Color.White else Ink, fontSize = 14.sp) }
                        }
                    }
                }
            }
            item {
                FormLabel("Loại món * (icon trên bản đồ)")
                com.example.foodmapvn.ui.components.CategoryPicker(category?.let { FoodCategory.from(it) }, { category = it.value })
            }
            item {
                FormLabel("Giờ mở cửa & giá")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    com.example.foodmapvn.ui.components.ClockTimeField("Giờ mở cửa", open, { open = it }, Modifier.weight(1f))
                    com.example.foodmapvn.ui.components.ClockTimeField("Giờ đóng cửa", close, { close = it }, Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    price, { v -> price = v.filter(Char::isDigit).take(8) }, label = { Text("Giá tham khảo món chính (đ)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        Box(Modifier.fillMaxWidth().background(CardBg).padding(16.dp)) {
            Button(
                onClick = {
                    val l = location ?: return@Button
                    val r = regionId ?: return@Button
                    saving = true
                    vm.createPlace(
                        NewPlaceInput(
                            r, name, address, l,
                            dishIds = listOf(mainMatch?.id ?: "$r-${com.example.foodmapvn.domain.Slugs.of(mainDish)}") + (dishIds - (mainMatch?.id ?: "")),
                            category = category,
                            openTime = open.ifBlank { null }, closeTime = close.ifBlank { null },
                            price = price.toLongOrNull(),
                            newDishName = if (mainMatch == null) mainDish.trim() else null,
                            description = description.ifBlank { null },
                        ),
                    ) { id -> saving = false; onCreated(id) }
                },
                enabled = valid && !saving,
                modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrickRed),
            ) { Text(if (saving) "Đang lưu…" else "Thêm quán", fontWeight = FontWeight.Bold, fontSize = 17.sp) }
        }
    }
    // Lỗi (thiếu quyền…) hiện ở Snackbar; mở lại nút để thử lại
    val msg by vm.message.collectAsStateWithLifecycle()
    LaunchedEffect(msg) { if (msg != null && saving) saving = false }
    if (picking) {
        LocationPickerDialog(
            location ?: region?.center ?: LatLng(16.4637, 107.5909),
            onDismiss = { picking = false },
            startAtMyLocation = location == null,
        ) { loc, addr ->
            picking = false; location = loc
            if (!addr.isNullOrBlank() && address.isBlank()) address = addr
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink, modifier = Modifier.padding(bottom = 6.dp))
}

// ============================ Quản lý doanh nghiệp (UC-22) ============================

@Composable
private fun BusinessesScreen(vm: AdminViewModel, onBack: () -> Unit) {
    val list by vm.businesses.collectAsStateWithLifecycle()
    val businessesLoading by vm.businessesLoading.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<BusinessStatus?>(BusinessStatus.PENDING) }
    var rejecting by remember { mutableStateOf<AdminBusiness?>(null) }
    var revoking by remember { mutableStateOf<AdminBusiness?>(null) }
    var deleting by remember { mutableStateOf<AdminBusiness?>(null) }
    val q = query.trim()
    val shown = list.filter {
        (filter == null || it.status == filter) &&
            (q.isBlank() || it.name.contains(q, true) || it.ownerName.contains(q, true) || it.ownerContact.contains(q, true))
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                BackCircleButton(onBack, Modifier.size(48.dp))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("Tổng quan › Doanh nghiệp", fontSize = 15.sp, color = InkSecondary)
                    Text("Quản lý doanh nghiệp", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
            }
        }
        item {
            SearchField(query, { query = it }, "Tìm theo tên doanh nghiệp, chủ tài khoản...", Modifier.fillMaxWidth().padding(horizontal = 16.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(BusinessStatus.entries) { st ->
                    val label = when (st) { BusinessStatus.PENDING -> "Chờ duyệt"; BusinessStatus.APPROVED -> "Đã xác minh"; BusinessStatus.REJECTED -> "Bị từ chối" }
                    ChipPill("$label (${list.count { it.status == st }})", filter == st) { filter = st }
                }
                item { ChipPill("Tất cả (${list.size})", filter == null) { filter = null } }
            }
        }
        if (businessesLoading) adminSkeleton()
        else if (shown.isEmpty()) item { EmptyHint("Không có doanh nghiệp nào") }
        items(if (businessesLoading) emptyList() else shown, key = { "biz_" + it.ownerId }) { b ->
            Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                BusinessManageCard(
                    b,
                    onApprove = { vm.reviewBusiness(b.ownerId, true) },
                    onReject = { rejecting = b },
                    onRevoke = { revoking = b },
                    onDelete = { deleting = b },
                )
            }
        }
    }
    rejecting?.let { b ->
        RejectDialog("Từ chối \"${b.name}\"", { rejecting = null }) { reason -> rejecting = null; vm.reviewBusiness(b.ownerId, false, reason) }
    }
    revoking?.let { b ->
        RejectDialog("Thu hồi xác minh \"${b.name}\"", { revoking = null }) { reason -> revoking = null; vm.revokeBusiness(b, reason) }
    }
    deleting?.let { b ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = CardBg,
            title = { Text("Xoá hồ sơ \"${b.name}\"?") },
            text = { Text("Chủ tài khoản sẽ phải đăng ký lại từ đầu. Các quán đã được duyệt trước đó vẫn giữ nguyên.") },
            confirmButton = { TextButton(onClick = { deleting = null; vm.deleteBusiness(b) }) { Text("Xoá", color = Danger) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Hủy", color = InkSecondary) } },
        )
    }
}

@Composable
private fun BusinessManageCard(b: AdminBusiness, onApprove: () -> Unit, onReject: () -> Unit, onRevoke: () -> Unit, onDelete: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Panel(Modifier.fillMaxWidth()) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(BrickRedSoft), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_store), null, tint = BrickRed, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(b.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(b.type.label, fontSize = 14.sp, color = InkSecondary)
                }
                when (b.status) {
                    BusinessStatus.PENDING -> Pill("Chờ duyệt", AmberSoft, Amber)
                    BusinessStatus.APPROVED -> Pill("Đã xác minh", SuccessGreenSoft, SuccessGreen)
                    BusinessStatus.REJECTED -> Pill("Bị từ chối", DangerSoft, Danger)
                }
                Box {
                    Icon(
                        painterResource(R.drawable.ic_more_vert), "Tuỳ chọn", tint = InkSecondary,
                        modifier = Modifier.padding(start = 4.dp).size(32.dp).clip(CircleShape).clickable { menu = true }.padding(4.dp),
                    )
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Xoá hồ sơ doanh nghiệp", color = Danger) }, onClick = { menu = false; onDelete() })
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Chủ tài khoản: ${b.ownerName}" + (b.ownerContact.takeIf { it.isNotBlank() }?.let { " · $it" } ?: ""), fontSize = 14.sp, color = Ink)
            Text(
                "Gửi ${b.createdAt ?: "—"}" + (b.reviewedAt?.let { " · xử lý $it" } ?: "") +
                    " · ${b.suggestionCount} đề xuất (${b.approvedSuggestionCount} đã duyệt)",
                fontSize = 13.sp, color = InkTertiary,
            )
            if (b.status == BusinessStatus.REJECTED && !b.rejectReason.isNullOrBlank()) {
                Text(
                    "Lý do: ${b.rejectReason}", fontSize = 13.sp, color = Danger,
                    modifier = Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(DangerSoft).padding(10.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                when (b.status) {
                    BusinessStatus.PENDING -> {
                        OutlinedButton(onClick = onReject, modifier = Modifier.weight(1f).height(46.dp), border = BorderStroke(1.5.dp, Danger), shape = RoundedCornerShape(14.dp)) {
                            Text("Từ chối", color = Danger, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = onApprove, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) {
                            Text("Xác minh", fontWeight = FontWeight.Bold)
                        }
                    }
                    BusinessStatus.APPROVED -> OutlinedButton(
                        onClick = onRevoke, modifier = Modifier.fillMaxWidth().height(46.dp), border = BorderStroke(1.5.dp, Danger), shape = RoundedCornerShape(14.dp),
                    ) { Text("Thu hồi xác minh", color = Danger, fontWeight = FontWeight.Bold) }
                    BusinessStatus.REJECTED -> Button(
                        onClick = onApprove, modifier = Modifier.fillMaxWidth().height(46.dp), shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    ) { Text("Xác minh lại", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}


@Composable
private fun RegionRow(r: AdminRegion, onOpen: () -> Unit, onInit: () -> Unit, onHidden: (Boolean) -> Unit, onSync: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    Panel(Modifier.fillMaxWidth().clickable(onClick = onOpen), padding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(if (r.exists && !r.hidden) SuccessGreenSoft else SandDark),
                contentAlignment = Alignment.Center,
            ) { Icon(painterResource(R.drawable.ic_bowl), null, tint = if (r.exists && !r.hidden) SuccessGreen else InkTertiary, modifier = Modifier.size(28.dp)) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(r.name, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (r.exists) "${r.dishCount} món · ${r.placeCount} quán" else "Chưa có dữ liệu – bấm để khởi tạo",
                    fontSize = 14.sp, color = InkSecondary,
                )
            }
            when {
                !r.exists -> Pill("Chưa khởi tạo", SandDark, InkSecondary)
                r.hidden -> Pill("Đã ẩn", DangerSoft, Danger)
                else -> Pill("Đang hiện", SuccessGreenSoft, SuccessGreen)
            }
            Box {
                Icon(
                    painterResource(R.drawable.ic_more_vert), "Tuỳ chọn", tint = InkSecondary,
                    modifier = Modifier.padding(start = 4.dp).size(32.dp).clip(CircleShape).clickable { menu = true }.padding(4.dp),
                )
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    if (!r.exists) {
                        DropdownMenuItem(text = { Text("Khởi tạo vùng") }, onClick = { menu = false; onInit() })
                    } else {
                        DropdownMenuItem(text = { Text("Xem món & quán") }, onClick = { menu = false; onOpen() })
                        DropdownMenuItem(
                            text = { Text(if (r.hidden) "Hiện lại cho người dùng" else "Ẩn khỏi app", color = if (r.hidden) SuccessGreen else Danger) },
                            onClick = { menu = false; onHidden(!r.hidden) },
                        )
                        DropdownMenuItem(text = { Text("Đồng bộ số món / quán") }, onClick = { menu = false; onSync() })
                    }
                }
            }
        }
    }
}


/**
 * Ô "Món chính" dùng chung trong Admin, giống bên người dùng: tự nhập tên món;
 * gõ trùng món có sẵn của vùng thì dùng món đó, không trùng thì tạo món mới khi lưu / duyệt.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DishInput(text: String, dishes: List<AdminDish>, label: String = "Món chính *", onChange: (String) -> Unit) {
    val match = dishes.firstOrNull { it.name.trim().equals(text.trim(), true) }
    OutlinedTextField(
        text, onChange,
        label = { Text(label) },
        placeholder = { Text("Vd. Bò nướng lá lốt") },
        supportingText = {
            Text(
                when {
                    text.isBlank() -> "Nhập tên món quán bán chính"
                    match != null -> "✓ Trùng món có sẵn của vùng"
                    else -> "Món mới – sẽ được thêm vào danh mục của vùng"
                },
            )
        },
        singleLine = true, modifier = Modifier.fillMaxWidth(),
    )
    val q = text.trim()
    val hints = if (q.isEmpty() || match != null) emptyList() else dishes.filter { it.name.contains(q, true) }.take(6)
    if (hints.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            hints.forEach { d ->
                Box(
                    Modifier.clip(RoundedCornerShape(50)).background(CardBg).border(1.dp, FieldBorder, RoundedCornerShape(50))
                        .clickable { onChange(d.name) }.padding(horizontal = 12.dp, vertical = 7.dp),
                ) { Text(d.name, fontSize = 13.sp, color = Ink) }
            }
        }
    }
}

/** "Món của quán" trong Chi tiết quán của Admin: danh sách món + thêm / sửa / bỏ. */
@Composable
private fun PlaceMenuSection(vm: AdminViewModel, placeId: String, regionId: String, menu: List<AdminMenuItem>) {
    var editing by remember { mutableStateOf<AdminMenuItem?>(null) }
    var adding by remember { mutableStateOf(false) }
    var removing by remember { mutableStateOf<AdminMenuItem?>(null) }
    Panel(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Món của quán (${menu.size})", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Sửa ở đây chỉ áp dụng cho quán này, không ảnh hưởng quán khác.", fontSize = 12.sp, color = InkTertiary)
            menu.forEach { m ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { editing = m }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Thumb(m.photos.firstOrNull(), FoodArtType.BUN_BO, 56.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(m.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            listOfNotNull(
                                m.specialtyName.takeIf { !it.equals(m.name, true) }?.let { "Đặc sản: $it" },
                                m.price?.let { money(it) } ?: "Chưa có giá",
                                "${m.photos.size} ảnh",
                            ).joinToString(" · "),
                            fontSize = 13.sp, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(painterResource(R.drawable.ic_chevron_right), null, tint = InkTertiary)
                }
                HorizontalDivider(color = DividerColor)
            }
            OutlinedButton(
                onClick = { adding = true }, modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.5.dp, BrickRed), shape = RoundedCornerShape(12.dp),
            ) { Text("+ Thêm món cho quán", color = BrickRed, fontWeight = FontWeight.Bold) }
        }
    }
    editing?.let { m ->
        MenuItemDialog(
            vm, regionId, m, isNew = false,
            onDismiss = { editing = null },
            onRemove = { editing = null; removing = m },
        ) { _, item -> editing = null; vm.saveMenuItem(placeId, item) }
    }
    if (adding) {
        MenuItemDialog(
            vm, regionId, AdminMenuItem(dishId = "", specialtyName = "", name = ""), isNew = true,
            onDismiss = { adding = false },
            onRemove = {},
        ) { specialty, item -> adding = false; vm.addMenuItem(placeId, regionId, specialty, item) }
    }
    removing?.let { m ->
        AlertDialog(
            onDismissRequest = { removing = null },
            containerColor = CardBg,
            title = { Text("Bỏ \"${m.name}\" khỏi quán?") },
            text = { Text("Món, giá và ảnh món của quán này sẽ bị xoá khỏi thực đơn. Đặc sản chung vẫn còn.") },
            confirmButton = { TextButton(onClick = { removing = null; vm.removeMenuItem(placeId, m) }) { Text("Bỏ món", color = Danger) } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Hủy", color = InkSecondary) } },
        )
    }
}

/** Sửa / thêm một món của quán: đặc sản (khi thêm), tên tại quán, giá, ảnh 0–5, mô tả, thời điểm, mẹo. */
@Composable
private fun MenuItemDialog(
    vm: AdminViewModel,
    regionId: String,
    initial: AdminMenuItem,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onRemove: () -> Unit,
    onSave: (specialty: String, item: AdminMenuItem) -> Unit,
) {
    val regionDishes by remember(regionId) { vm.dishesOf(regionId) }.collectAsState(initial = emptyList())
    var specialty by remember { mutableStateOf(initial.specialtyName) }
    var name by remember { mutableStateOf(initial.name) }
    var price by remember { mutableStateOf(initial.price?.toString().orEmpty()) }
    var photos by remember { mutableStateOf(initial.photos) }
    var desc by remember { mutableStateOf(initial.description.orEmpty()) }
    var bestTime by remember { mutableStateOf(initial.bestTime.orEmpty()) }
    var tips by remember { mutableStateOf(initial.tips.joinToString("\n")) }
    var uploading by remember { mutableStateOf(false) }
    val pick = rememberPhotoPicker(vm, { 5 - photos.size }, { uploading = it }) { photos = photos + it }
    val priceValue = price.filter(Char::isDigit).toLongOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBg,
        title = { Text(if (isNew) "Thêm món cho quán" else "Sửa món của quán") },
        text = {
            Column(
                Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (isNew) {
                    DishInput(specialty, regionDishes, label = "Đặc sản *") { v -> if (name.isBlank() || name == specialty) name = v; specialty = v }
                } else {
                    Text("Đặc sản: ${initial.specialtyName}", fontSize = 13.sp, color = InkSecondary)
                }
                com.example.foodmapvn.ui.components.PhotoStrip("Ảnh món của quán", photos, 0, 5, uploading, pick, { url -> photos = photos - url }, size = 72)
                OutlinedTextField(name, { name = it }, label = { Text("Tên món tại quán") }, singleLine = true)
                OutlinedTextField(
                    price, { price = it.filter(Char::isDigit).take(9) }, label = { Text("Giá tại quán (đ)") }, singleLine = true,
                    supportingText = { Text(priceValue?.let { money(it) } ?: "Để trống nếu chưa có giá") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                )
                OutlinedTextField(desc, { desc = it.take(1000) }, label = { Text("Mô tả") }, minLines = 2)
                OutlinedTextField(bestTime, { bestTime = it }, label = { Text("Thời điểm ăn ngon") }, singleLine = true)
                OutlinedTextField(tips, { tips = it }, label = { Text("Mẹo ăn (mỗi dòng một mẹo)") }, minLines = 2)
                if (!isNew) {
                    TextButton(onClick = onRemove) { Text("Bỏ món này khỏi quán", color = Danger) }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        specialty.trim(),
                        initial.copy(
                            name = name.trim().ifBlank { specialty.trim() },
                            price = priceValue,
                            photos = photos,
                            description = desc.trim().ifBlank { null },
                            bestTime = bestTime.trim().ifBlank { null },
                            tips = tips.lines().map { it.trim() }.filter { it.isNotEmpty() },
                        ),
                    )
                },
                enabled = !uploading && (if (isNew) specialty.isNotBlank() else name.isNotBlank()),
            ) { Text("Lưu", color = BrickRed) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy", color = InkSecondary) } },
    )
}

/** Dải ảnh đề xuất (Admin xem trước khi duyệt). */
@Composable
private fun SuggestionPhotoRow(photos: List<String>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(photos) { url ->
            SkeletonAsyncImage(
                model = url, contentDescription = null,
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                modifier = Modifier.size(132.dp).clip(RoundedCornerShape(16.dp)).background(SandDark),
            )
        }
    }
}
