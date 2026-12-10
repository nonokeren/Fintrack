package com.pam.fintrack.ui.catat

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pam.fintrack.data.model.BudgetLevel
import com.pam.fintrack.data.viewmodel.CatatViewModel
import com.pam.fintrack.data.viewmodel.Pratinjau
import com.pam.fintrack.ui.budget.*
import com.pam.fintrack.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatScreen(
    userId: String?,
    pesan: String?,
    onPesanShown: () -> Unit,
    onBack: () -> Unit,
    onSaved: (pesan: String) -> Unit,
    onAmbilDariKategoriLain: (categoryId: String) -> Unit,
    viewModel: CatatViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var menuTerbuka by rememberSaveable { mutableStateOf(false) }
    var pilihTanggal by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(userId) { viewModel.load(userId) }

    LaunchedEffect(pesan) {
        if (pesan != null) {
            viewModel.load()
            snackbar.showSnackbar(pesan)
            onPesanShown()
        }
    }

    val pilihFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onFotoDipilih(uri)
    }

    val pratinjau = state.pratinjau
    val terlewat = pratinjau?.level == BudgetLevel.TERLEWAT

    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.fillMaxSize()) {
            FinTopBar("Catat Transaksi", onBack = onBack, close = true)
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = PAD)
            ) {
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(14.dp)).background(BudgetBg).padding(4.dp)
                ) {
                    Segmen("Pengeluaran", Icons.Outlined.NorthEast, Danger, state.type == "expense") {
                        viewModel.onTypeChange("expense")
                    }
                    Segmen("Pemasukan", Icons.Outlined.SouthWest, Success, state.type == "income") {
                        viewModel.onTypeChange("income")
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text("Nominal", style = Ft.PM, color = NE08)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(40.dp)) {
                    Text("Rp", style = Ft.H3, color = NE04)
                    Spacer(Modifier.width(8.dp))
                    BasicTextField(
                        value = state.amountText,
                        onValueChange = viewModel::onAmountChange,
                        singleLine = true,
                        visualTransformation = RibuanTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = Ft.H1.copy(color = NE09),
                        cursorBrush = SolidColor(PR05),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (state.amountText.isEmpty()) Text("0", style = Ft.H1, color = NE02)
                            inner()
                        }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Box(Modifier.fillMaxWidth().height(2.dp).clip(RoundedCornerShape(1.dp)).background(PR05))

                if (state.type == "expense") {
                    Spacer(Modifier.height(18.dp))
                    FieldLabel("Kategori")
                    Box {
                        Row(
                            Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(14.dp))
                                .background(FieldBg)
                                .clickable { menuTerbuka = true }.padding(start = 8.dp, end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            state.kategoriTerpilih?.let { CategoryIconBox(it.id) } ?: Spacer(Modifier.width(8.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                state.kategoriTerpilih?.name ?: "Pilih kategori",
                                style = Ft.PM, color = NE09, modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Outlined.KeyboardArrowDown, null, tint = NE05, modifier = Modifier.size(20.dp))
                        }
                        DropdownMenu(
                            expanded = menuTerbuka,
                            onDismissRequest = { menuTerbuka = false },
                            containerColor = Color.White
                        ) {
                            state.kategoriPengeluaran.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c.name, style = Ft.PM) },
                                    leadingIcon = { CategoryIconBox(c.id, size = 32.dp) },
                                    onClick = {
                                        viewModel.onCategoryChange(c.id)
                                        menuTerbuka = false
                                    }
                                )
                            }
                        }
                    }
                }

                if (pratinjau != null) {
                    Spacer(Modifier.height(16.dp))
                    KartuPratinjau(pratinjau, onAmbil = { onAmbilDariKategoriLain(pratinjau.status.categoryId) })
                }

                Spacer(Modifier.height(16.dp))
                FieldLabel("Tanggal")
                ClickField(onClick = { pilihTanggal = true }) {
                    Icon(Icons.Outlined.CalendarToday, null, tint = NE05, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        state.date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"))),
                        style = Ft.P, color = NE09
                    )
                }

                Spacer(Modifier.height(16.dp))
                FieldLabel("Catatan")
                FinTextField(
                    value = state.note,
                    onValueChange = viewModel::onNoteChange,
                    icon = Icons.Outlined.Description,
                    placeholder = "Contoh: makan siang bareng tim",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))
                FieldLabel("Foto struk", extra = "(opsional)")
                val preview = state.fotoPreview
                if (preview == null) {
                    Row(
                        Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(14.dp))
                            .background(FieldBg)
                            .clickable {
                                pilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.PhotoCamera, null, tint = PR05, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Tambah foto struk", style = Ft.PB, color = PR05)
                    }
                } else {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(FieldBg).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            preview, contentDescription = "Foto struk", contentScale = ContentScale.Crop,
                            modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Text("Foto struk terpilih", style = Ft.PM, color = NE09, modifier = Modifier.weight(1f))
                        Text(
                            "Hapus", style = Ft.PB, color = Danger,
                            modifier = Modifier.clickable(onClick = viewModel::hapusFoto).padding(8.dp)
                        )
                    }
                }

                state.error?.let {
                    Text(it, style = Ft.C, color = Danger, modifier = Modifier.padding(top = 12.dp))
                }
                Spacer(Modifier.height(24.dp))
            }

            ActionBar {
                PrimaryButton(
                    if (terlewat) "Tetap Simpan" else "Simpan Transaksi",
                    onClick = { viewModel.save(onSaved) },
                    enabled = state.bisaSimpan,
                    loading = state.saving,
                    color = if (terlewat) Danger else PR05
                )
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp))
    }

    if (pilihTanggal) {
        val hariIniMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= hariIniMillis
            }
        )
        DatePickerDialog(
            onDismissRequest = { pilihTanggal = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        viewModel.onDateChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    pilihTanggal = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { pilihTanggal = false }) { Text("Batal") } }
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
private fun RowScope.Segmen(label: String, icon: ImageVector, warnaIkon: Color, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.weight(1f).fillMaxHeight()
            .then(if (selected) Modifier.shadow(2.dp, RoundedCornerShape(11.dp)) else Modifier)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) warnaIkon else NE05, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(label, style = if (selected) Ft.PB else Ft.PM, color = if (selected) NE09 else NE05)
    }
}

