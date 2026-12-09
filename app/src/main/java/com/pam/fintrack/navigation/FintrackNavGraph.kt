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
import com.pam.fintrack.ui.analytics.AnalisisScreen
import com.pam.fintrack.ui.analytics.DetailKategoriScreen
import com.pam.fintrack.ui.auth.LoginScreen
import com.pam.fintrack.ui.auth.RegisterScreen
import com.pam.fintrack.ui.auth.SplashScreen
import com.pam.fintrack.ui.placeholder.PlaceholderScreen
import com.pam.fintrack.ui.profile.ProfilScreen
import com.pam.fintrack.viewmodel.AnalyticsViewModel
import com.pam.fintrack.viewmodel.AuthViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun FintrackNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    analyticsViewModel: AnalyticsViewModel = viewModel(),
    authViewModel: AuthViewModel = viewModel()
) {
    val analyticsState by analyticsViewModel.uiState.collectAsState()
    val authState by authViewModel.authState.collectAsState()
    val context = LocalContext.current

    // Otomatis pindah ke Beranda jika Login / Register / Google berhasil
    LaunchedEffect(authState.isSuccess) {
        if (authState.isSuccess) {
            analyticsViewModel.fetchAnalyticsData(authState.userId)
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

        // 4. TAB NAVBAR UTAMA (BAGIAN DENNO & METTEU - MASIH PLACEHOLDER)
        composable(Screen.Beranda.route) {
            val userName = authState.userName ?: "Pengguna"
            val initials = userName.trim()
                .split(" ")
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifEmpty { "U" }

            androidx.compose.foundation.layout.Column(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color(0xFFFAFAFA))
            ) {
                // Header Beranda dengan Tombol Avatar Profil di Pojok Kiri Atas
                androidx.compose.foundation.layout.Row(
                    modifier = androidx.compose.ui.Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier
                            .size(44.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(com.pam.fintrack.ui.theme.PR05)
                            .clickable { navController.navigate(Screen.Profil.route) },
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        androidx.compose.material3.Text(
                            text = initials,
                            color = androidx.compose.ui.graphics.Color.White,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(
                        modifier = androidx.compose.ui.Modifier.width(12.dp)
                    )
                    androidx.compose.foundation.layout.Column {
                        androidx.compose.material3.Text(
                            text = "Halo, $userName",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = com.pam.fintrack.ui.theme.NE09
                        )
                        androidx.compose.material3.Text(
                            text = "Ketuk avatar di kiri atas untuk Profil",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = com.pam.fintrack.ui.theme.NE06
                        )
                    }
                }

                PlaceholderScreen(
                    title = "Beranda (Denno)",
                    subtitle = "Halaman utama kelompok"
                )
            }
        }
        composable(Screen.Transaksi.route) {
            PlaceholderScreen("Transaksi (Denno)", "Halaman riwayat transaksi")
        }
        composable(Screen.Catat.route) {
            PlaceholderScreen("Catat Transaksi (Metteu)", "Halaman tambah transaksi")
        }
        composable(Screen.Anggaran.route) {
            PlaceholderScreen("Anggaran (Metteu)", "Halaman batas anggaran")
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
                onSetBudgetClick = {
                    navController.navigate(Screen.AturAnggaran.route)
                }
            )
        }

        // 7. PROFIL (ANNITA)
        // 7. PROFIL (ANNITA)
        composable(Screen.Profil.route) {
            ProfilScreen(
                userName = authState.userName ?: "Pengguna Fintrack",
                userEmail = authState.userEmail ?: "Belum ada email",
                onBackClick = { navController.popBackStack() },
                onPengaturanClick = {
                    // Nanti diarahkan ke Pengaturan Metteu
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // 8. ATUR ANGGARAN (METTEU - PLACEHOLDER)
        composable(Screen.AturAnggaran.route) {
            PlaceholderScreen("Atur Anggaran (Metteu)", "Halaman pengaturan budget")
        }
    }
}