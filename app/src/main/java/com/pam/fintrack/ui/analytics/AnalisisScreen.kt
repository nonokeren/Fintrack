package com.pam.fintrack.ui.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pam.fintrack.data.model.CategorySummary
import com.pam.fintrack.ui.theme.*
import com.pam.fintrack.viewmodel.AnalyticsPeriod
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalisisScreen(
    categories: List<CategorySummary> = emptyList(),
    selectedPeriod: AnalyticsPeriod = AnalyticsPeriod.THIS_MONTH,
    periodSubtitle: String = "Bulan ini",
    comparisonSubtitle: String = "vs bulan lalu",
    errorMessage: String? = null,
    onPeriodSelected: (AnalyticsPeriod) -> Unit = {},
    onCustomDateRangeSelected: (Long, Long) -> Unit = { _, _ -> },
    onCategoryClick: (String) -> Unit,
    onAddExpenseClick: () -> Unit = {}
) {
    var showDateRangePicker by remember { mutableStateOf(false) }
    val dateRangePickerState = rememberDateRangePickerState()
    val totalExpense = remember(categories) { categories.sumOf { it.amount } }

    // Dialog Kalender untuk "Pilih tanggal"
    if (showDateRangePicker) {
        DatePickerDialog(
            onDismissRequest = { showDateRangePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val start = dateRangePickerState.selectedStartDateMillis
                        val end = dateRangePickerState.selectedEndDateMillis ?: start
                        if (start != null && end != null) {
                            onCustomDateRangeSelected(start, end)
                        }
                        showDateRangePicker = false
                    },
                    enabled = dateRangePickerState.selectedStartDateMillis != null
                ) {
                    Text("Terapkan", color = PR05, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDateRangePicker = false }) {
                    Text("Batal", color = NE06)
                }
            }
        ) {
            DateRangePicker(
                state = dateRangePickerState,
                title = {
                    Text(
                        text = "Pilih rentang tanggal",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                showModeToggle = false,
                modifier = Modifier.height(460.dp)
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA)),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 100.dp // Memberi ruang ekstra agar item paling bawah bisa di-scroll penuh di atas BottomBar
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header
        item {
            Column {
                Text(
                    text = "Analisis",
                    style = MaterialTheme.typography.headlineMedium,
                    color = NE09
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Ke mana uangmu paling banyak habis",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NE06
                )
            }
        }

        // 2. Filter Chips Periode
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AnalyticsPeriod.entries.forEach { period ->
                    val isSelected = selectedPeriod == period
                    val chipText = if (period == AnalyticsPeriod.CUSTOM && isSelected) {
                        periodSubtitle
                    } else {
                        period.label
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) PR05 else PR01.copy(alpha = 0.6f),
                        modifier = Modifier.clickable {
                            if (period == AnalyticsPeriod.CUSTOM) {
                                showDateRangePicker = true
                            } else {
                                onPeriodSelected(period)
                            }
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            if (period == AnalyticsPeriod.CUSTOM) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (isSelected) Color.White else NE07,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = chipText,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.White else NE07
                            )
                        }
                    }
                }
            }
        }

        // Pesan error jika gagal menarik data dari Supabase
        if (!errorMessage.isNullOrBlank()) {
            item {
                Text(
                    text = errorMessage,
                    color = DR00,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // EMPTY STATE: Jika belum ada pengeluaran pada periode ini
        if (categories.isEmpty() || totalExpense == 0L) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(PR01),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ReceiptLong,
                                contentDescription = "Belum ada pengeluaran",
                                tint = PR05,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Belum ada pengeluaran",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NE09
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kamu belum menambahkan pengeluaran pada periode ${periodSubtitle.lowercase()}. Yuk catat transaksimu!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NE06,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onAddExpenseClick,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PR05),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tambah Pengeluaran",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        } else {
            // 3. Kartu Insight Utama
            item {
                val topCategory = categories.first()
                val trendDescription = when {
                    topCategory.previousAmount == 0L -> "kategori tertinggi pada periode ini."
                    topCategory.trendPercentage > 0 -> "naik ${topCategory.trendPercentage}% ${comparisonSubtitle}."
                    topCategory.trendPercentage < 0 -> "turun ${kotlin.math.abs(topCategory.trendPercentage)}% ${comparisonSubtitle}."
                    else -> "sama seperti periode sebelumnya."
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PR05),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${topCategory.name} menghabiskan ${topCategory.percentage}% pengeluaranmu, $trendDescription",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                lineHeight = 22.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Coba pasang batas lebih ketat.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PR02
                            )
                        }
                    }
                }
            }

            // 4. Kartu Donut Chart & Legenda
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(145.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DonutChart(categories = categories)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Total keluar",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NE06
                                )
                                Text(
                                    text = formatShortRupiah(totalExpense),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NE09
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(18.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            categories.forEach { category ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onCategoryClick(category.id) },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(category.color)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = category.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = NE08
                                        )
                                    }
                                    Text(
                                        text = "${category.percentage}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NE09
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ketuk bagian untuk detail",
                                style = MaterialTheme.typography.bodySmall,
                                color = NE05
                            )
                        }
                    }
                }
            }

            // 5. Header Section Peringkat Kategori
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Peringkat kategori",
                        style = MaterialTheme.typography.titleLarge,
                        color = NE09
                    )
                    Text(
                        text = comparisonSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = NE06
                    )
                }
            }

            // 6. Daftar Peringkat Kategori (LazyList Items)
            itemsIndexed(
                items = categories,
                key = { _, item -> item.id }
            ) { index, category ->
                CategoryRankItem(
                    rank = index + 1,
                    category = category,
                    onClick = { onCategoryClick(category.id) }
                )
            }
        }
    }
}

private fun formatShortRupiah(amount: Long): String {
    return when {
        amount >= 1_000_000L -> String.format(Locale("id", "ID"), "Rp %.1f jt", amount / 1_000_000.0)
        amount >= 1_000L -> String.format(Locale("id", "ID"), "Rp %d rb", amount / 1_000L)
        else -> "Rp $amount"
    }
}
fun formatRupiah(amount: Long): String {
    val format = java.text.NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}
@Composable
fun DonutChart(
    categories: List<CategorySummary>,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 22.dp.toPx()
        val diameter = size.minDimension - strokeWidth
        val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
        var startAngle = -90f

        categories.forEach { category ->
            val sweepAngle = (category.percentage / 100f) * 360f
            drawArc(
                color = category.color,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            startAngle += sweepAngle
        }
    }
}

@Composable
fun CategoryRankItem(
    rank: Int,
    category: CategorySummary,
    onClick: () -> Unit
) {
    val isUp = category.trendPercentage > 0
    val badgeBg = if (isUp) DR01 else SS01
    val badgeText = if (isUp) DR00 else SS00

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$rank",
                style = MaterialTheme.typography.labelMedium,
                color = NE05,
                modifier = Modifier.width(18.dp)
            )

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(category.containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = category.name,
                    tint = category.color,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = NE09
                )
                Text(
                    text = formatRupiah(category.amount),
                    style = MaterialTheme.typography.bodySmall,
                    color = NE06
                )
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { category.percentage / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = category.color,
                    trackColor = PR01.copy(alpha = 0.5f)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${category.percentage}%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NE09
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = null,
                            tint = badgeText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${kotlin.math.abs(category.trendPercentage)}%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeText
                        )
                    }
                }
            }
        }
    }
}