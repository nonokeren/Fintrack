package com.pam.fintrack.data.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pam.fintrack.data.local.AppPrefs
import com.pam.fintrack.data.model.BudgetLevel
import com.pam.fintrack.data.model.BudgetStatus
import com.pam.fintrack.data.model.levelOf
import com.pam.fintrack.data.model.persenTerpakai
import com.pam.fintrack.data.repository.BudgetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.floor

private val ID = Locale.forLanguageTag("id-ID")

data class BudgetItemUi(
    val status: BudgetStatus,
    val level: BudgetLevel,
    val prediksi: String
) {
    val persen: Int get() = persenTerpakai(status.usedAmount, status.limitAmount)
}

data class AnggaranUiState(
    val loading: Boolean = true,
    val error: String? = null,
    val items: List<BudgetItemUi> = emptyList(),
    val tabungan: BudgetStatus? = null,
    val totalAnggaran: Long = 0,
    val totalTerpakai: Long = 0,
    val bulan: String = "",
    val sisaHari: Int = 0
) {
    val kosong: Boolean get() = items.none { it.status.limitAmount > 0 } && (tabungan?.limitAmount ?: 0) <= 0
    val persen: Int get() = persenTerpakai(totalTerpakai, totalAnggaran)

    val peringatan: BudgetItemUi?
        get() = items.filter { it.level == BudgetLevel.TERLEWAT }.maxByOrNull { it.status.ratio }
            ?: items.filter { it.level == BudgetLevel.HAMPIR_HABIS }.maxByOrNull { it.status.ratio }
    val jumlahPeringatan: Int get() = items.count { it.level != BudgetLevel.AMAN }
}

class AnggaranViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BudgetRepository()
    private val prefs = AppPrefs(application)
    private var userId: String? = null

    private val _uiState = MutableStateFlow(AnggaranUiState())
    val uiState: StateFlow<AnggaranUiState> = _uiState.asStateFlow()

    fun load(userId: String? = this.userId) {
        this.userId = userId
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }
            try {
                val statuses = repository.budgetStatus(userId)
                val today = LocalDate.now()
                val threshold = prefs.threshold
                val pengeluaran = statuses.filter { !it.isSavings && it.limitAmount > 0 }
                _uiState.value = AnggaranUiState(
                    loading = false,
                    items = pengeluaran.map {
                        BudgetItemUi(it, levelOf(it.usedAmount, it.limitAmount, threshold), prediksi(it, today))
                    },
                    tabungan = statuses.firstOrNull { it.isSavings },
                    totalAnggaran = pengeluaran.sumOf { it.limitAmount },
                    totalTerpakai = pengeluaran.sumOf { it.usedAmount },
                    bulan = today.format(DateTimeFormatter.ofPattern("MMMM yyyy", ID)),
                    sisaHari = today.lengthOfMonth() - today.dayOfMonth
                )
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, error = e.message ?: "Tidak bisa terhubung ke server") }
            }
        }
    }

    private fun prediksi(s: BudgetStatus, today: LocalDate): String {
        if (s.usedAmount > s.limitAmount) return "Sudah lewat batas"
        if (s.usedAmount == 0L) return "Cukup sampai akhir bulan"
        val perHari = s.usedAmount.toDouble() / today.dayOfMonth
        val hariLagi = floor(s.remaining / perHari).toLong()
        if (hariLagi <= 0) return "Hampir habis hari ini"
        val tanggalHabis = today.plusDays(hariLagi)
        return if (tanggalHabis.month != today.month || tanggalHabis.year != today.year) {
            "Cukup sampai akhir bulan"
        } else {
            "Habis sekitar " + tanggalHabis.format(DateTimeFormatter.ofPattern("d MMM", ID))
        }
    }
}
