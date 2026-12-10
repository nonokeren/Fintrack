package com.pam.fintrack.data.model

enum class BudgetLevel { AMAN, HAMPIR_HABIS, TERLEWAT }

data class BudgetStatus(
    val categoryId: String,
    val name: String,
    val isSavings: Boolean,
    val sort: Int,
    val limitAmount: Long,
    val usedAmount: Long
) {
    val remaining: Long get() = limitAmount - usedAmount
    val ratio: Float get() = if (limitAmount > 0) usedAmount.toFloat() / limitAmount else 0f
}

fun levelOf(used: Long, limit: Long, threshold: Float = 0.8f): BudgetLevel = when {
    limit <= 0 -> BudgetLevel.AMAN
    used > limit -> BudgetLevel.TERLEWAT
    used.toFloat() / limit >= threshold -> BudgetLevel.HAMPIR_HABIS
    else -> BudgetLevel.AMAN
}

fun persenTerpakai(used: Long, limit: Long): Int =
    if (limit <= 0) 0 else (used * 100 / limit).toInt()
