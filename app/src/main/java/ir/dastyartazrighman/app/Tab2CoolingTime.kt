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
import kotlin.math.ln
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Tab2CoolingTime() {
    var selectedPolymer by remember { mutableStateOf(EngineeringDatabase.polymers[0]) } // PP
    var polymerDropdownExpanded by remember { mutableStateOf(false) }

    var thicknessStr by remember { mutableStateOf("") }
    var meltTempStr by remember { mutableStateOf(NumUtils.fmt1(selectedPolymer.suggestedMeltTemp)) }
    var moldTempStr by remember { mutableStateOf(NumUtils.fmt1(selectedPolymer.suggestedMoldTemp)) }
    var ejectTempStr by remember { mutableStateOf(NumUtils.fmt1(selectedPolymer.suggestedEjectTemp)) }

    val thickness = thicknessStr.toDoubleOrNull() ?: 0.0
    val meltTemp = meltTempStr.toDoubleOrNull() ?: selectedPolymer.suggestedMeltTemp
    val moldTemp = moldTempStr.toDoubleOrNull() ?: selectedPolymer.suggestedMoldTemp
    val ejectTemp = ejectTempStr.toDoubleOrNull() ?: selectedPolymer.suggestedEjectTemp

    val isValidTemps = (meltTemp > ejectTemp) && (ejectTemp > moldTemp) && (thickness > 0.0)

    val theoreticalCoolingSec = remember(thickness, meltTemp, moldTemp, ejectTemp, selectedPolymer) {
        if (isValidTemps) {
            val ratio = (4.0 / PI) * ((meltTemp - moldTemp) / (ejectTemp - moldTemp))
            if (ratio > 1.0) {
                (thickness.pow(2.0) / (PI.pow(2.0) * selectedPolymer.thermalDiffusivity)) * ln(ratio)
            } else 0.0
        } else 0.0
    }

    val practicalCoolingSec = theoreticalCoolingSec * 1.15

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "محاسبه زمان خنک‌کاری قطعه",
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
                    expanded = polymerDropdownExpanded,
                    onExpandedChange = { polymerDropdownExpanded = !polymerDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedPolymer.persianName} (α = ${selectedPolymer.thermalDiffusivity} mm²/s)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("انتخاب نوع پلیمر") },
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
                                    Text("${poly.persianName} | مذاب: ${poly.suggestedMeltTemp.toInt()}° | پران: ${poly.suggestedEjectTemp.toInt()}°")
                                },
                                onClick = {
                                    selectedPolymer = poly
                                    meltTempStr = NumUtils.fmt1(poly.suggestedMeltTemp)
                                    moldTempStr = NumUtils.fmt1(poly.suggestedMoldTemp)
                                    ejectTempStr = NumUtils.fmt1(poly.suggestedEjectTemp)
                                    polymerDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = thicknessStr,
                    onValueChange = { thicknessStr = NumUtils.cleanDecimal(it).take(6) },
                    label = { Text("بیشینه ضخامت دیواره قطعه (mm)") },
                    placeholder = { Text("مثلاً: 2.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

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
                        value = moldTempStr,
                        onValueChange = { moldTempStr = NumUtils.cleanDecimal(it).take(6) },
                        label = { Text("دمای قالب (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ejectTempStr,
                        onValueChange = { ejectTempStr = NumUtils.cleanDecimal(it).take(6) },
                        label = { Text("دمای قطعه در زمان پران (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (thickness > 0.0 && !isValidTemps) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFDAD6)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "شرط دمایی: دمای مذاب باید بیشتر از دمای پران و دمای پران باید بیشتر از دمای قالب باشد.",
                    color = Color(0xFF410002),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (isValidTemps && theoreticalCoolingSec > 0.0) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "نتیجه محاسبه زمان خنک‌کاری",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f))

                    ResultLine(
                        label = "زمان خنک‌کاری تئوری (فرمول انتقال حرارت):",
                        value = "${NumUtils.fmt1(theoreticalCoolingSec)} ثانیه",
                        highlight = true
                    )
                    ResultLine(
                        label = "زمان پیشنهادی عملی در تولید (+15%):",
                        value = "${NumUtils.fmt1(practicalCoolingSec)} ثانیه",
                        highlight = true,
                        valueColor = Color(0xFF146C2E)
                    )
                    ResultLine(
                        label = "ضریب نفوذ حرارتی پلیمر (α):",
                        value = "${selectedPolymer.thermalDiffusivity} mm²/s"
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "فرمول استاندارد خنک‌کاری یک‌بعدی (پلیت):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "t_cool = (s² / (π² × α)) × ln[(4 / π) × (T_melt - T_mold) / (T_eject - T_mold)]",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
