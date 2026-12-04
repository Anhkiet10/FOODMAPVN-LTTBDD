package com.example.foodmapvn.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodmapvn.data.model.FoodArtType

/** Một ảnh trong dải vuốt: [caption] (vd. "Ảnh quán", tên món) hiện ở góc dưới trái. */
data class PagerPhoto(val url: String, val caption: String? = null)

/**
 * Dải ảnh vuốt ngang (quán + món, hoặc nhiều ảnh của một món).
 * - 0 ảnh: hình minh hoạ [fallbackArt]; 1 ảnh: ảnh tĩnh, không chấm.
 * - Nhiều ảnh: vuốt qua lại, chấm trang ở giữa dưới (≤ 10 ảnh), bộ đếm "2/7" ở góc dưới phải.
 * Bấm vào ảnh -> [onClick] (nếu có); vuốt không kích hoạt bấm.
 */
@Composable
fun PhotoPager(
    photos: List<PagerPhoto>,
    fallbackArt: FoodArtType,
    modifier: Modifier = Modifier,
    showCounter: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val click = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    if (photos.size <= 1) {
        Box(modifier) {
            FoodImage(photos.firstOrNull()?.url, fallbackArt, Modifier.fillMaxSize().then(click))
            photos.firstOrNull()?.caption?.let { Caption(it, Modifier.align(Alignment.BottomStart)) }
        }
        return
    }
    val state = rememberPagerState { photos.size }
    Box(modifier) {
        HorizontalPager(state = state, modifier = Modifier.fillMaxSize(), key = { i -> "$i-${photos[i].url}" }) { i ->
            FoodImage(photos[i].url, fallbackArt, Modifier.fillMaxSize().then(click))
        }
        val current = photos.getOrNull(state.currentPage)
        current?.caption?.let { Caption(it, Modifier.align(Alignment.BottomStart)) }
        if (photos.size <= 10) {
            PagerDots(
                count = photos.size,
                selected = state.currentPage,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
            )
        }
        if (showCounter) {
            Text(
                "${state.currentPage + 1}/${photos.size}",
                color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
private fun Caption(text: String, modifier: Modifier) {
    Text(
        text,
        color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .padding(8.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}
