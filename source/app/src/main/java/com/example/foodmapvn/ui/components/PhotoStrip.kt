package com.example.foodmapvn.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.foodmapvn.R
import com.example.foodmapvn.ui.theme.BrickRed
import com.example.foodmapvn.ui.theme.FieldBorder
import com.example.foodmapvn.ui.theme.Ink
import com.example.foodmapvn.ui.theme.InkTertiary
import com.example.foodmapvn.ui.theme.SandDark

/**
 * Dải ảnh có nút ✕ từng ảnh và ô "+ Thêm ảnh" (ẩn khi đủ [max]). Dùng cho ảnh món / ảnh quán,
 * cả Admin và chủ quán. Ảnh đầu tiên là ảnh đại diện.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotoStrip(
    title: String,
    photos: List<String>,
    min: Int,
    max: Int,
    uploading: Boolean,
    onAddClick: () -> Unit,
    onRemove: (String) -> Unit,
    size: Int = 96,
) {
    Column {
        Text(
            "$title * (${photos.size}/$max)",
            fontWeight = FontWeight.Bold, color = Ink, fontSize = 15.sp,
        )
        Text(
            if (photos.size < min) "Bắt buộc ít nhất $min ảnh, tối đa $max ảnh" else "Ảnh đầu tiên là ảnh đại diện · tối đa $max ảnh",
            fontSize = 12.sp, color = if (photos.size < min) BrickRed else InkTertiary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            photos.forEachIndexed { i, url ->
                Box(Modifier.size(size.dp).clip(RoundedCornerShape(12.dp)).background(SandDark)) {
                    AsyncImage(url, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    if (i == 0) {
                        Text(
                            "Đại diện", color = Color.White, fontSize = 10.sp,
                            modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)
                                .clip(RoundedCornerShape(6.dp)).background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Box(
                        Modifier.align(Alignment.TopEnd).padding(4.dp).size(26.dp).clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.55f)).clickable(enabled = !uploading) { onRemove(url) },
                        contentAlignment = Alignment.Center,
                    ) { Icon(painterResource(R.drawable.ic_close), "Bỏ ảnh", tint = Color.White, modifier = Modifier.size(16.dp)) }
                }
            }
            if (photos.size < max) {
                Box(
                    Modifier.size(size.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, FieldBorder, RoundedCornerShape(12.dp))
                        .clickable(enabled = !uploading, onClick = onAddClick),
                    contentAlignment = Alignment.Center,
                ) {
                    if (uploading) CircularProgressIndicator(Modifier.size(26.dp), strokeWidth = 2.dp)
                    else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painterResource(R.drawable.ic_add), null, tint = Ink)
                        Text("Thêm ảnh", fontSize = 12.sp, color = Ink)
                    }
                }
            }
        }
    }
}
