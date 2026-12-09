package com.pam.fintrack.ui.transaction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pam.fintrack.data.remote.TransactionDto
import com.pam.fintrack.data.viewmodel.HomeUiState
import com.pam.fintrack.ui.home.TransactionItemCard
import com.pam.fintrack.ui.theme.NE06
import com.pam.fintrack.ui.theme.NE09
import com.pam.fintrack.ui.theme.PR05

@Composable
fun TransaksiScreen(
    uiState: HomeUiState,
    onTransactionClick: (TransactionDto) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Semua") } // "Semua", "Pemasukan", "Pengeluaran"

    val filteredTransactions = remember(uiState.transactions, searchQuery, selectedFilter) {
        uiState.transactions.filter { tx ->
            val matchesType = when (selectedFilter) {
                "Pemasukan" -> tx.type.equals("income", ignoreCase = true)
                "Pengeluaran" -> tx.type.equals("expense", ignoreCase = true)
                else -> true
            }
            val matchesQuery = searchQuery.isBlank() ||
                    tx.title.contains(searchQuery, ignoreCase = true) ||
                    (uiState.categoryMap[tx.categoryId]?.name?.contains(searchQuery, ignoreCase = true) == true)
            matchesType && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Riwayat Transaksi",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = NE09
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Cari judul atau kategori...", color = NE06) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NE06) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Hapus", tint = NE06)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = PR05,
                unfocusedBorderColor = Color(0xFFE5E7EB)
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Semua", "Pemasukan", "Pengeluaran").forEach { filter ->
                val isSelected = selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedFilter = filter },
                    label = {
                        Text(
                            text = filter,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PR05,
                        selectedLabelColor = Color.White,
                        containerColor = Color.White,
                        labelColor = NE09
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Daftar Transaksi
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PR05)
            }
        } else if (filteredTransactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Tidak ada transaksi yang sesuai",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NE06
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredTransactions, key = { it.id }) { tx ->
                    TransactionItemCard(
                        transaction = tx,
                        category = uiState.categoryMap[tx.categoryId],
                        onClick = { onTransactionClick(tx) }
                    )
                }
            }
        }
    }
}