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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Tab3ClampingForce() {
    var selectedPolymer by remember { mutableStateOf(EngineeringDatabase.polymers[3]) } // ABS
    var polymerDropdownExpanded by remember { mutableStateOf(false) }

    var projectedAreaStr by remember { mutableStateOf("") }
    var factorStr by remember { mutableStateOf(NumUtils.fmt2(selectedPolymer.clampFactorDefault)) }
    var safetyMarginPercentStr by remember { mutableStateOf("15") }

    val projectedAreaCm2 = projectedAreaStr.toDoubleOrNull() ?: 0.0
    val clampFactor = factorStr.toDoubleOrNull() ?: selectedPolymer.clampFactorDefault
    val safetyMarginPercent = (safetyMarginPercentStr.toDoubleOrNull() ?: 15.0).coerceIn(0.0, 50.0)

    val baseClampingTons = projectedAreaCm2 * clampFactor
    val safeClampingTons = baseClampingTons * (1.0 + safetyMarginPercent / 100.0)
    val suggestedMachineText = remember(safeClampingTons) {
        if (safeClampingTons > 0.0) EngineeringDatabase.suggestCompanyMachine(safeClampingTons) else "-"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "محاسبه نیروی کلمپ (قفل قالب)",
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
                        value = "${selectedPolymer.persianName} (بازه: ${selectedPolymer.clampFactorMin} - ${selectedPolymer.clampFactorMax} ton/cm²)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("انتخاب جنس پلیمر") },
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
                                    Text("${poly.persianName} — ضریب پیشنهادی: ${poly.clampFactorDefault} ton/cm²")
                                },
                                onClick = {
                                    selectedPolymer = poly
                                    factorStr = NumUtils.fmt2(poly.clampFactorDefault)
                                    polymerDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = projectedAreaStr,
                    onValueChange = { projectedAreaStr = NumUtils.cleanDecimal(it).take(9) },
                    label = { Text("سطح تصویر کل قطعات و راهگاه (cm²)") },
                    placeholder = { Text("مثلاً: 380") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = factorStr,
                        onValueChange = { factorStr = NumUtils.cleanDecimal(it).take(6) },
                        label = { Text("ضریب فشار نوع مواد (ton/cm²)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                    OutlinedTextField(
                        value = safetyMarginPercentStr,
                        onValueChange = { safetyMarginPercentStr = NumUtils.cleanDecimal(it).take(5) },
                        label = { Text("حاشیه اطمینان (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }
        }

        if (projectedAreaCm2 > 0.0 && clampFactor > 0.0) {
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
                        text = "نتیجه محاسبه نیروی کلمپ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))

                    ResultLine(
                        label = "نیروی کلمپ پایه (سطح × ضریب):",
                        value = "${NumUtils.fmt1(baseClampingTons)} تن"
                    )
                    ResultLine(
                        label = "نیروی کلمپ نهایی با ضریب اطمینان:",
                        value = "${NumUtils.fmt1(safeClampingTons)} تن",
                        highlight = true,
                        valueColor = Color(0xFF146C2E)
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))
                    Text(
                        text = "پیشنهاد ماشین مناسب در سالن شرکت:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = suggestedMachineText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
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
                    text = "فرمول مهندسی نیروی قفل قالب:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "F_clamp (ton) = A_projected (cm²) × K_material (ton/cm²) × (1 + Safety%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
