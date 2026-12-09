package com.pam.fintrack.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pam.fintrack.navigation.Screen
import com.pam.fintrack.ui.theme.NE05
import com.pam.fintrack.ui.theme.PR01
import com.pam.fintrack.ui.theme.PR05

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun FintrackBottomBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val leftItems = listOf(
        BottomNavItem("Beranda", Icons.Outlined.Home, Screen.Beranda.route),
        BottomNavItem("Transaksi", Icons.Outlined.ReceiptLong, Screen.Transaksi.route)
    )
    val rightItems = listOf(
        BottomNavItem("Anggaran", Icons.Outlined.AccountBalanceWallet, Screen.Anggaran.route),
        BottomNavItem("Analisis", Icons.Outlined.PieChart, Screen.Analisis.route)
    )

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        // 2 Menu Kiri
        leftItems.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PR05,
                    selectedTextColor = PR05,
                    indicatorColor = PR01,
                    unselectedIconColor = NE05,
                    unselectedTextColor = NE05
                )
            )
        }

        // Tombol + di Tengah (Catat Transaksi)
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            FloatingActionButton(
                onClick = { onNavigate(Screen.Catat.route) },
                shape = RoundedCornerShape(16.dp),
                containerColor = PR05,
                contentColor = Color.White,
                modifier = Modifier
                    .size(52.dp)
                    .offset(y = (-6).dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Catat Transaksi",
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // 2 Menu Kanan
        rightItems.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PR05,
                    selectedTextColor = PR05,
                    indicatorColor = PR01,
                    unselectedIconColor = NE05,
                    unselectedTextColor = NE05
                )
            )
        }
    }
}