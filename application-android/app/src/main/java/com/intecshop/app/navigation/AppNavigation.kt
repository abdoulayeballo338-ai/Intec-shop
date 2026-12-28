package com.intecshop.app.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.intecshop.app.ui.screens.CartScreen
import com.intecshop.app.ui.screens.CatalogScreen
import com.intecshop.app.ui.screens.HomeScreen
import com.intecshop.app.ui.screens.LoginScreen
import com.intecshop.app.ui.screens.OrderDetailScreen
import com.intecshop.app.ui.screens.OrdersScreen
import com.intecshop.app.ui.screens.PaymentScreen
import com.intecshop.app.ui.screens.ProductDetailScreen
import com.intecshop.app.ui.screens.ProfileScreen
import com.intecshop.app.ui.screens.RegisterScreen
import com.intecshop.app.viewmodel.ShopViewModel

private data class BottomDestination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val destinations = listOf(
    BottomDestination("home", "Accueil", Icons.Default.Home),
    BottomDestination("products", "Produits", Icons.Default.ShoppingBag),
    BottomDestination("cart", "Panier", Icons.Default.ShoppingCart),
    BottomDestination("orders", "Commandes", Icons.AutoMirrored.Filled.ReceiptLong),
    BottomDestination("profile", "Profil", Icons.Default.PersonOutline)
)

@Composable
fun IntecShopNavigation(viewModel: ShopViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(state.initialized, state.isAuthenticated) {
        if (state.initialized) {
            val destination = if (state.isAuthenticated) "home" else "login"
            if (route != destination && route != "register") {
                navController.navigate(destination) {
                    popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    LaunchedEffect(state.error, state.notice) {
        val message = state.error ?: state.notice
        if (!message.isNullOrBlank()) {
            snackbarHost.showSnackbar(message)
            viewModel.dismissMessages()
        }
    }

    val showBottomBar = state.isAuthenticated &&
        destinations.any { it.route == route } &&
        route != "login" && route != "register"

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    destinations.forEach { destination ->
                        NavigationBarItem(
                            selected = route == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { androidx.compose.material3.Icon(destination.icon, contentDescription = destination.label) },
                            label = { Text(destination.label) }
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHost) }
    ) { padding ->
        if (!state.initialized) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("INTEC-SHOP", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    CircularProgressIndicator()
                }
            }
        } else {
            NavHost(
                navController = navController,
                startDestination = "login",
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                composable("login") {
                    LoginScreen(viewModel, onRegister = { navController.navigate("register") }) {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                composable("register") {
                    RegisterScreen(viewModel, onLogin = { navController.popBackStack() }) {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                composable("home") {
                    HomeScreen(state, viewModel,
                        onProduct = { navController.navigate("product/$it") },
                        onCatalog = { navController.navigate("products") })
                }
                composable("products") {
                    CatalogScreen(state, viewModel, onProduct = { navController.navigate("product/$it") })
                }
                composable("cart") {
                    CartScreen(state, viewModel, onOrder = { navController.navigate("order/$it") })
                }
                composable("orders") {
                    OrdersScreen(state, viewModel, onOrder = { navController.navigate("order/$it") })
                }
                composable("profile") {
                    ProfileScreen(state, viewModel) {
                        navController.navigate("login") {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
                composable("product/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    ProductDetailScreen(state, viewModel, entry.arguments?.getLong("id") ?: 0L,
                        onBack = { navController.popBackStack() })
                }
                composable("order/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    OrderDetailScreen(state, viewModel, entry.arguments?.getLong("id") ?: 0L,
                        onBack = { navController.popBackStack() },
                        onPayment = { navController.navigate("payment/$it") })
                }
                composable("payment/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                    PaymentScreen(state, viewModel, entry.arguments?.getLong("id") ?: 0L,
                        onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
