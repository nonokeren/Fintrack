package com.pam.fintrack.data.dummy

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.ui.graphics.Color
import com.pam.fintrack.data.model.CategorySummary
import com.pam.fintrack.data.model.FrequentItem
import com.pam.fintrack.data.model.TransactionItem
import com.pam.fintrack.data.model.UserProfile
import com.pam.fintrack.ui.theme.DR00
import com.pam.fintrack.ui.theme.DR01
import com.pam.fintrack.ui.theme.NE02
import com.pam.fintrack.ui.theme.NE05
import com.pam.fintrack.ui.theme.PR01
import com.pam.fintrack.ui.theme.PR05
import com.pam.fintrack.ui.theme.WR00
import com.pam.fintrack.ui.theme.WR01

object DummyData {
    val currentUser = UserProfile(
        name = "Metteu",
        email = "metteu@email.com",
        initial = "M",
        transactionCount = 128,
        categoryCount = 5,
        joinDate = "Nov 2026"
    )

    val categorySummaries = listOf(
        CategorySummary(
            id = "makanan",
            name = "Makanan",
            amount = 1_493_000L,
            previousAmount = 1_150_000L,
            percentage = 60,
            trendPercentage = 30,
            color = WR00,
            containerColor = WR01.copy(alpha = 0.6f),
            icon = Icons.Outlined.Restaurant,
            topItems = listOf(
                FrequentItem("Kopi Susu", 12, 336_000L),
                FrequentItem("Makan Siang", 15, 675_000L)
            ),
            biggestTransactions = listOf(
                TransactionItem("t1", "Traktir Ulang Tahun", "Makanan", 150_000L, "12 Nov · 19:30", true),
                TransactionItem("t2", "Makan Bareng Tim", "Makanan", 85_000L, "14 Nov · 12:10", false),
                TransactionItem("t3", "Makan Siang", "Makanan", 45_000L, "18 Nov · 12:30", true)
            )
        ),
        CategorySummary(
            id = "transportasi",
            name = "Transportasi",
            amount = 600_000L,
            previousAmount = 652_000L,
            percentage = 24,
            trendPercentage = -8,
            color = PR05,
            containerColor = PR01,
            icon = Icons.Outlined.DirectionsCar,
            topItems = listOf(
                FrequentItem("Ojek Online", 18, 360_000L),
                FrequentItem("Isi Bensin", 4, 240_000L)
            ),
            biggestTransactions = listOf(
                TransactionItem("t4", "Isi Bensin Full Tank", "Transportasi", 100_000L, "10 Nov · 08:15", true),
                TransactionItem("t5", "Grab ke Stasiun", "Transportasi", 48_000L, "15 Nov · 17:40", false)
            )
        ),
        CategorySummary(
            id = "belanja",
            name = "Belanja",
            amount = 350_000L,
            previousAmount = 280_000L,
            percentage = 14,
            trendPercentage = 25,
            color = DR00,
            containerColor = DR01,
            icon = Icons.Outlined.ShoppingBag,
            topItems = listOf(
                FrequentItem("Kebutuhan Kos", 3, 210_000L)
            ),
            biggestTransactions = listOf(
                TransactionItem("t6", "Skincare & Sabun", "Belanja", 185_000L, "05 Nov · 14:20", true),
                TransactionItem("t7", "Beli Alat Tulis", "Belanja", 75_000L, "11 Nov · 16:00", false)
            )
        ),
        CategorySummary(
            id = "lainnya",
            name = "Lainnya",
            amount = 60_000L,
            previousAmount = 90_000L,
            percentage = 2,
            trendPercentage = -33,
            color = NE05,
            containerColor = NE02.copy(alpha = 0.5f),
            icon = Icons.Outlined.GridView,
            topItems = listOf(
                FrequentItem("Parkir & Admin", 6, 60_000L)
            ),
            biggestTransactions = listOf(
                TransactionItem("t8", "Biaya Admin Bank", "Lainnya", 25_000L, "01 Nov · 09:00", false)
            )
        )
    )

    fun formatRupiah(amount: Long): String {
        return "Rp %,d".format(amount).replace(',', '.')
    }
}