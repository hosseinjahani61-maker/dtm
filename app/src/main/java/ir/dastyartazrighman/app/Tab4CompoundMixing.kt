package ir.dastyartazrighman.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

@Composable
fun Tab4CompoundMixing() {
    var names by remember { mutableStateOf(listOf("ماده 1", "ماده 2", "ماده 3", "ماده 4")) }
    var percents by remember { mutableStateOf(listOf("70", "20", "7", "3")) }

    // anchorIndex: 0..3 = specific row is anchor; -1 = Total Batch Weight row is anchor
    var anchorIndex by remember { mutableIntStateOf(-1) }
    var anchorWeightStr by remember { mutableStateOf("10") }
    var isKgUnit by remember { mutableStateOf(true) }

    val parsedPercents = percents.map { it.toDoubleOrNull() ?: 0.0 }
    val totalPercent = parsedPercents.sum()

    val anchorWeight = anchorWeightStr.toDoubleOrNull() ?: 0.0

    val totalBatchWeight = remember(anchorIndex, anchorWeight, parsedPercents) {
        if (anchorIndex == -1) {
            anchorWeight
        } else {
            val anchorPct = parsedPercents.getOrElse(anchorIndex) { 0.0 }
            if (anchorWeight > 0.0 && anchorPct > 0.0) {
                anchorWeight * (100.0 / anchorPct)
            } else 0.0
        }
    }

    val calculatedWeights = remember(totalBatchWeight, parsedPercents, anchorIndex, anchorWeight) {
        if (totalBatchWeight > 0.0) {
            parsedPercents.mapIndexed { idx, pct ->
                if (anchorIndex == idx) anchorWeight else (totalBatchWeight * pct / 100.0)
            }
        } else {
            listOf(0.0, 0.0, 0.0, 0.0)
        }
    }

    // Automatically enforces that sum of percentages is ALWAYS 100.0% (never >100 or <100)
    fun updatePercentStrict100(editedIndex: Int, rawInput: String) {
        val cleaned = NumUtils.cleanDecimal(rawInput).take(6)
        val rawVal = cleaned.toDoubleOrNull() ?: 0.0
        val clampedVal = rawVal.coerceIn(0.0, 100.0)

        val updated = parsedPercents.toMutableList()
        updated[editedIndex] = clampedVal

        var diff = 100.0 - updated.sum()
        // Adjust other rows (starting from row 3 downwards, skipping editedIndex) so total is strictly 100%
        val adjustOrder = listOf(3, 2, 1, 0).filter { it != editedIndex }
        for (idx in adjustOrder) {
            if (abs(diff) < 0.001) break
            val current = updated[idx]
            val nextVal = (current + diff).coerceIn(0.0, 100.0)
            diff -= (nextVal - current)
            updated[idx] = nextVal
        }

        percents = updated.mapIndexed { idx, v ->
            if (idx == editedIndex && (cleaned.isEmpty() || cleaned.endsWith("."))) {
                if (rawVal <= 100.0) cleaned else "100"
            } else {
                NumUtils.fmtClean(v)
            }
        }
    }

    val unitLabel = if (isKgUnit) "کیلوگرم (kg)" else "گرم (g)"
    val unitShort = if (isKgUnit) "kg" else "g"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "محاسبه فرمولاسیون مواد ترکیبی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = isKgUnit,
                    onClick = { isKgUnit = true },
                    label = { Text("کیلوگرم") }
                )
                FilterChip(
                    selected = !isKgUnit,
                    onClick = { isKgUnit = false },
                    label = { Text("گرم") }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "نام ماده",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1.1f)
                    )
                    Text(
                        text = "درصد وزنی (%)",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1.0f)
                    )
                    Text(
                        text = "مقدار ($unitShort)",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                // 4 Material Rows
                for (i in 0 until 4) {
                    val isRowAnchor = (anchorIndex == i)
                    val rowBg = if (isRowAnchor) Color(0xFFFFF8E1) else Color.Transparent

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .padding(vertical = 6.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = names[i],
                            onValueChange = { newVal ->
                                val copy = names.toMutableList()
                                copy[i] = newVal
                                names = copy
                            },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, textAlign = TextAlign.Center),
                            modifier = Modifier.weight(1.1f)
                        )

                        OutlinedTextField(
                            value = percents[i],
                            onValueChange = { newVal ->
                                updatePercentStrict100(i, newVal)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, textAlign = TextAlign.Center),
                            modifier = Modifier.weight(1.0f)
                        )

                        OutlinedTextField(
                            value = if (isRowAnchor) {
                                anchorWeightStr
                            } else {
                                if (totalBatchWeight > 0.0) NumUtils.fmt2(calculatedWeights[i]) else ""
                            },
                            onValueChange = { newVal ->
                                anchorIndex = i
                                anchorWeightStr = NumUtils.cleanDecimal(newVal).take(10)
                            },
                            placeholder = { Text("درج مقدار", fontSize = 11.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 13.sp,
                                fontWeight = if (isRowAnchor) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isRowAnchor) Color(0xFFB45309) else Color(0xFF146C2E),
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // Editable Total Row at Bottom
                val isTotalAnchor = (anchorIndex == -1)
                val totalRowBg = if (isTotalAnchor) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.primaryContainer

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(totalRowBg)
                        .padding(vertical = 8.dp, horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مجموع کل",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1.1f)
                    )

                    Text(
                        text = "${NumUtils.fmt1(totalPercent)} %",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = Color(0xFF146C2E),
                        modifier = Modifier.weight(1.0f)
                    )

                    OutlinedTextField(
                        value = if (isTotalAnchor) {
                            anchorWeightStr
                        } else {
                            if (totalBatchWeight > 0.0) NumUtils.fmt2(totalBatchWeight) else ""
                        },
                        onValueChange = { newVal ->
                            anchorIndex = -1
                            anchorWeightStr = NumUtils.cleanDecimal(newVal).take(10)
                        },
                        placeholder = { Text("وزن کل ($unitShort)", fontSize = 11.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isTotalAnchor) Color(0xFFB45309) else MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "راهنمای کاربری فرمولاسیون ($unitLabel):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "۱. مجموع درصد وزنی مواد همواره دقیقاً روی ۱۰۰٪ قفل است و با تغییر درصد هر ماده، درصد باقیمانده به‌صورت خودکار تنظیم می‌شود. ۲. می‌توانید وزن کل (مثلاً ۱۰ کیلوگرم) را در ردیف «مجموع کل» وارد کنید یا مقدار یکی از مواد را بنویسید تا وزن سایر اجزا فوراً محاسبه شود.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
