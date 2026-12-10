package com.pam.fintrack.ui.budget

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pam.fintrack.data.model.BudgetLevel
import com.pam.fintrack.data.model.BudgetStatus
import com.pam.fintrack.data.viewmodel.AnggaranUiState
import com.pam.fintrack.data.viewmodel.AnggaranViewModel
import com.pam.fintrack.data.viewmodel.BudgetItemUi
import com.pam.fintrack.ui.theme.*

@Composable
fun AnggaranScreen(
    userId: String?,
    pesan: String?,
    onPesanShown: () -> Unit,
    onAtur: (categoryId: String?) -> Unit,
    viewModel: AnggaranViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    LaunchedEffect(userId) { viewModel.load(userId) }

    LaunchedEffect(pesan) {
        if (pesan != null) {
            viewModel.load()
            snackbar.showSnackbar(pesan)
            onPesanShown()
        }
    }

    val context = LocalContext.current
    val izinLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) izinLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Box(Modifier.fillMaxSize().background(BudgetBg)) {
        when {
            state.loading && state.items.isEmpty() ->
                CircularProgressIndicator(Modifier.align(Alignment.Center), color = PR05)

            state.error != null && state.items.isEmpty() ->
                GagalMuat(state.error!!, onRetry = viewModel::load)

            state.kosong -> AnggaranKosong(state.bulan, onAtur = { onAtur(null) })

            else -> LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = PAD, end = PAD, bottom = 40.dp)
            ) {
                item { Header(state.bulan, state.sisaHari, onEdit = { onAtur(null) }) }
                item { KartuTerpakai(state) }
                state.peringatan?.let { p ->
                    item { Column { Spacer(Modifier.height(16.dp)); BannerPeringatan(p, state.jumlahPeringatan) } }
                }
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Per kategori", style = Ft.S2, color = NE09, modifier = Modifier.weight(1f))
                        Text(
                            "Atur anggaran", style = Ft.CM, color = PR05,
                            modifier = Modifier.clickable { onAtur(null) }
                        )
                    }
                }
                items(state.items, key = { it.status.categoryId }) { item ->
                    BudgetItem(item, onClick = { onAtur(item.status.categoryId) }, modifier = Modifier.padding(bottom = 8.dp))
                }
                state.tabungan?.takeIf { it.limitAmount > 0 }?.let { t ->
                    item(key = "tabungan") { BarisTabungan(t, onClick = { onAtur(t.categoryId) }) }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun Header(bulan: String, sisaHari: Int, onEdit: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp)) {
        Column(Modifier.weight(1f)) {
            Text("Anggaran", style = Ft.H4, color = NE09)
            Spacer(Modifier.height(2.dp))
            Text(if (onEdit != null) "$bulan · $sisaHari hari lagi" else bulan, style = Ft.C, color = NE05)
        }
        if (onEdit != null) {
            Box(
                Modifier.padding(top = 2.dp).size(40.dp).clip(RoundedCornerShape(12.dp)).background(PR01)
                    .clickable(onClick = onEdit),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Outlined.Edit, "Atur anggaran", tint = PR05, modifier = Modifier.size(20.dp)) }
        }
    }
}

@Composable
private fun KartuTerpakai(state: AnggaranUiState) {
    Box(
        Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(PR04, PR08)))
            .drawBehind {
                drawCircle(Color.White.copy(alpha = 0.04f), radius = 70.dp.toPx(),
                    center = Offset(size.width - 6.dp.toPx(), 16.dp.toPx()))
            }
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Column {
            Text("Terpakai bulan ini", style = Ft.C, color = PR02)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(rupiah(state.totalTerpakai), style = Ft.H3, color = Color.White, modifier = Modifier.weight(1f))
                Text("${state.persen}%", style = Ft.H5, color = Color.White)
            }
            Spacer(Modifier.height(2.dp))
            Text("dari batas ${rupiah(state.totalAnggaran)}", style = Ft.C, color = PR02)
            Spacer(Modifier.height(10.dp))
            FinProgress(
                state.totalTerpakai.toFloat() / state.totalAnggaran.coerceAtLeast(1),
                color = Color.White, track = Color.White.copy(alpha = 0.2f), height = 8.dp
            )
        }
    }
}

@Composable
private fun BannerPeringatan(p: BudgetItemUi, jumlah: Int) {
    val lewat = p.level == BudgetLevel.TERLEWAT
    val warna = if (lewat) Danger else WR00
    val latar = if (lewat) DangerBg else WarnBg
    val judul = if (lewat) "Anggaran ${p.status.name} sudah lewat ${rupiah(-p.status.remaining)}"
    else "Anggaran ${p.status.name} tinggal ${rupiah(p.status.remaining)}"
    var sub = "${levelLabel(p.level)} · ${p.persen}% terpakai"
    if (jumlah > 1) sub += " · ${jumlah - 1} kategori lain juga"
    Row(
        Modifier.fillMaxWidth().heightIn(min = 60.dp).clip(RoundedCornerShape(16.dp)).background(latar)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Outlined.WarningAmber, null, tint = warna, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(judul, style = Ft.PB, color = NE09)
            Text(sub, style = Ft.C, color = NE07)
        }
    }
}

@Composable
private fun BarisTabungan(t: BudgetStatus, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(68.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)
            .clickable(onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIconBox(t.categoryId)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(t.name, style = Ft.PM, color = NE09)
            Text("Disisihkan di awal bulan", style = Ft.C, color = NE05)
        }
        Text(rupiah(t.limitAmount), style = Ft.PB, color = Success)
    }
}

@Composable
private fun AnggaranKosong(bulan: String, onAtur: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = PAD),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header(bulan, 0, onEdit = null)
        Spacer(Modifier.height(90.dp))
        Box(Modifier.size(144.dp).clip(CircleShape).background(PR01), contentAlignment = Alignment.Center) {
            Box(Modifier.size(96.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.AccountBalanceWallet, null, tint = PR05, modifier = Modifier.size(44.dp))
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("Belum ada anggaran bulan ini", style = Ft.S1, color = NE09)
        Spacer(Modifier.height(6.dp))
        Text(
            "Bagi uangmu ke tiap kategori supaya Fintrack bisa mengingatkan sebelum kamu kebablasan.",
            style = Ft.P, color = NE05, textAlign = TextAlign.Center, modifier = Modifier.width(300.dp)
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Atur anggaran", onClick = onAtur, modifier = Modifier.width(240.dp), icon = Icons.Filled.Add)
        Spacer(Modifier.height(38.dp))
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White)
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
        ) {
            Text("Dengan anggaran, kamu bisa", style = Ft.CM, color = NE05)
            Spacer(Modifier.height(12.dp))
            listOf(
                "Menyisihkan tabungan lebih dulu",
                "Diingatkan saat anggaran hampir habis",
                "Tahu kapan anggaran tiap kategori habis"
            ).forEach {
                Row(Modifier.height(38.dp), verticalAlignment = Alignment.Top) {
                    Box(Modifier.size(24.dp).clip(CircleShape).background(SuccessBg), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Check, null, tint = Success, modifier = Modifier.size(14.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(it, style = Ft.P, color = NE08, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun GagalMuat(error: String, onRetry: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Outlined.ErrorOutline, null, Modifier.size(48.dp), tint = Danger)
        Spacer(Modifier.height(16.dp))
        Text("Gagal memuat anggaran", style = Ft.S2, color = NE09)
        Text(error, style = Ft.C, color = NE05, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Coba lagi", onClick = onRetry, modifier = Modifier.width(200.dp))
    }
}
