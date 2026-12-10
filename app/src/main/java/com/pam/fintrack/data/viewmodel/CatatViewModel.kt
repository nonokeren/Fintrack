package com.pam.fintrack.data.viewmodel

import android.app.Application
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pam.fintrack.data.local.AppPrefs
import com.pam.fintrack.data.model.BudgetLevel
import com.pam.fintrack.data.model.BudgetStatus
import com.pam.fintrack.data.model.levelOf
import com.pam.fintrack.data.model.persenTerpakai
import com.pam.fintrack.data.remote.CategoryDto
import com.pam.fintrack.data.repository.BudgetRepository
import com.pam.fintrack.notification.BudgetNotifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.LocalDate
import kotlin.math.max

data class Pratinjau(val status: BudgetStatus, val terpakaiBaru: Long, val level: BudgetLevel) {
    val sisaBaru: Long get() = status.limitAmount - terpakaiBaru
    val persen: Int get() = persenTerpakai(terpakaiBaru, status.limitAmount)
    val ratio: Float get() = terpakaiBaru.toFloat() / status.limitAmount
}

data class CatatUiState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val error: String? = null,
    val type: String = "expense",
    val amountText: String = "",
    val categoryId: String? = null,
    val note: String = "",
    val date: LocalDate = LocalDate.now(),
    val fotoPreview: ImageBitmap? = null,
    val threshold: Float = 0.8f,
    val categories: List<CategoryDto> = emptyList(),
    val statuses: List<BudgetStatus> = emptyList()
) {
    val amount: Long get() = amountText.toLongOrNull() ?: 0
    val kategoriPengeluaran: List<CategoryDto> get() = categories.filter { !it.id.equals("tabungan", true) }
    val kategoriTerpilih: CategoryDto? get() = categories.firstOrNull { it.id == categoryId }
    val bisaSimpan: Boolean get() = amount > 0 && (type == "income" || categoryId != null) && !saving

    val pratinjau: Pratinjau?
        get() {
            if (type != "expense" || amount <= 0) return null
            val s = statuses.firstOrNull { it.categoryId == categoryId } ?: return null
            if (s.limitAmount <= 0) return null
            val baru = s.usedAmount + amount
            return Pratinjau(s, baru, levelOf(baru, s.limitAmount, threshold))
        }
}

class CatatViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BudgetRepository()
    private val prefs = AppPrefs(application)
    private var userId: String? = null

    private val _uiState = MutableStateFlow(CatatUiState(threshold = prefs.threshold))
    val uiState: StateFlow<CatatUiState> = _uiState.asStateFlow()

    fun load(userId: String? = this.userId) {
        this.userId = userId
        viewModelScope.launch {
            try {
                val categories = repository.categories()
                val statuses = runCatching { repository.budgetStatus(userId) }.getOrDefault(emptyList())
                _uiState.update {
                    it.copy(
                        loading = false, categories = categories, statuses = statuses,
                        categoryId = it.categoryId ?: categories.firstOrNull { c -> !c.id.equals("tabungan", true) }?.id
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(loading = false, error = e.message ?: "Tidak bisa terhubung ke server") }
            }
        }
    }

    fun onTypeChange(type: String) = _uiState.update { it.copy(type = type) }
    fun onAmountChange(text: String) =
        _uiState.update { it.copy(amountText = text.filter(Char::isDigit).trimStart('0').take(12)) }
    fun onCategoryChange(id: String) = _uiState.update { it.copy(categoryId = id) }
    fun onNoteChange(text: String) = _uiState.update { it.copy(note = text.take(100)) }
    fun onDateChange(date: LocalDate) = _uiState.update { it.copy(date = date) }
    fun hapusFoto() = _uiState.update { it.copy(fotoPreview = null) }

    fun onFotoDipilih(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            try {
                val preview = withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    var sample = 1
                    while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1280) sample *= 2
                    resolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                    }?.asImageBitmap() ?: throw IOException("Foto tidak bisa dibaca")
                }
                _uiState.update { it.copy(fotoPreview = preview, error = null) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message ?: "Foto tidak bisa dibaca") }
            }
        }
    }

    fun save(onDone: (String) -> Unit) {
        val s = _uiState.value
        if (!s.bisaSimpan) return
        val pratinjau = s.pratinjau
        val categoryId = if (s.type == "expense") s.categoryId!! else "lainnya"
        val title = s.note.trim().ifBlank {
            if (s.type == "income") "Pemasukan" else s.kategoriTerpilih?.name ?: "Pengeluaran"
        }
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = null) }
            try {
                repository.addTransaction(
                    userId = userId,
                    type = s.type,
                    amount = s.amount,
                    categoryId = categoryId,
                    title = title,
                    date = s.date,
                    hasReceipt = s.fotoPreview != null
                )
                if (pratinjau != null && pratinjau.level != BudgetLevel.AMAN) {
                    BudgetNotifier.notifyIfNeeded(
                        getApplication(), pratinjau.status.categoryId, pratinjau.status.name,
                        pratinjau.level, pratinjau.terpakaiBaru, pratinjau.status.limitAmount
                    )
                }
                _uiState.update { it.copy(saving = false) }
                onDone(if (s.type == "income") "Pemasukan dicatat" else "Pengeluaran dicatat")
            } catch (e: Exception) {
                _uiState.update { it.copy(saving = false, error = e.message ?: "Gagal menyimpan") }
            }
        }
    }
}
