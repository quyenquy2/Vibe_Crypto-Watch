package com.example.cryptowatch.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cryptowatch.di.AppContainer
import com.example.cryptowatch.presentation.detail.CoinDetailIntent
import com.example.cryptowatch.presentation.detail.CoinDetailScreen
import com.example.cryptowatch.presentation.detail.CoinDetailViewModel
import com.example.cryptowatch.presentation.favorites.FavoritesIntent
import com.example.cryptowatch.presentation.favorites.FavoritesScreen
import com.example.cryptowatch.presentation.favorites.FavoritesViewModel
import com.example.cryptowatch.presentation.home.HomeIntent
import com.example.cryptowatch.presentation.home.HomeScreen
import com.example.cryptowatch.presentation.home.HomeViewModel
import com.example.cryptowatch.presentation.market.MarketIntent
import com.example.cryptowatch.presentation.market.MarketScreen
import com.example.cryptowatch.presentation.market.MarketViewModel
import com.example.cryptowatch.presentation.portfolio.PortfolioIntent
import com.example.cryptowatch.presentation.portfolio.PortfolioScreen
import com.example.cryptowatch.presentation.portfolio.PortfolioViewModel
import com.example.cryptowatch.presentation.theme.BitFundsBorder
import com.example.cryptowatch.presentation.theme.BitFundsDark
import com.example.cryptowatch.presentation.theme.BitFundsMuted

sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    data object Portfolio : Screen("portfolio", "Portfolio", Icons.Filled.Wallet, Icons.Outlined.Wallet)
    data object Market : Screen("market", "Market", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    data object Favorites : Screen("favorites", "Favorites", Icons.Filled.Star, Icons.Outlined.StarOutline)
    data object Detail : Screen("detail/{coinId}", "Detail", Icons.Filled.Home, Icons.Outlined.Home) {
        fun createRoute(coinId: String) = "detail/$coinId"
    }
}

@Composable
fun AppNavigation(
    appContainer: AppContainer,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        Screen.Home,
        Screen.Portfolio,
        Screen.Market,
        Screen.Favorites
    )

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                BitFundsBottomBar(
                    items = bottomNavItems,
                    currentRoute = currentRoute ?: Screen.Home.route,
                    onItemClick = { screen ->
                        if (currentRoute != screen.route) {
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Home.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val viewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(
                        appContainer.getCoinsUseCase,
                        appContainer.observeRealtimePricesUseCase,
                        appContainer.observeConnectionStateUseCase,
                        appContainer.toggleFavoriteUseCase
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    uiState = uiState,
                    onIntent = viewModel::processIntent,
                    onNavigateToDetail = { coinId ->
                        navController.navigate(Screen.Detail.createRoute(coinId))
                    },
                    onNavigateToAccounts = {
                        navController.navigate(Screen.Portfolio.route)
                    }
                )
            }

            composable(Screen.Portfolio.route) {
                val viewModel: PortfolioViewModel = viewModel(
                    factory = PortfolioViewModel.Factory(
                        appContainer.getCoinsUseCase,
                        appContainer.getHistoricalPricesUseCase,
                        appContainer.observeRealtimePricesUseCase
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                PortfolioScreen(
                    uiState = uiState,
                    onIntent = viewModel::processIntent,
                    onNavigateToDetail = { coinId ->
                        navController.navigate(Screen.Detail.createRoute(coinId))
                    }
                )
            }

            composable(Screen.Market.route) {
                val viewModel: MarketViewModel = viewModel(
                    factory = MarketViewModel.Factory(
                        appContainer.getCoinsUseCase,
                        appContainer.observeRealtimePricesUseCase,
                        appContainer.observeConnectionStateUseCase,
                        appContainer.toggleFavoriteUseCase
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                MarketScreen(
                    uiState = uiState,
                    onIntent = viewModel::processIntent,
                    onNavigateToDetail = { coinId ->
                        navController.navigate(Screen.Detail.createRoute(coinId))
                    }
                )
            }

            composable(Screen.Favorites.route) {
                val viewModel: FavoritesViewModel = viewModel(
                    factory = FavoritesViewModel.Factory(
                        appContainer.getCoinsUseCase,
                        appContainer.getFavoritesUseCase,
                        appContainer.observeRealtimePricesUseCase,
                        appContainer.toggleFavoriteUseCase
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                FavoritesScreen(
                    uiState = uiState,
                    onIntent = viewModel::processIntent,
                    onNavigateToDetail = { coinId ->
                        navController.navigate(Screen.Detail.createRoute(coinId))
                    }
                )
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("coinId") { type = NavType.StringType })
            ) { backStackEntry ->
                val coinId = backStackEntry.arguments?.getString("coinId") ?: "BTC"
                val viewModel: CoinDetailViewModel = viewModel(
                    key = "detail_$coinId",
                    factory = CoinDetailViewModel.Factory(
                        coinId,
                        appContainer.getCoinDetailUseCase,
                        appContainer.getHistoricalPricesUseCase,
                        appContainer.observeRealtimePricesUseCase,
                        appContainer.observeConnectionStateUseCase,
                        appContainer.toggleFavoriteUseCase
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                CoinDetailScreen(
                    uiState = uiState,
                    onIntent = viewModel::processIntent,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun BitFundsBottomBar(
    items: List<Screen>,
    currentRoute: String,
    onItemClick: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
        color = Color.White,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { screen ->
                val isSelected = currentRoute == screen.route
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .testTag("nav_${screen.route}")
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onItemClick(screen) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                        contentDescription = screen.title,
                        tint = if (isSelected) BitFundsDark else BitFundsMuted.copy(alpha = 0.6f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = screen.title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) BitFundsDark else BitFundsMuted.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
