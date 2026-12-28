package com.intecshop.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ShopColors = lightColorScheme(
    primary = Color(0xFF12325A),
    onPrimary = Color.White,
    secondary = Color(0xFF3598DB),
    onSecondary = Color.White,
    background = Color(0xFFF7F9FC),
    surface = Color.White,
    error = Color(0xFFB3261E)
)

@Composable
fun IntecShopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShopColors,
        typography = Typography(),
        content = content
    )
}
