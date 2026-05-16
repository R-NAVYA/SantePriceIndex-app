package com.example.santepriceindex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.santepriceindex.ui.calculator.CalculatorScreen
import com.example.santepriceindex.ui.mspinfo.MSPInfoScreen
import com.example.santepriceindex.ui.priceboard.PriceBoardScreen
import com.example.santepriceindex.ui.pricewatch.PriceWatchScreen
import com.example.santepriceindex.viewmodel.CommodityViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                SantePriceApp()
            }
        }
    }
}

@Composable
fun SantePriceApp() {
    val navController = rememberNavController()
    val viewModel: CommodityViewModel = viewModel()

    val items = listOf("pricewatch", "calculator", "priceboard", "mspinfo")
    val icons = listOf(
        Icons.Filled.List,
        Icons.Filled.Calculate,
        Icons.Filled.TableChart,
        Icons.Filled.Info
    )
    val labels = listOf("Prices", "Calculator", "Board", "MSP")

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                items.forEachIndexed { index, route ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = labels[index]) },
                        label = { Text(labels[index]) },
                        selected = currentRoute == route,
                        onClick = {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "pricewatch",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("pricewatch") { PriceWatchScreen(viewModel) }
            composable("calculator") { CalculatorScreen(viewModel) }
            composable("priceboard") { PriceBoardScreen(viewModel) }
            composable("mspinfo") { MSPInfoScreen(viewModel) }
        }
    }
}