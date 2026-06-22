package com.anil.travelgenieai.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.anil.travelgenieai.presentation.main.MainShellScreen
import com.anil.travelgenieai.presentation.onboarding.OnboardingScreen
import com.anil.travelgenieai.presentation.splash.SplashScreen

@Composable
fun TravelGenieNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Routes.Splash,
        modifier = modifier
    ) {
        composable(Routes.Splash) {
            SplashScreen(
                onSplashFinished = { onboardingComplete ->
                    val next = if (onboardingComplete) Routes.Main else Routes.Onboarding
                    navController.navigate(next) {
                        popUpTo(Routes.Splash) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.Onboarding) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Routes.Main) {
                        popUpTo(Routes.Onboarding) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(Routes.Main) {
            MainShellScreen()
        }
    }
}
