package com.pam.fintrack.data.repository

import com.pam.fintrack.data.model.BudgetStatus
import com.pam.fintrack.data.remote.BudgetUpsert
import com.pam.fintrack.data.remote.CategoryDto
import com.pam.fintrack.data.remote.NewTransactionDto
import com.pam.fintrack.data.remote.RetrofitClient
import com.pam.fintrack.data.remote.SupabaseApiService
import com.pam.fintrack.data.remote.TransactionDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate
import java.time.YearMonth

fun currentPeriod(): String = YearMonth.now().toString()

private val URUTAN = listOf("tabungan", "makanan", "transportasi", "belanja", "lainnya")
fun sortOf(categoryId: String): Int = URUTAN.indexOf(categoryId.lowercase()).let { if (it < 0) 99 else it }

class BudgetRepository(private val api: SupabaseApiService = RetrofitClient.apiService) {
    private fun requireUser(userId: String?): String =
        userId?.takeIf { it.isNotBlank() } ?: throw IllegalStateException("Silakan login terlebih dahulu")

    suspend fun categories(): List<CategoryDto> = withContext(Dispatchers.IO) {
        api.getCategories().sortedBy { sortOf(it.id) }
    }

    private suspend fun monthTransactions(userId: String, period: String): List<TransactionDto> {
        val bulan = YearMonth.parse(period)
        return api.getUserTransactionsInRange(
            userIdFilter = "eq.$userId",
            dateFilters = listOf("gte.${bulan.atDay(1)}", "lt.${bulan.plusMonths(1).atDay(1)}")
        )
    }

    suspend fun budgetStatus(userId: String?, period: String = currentPeriod()): List<BudgetStatus> =
        withContext(Dispatchers.IO) {
            val uid = requireUser(userId)
            val categories = api.getCategories()
            val limits = api.getBudgets("eq.$uid", "eq.$period").associate { it.categoryId to it.amount }
            val spent = monthTransactions(uid, period)
                .filter { it.type.equals("expense", ignoreCase = true) }
                .groupBy { it.categoryId }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
            categories.filter { limits.containsKey(it.id) }.map { c ->
                BudgetStatus(
                    categoryId = c.id,
                    name = c.name,
                    isSavings = c.id.equals("tabungan", ignoreCase = true),
                    sort = sortOf(c.id),
                    limitAmount = limits[c.id] ?: 0,
                    usedAmount = spent[c.id] ?: 0
                )
            }.sortedBy { it.sort }
        }

    suspend fun monthlyIncome(userId: String?, period: String = currentPeriod()): Long =
        withContext(Dispatchers.IO) {
            monthTransactions(requireUser(userId), period)
                .filter { it.type.equals("income", ignoreCase = true) }
                .sumOf { it.amount }
        }

    suspend fun saveBudgets(userId: String?, amounts: Map<String, Long>, period: String = currentPeriod()) =
        withContext(Dispatchers.IO) {
            val uid = requireUser(userId)
            val body = amounts.map { (categoryId, amount) -> BudgetUpsert(uid, period, categoryId, amount) }
            val response = api.upsertBudgets(body)
            if (!response.isSuccessful) throw IOException("Gagal menyimpan anggaran (${response.code()})")
        }

    suspend fun addTransaction(
        userId: String?,
        type: String,
        amount: Long,
        categoryId: String,
        title: String,
        date: LocalDate,
        hasReceipt: Boolean
    ) = withContext(Dispatchers.IO) {
        val response = api.insertTransaction(
            NewTransactionDto(requireUser(userId), categoryId, title, type, amount, date.toString(), hasReceipt)
        )
        if (!response.isSuccessful) throw IOException("Gagal menyimpan transaksi (${response.code()})")
    }
}
