package com.xiutai.pokequiz.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = EmberInk,
    secondary = MossTint,
    tertiary = AmberGlow,
    background = Cloud,
    surface = DawnMist
)

@Composable
fun PokeQuizTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}