@Composable
private fun KartuPratinjau(p: Pratinjau, onAmbil: () -> Unit) {
    val nama = p.status.name
    val batas = rupiah(p.status.limitAmount)
    val (latar, warna) = when (p.level) {
        BudgetLevel.AMAN -> PR01 to PR05
        BudgetLevel.HAMPIR_HABIS -> WarnBg to WR00
        BudgetLevel.TERLEWAT -> DangerBg to Danger
    }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(latar)
            .padding(16.dp)
    ) {
        Row {
            Icon(
                if (p.level == BudgetLevel.AMAN) Icons.Outlined.Info else Icons.Outlined.WarningAmber,
                null, tint = warna, modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    if (p.level == BudgetLevel.TERLEWAT) "Anggaran $nama akan lewat ${rupiah(-p.sisaBaru)}"
                    else "Sisa $nama setelah ini: ${rupiah(p.sisaBaru)}",
                    style = Ft.PB, color = NE09
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    if (p.level == BudgetLevel.TERLEWAT) "${rupiah(p.terpakaiBaru)} dari batas $batas"
                    else "${levelLabel(p.level)} · ${p.persen}% dari $batas",
                    style = Ft.C, color = NE07
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        FinProgress(p.ratio, warna, track = Color.White, height = 8.dp)
        if (p.level == BudgetLevel.TERLEWAT) {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(12.dp)).background(Color.White)
                    .clickable(onClick = onAmbil),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Repeat, null, tint = Danger, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ambil dari kategori lain", style = Ft.PB, color = Danger)
            }
        } else {
            Spacer(Modifier.height(6.dp))
            Text("${rupiah(p.terpakaiBaru)} terpakai", style = Ft.C, color = NE06)
        }
    }
}
