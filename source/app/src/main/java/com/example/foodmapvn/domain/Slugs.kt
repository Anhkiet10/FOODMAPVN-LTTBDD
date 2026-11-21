package com.example.foodmapvn.domain

import java.text.Normalizer

/** "Bò nướng Lạc Cảnh" -> "bo-nuong-lac-canh": chữ thường, không dấu, gạch nối (quy ước id của đặc tả). */
object Slugs {
    fun of(text: String): String =
        Normalizer.normalize(text.trim().lowercase().replace("đ", "d"), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "mon-moi" }
}
