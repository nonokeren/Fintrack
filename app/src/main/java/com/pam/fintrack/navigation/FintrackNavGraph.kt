package com.pam.fintrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.pam.fintrack.data.viewmodel.HomeViewModel
import com.pam.fintrack.ui.analytics.AnalisisScreen
import com.pam.fintrack.ui.analytics.DetailKategoriScreen
import com.pam.fintrack.ui.auth.LoginScreen
import com.pam.fintrack.ui.auth.RegisterScreen
import com.pam.fintrack.ui.auth.SplashScreen
import com.pam.fintrack.ui.budget.AnggaranScreen
import com.pam.fintrack.ui.budget.AturAnggaranScreen
import com.pam.fintrack.ui.catat.CatatScreen
import com.pam.fintrack.ui.home.BerandaScreen
import com.pam.fintrack.ui.pengaturan.PengaturanScreen
import com.pam.fintrack.ui.profile.ProfilScreen
import com.pam.fintrack.ui.transaction.DetailTransaksiScreen
import com.pam.fintrack.ui.transaction.TransaksiScreen
import com.pam.fintrack.viewmodel.AnalyticsViewModel
import com.pam.fintrack.viewmodel.AuthViewModel

@Composable
fun FintrackNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    analyticsViewModel: AnalyticsViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel()
) {
    val analyticsState by analyticsViewModel.uiState.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val context = LocalContext.current

    // Otomatis pindah ke Beranda jika Login / Register / Google berhasil
    LaunchedEffect(authState.isSuccess) {
        if (authState.isSuccess) {
            analyticsViewModel.fetchAnalyticsData(authState.userId)
            homeViewModel.fetchDashboardData(authState.userId)
            navController.navigate(Screen.Beranda.route) {
                popUpTo(0) { inclusive = true }
            }
            authViewModel.clearNavigationFlag()
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // 1. SPLASH SCREEN (ANNITA)
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Beranda.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // 2. LOGIN SCREEN (ANNITA)
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = { email, password ->
                    authViewModel.loginWithEmail(email, password)
                },
                onGoogleLoginClick = {
                    authViewModel.loginWithGoogle(context)
                },
                onNavigateToRegister = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Register.route)
                },
                isLoading = authState.isLoading,
                errorMessage = authState.errorMessage
            )
        }

        // 3. REGISTER SCREEN (ANNITA)
        composable(Screen.Register.route) {
            RegisterScreen(
                onBackClick = {
                    authViewModel.resetState()
                    navController.popBackStack()
                },
                onRegisterClick = { fullName, email, password, confirmPass ->
                    authViewModel.registerWithEmail(fullName, email, password, confirmPass)
                },
                onGoogleRegisterClick = {
                    authViewModel.loginWithGoogle(context)
                },
                onNavigateToLogin = {
                    authViewModel.resetState()
                    navController.popBackStack()
                },
                isLoading = authState.isLoading,
                errorMessage = authState.errorMessage
            )
        }

        // 4. TAB NAVBAR UTAMA (BAGIAN DENNO & METTEU)
        composable(Screen.Beranda.route) {
            val homeState by homeViewModel.uiState.collectAsState()
            LaunchedEffect(authState.userId) {
                homeViewModel.fetchDashboardData(authState.userId)
            }
            BerandaScreen(
                userName = authState.userName ?: "Pengguna",
                uiState = homeState,
                onProfileClick = { navController.navigate(Screen.Profil.route) },
                onSeeAllTransactionsClick = {
                    navController.navigate(Screen.Transaksi.route) {
                        popUpTo(Screen.Beranda.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onSeeBudgetClick = {
                    navController.navigate(Screen.Anggaran.route) {
                        popUpTo(Screen.Beranda.route) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onTopCategoryClick = { categoryId ->
                    if (analyticsState.categories.isEmpty()) {
                        analyticsViewModel.fetchAnalyticsData(authState.userId)
                    }
                    navController.navigate(Screen.DetailKategori.createRoute(categoryId))
                },
                onTransactionClick = { tx ->
                    navController.navigate(Screen.DetailTransaksi.createRoute(tx.id))
                }
            )
        }

        composable(Screen.Transaksi.route) {
            val homeState by homeViewModel.uiState.collectAsState()
            TransaksiScreen(
                uiState = homeState,
                onTransactionClick = { tx ->
                    navController.navigate(Screen.DetailTransaksi.createRoute(tx.id))
                }
            )
        }

        composable(Screen.Catat.route) { entry ->
            val pesan by entry.savedStateHandle.getStateFlow<String?>(KEY_PESAN, null).collectAsState()
            CatatScreen(
                userId = authState.userId,
                pesan = pesan,
                onPesanShown = { entry.savedStateHandle[KEY_PESAN] = null },
                onBack = { navController.popBackStack() },
                onSaved = { msg ->
                    homeViewModel.fetchDashboardData(authState.userId)
                    analyticsViewModel.fetchAnalyticsData(authState.userId)
                    navController.kembaliDenganPesan(msg)
                },
                onAmbilDariKategoriLain = { categoryId ->
                    navController.navigate(Screen.AturAnggaran.createRoute(categoryId))
                }
            )
        }

        composable(Screen.Anggaran.route) { entry ->
            val pesan by entry.savedStateHandle.getStateFlow<String?>(KEY_PESAN, null).collectAsState()
            AnggaranScreen(
                userId = authState.userId,
                pesan = pesan,
                onPesanShown = { entry.savedStateHandle[KEY_PESAN] = null },
                onAtur = { categoryId -> navController.navigate(Screen.AturAnggaran.createRoute(categoryId)) }
            )
        }

        // 5. ANALISIS UC-3 (ANNITA)
        composable(Screen.Analisis.route) {
            LaunchedEffect(Unit) {
                if (analyticsState.categories.isEmpty() && !analyticsState.isLoading) {
                    analyticsViewModel.fetchAnalyticsData(authState.userId)
                }
            }
            AnalisisScreen(
                categories = analyticsState.categories,
                selectedPeriod = analyticsState.selectedPeriod,
                periodSubtitle = analyticsState.periodSubtitle,
                comparisonSubtitle = analyticsState.comparisonSubtitle,
                errorMessage = analyticsState.errorMessage,
                onPeriodSelected = { period ->
                    analyticsViewModel.selectPeriod(period)
                },
                onCustomDateRangeSelected = { startMillis, endMillis ->
                    analyticsViewModel.setCustomDateRange(startMillis, endMillis)
                },
                onCategoryClick = { categoryId ->
                    navController.navigate(Screen.DetailKategori.createRoute(categoryId))
                },
                onAddExpenseClick = {
                    navController.navigate(Screen.Catat.route)
                }
            )
        }

        // 6. DETAIL KATEGORI UC-3 (ANNITA)
        composable(
            route = Screen.DetailKategori.route,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: "makanan"
            DetailKategoriScreen(
                categoryId = categoryId,
                categories = analyticsState.categories,
                onBackClick = { navController.popBackStack() },
                onTransactionClick = { transactionId ->
                    navController.navigate(Screen.DetailTransaksi.createRoute(transactionId))
                },
                onSetBudgetClick = {
                    navController.navigate(Screen.AturAnggaran.createRoute(categoryId))
                }
            )
        }

        // 7. PROFIL (ANNITA)
        composable(Screen.Profil.route) {
            ProfilScreen(
                userName = authState.userName ?: "Pengguna Fintrack",
                userEmail = authState.userEmail ?: "Belum ada email",
                onBackClick = { navController.popBackStack() },
                onPengaturanClick = {
                    navController.navigate(Screen.Pengaturan.route)
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 8. ATUR ANGGARAN (METTEU)
        composable(
            route = Screen.AturAnggaran.route,
            arguments = listOf(navArgument("categoryId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            AturAnggaranScreen(
                userId = authState.userId,
                onBack = { navController.popBackStack() },
                onSaved = { msg -> navController.kembaliDenganPesan(msg) }
            )
        }

        composable(Screen.Pengaturan.route) {
            PengaturanScreen(onBack = { navController.popBackStack() })
        }

        // 9. DETAIL TRANSAKSI (DENNO)
        composable(
            route = Screen.DetailTransaksi.route,
            arguments = listOf(navArgument("transactionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val txId = backStackEntry.arguments?.getString("transactionId")
            val homeState by homeViewModel.uiState.collectAsState()
            val transaction = homeState.transactions.find { it.id == txId }

            DetailTransaksiScreen(
                transaction = transaction,
                categories = homeState.categoryMap.values.toList(),
                isLoading = homeState.isLoading,
                onBackClick = { navController.popBackStack() },
                onSaveEdit = { title, amount, type, categoryId, date ->
                    if (txId != null) {
                        homeViewModel.updateTransaction(
                            transactionId = txId,
                            title = title,
                            amount = amount,
                            type = type,
                            categoryId = categoryId,
                            transactionDate = date,
                            userId = authState.userId,
                            onSuccess = {
                                analyticsViewModel.fetchAnalyticsData(authState.userId)
                                navController.popBackStack()
                            }
                        )
                    }
                },
                onDeleteConfirm = {
                    if (txId != null) {
                        homeViewModel.deleteTransaction(txId, authState.userId)
                        analyticsViewModel.fetchAnalyticsData(authState.userId)
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

const val KEY_PESAN = "pesan"

fun NavHostController.kembaliDenganPesan(pesan: String) {
    previousBackStackEntry?.savedStateHandle?.set(KEY_PESAN, pesan)
    popBackStack()
}