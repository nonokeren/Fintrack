package com.pam.fintrack.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pam.fintrack.data.remote.CategoryDto
import com.pam.fintrack.data.remote.TransactionDto
import com.pam.fintrack.data.viewmodel.HomeUiState
import com.pam.fintrack.ui.theme.NE06
import com.pam.fintrack.ui.theme.NE09
import com.pam.fintrack.ui.theme.PR05
import java.text.NumberFormat
import java.util.Locale

@Composable
fun BerandaScreen(
    userName: String,
    uiState: HomeUiState,
    onProfileClick: () -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onSeeBudgetClick: () -> Unit = {},
    onTopCategoryClick: (String) -> Unit = {},
    onTransactionClick: (TransactionDto) -> Unit
) {
    val initials = userName.trim()
        .split(" ")
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "U" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA)),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Profil
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PR05)
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Halo, $userName",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NE09
                    )
                    Text(
                        text = "Pantau ringkasan keuanganmu hari ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = NE06
                    )
                }
            }
        }

        // 2. Kartu Total Saldo, Pemasukan, & Pengeluaran
        item {
            BalanceSummaryCard(
                totalBalance = uiState.totalBalance,
                totalIncome = uiState.totalIncome,
                totalExpense = uiState.totalExpense
            )
        }

        // 3. Widget Pengeluaran Hari Ini
        item {
            TodayExpenseWidgetCard(
                todayExpense = uiState.todayExpense,
                dailySafeLimit = uiState.dailySafeLimit,
                transactionCount = uiState.todayTransactionCount
            )
        }

        // 4. Widget Sisa Anggaran
        item {
            RemainingBudgetWidgetCard(
                remainingBudget = uiState.remainingBudget,
                totalBudget = uiState.totalBudgetLimit,
                lowestCategoryName = uiState.lowestBudgetCategoryName,
                lowestCategoryRemaining = uiState.lowestBudgetRemaining,
                onSeeBudgetClick = onSeeBudgetClick
            )
        }

        // 5. Widget Kategori Terbesar Bulan Ini
        item {
            TopCategoryWidgetCard(
                uiState = uiState,
                onClick = {
                    val matchedCategoryId = uiState.categoryMap.values
                        .find { it.name.equals(uiState.topCategoryName, ignoreCase = true) }
                        ?.id
                        ?: uiState.topCategoryName.trim().lowercase()

                    if (matchedCategoryId.isNotBlank()) {
                        onTopCategoryClick(matchedCategoryId)
                    }
                }
            )
        }

        // 6. Header Section Transaksi Terbaru
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaksi Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NE09
                )
                Text(
                    text = "Lihat Semua",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PR05,
                    modifier = Modifier.clickable { onSeeAllTransactionsClick() }
                )
            }
        }

        // 7. Daftar 5 Transaksi Terbaru
        if (uiState.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PR05)
                }
            }
        } else if (uiState.errorMessage != null) {
            item {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else if (uiState.transactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Belum ada transaksi",
                            fontWeight = FontWeight.SemiBold,
                            color = NE09
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tekan tombol + di bawah untuk mulai mencatat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NE06
                        )
                    }
                }
            }
        } else {
            items(uiState.transactions.take(5), key = { it.id }) { transaction ->
                val category = uiState.categoryMap[transaction.categoryId]
                TransactionItemCard(
                    transaction = transaction,
                    category = category,
                    onClick = { onTransactionClick(transaction) }
                )
            }
        }
    }
}

@Composable
private fun TodayExpenseWidgetCard(
    todayExpense: Long,
    dailySafeLimit: Long,
    transactionCount: Int
) {
    val isOverLimit = dailySafeLimit > 0L && todayExpense > dailySafeLimit
    val progress = if (dailySafeLimit > 0L) {
        (todayExpense.toFloat() / dailySafeLimit.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val barColor = if (isOverLimit) Color(0xFFDC2626) else Color(0xFF16A34A)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Pengeluaran hari ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = NE06
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = formatRupiah(todayExpense),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = NE09
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isOverLimit) Color(0xFFFEE2E2) else Color(0xFFDCFCE7)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isOverLimit) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (isOverLimit) "Di atas batas aman" else "Dalam batas aman",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isOverLimit) Color(0xFFDC2626) else Color(0xFF15803D)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFF1F5F9))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(barColor)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Batas aman harian ${formatRupiah(dailySafeLimit)} · $transactionCount transaksi",
                style = MaterialTheme.typography.bodySmall,
                color = NE06
            )
        }
    }
}

