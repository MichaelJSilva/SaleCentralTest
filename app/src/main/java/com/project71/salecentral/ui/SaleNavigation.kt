package com.project71.salecentral.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.project71.salecentral.ui.screen.home.HomeScreen
import com.project71.salecentral.ui.screen.sale.NewSaleScreen
import kotlinx.serialization.Serializable

@Serializable
data object Home
@Serializable
data object NewSale

@Composable
fun SaleNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Home) {
        composable<Home> {
            HomeScreen(onNavigateToNewSale = { navController.navigate(NewSale) })
        }
        composable<NewSale> {
            NewSaleScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}