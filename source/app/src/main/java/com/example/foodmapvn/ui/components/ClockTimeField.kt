package com.example.foodmapvn.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.foodmapvn.R

/** Ô giờ: bấm mở đồng hồ chọn giờ (TimePickerDialog 24h), trả về "HH:mm"; nút ✕ để xoá. */
@Composable
fun ClockTimeField(label: String, value: String, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val parts = value.split(":")
    val h = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 7
    val m = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
    Box(modifier) {
        OutlinedTextField(
            value = value, onValueChange = {}, readOnly = true,
            label = { Text(label) }, placeholder = { Text("--:--") },
            trailingIcon = {
                if (value.isNotEmpty()) {
                    Icon(painterResource(R.drawable.ic_close), "Xoá giờ", modifier = Modifier.clickable { onPick("") })
                }
            },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        // Lớp phủ để bấm cả ô (trừ nút xoá) là mở đồng hồ
        Box(
            Modifier
                .matchParentSize()
                .padding(end = if (value.isNotEmpty()) 48.dp else 0.dp)
                .clickable {
                    android.app.TimePickerDialog(context, { _, hour, minute -> onPick("%02d:%02d".format(hour, minute)) }, h, m, true).show()
                },
        )
    }
}
