package com.pam.fintrack.ui.budget

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pam.fintrack.data.model.BudgetLevel
import com.pam.fintrack.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

val BudgetBg = Color(0xFFF6F8FC)

val FieldBg = Color(0xFFF1F5FD)

val Danger = Color(0xFFD8412A)
val DangerBg = Color(0xFFFBE7E4)
val WarnBg = Color(0xFFFFF9D9)
val Success = Color(0xFF14A83A)
val SuccessBg = Color(0xFFE0F8E6)

private fun ts(size: Int, weight: Int, line: Int) = TextStyle(
    fontFamily = PlusJakartaSans,
    fontSize = size.sp,
    fontWeight = FontWeight(weight),
    lineHeight = line.sp,
    letterSpacing = 0.sp
)

object Ft {
    val H1 = ts(32, 700, 40)
    val H3 = ts(24, 700, 32)
    val H4 = ts(22, 600, 30)
    val H5 = ts(20, 600, 28)
    val S1 = ts(18, 600, 26)
    val S2 = ts(16, 600, 24)
    val P = ts(14, 400, 20)
    val PM = ts(14, 500, 20)
    val PB = ts(14, 600, 20)
    val C = ts(12, 400, 16)
    val CM = ts(12, 600, 16)
}

val PAD = 24.dp

@Composable
fun IconBox(
    icon: ImageVector,
    container: Color,
    content: Color,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    radius: Dp = 12.dp
) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(radius)).background(container),
        contentAlignment = Alignment.Center
    ) { Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(iconSize)) }
}

@Composable
fun CategoryIconBox(icon: String, size: Dp = 40.dp) {
    val (container, content) = categoryColors(icon)
    IconBox(categoryIcon(icon), container, content, size, iconSize = size * 0.48f)
}

@Composable
fun FinProgress(
    ratio: Float,
    color: Color,
    modifier: Modifier = Modifier,
    track: Color = BudgetBg,
    height: Dp = 6.dp
) {
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(50)).background(track)) {
        Box(
            Modifier.fillMaxWidth(ratio.coerceIn(0f, 1f)).fillMaxHeight()
                .clip(RoundedCornerShape(50)).background(color)
        )
    }
}

@Composable
fun StatusChip(text: String, container: Color, content: Color) {
    Box(
        Modifier.height(24.dp).clip(RoundedCornerShape(12.dp)).background(container).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, style = Ft.CM, color = content) }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    color: Color = PR05,
    icon: ImageVector? = null
) {
    val aktif = enabled && !loading
    Row(
        modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
            .background(if (aktif || loading) color else color.copy(alpha = 0.4f))
            .clickable(enabled = aktif, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
        } else {
            if (icon != null) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = Ft.S2, color = Color.White)
        }
    }
}

@Composable
fun ActionBar(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)
        .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(NE02))
        Box(Modifier.fillMaxWidth().padding(start = PAD, end = PAD, top = 15.dp, bottom = 16.dp)) { content() }
    }
}

@Composable
fun FinTopBar(title: String, onBack: () -> Unit, close: Boolean = false, background: Color = Color.White) {
    Row(
        Modifier.fillMaxWidth().background(background).height(56.dp).padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(BudgetBg).clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (close) Icons.Outlined.Close else Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = if (close) "Tutup" else "Kembali",
                tint = NE09, modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(title, style = Ft.S1, color = NE09)
    }
}

@Composable
fun FieldLabel(text: String, modifier: Modifier = Modifier, extra: String? = null) {
    Row(modifier.padding(bottom = 8.dp)) {
        Text(text, style = Ft.PM, color = NE08)
        if (extra != null) Text(" $extra", style = Ft.P, color = NE04)
    }
}

@Composable
fun ClickField(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 52.dp,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(14.dp))
            .background(FieldBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun FinTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    icon: ImageVector? = null,
    prefix: String? = null,
    textStyle: TextStyle = Ft.P,
    textAlign: TextAlign = TextAlign.Start,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = textStyle.copy(color = NE09, textAlign = textAlign),
        cursorBrush = SolidColor(PR05),
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        interactionSource = interaction,
        modifier = modifier,
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(14.dp))
                    .background(if (focused) PR01 else FieldBg)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Icon(icon, null, tint = if (focused) PR05 else NE05, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                }
                if (prefix != null) {
                    Text(prefix, style = Ft.P, color = NE04)
                    Spacer(Modifier.width(6.dp))
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            placeholder, style = textStyle.copy(textAlign = textAlign), color = NE04,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    inner()
                }
            }
        }
    )
}

@Composable
fun FinToggle(checked: Boolean, onChange: (Boolean) -> Unit) {
    Box(
        Modifier.size(width = 44.dp, height = 26.dp).clip(RoundedCornerShape(13.dp))
            .background(if (checked) PR05 else NE02)
            .clickable { onChange(!checked) }
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) { Box(Modifier.size(20.dp).clip(CircleShape).background(Color.White)) }
}

private val idFormat = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))

fun rupiah(value: Long): String =
    (if (value < 0) "-" else "") + "Rp " + idFormat.format(kotlin.math.abs(value))

fun categoryIcon(categoryId: String): ImageVector = when (categoryId.lowercase()) {
    "tabungan" -> Icons.Outlined.Savings
    "makanan" -> Icons.Outlined.Restaurant
    "transportasi" -> Icons.Outlined.DirectionsCar
    "belanja" -> Icons.Outlined.ShoppingBag
    else -> Icons.Outlined.GridView
}

fun categoryColors(categoryId: String): Pair<Color, Color> = when (categoryId.lowercase()) {
    "tabungan" -> SuccessBg to Success
    "makanan" -> WarnBg to WR00
    "transportasi" -> PR01 to PR05
    "belanja" -> DangerBg to Danger
    else -> NE02 to NE07
}

fun levelColor(level: BudgetLevel): Color = when (level) {
    BudgetLevel.AMAN -> PR05
    BudgetLevel.HAMPIR_HABIS -> WR00
    BudgetLevel.TERLEWAT -> Danger
}

fun levelContainer(level: BudgetLevel): Color = when (level) {
    BudgetLevel.AMAN -> PR01
    BudgetLevel.HAMPIR_HABIS -> WarnBg
    BudgetLevel.TERLEWAT -> DangerBg
}

fun levelLabel(level: BudgetLevel): String = when (level) {
    BudgetLevel.AMAN -> "Aman"
    BudgetLevel.HAMPIR_HABIS -> "Hampir habis"
    BudgetLevel.TERLEWAT -> "Terlewat"
}

class RibuanTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val n = digits.length
        val out = StringBuilder()
        for (i in 0 until n) {
            if (i > 0 && (n - i) % 3 == 0) out.append('.')
            out.append(digits[i])
        }
        val formatted = out.toString()
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                var dots = 0
                for (i in 1 until offset) if ((n - i) % 3 == 0) dots++
                if (offset in 1 until n && (n - offset) % 3 == 0) dots++
                return offset + dots
            }

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset).count { it != '.' }
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}
