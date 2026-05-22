package com.project71.salecentral.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.project71.salecentral.ui.screen.detail.OrderDetailScreen
import com.project71.salecentral.ui.screen.home.HomeScreen
import com.project71.salecentral.ui.screen.sale.NewSaleScreen
import kotlinx.serialization.Serializable

@Serializable
data object Home

@Serializable
data object NewSale

@Serializable
data class OrderDetail(val saleId: Long)

@Composable
fun SaleNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(
                onNavigateToNewSale = { navController.navigate(NewSale) },
                onNavigateToDetail = { saleId -> navController.navigate(OrderDetail(saleId)) },
            )
        }
        composable<NewSale> {
            NewSaleScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable<OrderDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<OrderDetail>()
            OrderDetailScreen(
                saleId = route.saleId,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