@Composable
private fun RemainingBudgetWidgetCard(
    remainingBudget: Long,
    totalBudget: Long,
    lowestCategoryName: String?,
    lowestCategoryRemaining: Long,
    onSeeBudgetClick: () -> Unit
) {
    val progress = if (totalBudget > 0L) {
        ((totalBudget - remainingBudget).toFloat() / totalBudget.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PR05.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = PR05,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sisa anggaran",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = NE09
                    )
                    Text(
                        text = "${formatRupiah(remainingBudget)} dari ${formatRupiah(totalBudget)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NE06
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSeeBudgetClick() }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lihat",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PR05
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = PR05,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color(0xFFF1F5F9))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFEAB308))
                )
            }

            if (lowestCategoryName != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = Color(0xFFEAB308),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$lowestCategoryName tinggal ${formatRupiah(lowestCategoryRemaining)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = NE09
                    )
                }
            }
        }
    }
}

@Composable
private fun TopCategoryWidgetCard(
    uiState: HomeUiState,
    onClick: () -> Unit = {}
) {
    val badgeColor = parseHexColor(uiState.topCategoryColorHex)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kategori terbesar bulan ini",
                        style = MaterialTheme.typography.bodySmall,
                        color = NE06
                    )
                    Text(
                        text = "${uiState.topCategoryName} · ${uiState.topCategoryPercentage}%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = NE09
                    )
                }

                val change = uiState.topCategoryChangePercent
                if (change != null) {
                    val isUp = change >= 0
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isUp) Color(0xFFFEE2E2) else Color(0xFFDCFCE7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                contentDescription = null,
                                tint = if (isUp) Color(0xFFDC2626) else Color(0xFF15803D),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${if (isUp) "Naik" else "Turun"} ${kotlin.math.abs(change)}%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isUp) Color(0xFFDC2626) else Color(0xFF15803D)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Multi-segment progress bar per kategori bulan ini
            if (uiState.monthCategoryBreakdown.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFF1F5F9))
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    uiState.monthCategoryBreakdown.forEach { item ->
                        if (item.percentage > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .weight(item.percentage)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(parseHexColor(item.colorHex))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceSummaryCard(
    totalBalance: Long,
    totalIncome: Long,
    totalExpense: Long
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PR05)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Total Saldo",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatRupiah(totalBalance),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E).copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                            contentDescription = "Pemasukan",
                            tint = Color(0xFF86EFAC),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Pemasukan",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = formatRupiah(totalIncome),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444).copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.TrendingDown,
                            contentDescription = "Pengeluaran",
                            tint = Color(0xFFFCA5A5),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Pengeluaran",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Text(
                            text = formatRupiah(totalExpense),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItemCard(
    transaction: TransactionDto,
    category: CategoryDto?,
    onClick: () -> Unit
) {
    val isIncome = transaction.type.equals("income", ignoreCase = true)
    val badgeColor = parseHexColor(category?.colorHex)
    val amountColor = if (isIncome) Color(0xFF16A34A) else Color(0xFFDC2626)
    val prefix = if (isIncome) "+ " else "- "

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ReceiptLong,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NE09,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${category?.name ?: "Lainnya"} • ${transaction.transactionDate.take(10)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NE06
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = prefix + formatRupiah(transaction.amount),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = amountColor
            )
        }
    }
}

fun formatRupiah(amount: Long): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    format.maximumFractionDigits = 0
    return format.format(amount)
}

fun parseHexColor(hex: String?): Color {
    return try {
        if (hex.isNullOrBlank()) PR05
        else Color(android.graphics.Color.parseColor(if (hex.startsWith("#")) hex else "#$hex"))
    } catch (_: Exception) {
        PR05
    }
}