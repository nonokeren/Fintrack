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
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.pam.fintrack.data.local.AppPrefs
import com.pam.fintrack.notification.BudgetNotifier
import com.pam.fintrack.sensor.ShakeEffect
import android.content.Intent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private var tujuanNotif by mutableStateOf<Pair<String, String?>?>(null)

    private fun bacaIntent(intent: Intent?) {
        val buka = intent?.getStringExtra(BudgetNotifier.EXTRA_BUKA) ?: return
        tujuanNotif = buka to intent.getStringExtra(BudgetNotifier.EXTRA_KATEGORI)
        intent.removeExtra(BudgetNotifier.EXTRA_BUKA)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        bacaIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) bacaIntent(intent)
        BudgetNotifier.createChannel(this)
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

                val context = LocalContext.current
                val prefs = remember { AppPrefs(context) }
                ShakeEffect(enabled = showBottomBar && prefs.goyangCatat) {
                    navController.navigate(Screen.Catat.route) { launchSingleTop = true }
                }

                LaunchedEffect(tujuanNotif, showBottomBar) {
                    val (buka, kategori) = tujuanNotif ?: return@LaunchedEffect
                    if (!showBottomBar) return@LaunchedEffect
                    tujuanNotif = null
                    when (buka) {
                        BudgetNotifier.BUKA_ANGGARAN -> navController.navigate(Screen.Anggaran.route) { launchSingleTop = true }
                        BudgetNotifier.BUKA_ATUR -> navController.navigate(Screen.AturAnggaran.createRoute(kategori))
                        BudgetNotifier.BUKA_CATAT -> navController.navigate(Screen.Catat.route) { launchSingleTop = true }
                    }
                }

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