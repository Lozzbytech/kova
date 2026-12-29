package com.example.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderConfirmationScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WishlistScreen
import com.example.ui.theme.KovaTheme
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.launch

object KovaRoutes {
    const val ROUTE_HOME = "home"
    const val ROUTE_EXPLORE = "explore"
    const val ROUTE_SAVED = "saved"
    const val ROUTE_BAG = "bag"
    const val ROUTE_PROFILE = "profile"
    const val ROUTE_DETAIL = "detail"
    const val ROUTE_CHECKOUT = "checkout"
    const val ROUTE_CONFIRMATION = "confirmation"
    const val ARG_PRODUCT_ID = "productId"
}

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = KovaRoutes.ROUTE_HOME,
        labelRes = R.string.nav_shop,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    TopLevelDestination(
        route = KovaRoutes.ROUTE_EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        testTag = "nav_explore"
    ),
    TopLevelDestination(
        route = KovaRoutes.ROUTE_SAVED,
        labelRes = R.string.nav_saved,
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder,
        testTag = "nav_saved"
    ),
    TopLevelDestination(
        route = KovaRoutes.ROUTE_BAG,
        labelRes = R.string.nav_bag,
        selectedIcon = Icons.Filled.ShoppingBag,
        unselectedIcon = Icons.Outlined.ShoppingBag,
        testTag = "nav_bag"
    ),
    TopLevelDestination(
        route = KovaRoutes.ROUTE_PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile"
    )
)

