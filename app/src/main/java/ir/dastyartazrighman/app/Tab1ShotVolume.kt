package ir.dastyartazrighman.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Tab1ShotVolume() {
    var selectedMachine by remember { mutableStateOf(EngineeringDatabase.machines[7]) }
    var machineDropdownExpanded by remember { mutableStateOf(false) }

    var selectedPolymer by remember { mutableStateOf(EngineeringDatabase.polymers[3]) }
    var polymerDropdownExpanded by remember { mutableStateOf(false) }

    var meltTempStr by remember { mutableStateOf(NumUtils.fmt1(selectedPolymer.suggestedMeltTemp)) }
    var screwDiameterStr by remember { mutableStateOf(NumUtils.fmt1(selectedMachine.screwDiameterMm)) }
    var partWeightStr by remember { mutableStateOf("") }
    var cavitiesStr by remember { mutableStateOf("1") }
    var runnerWeightStr by remember { mutableStateOf("0") }
    var cushionPercentStr by remember { mutableStateOf("10") }

    val meltTemp = meltTempStr.toDoubleOrNull() ?: selectedPolymer.suggestedMeltTemp
    val screwDiameter = screwDiameterStr.toDoubleOrNull() ?: selectedMachine.screwDiameterMm
    val partWeight = partWeightStr.toDoubleOrNull() ?: 0.0
    val cavities = (cavitiesStr.toIntOrNull() ?: 1).coerceAtLeast(1)
    val runnerWeight = runnerWeightStr.toDoubleOrNull() ?: 0.0
    val cushionPercent = (cushionPercentStr.toDoubleOrNull() ?: 10.0).coerceIn(0.0, 50.0)

    val effectiveMeltDensity = remember(selectedPolymer, meltTemp) {
        EngineeringDatabase.getAdjustedMeltDensity(selectedPolymer, meltTemp)
    }

    val totalShotWeight = (partWeight * cavities) + runnerWeight
    val pureMeltVolumeCm3 = if (totalShotWeight > 0 && effectiveMeltDensity > 0) {
        totalShotWeight / effectiveMeltDensity
    } else 0.0

    val meteringVolumeCm3 = pureMeltVolumeCm3 * (1.0 + cushionPercent / 100.0)

    val screwAreaCm2 = if (screwDiameter > 0) {
        PI * (screwDiameter / 20.0).pow(2.0)
    } else 0.0

    val pureStrokeMm = if (screwAreaCm2 > 0 && pureMeltVolumeCm3 > 0) {
        (pureMeltVolumeCm3 / screwAreaCm2) * 10.0
    } else 0.0

    val meteringStrokeMm = if (screwAreaCm2 > 0 && meteringVolumeCm3 > 0) {
        (meteringVolumeCm3 / screwAreaCm2) * 10.0
    } else 0.0

    val cushionMm = (meteringStrokeMm - pureStrokeMm).coerceAtLeast(0.0)

    val maxStrokeMm = selectedMachine.screwStrokeMm
    val strokeUsagePercent = if (maxStrokeMm != null && maxStrokeMm > 0 && meteringStrokeMm > 0) {
        (meteringStrokeMm / maxStrokeMm) * 100.0
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "محاسبه حجم بارگیری و کورس ماردون",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = machineDropdownExpanded,
                    onExpandedChange = { machineDropdownExpanded = !machineDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedMachine.name} — ${selectedMachine.hallCodes}",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("انتخاب ماشین تزریق شرکت") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = machineDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = machineDropdownExpanded,
                        onDismissRequest = { machineDropdownExpanded = false }
                    ) {
                        EngineeringDatabase.machines.forEach { machine ->
                            DropdownMenuItem(
                                text = {
                                    Text("${machine.name} | کورس: ${machine.screwStrokeMm?.toInt() ?: "نامشخص"} mm | ${machine.hallCodes}")
                                },
                                onClick = {
                                    selectedMachine = machine
                                    screwDiameterStr = NumUtils.fmt1(machine.screwDiameterMm)
                                    machineDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = screwDiameterStr,
                        onValueChange = { screwDiameterStr = NumUtils.cleanDecimal(it).take(6) },
                        label = { Text("قطر سیلندر (mm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = selectedMachine.tieBarsMm,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("فاصله میل‌راهنما (mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = polymerDropdownExpanded,
                    onExpandedChange = { polymerDropdownExpanded = !polymerDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedPolymer.persianName} (چگالی مذاب: ${NumUtils.fmt3(effectiveMeltDensity)})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("نوع پلیمر") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = polymerDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = polymerDropdownExpanded,
                        onDismissRequest = { polymerDropdownExpanded = false }
                    ) {
                        EngineeringDatabase.polymers.forEach { poly ->
                            DropdownMenuItem(
                                text = {
                                    Text("${poly.persianName} — دمای پیشنهادی: ${poly.suggestedMeltTemp.toInt()}°C")
                                },
                                onClick = {
                                    selectedPolymer = poly
                                    meltTempStr = NumUtils.fmt1(poly.suggestedMeltTemp)
                                    polymerDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = meltTempStr,
                    onValueChange = { meltTempStr = NumUtils.cleanDecimal(it).take(6) },
                    label = { Text("دمای مذاب پیشنهادی / قابل ویرایش (°C)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = partWeightStr,
                        onValueChange = { partWeightStr = NumUtils.cleanDecimal(it).take(8) },
                        label = { Text("وزن هر قطعه (گرم)") },
                        placeholder = { Text("مثلاً: 180") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = cavitiesStr,
                        onValueChange = { cavitiesStr = NumUtils.cleanDecimal(it).filter { c -> c.isDigit() }.take(3) },
                        label = { Text("تعداد حفره") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = runnerWeightStr,
                        onValueChange = { runnerWeightStr = NumUtils.cleanDecimal(it).take(7) },
                        label = { Text("وزن راهگاه (گرم)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cushionPercentStr,
                        onValueChange = { cushionPercentStr = NumUtils.cleanDecimal(it).take(5) },
                        label = { Text("کوشن / اطمینان (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (partWeight > 0) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "نتیجه محاسبه حجم بارگیری",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))

                    ResultLine("وزن کل شات (قطعه + راهگاه):", "${NumUtils.fmt1(totalShotWeight)} گرم")
                    ResultLine("چگالی مذاب در دمای ${meltTemp.toInt()}°C:", "${NumUtils.fmt3(effectiveMeltDensity)} g/cm³")
                    ResultLine("حجم مذاب خالص:", "${NumUtils.fmt1(pureMeltVolumeCm3)} cm³")
                    ResultLine("حجم بارگیری نهایی (با کوشن):", "${NumUtils.fmt1(meteringVolumeCm3)} cm³", highlight = true)
                    ResultLine("کورس خالص تزریق (بدون کوشن):", "${NumUtils.fmt1(pureStrokeMm)} میلی‌متر")
                    ResultLine(
                        label = "مقدار کوشن (بالشتک مذاب):",
                        value = "${NumUtils.fmt1(cushionMm)} میلی‌متر (${NumUtils.fmt1(cushionPercent)}%)",
                        highlight = true,
                        valueColor = MaterialTheme.colorScheme.primary
                    )
                    ResultLine("کورس بارگیری کل ماردون:", "${NumUtils.fmt1(meteringStrokeMm)} میلی‌متر", highlight = true)

                    if (strokeUsagePercent != null) {
                        val statusText = when {
                            strokeUsagePercent < 20.0 -> "${NumUtils.fmt1(strokeUsagePercent)}% (کمتر از ۲۰٪ - خطر اقامت طولانی مذاب)"
                            strokeUsagePercent > 80.0 -> "${NumUtils.fmt1(strokeUsagePercent)}% (بیش از ۸۰٪ - نزدیک به سقف ظرفیت)"
                            else -> "${NumUtils.fmt1(strokeUsagePercent)}% (محدوده استاندارد ۲۰٪ تا ۸۰٪)"
                        }
                        val statusColor = if (strokeUsagePercent in 20.0..80.0) Color(0xFF146C2E) else Color(0xFFB3261E)
                        ResultLine("درصد استفاده از کورس اسمی:", statusText, valueColor = statusColor)
                    }
                }
            }
        }
    }
}

@Composable
fun ResultLine(
    label: String,
    value: String,
    highlight: Boolean = false,
    valueColor: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = valueColor
        )
    }
}
