package com.pam.fintrack.viewmodel

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pam.fintrack.data.model.CategorySummary
import com.pam.fintrack.data.model.FrequentItem
import com.pam.fintrack.data.model.TransactionItem
import com.pam.fintrack.data.remote.CategoryDto
import com.pam.fintrack.data.remote.RetrofitClient
import com.pam.fintrack.data.remote.TransactionDto
import com.pam.fintrack.ui.theme.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

enum class AnalyticsPeriod(val label: String) {
    THIS_WEEK("Minggu ini"),
    THIS_MONTH("Bulan ini"),
    CUSTOM("Pilih tanggal")
}

data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.THIS_MONTH,
    val customStartMillis: Long? = null,
    val customEndMillis: Long? = null,
    val periodSubtitle: String = "Bulan ini",
    val comparisonSubtitle: String = "vs bulan lalu",
    val categories: List<CategorySummary> = emptyList(),
    val totalExpense: Long = 0L,
    val errorMessage: String? = null
)

class AnalyticsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState(isLoading = false))
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    private var cachedCategories: List<CategoryDto> = emptyList()
    private var cachedUserTransactions: List<TransactionDto> = emptyList()
    private var activeUserId: String? = null

    fun fetchAnalyticsData(currentUserId: String? = activeUserId) {
        activeUserId = currentUserId

        // Jika belum login / userId kosong, paksa tampilkan empty state
        if (currentUserId.isNullOrBlank()) {
            cachedUserTransactions = emptyList()
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                categories = emptyList(),
                totalExpense = 0L,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                cachedCategories = RetrofitClient.apiService.getCategories()
                val remoteTransactions = RetrofitClient.apiService.getExpenseTransactions(userIdFilter = "eq.$currentUserId")

                // Hanya ambil transaksi milik user yang sedang login (abaikan user_id == null)
                cachedUserTransactions = remoteTransactions.filter {
                    !it.userId.isNullOrBlank() && it.userId.equals(currentUserId, ignoreCase = true)
                }

                applyPeriodFilter(
                    period = _uiState.value.selectedPeriod,
                    startMillis = _uiState.value.customStartMillis,
                    endMillis = _uiState.value.customEndMillis
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Gagal memuat data: ${e.localizedMessage}"
                )
            }
        }
    }

    // Panggil saat Logout agar cache data akun sebelumnya bersih
    fun clearAnalyticsData() {
        activeUserId = null
        cachedUserTransactions = emptyList()
        _uiState.value = AnalyticsUiState(isLoading = false)
    }

    fun selectPeriod(period: AnalyticsPeriod) {
        _uiState.value = _uiState.value.copy(selectedPeriod = period, errorMessage = null)
        if (cachedCategories.isEmpty() && !activeUserId.isNullOrBlank()) {
            fetchAnalyticsData(activeUserId)
        } else {
            applyPeriodFilter(
                period = period,
                startMillis = _uiState.value.customStartMillis,
                endMillis = _uiState.value.customEndMillis
            )
        }
    }

    fun setCustomDateRange(startMillis: Long, endMillis: Long) {
        _uiState.value = _uiState.value.copy(
            selectedPeriod = AnalyticsPeriod.CUSTOM,
            customStartMillis = startMillis,
            customEndMillis = endMillis,
            errorMessage = null
        )
        if (cachedCategories.isEmpty() && !activeUserId.isNullOrBlank()) {
            fetchAnalyticsData(activeUserId)
        } else {
            applyPeriodFilter(
                period = AnalyticsPeriod.CUSTOM,
                startMillis = startMillis,
                endMillis = endMillis
            )
        }
    }

    private fun applyPeriodFilter(
        period: AnalyticsPeriod,
        startMillis: Long?,
        endMillis: Long?
    ) {
        val zone = ZoneId.systemDefault()
        val systemToday = LocalDate.now(zone)
        // Gunakan tanggal transaksi terbaru jika jam emulator tidak di 2026
        val today = if (systemToday.year != 2026) {
            cachedUserTransactions
                .mapNotNull { parseLocalDate(it.transactionDate) }
                .maxOrNull() ?: systemToday
        } else {
            systemToday
        }

        val formatter = DateTimeFormatter.ofPattern("d MMM", Locale("id", "ID"))

        val (startDate, endDate, prevStart, prevEnd, compLabel) = when (period) {
            AnalyticsPeriod.THIS_WEEK -> {
                val startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                val prevWeekStart = startOfWeek.minusWeeks(1)
                val prevWeekEnd = startOfWeek.minusDays(1)
                FilterRange(startOfWeek, today, prevWeekStart, prevWeekEnd, "vs minggu lalu")
            }
            AnalyticsPeriod.THIS_MONTH -> {
                val startOfMonth = today.withDayOfMonth(1)
                val prevMonthStart = startOfMonth.minusMonths(1)
                val prevMonthEnd = startOfMonth.minusDays(1)
                FilterRange(startOfMonth, today, prevMonthStart, prevMonthEnd, "vs bulan lalu")
            }
            AnalyticsPeriod.CUSTOM -> {
                val sDate = startMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneId.of("UTC")).toLocalDate()
                } ?: today.withDayOfMonth(1)
                val eDate = endMillis?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneId.of("UTC")).toLocalDate()
                } ?: today

                val daysSpan = (eDate.toEpochDay() - sDate.toEpochDay() + 1).coerceAtLeast(1)
                val pEnd = sDate.minusDays(1)
                val pStart = pEnd.minusDays(daysSpan - 1)
                FilterRange(sDate, eDate, pStart, pEnd, "vs periode sblmnya")
            }
        }

        val periodLabel = if (period == AnalyticsPeriod.CUSTOM) {
            "${startDate.format(formatter)} – ${endDate.format(formatter)}"
        } else {
            period.label
        }

        val currentTrx = cachedUserTransactions.filter { trx ->
            val d = parseLocalDate(trx.transactionDate)
            d != null && !d.isBefore(startDate) && !d.isAfter(endDate)
        }

        val prevTrx = cachedUserTransactions.filter { trx ->
            val d = parseLocalDate(trx.transactionDate)
            d != null && !d.isBefore(prevStart) && !d.isAfter(prevEnd)
        }

        val totalCurrentExpense = currentTrx.sumOf { it.amount }

        if (totalCurrentExpense == 0L) {
            _uiState.value = _uiState.value.copy(
                isLoading = false,
                selectedPeriod = period,
                customStartMillis = startMillis,
                customEndMillis = endMillis,
                periodSubtitle = periodLabel,
                comparisonSubtitle = compLabel,
                categories = emptyList(),
                totalExpense = 0L
            )
            return
        }

        val summaries = cachedCategories.mapNotNull { cat ->
            val catCurrentTrx = currentTrx.filter { it.categoryId == cat.id }
            val catPrevTrx = prevTrx.filter { it.categoryId == cat.id }

            val currentAmount = catCurrentTrx.sumOf { it.amount }
            if (currentAmount == 0L) return@mapNotNull null

            val prevAmount = catPrevTrx.sumOf { it.amount }
            val percentage = ((currentAmount.toDouble() / totalCurrentExpense) * 100).roundToInt()
            val trend = if (prevAmount > 0) {
                (((currentAmount - prevAmount).toDouble() / prevAmount) * 100).roundToInt()
            } else 0

            val frequentItems = catCurrentTrx
                .groupBy { it.title }
                .map { (title, list) ->
                    FrequentItem(
                        name = title,
                        count = list.size,
                        totalAmount = list.sumOf { it.amount }
                    )
                }
                .sortedByDescending { it.totalAmount }

            val biggestTrx = catCurrentTrx
                .sortedByDescending { it.amount }
                .map { trx ->
                    TransactionItem(
                        id = trx.id,
                        title = trx.title,
                        categoryName = cat.name,
                        amount = trx.amount,
                        dateTime = trx.transactionDate.take(10),
                        hasReceipt = trx.hasReceipt
                    )
                }

            val (color, containerColor, icon) = when (cat.id) {
                "makanan" -> Triple(WR00, WR01.copy(alpha = 0.6f), Icons.Outlined.Restaurant)
                "transportasi" -> Triple(PR05, PR01, Icons.Outlined.DirectionsCar)
                "belanja" -> Triple(DR00, DR01, Icons.Outlined.ShoppingBag)
                else -> Triple(NE05, NE02.copy(alpha = 0.5f), Icons.Outlined.GridView)
            }

            CategorySummary(
                id = cat.id,
                name = cat.name,
                amount = currentAmount,
                previousAmount = prevAmount,
                percentage = percentage,
                trendPercentage = trend,
                color = color,
                containerColor = containerColor,
                icon = icon,
                topItems = frequentItems,
                biggestTransactions = biggestTrx
            )
        }.sortedByDescending { it.amount }

        _uiState.value = _uiState.value.copy(
            isLoading = false,
            selectedPeriod = period,
            customStartMillis = startMillis,
            customEndMillis = endMillis,
            periodSubtitle = periodLabel,
            comparisonSubtitle = compLabel,
            categories = summaries,
            totalExpense = totalCurrentExpense
        )
    }

    private fun parseLocalDate(rawDate: String): LocalDate? {
        return try {
            LocalDate.parse(rawDate.trim().take(10))
        } catch (e: Exception) {
            null
        }
    }

    private data class FilterRange(
        val start: LocalDate,
        val end: LocalDate,
        val prevStart: LocalDate,
        val prevEnd: LocalDate,
        val comparisonLabel: String
    )
}