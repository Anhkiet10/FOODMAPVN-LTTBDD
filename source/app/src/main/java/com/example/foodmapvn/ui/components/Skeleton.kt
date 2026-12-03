package com.example.foodmapvn.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Skeleton Animation: khung xám có dải sáng chạy ngang, hiện trong lúc chờ dữ liệu
 * thay cho vòng xoay, để người dùng thấy trước bố cục màn hình sắp hiện.
 * Chỉ dùng Compose có sẵn, không thêm thư viện.
 */

private val SkeletonBase = Color(0xFFEFE9E3)
private val SkeletonHighlight = Color(0xFFFAF7F4)

/**
 * Tô nền skeleton có hiệu ứng lấp lánh (shimmer).
 * Giá trị chạy của animation chỉ được đọc trong pha vẽ nên không làm recompose mỗi khung hình.
 */
fun Modifier.shimmer(shape: Shape = RoundedCornerShape(8.dp)): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerProgress",
    )
    this
        .clip(shape)
        .drawBehind {
            val band = size.width.coerceAtLeast(240f) * 0.6f
            val start = -band + (size.width + band) * progress.value
            drawRect(SkeletonBase)
            drawRect(
                Brush.horizontalGradient(
                    colors = listOf(SkeletonBase, SkeletonHighlight, SkeletonBase),
                    startX = start,
                    endX = start + band,
                ),
            )
        }
}

/** Một khối skeleton bất kỳ (ảnh, nút, chip...). */
@Composable
fun SkeletonBox(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(8.dp)) {
    Box(modifier.shimmer(shape))
}

/** Một dòng chữ giả; [fraction] là tỉ lệ chiều rộng so với chỗ chứa. */
@Composable
fun SkeletonLine(fraction: Float = 1f, height: Dp = 14.dp, modifier: Modifier = Modifier) {
    SkeletonBox(modifier.fillMaxWidth(fraction).height(height), RoundedCornerShape(6.dp))
}

/** Hình tròn giả (ảnh đại diện, icon). */
@Composable
fun SkeletonCircle(size: Dp, modifier: Modifier = Modifier) {
    SkeletonBox(modifier.size(size), CircleShape)
}

/** Một dòng danh sách: ảnh nhỏ bên trái + 2–3 dòng chữ. */
@Composable
fun SkeletonListItem(
    modifier: Modifier = Modifier,
    thumbnailSize: Dp = 56.dp,
    circleThumbnail: Boolean = false,
    lines: Int = 2,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (circleThumbnail) SkeletonCircle(thumbnailSize)
        else SkeletonBox(Modifier.size(thumbnailSize), RoundedCornerShape(10.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonLine(0.7f, 16.dp)
            SkeletonLine(0.45f, 12.dp)
            if (lines >= 3) SkeletonLine(0.85f, 12.dp)
        }
    }
}

/** Thẻ lớn có ảnh (thẻ món ở Khám phá, thẻ quán). */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier, imageHeight: Dp = 150.dp) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkeletonBox(Modifier.fillMaxWidth().height(imageHeight), RoundedCornerShape(12.dp))
        Spacer(Modifier.height(2.dp))
        SkeletonLine(0.6f, 18.dp)
        SkeletonLine(0.4f, 12.dp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonLine(0.35f, 22.dp)
            Spacer(Modifier.weight(1f))
            SkeletonBox(Modifier.width(96.dp).height(36.dp), RoundedCornerShape(18.dp))
        }
    }
}

/** Màn chi tiết (món, quán): ảnh lớn + tiêu đề + các dòng thông tin + vài dòng danh sách. */
@Composable
fun SkeletonDetail(modifier: Modifier = Modifier, heroHeight: Dp = 240.dp, listItems: Int = 3) {
    Column(modifier.fillMaxSize().semantics { contentDescription = "Đang tải" }) {
        SkeletonBox(Modifier.fillMaxWidth().height(heroHeight), RoundedCornerShape(0.dp))
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SkeletonLine(0.65f, 24.dp)
            SkeletonLine(0.4f, 14.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { SkeletonBox(Modifier.width(84.dp).height(30.dp), RoundedCornerShape(15.dp)) }
            }
            Spacer(Modifier.height(4.dp))
            SkeletonLine(1f, 12.dp)
            SkeletonLine(0.9f, 12.dp)
            SkeletonLine(0.75f, 12.dp)
            Spacer(Modifier.height(8.dp))
            SkeletonLine(0.35f, 18.dp)
            repeat(listItems) { SkeletonListItem(Modifier.padding(top = 6.dp)) }
        }
    }
}

/** Danh sách skeleton không cuộn, dùng khi màn không phải LazyColumn. */
@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    count: Int = 6,
    item: @Composable () -> Unit = { SkeletonListItem() },
) {
    Column(
        modifier.fillMaxWidth().semantics { contentDescription = "Đang tải" },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        repeat(count) { item() }
    }
}

/** Chèn [count] dòng skeleton vào LazyColumn đang có. */
fun LazyListScope.skeletonItems(
    count: Int = 6,
    modifier: Modifier = Modifier,
    item: @Composable () -> Unit = { SkeletonListItem() },
) {
    items(count, key = { "skeleton_$it" }, contentType = { "skeleton" }) {
        Box(modifier.semantics { contentDescription = "Đang tải" }) { item() }
    }
}

/** Màn hồ sơ: ảnh đại diện + tên + hàng số liệu + các dòng menu. */
@Composable
fun SkeletonProfile(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(16.dp).semantics { contentDescription = "Đang tải" },
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkeletonCircle(72.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SkeletonLine(0.6f, 20.dp)
                SkeletonLine(0.4f, 12.dp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) { SkeletonBox(Modifier.weight(1f).height(64.dp), RoundedCornerShape(12.dp)) }
        }
        Spacer(Modifier.height(4.dp))
        repeat(5) { SkeletonListItem(thumbnailSize = 36.dp, lines = 2) }
    }
}

/** Biểu mẫu (sửa hồ sơ, đăng ký doanh nghiệp): [fields] ô nhập giả, có thể kèm ảnh đại diện ở trên. */
@Composable
fun SkeletonForm(modifier: Modifier = Modifier, fields: Int = 4, withAvatar: Boolean = false) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).semantics { contentDescription = "Đang tải" },
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (withAvatar) {
            SkeletonCircle(96.dp)
            Spacer(Modifier.height(4.dp))
        }
        repeat(fields) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SkeletonLine(0.3f, 12.dp)
                SkeletonBox(Modifier.fillMaxWidth().height(52.dp), RoundedCornerShape(12.dp))
            }
        }
        Spacer(Modifier.height(4.dp))
        SkeletonBox(Modifier.fillMaxWidth().height(50.dp), RoundedCornerShape(25.dp))
    }
}
