package com.xiutai.pokequiz

import android.os.Bundle
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.res.stringResource
import com.xiutai.pokequiz.core.navigation.AppDestination
import com.xiutai.pokequiz.core.ui.theme.PokeQuizTheme
import com.xiutai.pokequiz.feature.detail.DetailScreenRoute
import com.xiutai.pokequiz.feature.home.HomeScreenRoute
import com.xiutai.pokequiz.feature.root.RootViewModel
import com.xiutai.pokequiz.feature.splash.SplashScreenRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val appContainer = (application as PokeQuizApplication).container
        val rootViewModel = ViewModelProvider(
            this,
            RootViewModel.factory(appContainer.preferences)
        )[RootViewModel::class.java]
        installSplashScreen().setKeepOnScreenCondition {
            rootViewModel.uiState.value.isLoading
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                scrim = AndroidColor.TRANSPARENT,
                darkScrim = AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                scrim = AndroidColor.TRANSPARENT,
                darkScrim = AndroidColor.TRANSPARENT
            )
        )
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        setContent {
            PokeQuizTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppRoot(
                        container = appContainer,
                        rootViewModel = rootViewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun AppRoot(
    container: AppContainer,
    rootViewModel: RootViewModel
) {
    val navController = rememberNavController()
    val rootState = rootViewModel.uiState.collectAsStateWithLifecycle()

    if (rootState.value.isLoading) {
        return
    }

    val startDestination = if (rootState.value.shouldShowWelcome) {
        AppDestination.Welcome.route
    } else {
        AppDestination.Home.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AppDestination.Welcome.route) {
            SplashScreenRoute(
                title = stringResource(R.string.splash_welcome_title),
                subtitle = stringResource(R.string.splash_welcome_subtitle),
                onContinue = {
                    rootViewModel.onWelcomeDismissed()
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Welcome.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(AppDestination.Home.route) {
            HomeScreenRoute(
                repository = container.repository,
                onPokemonSelected = { pokemonName ->
                    navController.navigate(AppDestination.Detail.createRoute(pokemonName))
                }
            )
        }
        composable(
            route = AppDestination.Detail.route,
            arguments = AppDestination.Detail.arguments
        ) { backStackEntry ->
            DetailScreenRoute(
                repository = container.repository,
                pokemonName = backStackEntry.arguments?.getString(AppDestination.Detail.pokemonNameArg).orEmpty(),
                onBackClick = navController::popBackStack
            )
        }
    }
}