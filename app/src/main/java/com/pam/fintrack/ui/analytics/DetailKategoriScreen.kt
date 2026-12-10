package com.pam.fintrack.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pam.fintrack.data.model.CategorySummary
import com.pam.fintrack.ui.home.formatRupiah
import com.pam.fintrack.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailKategoriScreen(
    categoryId: String,
    categories: List<CategorySummary> = emptyList(),
    onBackClick: () -> Unit,
    onTransactionClick: (String) -> Unit = {},
    onSetBudgetClick: (String) -> Unit
) {
    val category = categories.find { it.id.equals(categoryId, ignoreCase = true) }
        ?: categories.firstOrNull()

    if (category == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detail Kategori", color = NE09) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = NE09
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAFAFA))
                )
            },
            containerColor = Color(0xFFFAFAFA)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PR05)
            }
        }
        return
    }

    val isUp = category.trendPercentage > 0
    val trendBg = if (isUp) DR01 else SS01
    val trendColor = if (isUp) DR00 else SS00
    val trendText = when {
        category.previousAmount == 0L -> "Data baru bulan ini"
        isUp -> "Naik ${kotlin.math.abs(category.trendPercentage)}% dari bulan lalu (${formatRupiah(category.previousAmount)})"
        category.trendPercentage < 0 -> "Turun ${kotlin.math.abs(category.trendPercentage)}% dari bulan lalu (${formatRupiah(category.previousAmount)})"
        else -> "Sama dengan bulan lalu (${formatRupiah(category.previousAmount)})"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = NE09
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PR01.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = NE09,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAFAFA))
            )
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = { onSetBudgetClick(category.id) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PR05),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Atur batas untuk ${category.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        },
        containerColor = Color(0xFFFAFAFA)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Kartu Ringkasan Total Kategori
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(category.containerColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = category.color,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Total bulan ini",
                                style = MaterialTheme.typography.bodySmall,
                                color = NE06
                            )
                            Text(
                                text = formatRupiah(category.amount),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = NE09
                            )
                            Text(
                                text = "${category.percentage}% dari pengeluaranmu",
                                style = MaterialTheme.typography.bodySmall,
                                color = NE06
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = trendBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isUp) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown,
                                        contentDescription = null,
                                        tint = trendColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = trendText,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = trendColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Section Paling Sering
            item {
                Text(
                    text = "Paling sering",
                    style = MaterialTheme.typography.titleLarge,
                    color = NE09
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (category.topItems.isEmpty()) {
                        Text(
                            text = "Belum ada transaksi pada kategori ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NE06,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            category.topItems.forEachIndexed { idx, freqItem ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(PR01),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Repeat,
                                            contentDescription = null,
                                            tint = PR05,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = freqItem.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NE09
                                        )
                                        Text(
                                            text = "${freqItem.count} kali bulan ini",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NE06
                                        )
                                    }
                                    Text(
                                        text = formatRupiah(freqItem.totalAmount),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = NE09
                                    )
                                }
                                if (idx < category.topItems.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = NE02.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Section Transaksi Terbesar
            item {
                Text(
                    text = "Transaksi terbesar",
                    style = MaterialTheme.typography.titleLarge,
                    color = NE09
                )
            }

            if (category.biggestTransactions.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada daftar transaksi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NE06,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(category.biggestTransactions, key = { it.id }) { trx ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (trx.id.isNotBlank()) {
                                    onTransactionClick(trx.id)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(category.containerColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = category.icon,
                                    contentDescription = null,
                                    tint = category.color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trx.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NE09
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = trx.dateTime,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NE06
                                    )
                                    if (trx.hasReceipt) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Outlined.PhotoCamera,
                                            contentDescription = "Ada struk",
                                            tint = NE05,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "-${formatRupiah(trx.amount)}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = NE09
                            )
                        }
                    }
                }
            }
        }
    }
}