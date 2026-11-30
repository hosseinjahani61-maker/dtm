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
    var anchorIndex by remember { mutableIntStateOf(0) }
    var anchorWeightStr by remember { mutableStateOf("35") }
    var isKgUnit by remember { mutableStateOf(true) }

    val parsedPercents = percents.map { it.toDoubleOrNull() ?: 0.0 }
    val totalPercent = parsedPercents.sum()

    val anchorWeight = anchorWeightStr.toDoubleOrNull() ?: 0.0
    val anchorPercent = parsedPercents.getOrElse(anchorIndex) { 0.0 }

    val totalBatchWeight = remember(anchorWeight, anchorPercent) {
        if (anchorWeight > 0.0 && anchorPercent > 0.0) {
            anchorWeight * (100.0 / anchorPercent)
        } else 0.0
    }

    val calculatedWeights = remember(totalBatchWeight, parsedPercents, anchorIndex, anchorWeight) {
        if (totalBatchWeight > 0.0) {
            parsedPercents.mapIndexed { idx, pct ->
                if (idx == anchorIndex) anchorWeight else (totalBatchWeight * pct / 100.0)
            }
        } else {
            listOf(0.0, 0.0, 0.0, 0.0)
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
                // Table Header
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
                    val isAnchor = (i == anchorIndex)
                    val rowBg = if (isAnchor) Color(0xFFFFF8E1) else Color.Transparent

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
                                val copy = percents.toMutableList()
                                copy[i] = NumUtils.cleanDecimal(newVal).take(6)
                                percents = copy
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, textAlign = TextAlign.Center),
                            modifier = Modifier.weight(1.0f)
                        )

                        OutlinedTextField(
                            value = if (isAnchor) {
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
                                fontWeight = if (isAnchor) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isAnchor) Color(0xFFB45309) else Color(0xFF146C2E),
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }

                // Total Row at the Bottom
                val isPercentValid = abs(totalPercent - 100.0) < 0.01
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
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
                        color = if (isPercentValid) Color(0xFF146C2E) else Color(0xFFB3261E),
                        modifier = Modifier.weight(1.0f)
                    )
                    Text(
                        text = if (totalBatchWeight > 0.0) "${NumUtils.fmt2(totalBatchWeight)} $unitShort" else "0 $unitShort",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }

        if (abs(totalPercent - 100.0) >= 0.01) {
            Card(
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDAD6)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "توجه: مجموع درصد وزنی مواد در حال حاضر ${NumUtils.fmt1(totalPercent)}٪ است. برای فرمولاسیون استاندارد، جمع درصدها باید برابر ۱۰۰٪ باشد.",
                    color = Color(0xFF410002),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(10.dp)
                )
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
                    text = "۱. درصد وزنی ماده ۱ تا ۴ را در ستون میانی وارد کنید.
۲. فقط مقدار یکی از مواد را در ستون آخر بنویسید (ردیف زردرنگ مبنا)؛ سیستم بلافاصله مقدار سایر مواد و مجموع کل را محاسبه می‌کند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
