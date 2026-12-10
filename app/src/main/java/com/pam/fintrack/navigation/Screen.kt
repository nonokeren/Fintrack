package com.pam.fintrack.navigation

sealed class Screen(val route: String) {
    // Bagian Annita (Auth - Tanpa Navbar)
    data object DetailTransaksi : Screen("detail_transaksi/{transactionId}") {
        fun createRoute(transactionId: String) = "detail_transaksi/$transactionId"
    }
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")

    // Tab Utama di Bottom Navbar
    data object Beranda : Screen("beranda")       // Denno
    data object Transaksi : Screen("transaksi")   // Denno
    data object Catat : Screen("catat")           // Metteu (Tombol +)
    data object Anggaran : Screen("anggaran")     // Metteu
    data object Analisis : Screen("analisis")     // Annita (UC-3)

    // Halaman Sekunder (Tanpa Navbar)
    data object DetailKategori : Screen("detail_kategori/{categoryId}") {
        fun createRoute(categoryId: String) = "detail_kategori/$categoryId"
    }
    data object Profil : Screen("profil")               // Annita
    data object AturAnggaran : Screen("atur_anggaran?categoryId={categoryId}") {  // Metteu
        fun createRoute(categoryId: String? = null) =
            if (categoryId.isNullOrBlank()) "atur_anggaran" else "atur_anggaran?categoryId=$categoryId"
    }
    data object Pengaturan : Screen("pengaturan")
}