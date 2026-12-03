package com.example.foodmapvn.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.SubcomposeAsyncImage
import com.example.foodmapvn.data.model.FoodArtType

/**
 * Ảnh món/quán: có imageUrl (Cloudinary) thì tải ảnh thật bằng Coil,
 * chưa có thì vẽ ảnh minh hoạ FoodArt (cũng dùng làm ảnh lỗi).
 * Trong lúc ảnh đang tải hiện khung skeleton lấp lánh.
 */
@Composable
fun FoodImage(
    imageUrl: String?,
    fallbackArt: FoodArtType,
    modifier: Modifier = Modifier,
) {
    if (imageUrl.isNullOrBlank()) {
        FoodArt(fallbackArt, modifier)
    } else {
        SubcomposeAsyncImage(
            model = imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            loading = { SkeletonBox(Modifier.fillMaxSize(), RectangleShape) },
            error = { FoodArt(fallbackArt, Modifier) },
            modifier = modifier,
        )
    }
}

/**
 * Ảnh tải từ mạng (ảnh đánh giá, ảnh đại diện, ảnh quán...): trong lúc tải hiện khung skeleton lấp lánh.
 * Dùng thay cho AsyncImage của Coil, cùng tham số chính.
 */
@Composable
fun SkeletonAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        loading = { SkeletonBox(Modifier.fillMaxSize(), RectangleShape) },
        modifier = modifier,
    )
}
