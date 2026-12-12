package com.pam.fintrack.data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pam.fintrack.data.remote.CategoryDto
import com.pam.fintrack.data.remote.RetrofitClient
import com.pam.fintrack.data.remote.TransactionDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

data class CategoryBreakdownItem(
    val categoryName: String,
    val colorHex: String,
    val amount: Long,
    val percentage: Float
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val totalBalance: Long = 0L,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val transactions: List<TransactionDto> = emptyList(),
    val categoryMap: Map<String, CategoryDto> = emptyMap(),
    val errorMessage: String? = null,
    // Widget 1: Pengeluaran Hari Ini
    val todayExpense: Long = 0L,
    val todayTransactionCount: Int = 0,
    val dailySafeLimit: Long = 0L,
    // Widget 2: Sisa Anggaran
    val totalBudgetLimit: Long = 0L,
    val remainingBudget: Long = 0L,
    val lowestBudgetCategoryName: String? = null,
    val lowestBudgetRemaining: Long = 0L,
    // Widget 3: Kategori Terbesar Bulan Ini
    val topCategoryName: String = "Belum ada",
    val topCategoryColorHex: String = "#F59E0B",
    val topCategoryPercentage: Int = 0,
    val topCategoryChangePercent: Int? = null,
    val monthCategoryBreakdown: List<CategoryBreakdownItem> = emptyList()
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun fetchDashboardData(userId: String?) {
        // Jika belum login / userId kosong, reset state agar data akun lain tidak muncul
        if (userId.isNullOrBlank()) {
            _uiState.value = HomeUiState(isLoading = false)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val categories = RetrofitClient.apiService.getCategories()
                val allTransactions = RetrofitClient.apiService.getAllTransactions(
                    userIdFilter = "eq.$userId"
                )
                val catMap = categories.associateBy { it.id }

                // Hanya ambil transaksi milik userId yang sedang login (tanpa user_id == null)
                val userTransactions = allTransactions.filter {
                    !it.userId.isNullOrBlank() && it.userId.equals(userId, ignoreCase = true)
                }

                val income = userTransactions
                    .filter { it.type.equals("income", ignoreCase = true) }
                    .sumOf { it.amount }

                val expenses = userTransactions
                    .filter { it.type.equals("expense", ignoreCase = true) }

                val totalExpense = expenses.sumOf { it.amount }

                // --- Perhitungan Tanggal ---
                val todayStr = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val currentMonthPrefix = YearMonth.now().toString() // yyyy-MM
                val prevMonthPrefix = YearMonth.now().minusMonths(1).toString()

                // 1. Pengeluaran Hari Ini
                val todayExpenses = expenses.filter { it.transactionDate.startsWith(todayStr) }
                val todayExpenseSum = todayExpenses.sumOf { it.amount }
                val todayTxCount = userTransactions.count { it.transactionDate.startsWith(todayStr) }

                // 2. Anggaran & Batas Aman Harian (dari budget_limit kategori)
                val monthExpenses = expenses.filter { it.transactionDate.startsWith(currentMonthPrefix) }
                val totalBudget = categories.sumOf { it.budgetLimit }
                val totalMonthExpense = monthExpenses.sumOf { it.amount }
                val remainingBudget = (totalBudget - totalMonthExpense).coerceAtLeast(0L)
                val dailySafe = if (totalBudget > 0L) totalBudget / 30L else 50_000L

                val categoryRemains = categories
                    .filter { it.budgetLimit > 0L }
                    .map { cat ->
                        val spent = monthExpenses.filter { it.categoryId == cat.id }.sumOf { it.amount }
                        cat.name to (cat.budgetLimit - spent)
                    }
                val lowestCat = categoryRemains.minByOrNull { it.second }

                // 3. Kategori Terbesar Bulan Ini
                val groupedByCat = monthExpenses.groupBy { it.categoryId }
                    .mapValues { entry -> entry.value.sumOf { it.amount } }
                    .toList()
                    .sortedByDescending { it.second }

                val breakdown = if (totalMonthExpense > 0L) {
                    groupedByCat.map { (catId, amt) ->
                        val cat = catMap[catId]
                        CategoryBreakdownItem(
                            categoryName = cat?.name ?: "Lainnya",
                            colorHex = cat?.colorHex ?: "#3B82F6",
                            amount = amt,
                            percentage = amt.toFloat() / totalMonthExpense.toFloat()
                        )
                    }
                } else emptyList()

                val topPair = groupedByCat.firstOrNull()
                val topCatDto = topPair?.let { catMap[it.first] }
                val topPct = if (topPair != null && totalMonthExpense > 0L) {
                    ((topPair.second * 100.0) / totalMonthExpense).toInt()
                } else 0

                val prevMonthTopSpent = if (topPair != null) {
                    expenses.filter {
                        it.transactionDate.startsWith(prevMonthPrefix) && it.categoryId == topPair.first
                    }.sumOf { it.amount }
                } else 0L

                val changePct = if (topPair != null && prevMonthTopSpent > 0L) {
                    (((topPair.second - prevMonthTopSpent) * 100.0) / prevMonthTopSpent).toInt()
                } else null

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        totalBalance = income - totalExpense,
                        totalIncome = income,
                        totalExpense = totalExpense,
                        transactions = userTransactions,
                        categoryMap = catMap,
                        todayExpense = todayExpenseSum,
                        todayTransactionCount = todayTxCount,
                        dailySafeLimit = dailySafe,
                        totalBudgetLimit = totalBudget,
                        remainingBudget = remainingBudget,
                        lowestBudgetCategoryName = lowestCat?.first,
                        lowestBudgetRemaining = lowestCat?.second?.coerceAtLeast(0L) ?: 0L,
                        topCategoryName = topCatDto?.name ?: "Belum ada",
                        topCategoryColorHex = topCatDto?.colorHex ?: "#F59E0B",
                        topCategoryPercentage = topPct,
                        topCategoryChangePercent = changePct,
                        monthCategoryBreakdown = breakdown
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat data: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun clearDashboardData() {
        _uiState.value = HomeUiState(isLoading = false)
    }

    fun deleteTransaction(transactionId: String, userId: String?) {
        viewModelScope.launch {
            try {
                RetrofitClient.apiService.deleteTransaction("eq.$transactionId")
                fetchDashboardData(userId)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = "Gagal menghapus transaksi: ${e.localizedMessage}")
                }
            }
        }
    }

    fun updateTransaction(
        transactionId: String,
        title: String,
        amount: Long,
        type: String,
        categoryId: String,
        transactionDate: String,
        userId: String?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val body = mapOf(
                    "title" to title,
                    "amount" to amount,
                    "type" to type,
                    "category_id" to categoryId,
                    "transaction_date" to transactionDate
                )
                RetrofitClient.apiService.updateTransaction("eq.$transactionId", body)
                fetchDashboardData(userId)
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memperbarui transaksi: ${e.localizedMessage}"
                    )
                }
            }
        }
    }
}