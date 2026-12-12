package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.components.GlassNavBar
import com.example.ui.components.GlassNavDestination
import com.example.ui.components.captureBackdrop
import com.example.ui.components.rememberBackdropState
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.MeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.VipScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.LayarKitaViewModel

private const val ROUTE_BERANDA = "beranda"
private const val ROUTE_VIP = "vip"
private const val ROUTE_ME = "me"
private const val ROUTE_JELAJAH = "jelajah"
private const val ROUTE_CARI = "cari"
private const val ROUTE_KOLEKSI = "koleksi"
private const val ROUTE_PENGATURAN = "pengaturan"
private const val ROUTE_DETAIL = "detail/{mediaId}"
private const val ROUTE_PLAYER = "player/{mediaId}/{episodeNumber}"

private data class BottomNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    BottomNavDestination(
        route = ROUTE_BERANDA,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    BottomNavDestination(
        route = ROUTE_VIP,
        labelRes = R.string.nav_vip,
        selectedIcon = Icons.Rounded.Star,
        unselectedIcon = Icons.Outlined.Star,
        testTag = "nav_tab_vip"
    ),
    BottomNavDestination(
        route = ROUTE_ME,
        labelRes = R.string.nav_me,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_me"
    )
)

@Composable
fun LayarKitaApp(
    viewModel: LayarKitaViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route

    val showTopLevelNav = currentRoute in setOf(
        ROUTE_BERANDA,
        ROUTE_VIP,
        ROUTE_ME,
        ROUTE_JELAJAH,
        ROUTE_KOLEKSI,
        ROUTE_PENGATURAN
    )
    // Sub-layar dari Me/Jelajah tetap menyorot tab induknya di navbar.
    val selectedNavRoute = when (currentRoute) {
        ROUTE_KOLEKSI, ROUTE_PENGATURAN -> ROUTE_ME
        ROUTE_JELAJAH, ROUTE_CARI -> ROUTE_BERANDA
        else -> currentRoute
    }
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val backdrop = rememberBackdropState()

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openDetail(mediaId: String) {
        navController.navigate("detail/$mediaId")
    }

    fun openPlayer(mediaId: String, episodeNumber: Int) {
        navController.navigate("player/$mediaId/$episodeNumber")
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavigationRail = maxWidth >= 840.dp

        if (useNavigationRail && showTopLevelNav) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = dest.route == selectedNavRoute
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = {
                                Text(
                                    text = stringResource(dest.labelRes),
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    LayarKitaNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        contentPadding = PaddingValues(0.dp),
                        onOpenDetail = ::openDetail,
                        onOpenPlayer = ::openPlayer,
                        onNavigateTopLevel = ::navigateTopLevel
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                LayarKitaNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    contentPadding = PaddingValues(bottom = if (showTopLevelNav) 92.dp else 0.dp),
                    onOpenDetail = ::openDetail,
                    onOpenPlayer = ::openPlayer,
                    onNavigateTopLevel = ::navigateTopLevel,
                    modifier = Modifier.captureBackdrop(backdrop)
                )
                if (showTopLevelNav) {
                    GlassNavBar(
                        destinations = TopLevelDestinations.map { dest ->
                            GlassNavDestination(
                                route = dest.route,
                                label = stringResource(dest.labelRes),
                                selectedIcon = dest.selectedIcon,
                                unselectedIcon = dest.unselectedIcon,
                                testTag = dest.testTag
                            )
                        },
                        selectedRoute = selectedNavRoute,
                        backdrop = backdrop,
                        glassEnabled = appSettings.liquidGlass,
                        glassPerformance = appSettings.glassPerformance,
                        onNavigate = ::navigateTopLevel,
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

@Composable
private fun LayarKitaNavHost(
    navController: androidx.navigation.NavHostController,
    viewModel: LayarKitaViewModel,
    contentPadding: PaddingValues,
    onOpenDetail: (String) -> Unit,
    onOpenPlayer: (String, Int) -> Unit,
    onNavigateTopLevel: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_BERANDA,
        modifier = modifier.fillMaxSize()
    ) {
        composable(ROUTE_BERANDA) {
            HomeScreen(
                viewModel = viewModel,
                onMediaClick = onOpenDetail,
                onPlayMedia = onOpenPlayer,
                onNavigateToGenre = { genre ->
                    viewModel.selectExploreType(null)
                    viewModel.selectExploreGenre(genre)
                    onNavigateTopLevel(ROUTE_JELAJAH)
                },
                onNavigateToSearch = { onNavigateTopLevel(ROUTE_CARI) },
                contentPadding = contentPadding
            )
        }

        composable(ROUTE_VIP) {
            VipScreen(
                viewModel = viewModel,
                contentPadding = contentPadding
            )
        }

        composable(ROUTE_ME) {
            MeScreen(
                viewModel = viewModel,
                onOpenCollection = { navController.navigate(ROUTE_KOLEKSI) },
                onOpenSettings = { navController.navigate(ROUTE_PENGATURAN) },
                onOpenVip = { onNavigateTopLevel(ROUTE_VIP) },
                contentPadding = contentPadding
            )
        }

        composable(ROUTE_JELAJAH) {
            ExploreScreen(
                viewModel = viewModel,
                onMediaClick = onOpenDetail,
                contentPadding = contentPadding
            )
        }

        composable(ROUTE_CARI) {
            SearchScreen(
                viewModel = viewModel,
                onMediaClick = onOpenDetail,
                onPlayMedia = onOpenPlayer,
                contentPadding = contentPadding
            )
        }

        composable(ROUTE_KOLEKSI) {
            CollectionScreen(
                viewModel = viewModel,
                onMediaClick = onOpenDetail,
                onPlayMedia = onOpenPlayer,
                onNavigateToExplore = { onNavigateTopLevel(ROUTE_JELAJAH) },
                contentPadding = contentPadding
            )
        }

        composable(ROUTE_PENGATURAN) {
            SettingsScreen(
                viewModel = viewModel,
                contentPadding = contentPadding
            )
        }

        composable(
            route = ROUTE_DETAIL,
            arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
        ) { entry ->
            val mediaId = entry.arguments?.getString("mediaId").orEmpty()
            DetailScreen(
                mediaId = mediaId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onPlay = onOpenPlayer,
                onMediaClick = onOpenDetail
            )
        }

        composable(
            route = ROUTE_PLAYER,
            arguments = listOf(
                navArgument("mediaId") { type = NavType.StringType },
                navArgument("episodeNumber") { type = NavType.IntType }
            )
        ) { entry ->
            val mediaId = entry.arguments?.getString("mediaId").orEmpty()
            val ep = entry.arguments?.getInt("episodeNumber") ?: 1
            PlayerScreen(
                mediaId = mediaId,
                initialEpisodeNumber = ep,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
