package com.xiutai.pokequiz.core.ui

import androidx.compose.ui.graphics.Color
import com.xiutai.pokequiz.core.common.AppConstants

object PokemonColorMapper {
    private val colorMap = mapOf(
        "black" to Color(0xFF31363F),
        "blue" to Color(0xFFCFE7FF),
        "brown" to Color(0xFFD8B08C),
        "gray" to Color(0xFFD9DEE6),
        "green" to Color(0xFFD5F0D4),
        "pink" to Color(0xFFF7D6E8),
        "purple" to Color(0xFFE6D8F5),
        "red" to Color(0xFFFFD9D2),
        "white" to Color(0xFFFFFCF8),
        "yellow" to Color(0xFFFFF0B8),
        AppConstants.UnknownColorKey to Color(0xFFECE8E1)
    )

    fun resolve(colorName: String?): Color {
        return colorMap[colorName?.lowercase()] ?: colorMap.getValue(AppConstants.UnknownColorKey)
    }
}