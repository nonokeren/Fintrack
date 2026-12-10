package com.pam.fintrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pam.fintrack.navigation.FintrackNavGraph
import com.pam.fintrack.navigation.Screen
import com.pam.fintrack.ui.components.FintrackBottomBar
import com.pam.fintrack.ui.theme.FintrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FintrackTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val showBottomBar = currentRoute in listOf(
                    Screen.Beranda.route,
                    Screen.Transaksi.route,
                    Screen.Anggaran.route,
                    Screen.Analisis.route
                )

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            FintrackBottomBar(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    if (route == Screen.Beranda.route) {
                                        navController.popBackStack(
                                            route = Screen.Beranda.route,
                                            inclusive = false
                                        )
                                    } else {
                                        navController.navigate(route) {
                                            popUpTo(Screen.Beranda.route) {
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
                    FintrackNavGraph(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}