package com.pam.fintrack.ui.pengaturan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pam.fintrack.data.local.AppPrefs
import com.pam.fintrack.reminder.ReminderScheduler
import com.pam.fintrack.ui.budget.*
import com.pam.fintrack.ui.theme.*

@Composable
fun PengaturanScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { AppPrefs(context) }

    var awalPeriode by remember { mutableIntStateOf(prefs.awalPeriode) }
    var ingatkan by remember { mutableIntStateOf(prefs.ingatkanPersen) }
    var terlewat by remember { mutableStateOf(prefs.notifTerlewat) }
    var hampirHabis by remember { mutableStateOf(prefs.notifHampirHabis) }
    var pengingat by remember { mutableStateOf(prefs.pengingatMencatat) }
    var sembunyikan by remember { mutableStateOf(prefs.sembunyikanNominal) }
    var goyang by remember { mutableStateOf(prefs.goyangCatat) }
    var lokasi by remember { mutableStateOf(prefs.simpanLokasi) }

    var dialog by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().background(BudgetBg)) {
        FinTopBar("Pengaturan", onBack = onBack)
        Box(Modifier.fillMaxWidth().height(1.dp).background(NE02))
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = PAD)
        ) {
            Seksi("Anggaran") {
                BarisNilai(Icons.Outlined.Event, "Awal periode", "Sesuaikan dengan tanggal kiriman", "Tgl $awalPeriode") {
                    dialog = "periode"
                }
                BarisNilai(Icons.Outlined.WarningAmber, "Ingatkan saat terpakai", null, "$ingatkan%", garis = false) {
                    dialog = "persen"
                }
            }
            Seksi("Notifikasi") {
                BarisSwitch(Icons.Outlined.NotificationsActive, "Anggaran terlewat", null, terlewat) {
                    terlewat = it; prefs.notifTerlewat = it
                }
                BarisSwitch(Icons.Outlined.Notifications, "Anggaran hampir habis", null, hampirHabis) {
                    hampirHabis = it; prefs.notifHampirHabis = it
                }
                BarisSwitch(Icons.Outlined.AccessTime, "Pengingat mencatat", "Setiap hari pukul 20.00", pengingat, garis = false) {
                    pengingat = it; prefs.pengingatMencatat = it
                    ReminderScheduler.atur(context, it)
                }
            }
            Seksi("Sensor") {
                BarisSwitch(Icons.Outlined.Fingerprint, "Sembunyikan nominal", "Tampilkan dengan sidik jari", sembunyikan) {
                    sembunyikan = it; prefs.sembunyikanNominal = it
                }
                BarisSwitch(Icons.Outlined.Vibration, "Goyang untuk catat cepat", "Langsung buka form Catat", goyang) {
                    goyang = it; prefs.goyangCatat = it
                }
                BarisSwitch(Icons.Outlined.LocationOn, "Simpan lokasi transaksi", "Untuk analisis tempat belanja", lokasi, garis = false) {
                    lokasi = it; prefs.simpanLokasi = it
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    when (dialog) {
        "periode" -> DialogPilihan(
            judul = "Awal periode",
            pilihan = listOf(1, 5, 10, 15, 20, 25),
            terpilih = awalPeriode,
            label = { "Tanggal $it" },
            onPilih = { awalPeriode = it; prefs.awalPeriode = it; dialog = null },
            onTutup = { dialog = null }
        )
        "persen" -> DialogPilihan(
            judul = "Ingatkan saat terpakai",
            pilihan = listOf(70, 75, 80, 85, 90),
            terpilih = ingatkan,
            label = { "$it%" },
            onPilih = { ingatkan = it; prefs.ingatkanPersen = it; dialog = null },
            onTutup = { dialog = null }
        )
    }
}

@Composable
private fun Seksi(judul: String, isi: @Composable ColumnScope.() -> Unit) {
    Spacer(Modifier.height(20.dp))
    Text(judul, style = Ft.CM, color = NE05)
    Spacer(Modifier.height(8.dp))
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White), content = isi)
}

@Composable
private fun BarisDasar(
    icon: ImageVector,
    judul: String,
    sub: String?,
    garis: Boolean,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit
) {
    Box(modifier.fillMaxWidth().height(if (sub != null) 72.dp else 56.dp)) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBox(icon, PR01, PR05, size = 32.dp, iconSize = 18.dp, radius = 10.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(judul, style = Ft.PM, color = NE09)
                if (sub != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(sub, style = Ft.C, color = NE05)
                }
            }
            trailing()
        }
        if (garis) {
            Box(
                Modifier.align(Alignment.BottomStart).padding(start = 60.dp, end = 16.dp)
                    .fillMaxWidth().height(1.dp).background(NE02)
            )
        }
    }
}

@Composable
private fun BarisNilai(icon: ImageVector, judul: String, sub: String?, nilai: String, garis: Boolean = true, onClick: () -> Unit) {
    BarisDasar(icon, judul, sub, garis, Modifier.clickable(onClick = onClick)) {
        Text(nilai, style = Ft.PM, color = PR05)
        Spacer(Modifier.width(2.dp))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = NE04, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun BarisSwitch(icon: ImageVector, judul: String, sub: String?, checked: Boolean, garis: Boolean = true, onChange: (Boolean) -> Unit) {
    BarisDasar(icon, judul, sub, garis) { FinToggle(checked, onChange) }
}

@Composable
private fun DialogPilihan(
    judul: String,
    pilihan: List<Int>,
    terpilih: Int,
    label: (Int) -> String,
    onPilih: (Int) -> Unit,
    onTutup: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(judul, style = Ft.S1) },
        text = {
            Column {
                pilihan.forEach { v ->
                    Row(
                        Modifier.fillMaxWidth().selectable(selected = v == terpilih, onClick = { onPilih(v) })
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = v == terpilih, onClick = { onPilih(v) },
                            colors = RadioButtonDefaults.colors(selectedColor = PR05)
                        )
                        Text(label(v))
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onTutup) { Text("Tutup") } },
        containerColor = Color.White
    )
}
