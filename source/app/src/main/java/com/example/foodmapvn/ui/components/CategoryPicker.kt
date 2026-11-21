package com.example.foodmapvn.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodmapvn.data.model.FoodCategory
import com.example.foodmapvn.ui.theme.BrickRed
import com.example.foodmapvn.ui.theme.FieldBorder
import com.example.foodmapvn.ui.theme.Ink
import com.example.foodmapvn.ui.theme.InkSecondary
import com.example.foodmapvn.ui.theme.InkTertiary

// Cùng màu với ghim trên bản đồ (ui/map/PlaceLayers.kt)
private val PinIcon = Color(0xFF3A2A20)
private val PinRingNew = Color(0xFFD6D1CB)   // quán mới, chưa có đánh giá
private val MapBg = Color(0xFFEFEDE6)

/** Ghim quán y như trên bản đồ: vòng trắng viền màu uy tín, icon loại món ở giữa. */
@Composable
fun CategoryPin(category: FoodCategory, ring: Color = PinRingNew, size: Int = 44) {
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(Color.White).border((size / 12f).dp, ring, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(category.iconRes), category.label, tint = PinIcon, modifier = Modifier.size((size * 0.5f).dp))
    }
}

/**
 * Chọn loại món của quán (quyết định icon ghim trên bản đồ) + ô xem trước ghim.
 * Dùng chung cho người dùng (Đề xuất quán) và Admin (Thêm / sửa quán, sửa đề xuất).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPicker(selected: FoodCategory?, onSelect: (FoodCategory) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        // Xem trước: ghim đặt trên nền bản đồ
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MapBg).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected != null) CategoryPin(selected) else {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White).border(3.dp, PinRingNew, CircleShape),
                    contentAlignment = Alignment.Center,
                ) { Text("?", color = InkTertiary, fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("Xem trước trên bản đồ", fontSize = 12.sp, color = InkSecondary)
                Text(selected?.label ?: "Chưa chọn loại món", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Ink)
            }
        }
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FoodCategory.entries.forEach { c ->
                val on = c == selected
                Row(
                    Modifier.clip(RoundedCornerShape(50))
                        .background(if (on) BrickRed else Color.White)
                        .border(1.dp, if (on) BrickRed else FieldBorder, RoundedCornerShape(50))
                        .clickable { onSelect(c) }
                        .padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(c.iconRes), null, tint = if (on) Color.White else PinIcon, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(c.label, color = if (on) Color.White else Ink, fontSize = 13.sp)
                }
            }
        }
    }
}
