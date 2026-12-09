package com.pam.fintrack.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategorySummary(
    val id: String,
    val name: String,
    val amount: Long,
    val previousAmount: Long,
    val percentage: Int,
    val trendPercentage: Int, // Positif = naik (merah), Negatif = turun (hijau)
    val color: Color,
    val containerColor: Color,
    val icon: ImageVector,
    val topItems: List<FrequentItem>,
    val biggestTransactions: List<TransactionItem>
)

data class FrequentItem(
    val name: String,
    val count: Int,
    val totalAmount: Long
)

data class TransactionItem(
    val id: String,
    val title: String,
    val categoryName: String,
    val amount: Long,
    val dateTime: String,
    val hasReceipt: Boolean = false
)

data class UserProfile(
    val name: String,
    val email: String,
    val initial: String,
    val transactionCount: Int,
    val categoryCount: Int,
    val joinDate: String
)