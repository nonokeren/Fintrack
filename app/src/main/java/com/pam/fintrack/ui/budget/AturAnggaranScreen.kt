package com.pam.fintrack.ui.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pam.fintrack.data.viewmodel.AturAnggaranViewModel
import com.pam.fintrack.ui.theme.*

@Composable
fun AturAnggaranScreen(
    userId: String?,
    onBack: () -> Unit,
    onSaved: (pesan: String) -> Unit,
    viewModel: AturAnggaranViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(userId) { viewModel.load(userId) }

    LaunchedEffect(state.loading) {
        if (!state.loading && state.categories.any { it.id == viewModel.focusCategoryId }) {
            focusRequester.requestFocus()
        }
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        FinTopBar("Atur Anggaran", onBack = onBack)
        if (state.loading) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PR05)
            }
        } else {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = PAD)
            ) {
                Spacer(Modifier.height(12.dp))
                FieldLabel("Uang bulan ini")
                FinTextField(
                    value = state.uangText,
                    onValueChange = viewModel::onUangChange,
                    icon = Icons.Outlined.AccountBalanceWallet,
                    prefix = "Rp",
                    placeholder = "0",
                    visualTransformation = RibuanTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(state.periodeLabel, style = Ft.C, color = NE05)

                Spacer(Modifier.height(20.dp))
                Text("Bagi ke kategori", style = Ft.S2, color = NE09)
                Spacer(Modifier.height(8.dp))

                state.categories.forEach { c ->
                    Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
                        CategoryIconBox(c.id)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(c.name, style = Ft.PM, color = NE09)
                            if (c.id.equals("tabungan", ignoreCase = true)) Text("Disisihkan duluan", style = Ft.C, color = Success)
                        }
                        KolomRupiah(
                            value = state.inputs[c.id].orEmpty(),
                            onValueChange = { viewModel.onAmountChange(c.id, it) },
                            modifier = Modifier.width(160.dp)
                                .then(if (c.id == viewModel.focusCategoryId) Modifier.focusRequester(focusRequester) else Modifier)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                StatusPembagian(state.belumDibagi, state.totalDibagi)

                Row(Modifier.padding(top = 18.dp, bottom = 16.dp)) {
                    Icon(Icons.Outlined.Info, null, tint = NE05, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Kamu akan diingatkan saat anggaran sebuah kategori sudah terpakai ${state.ingatkanPersen}%.",
                        style = Ft.C, color = NE05
                    )
                }
                state.error?.let { Text(it, style = Ft.C, color = Danger, modifier = Modifier.padding(bottom = 8.dp)) }
            }
        }
        ActionBar {
            PrimaryButton(
                "Simpan Anggaran",
                onClick = { viewModel.save(onSaved) },
                enabled = !state.loading,
                loading = state.saving
            )
        }
    }
}

@Composable
private fun KolomRupiah(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = Ft.PB.copy(color = NE09, textAlign = TextAlign.End),
        cursorBrush = SolidColor(PR05),
        visualTransformation = RibuanTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
        interactionSource = interaction,
        modifier = modifier,
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (focused) PR01 else FieldBg)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Rp", style = Ft.P, color = NE04)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) Text("0", style = Ft.PB, color = NE04)
                    inner()
                }
            }
        }
    )
}

@Composable
private fun StatusPembagian(belumDibagi: Long, totalDibagi: Long) {
    val beres = belumDibagi == 0L && totalDibagi > 0
    val lebih = belumDibagi < 0
    val latar = when { lebih -> DangerBg; beres -> SuccessBg; else -> PR01 }
    val warna = when { lebih -> Danger; beres -> Success; else -> PR05 }
    val judul = when {
        lebih -> "Pembagian melebihi uang bulan ini"
        beres -> "Semua uang sudah dibagi"
        else -> "Masih ada uang yang belum dibagi"
    }
    val kanan = if (lebih) "Lebih: ${rupiah(-belumDibagi)}" else "Belum dibagi: ${rupiah(belumDibagi)}"
    Row(
        Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(14.dp)).background(latar)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(24.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
            Icon(if (beres) Icons.Filled.Check else Icons.Outlined.PriorityHigh, null, tint = warna, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(judul, style = Ft.PM, color = NE09, modifier = Modifier.weight(1f))
        Text(kanan, style = Ft.CM, color = warna)
    }
}
