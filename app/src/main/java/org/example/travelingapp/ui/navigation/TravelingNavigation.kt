package org.example.travelingapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.travelingapp.ui.screens.createdestination.CreateDestinationScreen
import org.example.travelingapp.ui.screens.destinationdetail.DestinationDetailScreen
import org.example.travelingapp.ui.screens.forgotpassword.ForgotPasswordScreen
import org.example.travelingapp.ui.screens.login.LoginScreen
import org.example.travelingapp.ui.screens.main.MainScreen
import org.example.travelingapp.ui.screens.onboarding.OnboardingScreen
import org.example.travelingapp.ui.screens.register.RegisterScreen
import org.example.travelingapp.ui.screens.rentcar.RentCarScreen
import org.example.travelingapp.ui.screens.splash.SplashScreen

@Composable
fun TravelingNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    appStateViewModel: AppStateViewModel = hiltViewModel(),
) {
    val appState by appStateViewModel.state.collectAsState()
    val onBack: () -> Unit = { navController.popBackStack() }

    NavHost(
        navController = navController,
        startDestination = if (appState.isOnboardingCompleted) Route.Login else Route.Splash,
        modifier = modifier
    ) {
        composable<Route.Splash> {
            SplashScreen(
                onFinished = {
                    navController.navigate(if (appState.isOnboardingCompleted) Route.Login else Route.Onboarding) {
                        popUpTo<Route.Splash> { inclusive = true }
                    }
                }
            )
        }
        composable<Route.Onboarding> {
            OnboardingScreen(
                onCompleted = {
                    navController.navigate(Route.Login) {
                        popUpTo<Route.Onboarding> { inclusive = true }
                    }
                }
            )
        }
        composable<Route.Login> {
            LoginScreen(
                onLoggedIn = {
                    navController.navigate(Route.Home) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onCreateAccount = { navController.navigate(Route.Register) },
                onForgotPassword = { navController.navigate(Route.ForgotPassword) }
            )
        }
        composable<Route.Register> {
            RegisterScreen(
                onBack = onBack,
                onNavigateToLogin = onBack
            )
        }
        composable<Route.ForgotPassword> {
            ForgotPasswordScreen(onBack = onBack)
        }
        composable<Route.Home> {
            MainScreen(
                isAdmin = appState.isAdmin,
                onNavigateToRentCar = { navController.navigate(Route.RentCar) },
                onNavigateToCreateDestination = { navController.navigate(Route.CreateDestination) },
                onNavigateToDestinationDetail = { id -> navController.navigate(Route.DestinationDetail(id)) },
                onLoggedOut = {
                    navController.navigate(Route.Login) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable<Route.RentCar> {
            RentCarScreen(onBack = onBack)
        }
        composable<Route.CreateDestination> {
            CreateDestinationScreen(onBack = onBack)
        }
        composable<Route.DestinationDetail> { backStackEntry ->
            DestinationDetailScreen(
                destinationId = backStackEntry.toRoute<Route.DestinationDetail>().destinationId,
                isAdmin = appState.isAdmin,
                onBack = onBack
            )
        }
    }
}
