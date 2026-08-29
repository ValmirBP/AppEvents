package br.com.valmir.eventshow.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.com.valmir.eventshow.data.AuthRepository
import br.com.valmir.eventshow.ui.events.EventDetailScreen
import br.com.valmir.eventshow.ui.home.HomeScreen
import br.com.valmir.eventshow.ui.login.LoginScreen
import br.com.valmir.eventshow.ui.purchases.PurchaseDetailScreen
import br.com.valmir.eventshow.ui.signup.SignUpScreen
import br.com.valmir.eventshow.ui.splash.SplashScreen
import kotlinx.serialization.Serializable

@Serializable
private data object SplashRoute

@Serializable
private data object LoginRoute

@Serializable
private data object SignUpRoute

@Serializable
private data object HomeRoute

@Serializable
private data class EventDetailRoute(val eventId: String)

@Serializable
private data class PurchaseDetailRoute(val eventId: String)

@Composable
fun EventShowApp() {
    val navController = rememberNavController()
    val isSignedIn by AuthRepository.isSignedInFlow.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = SplashRoute) {
        composable<SplashRoute> {
            SplashScreen(
                ready = isSignedIn != null,
                onFinished = {
                    val destination: Any = if (isSignedIn == true) HomeRoute else LoginRoute
                    navController.navigate(destination) {
                        popUpTo(SplashRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<LoginRoute> {
            LoginScreen(
                onSignedIn = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                },
                onCreateAccount = { navController.navigate(SignUpRoute) },
            )
        }
        composable<SignUpRoute> {
            SignUpScreen(
                onSignedUp = {
                    navController.navigate(HomeRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable<HomeRoute> {
            HomeScreen(
                onEventClick = { navController.navigate(EventDetailRoute(it)) },
                onPurchaseClick = { navController.navigate(PurchaseDetailRoute(it)) },
                onSignOut = {
                    AuthRepository.signOut()
                    navController.navigate(LoginRoute) {
                        popUpTo(HomeRoute) { inclusive = true }
                    }
                },
            )
        }
        composable<EventDetailRoute> { entry ->
            EventDetailScreen(
                eventId = entry.toRoute<EventDetailRoute>().eventId,
                onBack = { navController.popBackStack() },
            )
        }
        composable<PurchaseDetailRoute> { entry ->
            PurchaseDetailScreen(
                eventId = entry.toRoute<PurchaseDetailRoute>().eventId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
