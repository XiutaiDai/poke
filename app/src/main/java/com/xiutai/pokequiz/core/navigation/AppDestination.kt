package com.xiutai.pokequiz.core.navigation

import android.net.Uri
import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class AppDestination(val route: String) {
    data object Welcome : AppDestination("welcome")

    data object Home : AppDestination("home")

    data object Detail : AppDestination("detail/{pokemonName}") {
        const val pokemonNameArg = "pokemonName"

        val arguments = listOf(
            navArgument(pokemonNameArg) {
                type = NavType.StringType
            }
        )

        fun createRoute(pokemonName: String): String {
            return "detail/${Uri.encode(pokemonName)}"
        }
    }
}