@Composable
fun KovaApp(viewModel: ShopViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()

    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    KovaTheme(themeMode = themeMode) {
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        val showNavigationChrome = currentRoute in topLevelDestinations.map { it.route }

        val badgeScale by animateFloatAsState(
            targetValue = if (uiState.totalBagCount > 0) 1f else 0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "bag_badge_scale"
        )

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        fun showAddedSnackbar(productName: String) {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val res = snackbarHostState.showSnackbar(
                    message = "Added $productName to bag",
                    actionLabel = "View Bag",
                    duration = SnackbarDuration.Short
                )
                if (res == SnackbarResult.ActionPerformed) {
                    navigateTopLevel(KovaRoutes.ROUTE_BAG)
                }
            }
        }

        fun showRemovedSnackbar() {
            scope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val res = snackbarHostState.showSnackbar(
                    message = "Removed from bag",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (res == SnackbarResult.ActionPerformed) {
                    viewModel.undoRemoveCartItem()
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp
            val gridColumns = if (maxWidth >= 840.dp) 3 else 2

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail && showNavigationChrome) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = WindowInsets.safeDrawing
                    ) {
                        Spacer(Modifier.weight(1f))
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    NavItemIcon(
                                        destination = dest,
                                        selected = selected,
                                        bagCount = uiState.totalBagCount,
                                        badgeScale = badgeScale
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useRail && showNavigationChrome) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 3.dp
                            ) {
                                topLevelDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(dest.route) },
                                        icon = {
                                            NavItemIcon(
                                                destination = dest,
                                                selected = selected,
                                                bagCount = uiState.totalBagCount,
                                                badgeScale = badgeScale
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = KovaRoutes.ROUTE_HOME,
                            enterTransition = { fadeIn() },
                            exitTransition = { fadeOut() }
                        ) {
                            composable(KovaRoutes.ROUTE_HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    isDark = isDark,
                                    gridColumns = gridColumns,
                                    onToggleTheme = { viewModel.toggleQuickTheme(isDark) },
                                    onOpenSearch = { navigateTopLevel(KovaRoutes.ROUTE_EXPLORE) },
                                    onCategorySelected = viewModel::selectCategory,
                                    onProductClick = { id ->
                                        navController.navigate("${KovaRoutes.ROUTE_DETAIL}/$id")
                                    },
                                    onFavoriteClick = viewModel::toggleFavorite,
                                    onQuickAdd = { product ->
                                        viewModel.addToBag(product)
                                        showAddedSnackbar(product.name)
                                    },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                )
                            }

                            composable(KovaRoutes.ROUTE_EXPLORE) {
                                ExploreScreen(
                                    uiState = uiState,
                                    gridColumns = gridColumns,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onCategorySelected = viewModel::selectCategory,
                                    onSortSelected = viewModel::selectSortOption,
                                    onClearFilters = viewModel::clearExploreFilters,
                                    onProductClick = { id ->
                                        navController.navigate("${KovaRoutes.ROUTE_DETAIL}/$id")
                                    },
                                    onFavoriteClick = viewModel::toggleFavorite,
                                    onQuickAdd = { product ->
                                        viewModel.addToBag(product)
                                        showAddedSnackbar(product.name)
                                    },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                )
                            }

                            composable(KovaRoutes.ROUTE_SAVED) {
                                WishlistScreen(
                                    uiState = uiState,
                                    onProductClick = { id ->
                                        navController.navigate("${KovaRoutes.ROUTE_DETAIL}/$id")
                                    },
                                    onRemoveFavorite = viewModel::toggleFavorite,
                                    onMoveToBag = { product ->
                                        viewModel.addToBag(product)
                                        viewModel.toggleFavorite(product.id)
                                        showAddedSnackbar(product.name)
                                    },
                                    onBrowseCatalog = { navigateTopLevel(KovaRoutes.ROUTE_HOME) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                )
                            }

                            composable(KovaRoutes.ROUTE_BAG) {
                                CartScreen(
                                    uiState = uiState,
                                    onQuantityChange = { id, delta ->
                                        val willRemove = (uiState.cartItems.firstOrNull { it.id == id }?.quantity ?: 1) + delta <= 0
                                        viewModel.updateQuantity(id, delta)
                                        if (willRemove) showRemovedSnackbar()
                                    },
                                    onRemoveItem = { id ->
                                        viewModel.removeCartItem(id)
                                        showRemovedSnackbar()
                                    },
                                    onPromoInputChange = viewModel::updatePromoInput,
                                    onApplyPromo = viewModel::applyPromoCode,
                                    onRemovePromo = viewModel::removePromoCode,
                                    onProductClick = { id ->
                                        navController.navigate("${KovaRoutes.ROUTE_DETAIL}/$id")
                                    },
                                    onProceedToCheckout = {
                                        viewModel.resetCheckoutFlow()
                                        navController.navigate(KovaRoutes.ROUTE_CHECKOUT)
                                    },
                                    onBrowseCatalog = { navigateTopLevel(KovaRoutes.ROUTE_HOME) },
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                )
                            }

                            composable(KovaRoutes.ROUTE_PROFILE) {
                                ProfileScreen(
                                    uiState = uiState,
                                    themeMode = themeMode,
                                    notificationsEnabled = notificationsEnabled,
                                    onThemeModeSelected = viewModel::setThemeMode,
                                    onNotificationsToggle = viewModel::setNotificationsEnabled,
                                    modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                                )
                            }

                            composable(
                                route = "${KovaRoutes.ROUTE_DETAIL}/{${KovaRoutes.ARG_PRODUCT_ID}}",
                                arguments = listOf(navArgument(KovaRoutes.ARG_PRODUCT_ID) { type = NavType.StringType })
                            ) { entry ->
                                val id = entry.arguments?.getString(KovaRoutes.ARG_PRODUCT_ID).orEmpty()
                                val product = viewModel.productById(id) ?: uiState.products.first()
                                ProductDetailScreen(
                                    product = product,
                                    isFavorite = product.id in uiState.favoriteIds,
                                    onBack = { navController.popBackStack() },
                                    onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                                    onAddToBag = { colorName, editionLabel, priceDelta ->
                                        viewModel.addToBag(product, colorName, editionLabel, priceDelta)
                                        showAddedSnackbar(product.name)
                                    }
                                )
                            }

                            composable(KovaRoutes.ROUTE_CHECKOUT) {
                                CheckoutScreen(
                                    uiState = uiState,
                                    onBack = { navController.popBackStack() },
                                    onStepSelected = viewModel::setCheckoutStep,
                                    onSelectAddress = viewModel::selectAddress,
                                    onAddAddress = viewModel::addAddress,
                                    onSelectDelivery = viewModel::selectDelivery,
                                    onSelectPayment = viewModel::selectPayment,
                                    onAddCard = viewModel::addCard,
                                    onBillingToggle = viewModel::setBillingSameAsShipping,
                                    onPlaceOrder = {
                                        viewModel.placeOrder {
                                            navController.navigate(KovaRoutes.ROUTE_CONFIRMATION) {
                                                popUpTo(KovaRoutes.ROUTE_CHECKOUT) { inclusive = true }
                                            }
                                        }
                                    }
                                )
                            }

                            composable(KovaRoutes.ROUTE_CONFIRMATION) {
                                val order = uiState.latestOrder
                                if (order != null) {
                                    OrderConfirmationScreen(
                                        order = order,
                                        onContinueShopping = {
                                            navController.navigate(KovaRoutes.ROUTE_HOME) {
                                                popUpTo(KovaRoutes.ROUTE_HOME) { inclusive = true }
                                            }
                                        },
                                        onViewOrders = {
                                            navController.navigate(KovaRoutes.ROUTE_PROFILE) {
                                                popUpTo(KovaRoutes.ROUTE_HOME)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItemIcon(
    destination: TopLevelDestination,
    selected: Boolean,
    bagCount: Int,
    badgeScale: Float
) {
    val iconVector = if (selected) destination.selectedIcon else destination.unselectedIcon
    val label = stringResource(destination.labelRes)
    if (destination.route == KovaRoutes.ROUTE_BAG && bagCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.scale(badgeScale)
                ) {
                    Text(text = if (bagCount > 9) "9+" else "$bagCount")
                }
            }
        ) {
            Icon(imageVector = iconVector, contentDescription = label)
        }
    } else {
        Icon(imageVector = iconVector, contentDescription = label)
    }
}
