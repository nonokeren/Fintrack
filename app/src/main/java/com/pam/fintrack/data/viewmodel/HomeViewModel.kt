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

data class HomeUiState(
    val isLoading: Boolean = false,
    val totalBalance: Long = 0L,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val transactions: List<TransactionDto> = emptyList(),
    val categoryMap: Map<String, CategoryDto> = emptyMap(),
    val errorMessage: String? = null
)

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun fetchDashboardData(userId: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val categories = RetrofitClient.apiService.getCategories()
                val allTransactions = RetrofitClient.apiService.getAllTransactions()

                val userTransactions = if (!userId.isNullOrBlank()) {
                    allTransactions.filter { it.userId == userId || it.userId == null }
                } else {
                    allTransactions
                }

                val income = userTransactions
                    .filter { it.type.equals("income", ignoreCase = true) }
                    .sumOf { it.amount }

                val expense = userTransactions
                    .filter { it.type.equals("expense", ignoreCase = true) }
                    .sumOf { it.amount }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        totalBalance = income - expense,
                        totalIncome = income,
                        totalExpense = expense,
                        transactions = userTransactions,
                        categoryMap = categories.associateBy { cat -> cat.id }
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