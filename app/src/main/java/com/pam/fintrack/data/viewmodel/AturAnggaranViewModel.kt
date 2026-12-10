package com.pam.fintrack.data.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.pam.fintrack.data.local.AppPrefs
import com.pam.fintrack.data.remote.CategoryDto
import com.pam.fintrack.data.repository.BudgetRepository
import com.pam.fintrack.data.repository.currentPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

data class AturUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val uangText: String = "",
    val periodeLabel: String = "",
    val ingatkanPersen: Int = 80,
    val categories: List<CategoryDto> = emptyList(),
    val inputs: Map<String, String> = emptyMap()
) {
    val uang: Long get() = uangText.toLongOrNull() ?: 0
    val totalDibagi: Long get() = inputs.values.sumOf { it.toLongOrNull() ?: 0 }
    val belumDibagi: Long get() = uang - totalDibagi
}

class AturAnggaranViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val repository = BudgetRepository()
    private val prefs = AppPrefs(application)
    private val period = currentPeriod()
    private var userId: String? = null

    val focusCategoryId: String? = savedStateHandle.get<String>("categoryId")?.takeIf { it.isNotBlank() }

    private val _uiState = MutableStateFlow(AturUiState())
    val uiState: StateFlow<AturUiState> = _uiState.asStateFlow()

    fun load(userId: String?) {
        this.userId = userId
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            try {
                val categories = repository.categories()
                val limits = repository.budgetStatus(userId, period).associate { it.categoryId to it.limitAmount }
                val uang = prefs.uangBulanIni(period) ?: repository.monthlyIncome(userId, period)
                val bulan = YearMonth.parse(period)
                val namaBulan = bulan.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID")))
                _uiState.value = AturUiState(
                    loading = false,
                    uangText = if (uang > 0) uang.toString() else "",
                    periodeLabel = "Periode 1 – ${bulan.lengthOfMonth()} $namaBulan",
                    ingatkanPersen = prefs.ingatkanPersen,
                    categories = categories,
                    inputs = categories.associate { c ->
                        c.id to (limits[c.id]?.takeIf { it > 0 }?.toString() ?: "")
                    }
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, error = e.message ?: "Tidak bisa terhubung ke server") }
            }
        }
    }

    private fun angka(text: String) = text.filter { it.isDigit() }.trimStart('0').take(12)

    fun onUangChange(text: String) = _uiState.update { it.copy(uangText = angka(text)) }

    fun onAmountChange(categoryId: String, text: String) =
        _uiState.update { it.copy(inputs = it.inputs + (categoryId to angka(text))) }

    fun save(onDone: (String) -> Unit) {
        val s = _uiState.value
        val amounts = s.inputs.mapValues { it.value.toLongOrNull() ?: 0 }
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null) }
            try {
                repository.saveBudgets(userId, amounts, period)
                prefs.simpanUangBulanIni(period, s.uang)
                _uiState.update { it.copy(saving = false) }
                onDone("Anggaran disimpan")
            } catch (e: Exception) {
                _uiState.update { it.copy(saving = false, error = e.message ?: "Gagal menyimpan") }
            }
        }
    }
}
