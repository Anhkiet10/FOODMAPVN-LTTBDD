package com.example.foodmapvn.ui.notification

import com.example.foodmapvn.ui.components.SkeletonListItem
import com.example.foodmapvn.ui.components.SkeletonList
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.example.foodmapvn.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodmapvn.data.model.NotificationItem
import com.example.foodmapvn.data.model.NotificationType
import com.example.foodmapvn.data.repository.NotificationRepository
import com.example.foodmapvn.ui.components.ScreenHeader
import com.example.foodmapvn.ui.theme.BrickRed
import com.example.foodmapvn.ui.theme.BrickRedSoft
import com.example.foodmapvn.ui.theme.Ink
import com.example.foodmapvn.ui.theme.InkSecondary
import com.example.foodmapvn.ui.theme.InkTertiary
import com.example.foodmapvn.ui.theme.SandDark
import com.example.foodmapvn.ui.theme.SuccessGreen
import com.example.foodmapvn.ui.theme.Amber
import kotlinx.coroutines.launch

/** UC-16: danh sách thông báo + đánh dấu đã đọc (từng cái hoặc tất cả). */
@Composable
fun NotificationsRoute(
    repository: NotificationRepository,
    onBack: () -> Unit,
    onPlaceClick: (placeId: String) -> Unit,
    /** Đề xuất bị từ chối -> mở "Đề xuất của tôi" để xem lý do. */
    onSuggestionClick: () -> Unit = {},
    /** Thông báo về quán của chủ quán -> mở "Quán của tôi". */
    onMyPlacesClick: () -> Unit = {},
) {
    val flow = remember(repository) { repository.getNotifications() }
    // null = đang tải lần đầu (hiện skeleton)
    val loaded by flow.collectAsState<List<NotificationItem>, List<NotificationItem>?>(initial = null)
    val items = loaded.orEmpty()
    val scope = rememberCoroutineScope()
    val unread = items.count { !it.read }

    Scaffold(containerColor = Color.White) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            ScreenHeader("Thông báo", onBack) {
                if (unread > 0) {
                    TextButton(onClick = { scope.launch { repository.markAllRead() } }) {
                        Text("Đọc tất cả", color = BrickRed, fontSize = 13.sp)
                    }
                }
            }
            if (loaded == null) {
                SkeletonList(Modifier.padding(16.dp), count = 6) { SkeletonListItem(thumbnailSize = 40.dp, circleThumbnail = true) }
            } else if (items.isEmpty()) {
                Text(
                    "Chưa có thông báo nào", color = InkTertiary, fontSize = 14.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                )
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(items, key = { it.id }) { n ->
                    NotificationRow(n) {
                        if (!n.read) scope.launch { repository.markRead(n.id) }
                        // Đề xuất được duyệt: mở thẳng quán mới tạo
                        when {
                            n.type == NotificationType.SUGGESTION_APPROVED && !n.refId.isNullOrBlank() -> onPlaceClick(n.refId)
                            n.type == NotificationType.SUGGESTION_REJECTED -> onSuggestionClick()
                            n.type == NotificationType.PRICE_WARNING && !n.refId.isNullOrBlank() -> onPlaceClick(n.refId)
                            n.type == NotificationType.DISH_APPROVED && !n.refId.isNullOrBlank() -> onPlaceClick(n.refId)
                            n.type == NotificationType.PLACE_REOPENED && !n.refId.isNullOrBlank() -> onPlaceClick(n.refId)
                            // Admin sửa thông tin / món / ảnh -> mở quán xem thay đổi; quán bị xoá -> "Quán của tôi"
                            n.type == NotificationType.PLACE_UPDATED && !n.refId.isNullOrBlank() -> onPlaceClick(n.refId)
                            n.type == NotificationType.PLACE_DELETED -> onMyPlacesClick()
                            // Quán bị tạm ngưng / đóng / cảnh cáo, kháng cáo bị từ chối -> "Quán của tôi" để xem lý do và kháng cáo
                            n.type in setOf(
                                NotificationType.PLACE_SUSPENDED, NotificationType.PLACE_CLOSED,
                                NotificationType.PLACE_WARNED, NotificationType.APPEAL_REJECTED, NotificationType.DISH_REJECTED,
                                NotificationType.BUSINESS_APPROVED, NotificationType.BUSINESS_REVOKED,
                            ) -> onMyPlacesClick()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(n: NotificationItem, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .background(if (n.read) Color.White else BrickRedSoft)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(if (n.read) SandDark else Color.White),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(n.type.icon()), contentDescription = null, tint = n.type.tint(), modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(n.title, fontSize = 14.sp, fontWeight = if (n.read) FontWeight.Normal else FontWeight.Bold, color = Ink)
            if (!n.body.isNullOrBlank()) Text(n.body, fontSize = 13.sp, color = InkSecondary)
            if (n.createdAt != null) Text(n.createdAt, fontSize = 11.sp, color = InkTertiary, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

private fun NotificationType.icon(): Int = when (this) {
    NotificationType.SUGGESTION_APPROVED -> R.drawable.ic_check
    NotificationType.SUGGESTION_REJECTED -> R.drawable.ic_close
    NotificationType.BADGE -> R.drawable.ic_verified
    NotificationType.HELPFUL -> R.drawable.ic_star
    NotificationType.PRICE_WARNING -> R.drawable.ic_flag
    NotificationType.DISH_APPROVED -> R.drawable.ic_check
    NotificationType.DISH_REJECTED -> R.drawable.ic_close
    NotificationType.PLACE_SUSPENDED, NotificationType.PLACE_CLOSED, NotificationType.PLACE_WARNED -> R.drawable.ic_flag
    NotificationType.PLACE_REOPENED -> R.drawable.ic_check
    NotificationType.APPEAL_REJECTED -> R.drawable.ic_close
    NotificationType.PLACE_UPDATED -> R.drawable.ic_store
    NotificationType.PLACE_DELETED -> R.drawable.ic_close
    NotificationType.BUSINESS_APPROVED -> R.drawable.ic_verified
    NotificationType.BUSINESS_REJECTED, NotificationType.BUSINESS_REVOKED -> R.drawable.ic_close
}

private fun NotificationType.tint(): Color = when (this) {
    NotificationType.SUGGESTION_APPROVED, NotificationType.BADGE, NotificationType.DISH_APPROVED, NotificationType.PLACE_REOPENED -> SuccessGreen
    NotificationType.SUGGESTION_REJECTED, NotificationType.PRICE_WARNING, NotificationType.DISH_REJECTED,
    NotificationType.PLACE_SUSPENDED, NotificationType.PLACE_CLOSED, NotificationType.APPEAL_REJECTED -> BrickRed
    NotificationType.PLACE_WARNED, NotificationType.PLACE_UPDATED -> Amber
    NotificationType.PLACE_DELETED -> BrickRed
    NotificationType.BUSINESS_APPROVED -> SuccessGreen
    NotificationType.BUSINESS_REJECTED, NotificationType.BUSINESS_REVOKED -> BrickRed
    NotificationType.HELPFUL -> Amber
}
