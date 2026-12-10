package com.pam.fintrack.ui.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pam.fintrack.data.model.BudgetLevel
import com.pam.fintrack.data.model.BudgetStatus
import com.pam.fintrack.data.model.levelOf
import com.pam.fintrack.data.viewmodel.BudgetItemUi
import com.pam.fintrack.ui.theme.*

@Composable
fun BudgetItem(item: BudgetItemUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val s = item.status
    val chipText = if (item.level == BudgetLevel.HAMPIR_HABIS) NE09 else levelColor(item.level)
    Column(
        modifier.fillMaxWidth().height(92.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)
            .clickable(onClick = onClick).padding(start = 16.dp, end = 16.dp, top = 12.dp)
    ) {
        Row(Modifier.height(44.dp)) {
            Box(Modifier.padding(top = 2.dp)) { CategoryIconBox(s.categoryId) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.name, style = Ft.PM, color = NE09)
                Text("${rupiah(s.usedAmount)} / ${rupiah(s.limitAmount)}", style = Ft.C, color = NE05)
            }
            Box(Modifier.padding(top = 2.dp)) {
                StatusChip(levelLabel(item.level), levelContainer(item.level), chipText)
            }
        }
        Spacer(Modifier.height(6.dp))
        FinProgress(s.ratio, levelColor(item.level))
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Schedule, null, Modifier.size(12.dp), tint = NE04)
            Spacer(Modifier.width(4.dp))
            Text(item.prediksi, style = Ft.C, color = NE05)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF6F8FC)
@Composable
private fun BudgetItemPreview() {
    val s = BudgetStatus("makanan", "Makanan", false, 1, 1_500_000, 1_493_000)
    FintrackTheme {
        BudgetItem(
            BudgetItemUi(s, levelOf(s.usedAmount, s.limitAmount), "Hampir habis hari ini"),
            onClick = {}, modifier = Modifier.padding(24.dp)
        )
    }
}
