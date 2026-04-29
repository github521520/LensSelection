package com.mindvision.lensapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.mindvision.lensapp.ui.calculator.CalculatorScreen
import com.mindvision.lensapp.ui.detail.DetailScreen
import com.mindvision.lensapp.ui.reference.ReferenceScreen
import com.mindvision.lensapp.ui.selection.SelectionScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Calculator : Screen("calculator", "计算器", Icons.Filled.Calculate)
    data object Selection : Screen("selection?focal={focal}&sensorW={sensorW}&sensorH={sensorH}&wd={wd}&mount={mount}", "选型", Icons.Filled.Search) {
        const val BASE = "selection"
        fun create(
            focal: Double? = null,
            sensorW: Double? = null,
            sensorH: Double? = null,
            wd: Double? = null,
            mount: String? = null
        ): String {
            val args = listOfNotNull(
                focal?.let { "focal=$it" },
                sensorW?.let { "sensorW=$it" },
                sensorH?.let { "sensorH=$it" },
                wd?.let { "wd=$it" },
                mount?.let { "mount=$it" }
            ).joinToString("&")
            return if (args.isEmpty()) BASE else "$BASE?$args"
        }
    }
    data object Reference : Screen("reference", "参考", Icons.Filled.Info)
    data object Detail : Screen("detail/{lensId}", "详情", Icons.Filled.Info) {
        fun create(lensId: Long) = "detail/$lensId"
    }
}

private val bottomTabs = listOf(Screen.Calculator, Screen.Selection, Screen.Reference)

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = bottomTabs.any { tab ->
        currentRoute?.startsWith(tab.route.substringBefore("?").substringBefore("/{")) == true
    } && currentRoute?.startsWith("detail/") != true

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    val dest = backStack?.destination
                    bottomTabs.forEach { tab ->
                        val tabBase = tab.route.substringBefore("?").substringBefore("/{")
                        val selected = dest?.hierarchy?.any {
                            it.route?.substringBefore("?")?.substringBefore("/{") == tabBase
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tabBase) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Calculator.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Calculator.route) {
                CalculatorScreen(onViewMatches = { focal, sW, sH, wd ->
                    navController.navigate(Screen.Selection.create(focal, sW, sH, wd))
                })
            }
            composable(
                route = Screen.Selection.route,
                arguments = listOf(
                    navArgument("focal") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("sensorW") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("sensorH") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("wd") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("mount") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) {
                SelectionScreen(onLensClick = { id -> navController.navigate(Screen.Detail.create(id)) })
            }
            composable(Screen.Reference.route) { ReferenceScreen() }
            composable(
                route = Screen.Detail.route,
                arguments = listOf(navArgument("lensId") { type = NavType.LongType })
            ) {
                DetailScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
