package ir.dastyartazrighman.app

import java.util.Locale

data class PolymerSpec(
    val code: String,
    val persianName: String,
    val solidDensity: Double,       // g/cm3 at room temp
    val meltDensityRef: Double,     // g/cm3 at suggestedMeltTemp
    val thermalExpCoeff: Double,    // volumetric thermal expansion / C (~0.0005 - 0.0008)
    val suggestedMeltTemp: Double,  // C
    val suggestedMoldTemp: Double,  // C
    val suggestedEjectTemp: Double, // C
    val thermalDiffusivity: Double, // mm2/s (alpha)
    val clampFactorMin: Double,     // ton/cm2
    val clampFactorMax: Double,     // ton/cm2
    val clampFactorDefault: Double  // ton/cm2
)

data class MachineSpec(
    val id: Int,
    val name: String,
    val tonnage: Int,
    val screwDiameterMm: Double,
    val screwStrokeMm: Double?,
    val shotWeightPsGr: Double?,
    val tieBarsMm: String,
    val hallCodes: String
)

object EngineeringDatabase {

    val polymers = listOf(
        PolymerSpec(
            code = "PP",
            persianName = "پلی‌پروپیلن (PP)",
            solidDensity = 0.905,
            meltDensityRef = 0.74,
            thermalExpCoeff = 0.00072,
            suggestedMeltTemp = 220.0,
            suggestedMoldTemp = 40.0,
            suggestedEjectTemp = 90.0,
            thermalDiffusivity = 0.096,
            clampFactorMin = 0.25,
            clampFactorMax = 0.40,
            clampFactorDefault = 0.32
        ),
        PolymerSpec(
            code = "PE-HD",
            persianName = "پلی‌اتیلن سنگین (HDPE)",
            solidDensity = 0.955,
            meltDensityRef = 0.76,
            thermalExpCoeff = 0.00075,
            suggestedMeltTemp = 215.0,
            suggestedMoldTemp = 35.0,
            suggestedEjectTemp = 80.0,
            thermalDiffusivity = 0.115,
            clampFactorMin = 0.25,
            clampFactorMax = 0.40,
            clampFactorDefault = 0.32
        ),
        PolymerSpec(
            code = "PE-LD",
            persianName = "پلی‌اتیلن سبک (LDPE)",
            solidDensity = 0.922,
            meltDensityRef = 0.75,
            thermalExpCoeff = 0.00078,
            suggestedMeltTemp = 195.0,
            suggestedMoldTemp = 30.0,
            suggestedEjectTemp = 65.0,
            thermalDiffusivity = 0.105,
            clampFactorMin = 0.20,
            clampFactorMax = 0.35,
            clampFactorDefault = 0.28
        ),
        PolymerSpec(
            code = "ABS",
            persianName = "ای‌بی‌اس (ABS)",
            solidDensity = 1.05,
            meltDensityRef = 0.94,
            thermalExpCoeff = 0.00056,
            suggestedMeltTemp = 235.0,
            suggestedMoldTemp = 60.0,
            suggestedEjectTemp = 85.0,
            thermalDiffusivity = 0.102,
            clampFactorMin = 0.35,
            clampFactorMax = 0.50,
            clampFactorDefault = 0.42
        ),
        PolymerSpec(
            code = "GPPS",
            persianName = "پلی‌استایرن معمولی (GPPS)",
            solidDensity = 1.05,
            meltDensityRef = 0.95,
            thermalExpCoeff = 0.00055,
            suggestedMeltTemp = 215.0,
            suggestedMoldTemp = 45.0,
            suggestedEjectTemp = 80.0,
            thermalDiffusivity = 0.090,
            clampFactorMin = 0.30,
            clampFactorMax = 0.45,
            clampFactorDefault = 0.38
        ),
        PolymerSpec(
            code = "HIPS",
            persianName = "پلی‌استایرن مقاوم (HIPS)",
            solidDensity = 1.04,
            meltDensityRef = 0.93,
            thermalExpCoeff = 0.00058,
            suggestedMeltTemp = 220.0,
            suggestedMoldTemp = 45.0,
            suggestedEjectTemp = 80.0,
            thermalDiffusivity = 0.092,
            clampFactorMin = 0.32,
            clampFactorMax = 0.48,
            clampFactorDefault = 0.40
        ),
        PolymerSpec(
            code = "PC",
            persianName = "پلی‌کربنات (PC)",
            solidDensity = 1.20,
            meltDensityRef = 1.06,
            thermalExpCoeff = 0.00052,
            suggestedMeltTemp = 295.0,
            suggestedMoldTemp = 95.0,
            suggestedEjectTemp = 125.0,
            thermalDiffusivity = 0.108,
            clampFactorMin = 0.50,
            clampFactorMax = 0.75,
            clampFactorDefault = 0.62
        ),
        PolymerSpec(
            code = "PA6",
            persianName = "پلی‌آمید ۶ (PA6)",
            solidDensity = 1.13,
            meltDensityRef = 0.98,
            thermalExpCoeff = 0.00062,
            suggestedMeltTemp = 255.0,
            suggestedMoldTemp = 75.0,
            suggestedEjectTemp = 110.0,
            thermalDiffusivity = 0.112,
            clampFactorMin = 0.45,
            clampFactorMax = 0.65,
            clampFactorDefault = 0.55
        ),
        PolymerSpec(
            code = "PA66",
            persianName = "پلی‌آمید ۶۶ (PA66)",
            solidDensity = 1.14,
            meltDensityRef = 0.99,
            thermalExpCoeff = 0.00062,
            suggestedMeltTemp = 280.0,
            suggestedMoldTemp = 80.0,
            suggestedEjectTemp = 125.0,
            thermalDiffusivity = 0.114,
            clampFactorMin = 0.50,
            clampFactorMax = 0.70,
            clampFactorDefault = 0.60
        ),
        PolymerSpec(
            code = "POM",
            persianName = "پلی‌استال (POM)",
            solidDensity = 1.41,
            meltDensityRef = 1.18,
            thermalExpCoeff = 0.00068,
            suggestedMeltTemp = 205.0,
            suggestedMoldTemp = 85.0,
            suggestedEjectTemp = 115.0,
            thermalDiffusivity = 0.118,
            clampFactorMin = 0.45,
            clampFactorMax = 0.65,
            clampFactorDefault = 0.55
        ),
        PolymerSpec(
            code = "PMMA",
            persianName = "آکریلیک / پلکسی (PMMA)",
            solidDensity = 1.18,
            meltDensityRef = 1.05,
            thermalExpCoeff = 0.00054,
            suggestedMeltTemp = 245.0,
            suggestedMoldTemp = 65.0,
            suggestedEjectTemp = 90.0,
            thermalDiffusivity = 0.098,
            clampFactorMin = 0.45,
            clampFactorMax = 0.65,
            clampFactorDefault = 0.55
        ),
        PolymerSpec(
            code = "PVC",
            persianName = "پی‌وی‌سی سخت (Rigid PVC)",
            solidDensity = 1.38,
            meltDensityRef = 1.24,
            thermalExpCoeff = 0.00050,
            suggestedMeltTemp = 185.0,
            suggestedMoldTemp = 35.0,
            suggestedEjectTemp = 65.0,
            thermalDiffusivity = 0.088,
            clampFactorMin = 0.40,
            clampFactorMax = 0.60,
            clampFactorDefault = 0.50
        ),
        PolymerSpec(
            code = "PET",
            persianName = "پلی‌اتیلن ترفتالات (PET)",
            solidDensity = 1.35,
            meltDensityRef = 1.17,
            thermalExpCoeff = 0.00060,
            suggestedMeltTemp = 275.0,
            suggestedMoldTemp = 30.0,
            suggestedEjectTemp = 70.0,
            thermalDiffusivity = 0.105,
            clampFactorMin = 0.45,
            clampFactorMax = 0.65,
            clampFactorDefault = 0.55
        ),
        PolymerSpec(
            code = "SAN",
            persianName = "استایرن آکریلونیتریل (SAN)",
            solidDensity = 1.08,
            meltDensityRef = 0.96,
            thermalExpCoeff = 0.00055,
            suggestedMeltTemp = 230.0,
            suggestedMoldTemp = 55.0,
            suggestedEjectTemp = 82.0,
            thermalDiffusivity = 0.095,
            clampFactorMin = 0.35,
            clampFactorMax = 0.50,
            clampFactorDefault = 0.42
        )
    )

    // Data extracted directly from company machine table (Battenfeld&POOLAD + list machine)
    val machines = listOf(
        MachineSpec(1, "TM 500/210 (Ø30)", 50, 30.0, 150.0, 95.0, "320×320", "ماشین 11"),
        MachineSpec(2, "POOLAD 90 (Ø30)", 90, 30.0, 170.0, 113.0, "360×360", "ماشین 62"),
        MachineSpec(3, "TM 1000/350 (Ø35)", 100, 35.0, 175.0, 153.0, "420×420", "ماشین 1 تا 9"),
        MachineSpec(4, "TM 1000/525 (Ø35)", 100, 35.0, 200.0, 176.0, "420×420", "ماشین 1 تا 9"),
        MachineSpec(5, "TM 1000/525 (Ø40)", 100, 40.0, 200.0, 228.0, "420×420", "ماشین 1 تا 9"),
        MachineSpec(6, "TM 1300/525 (Ø40)", 130, 40.0, 200.0, 228.0, "470×470", "ماشین 10"),
        MachineSpec(7, "POOLAD 160 (Ø40)", 160, 40.0, null, 254.0, "470×470", "ماشین 34 و 61"),
        MachineSpec(8, "TM 2100/1000 (Ø50)", 210, 50.0, 250.0, 446.0, "570×570", "ماشین 23 تا 28"),
        MachineSpec(9, "TM 2100/1330 (Ø50)", 210, 50.0, 275.0, 491.0, "570×570", "ماشین 23 تا 28"),
        MachineSpec(10, "TM 2100/1330 (Ø55)", 210, 55.0, 275.0, 594.0, "570×570", "ماشین 23 تا 28"),
        MachineSpec(11, "POOLAD 260 (Ø50)", 260, 50.0, null, 552.0, "580×580", "ماشین 35 و 60"),
        MachineSpec(12, "TM 2700/1330 (Ø55)", 270, 55.0, 275.0, 594.0, "630×630", "ماشین 21، 22، 43-46"),
        MachineSpec(13, "TM 2700/1900 (Ø55)", 270, 55.0, 325.0, 703.0, "630×630", "ماشین 21، 22، 43-46"),
        MachineSpec(14, "TM 2700/1900 (Ø65)", 270, 65.0, 325.0, 981.0, "630×630", "ماشین 21، 22، 43-46"),
        MachineSpec(15, "TM 3500/1900 (Ø65)", 350, 65.0, 325.0, 981.0, "710×710", "ماشین 47-50، 58، 59"),
        MachineSpec(16, "TM 3500/2800 (Ø75)", 350, 75.0, 375.0, 1508.0, "710×710", "ماشین 47-50، 58، 59"),
        MachineSpec(17, "POOLAD 500 (Ø75)", 500, 75.0, 425.0, 1764.0, "840×840", "ماشین 63"),
        MachineSpec(18, "HM 5500/2800 (Ø75)", 550, 75.0, 375.0, 1508.0, "900×900", "ماشین 56"),
        MachineSpec(19, "HM 8000/7700 (Ø100)", 800, 100.0, 400.0, 3574.0, "1120×1020", "ماشین 54 و 55"),
        MachineSpec(20, "HM 13000/19000 (Ø135)", 1300, 135.0, 975.0, 8792.0, "1600×1250", "ماشین 51"),
        MachineSpec(21, "سایر ماشین‌ها (ورود دستی قطر سیلندر)", 0, 45.0, null, null, "-", "Toshiba / FCS / Lamp")
    )

    val hallTonnages = listOf(
        50 to "50 تن (Battenfeld #11 | Toshiba #12-13)",
        80 to "80 تن (Toshiba #14-17)",
        90 to "90 تن (Borche #62)",
        100 to "100 تن (Battenfeld #1-9)",
        125 to "125 تن (Toshiba #18)",
        130 to "130 تن (Battenfeld #10)",
        160 to "160 تن (Lamp #29 | Borche #34, #61)",
        200 to "200 تن (Toshiba #19, #31-33)",
        210 to "210 تن (Battenfeld #23-28)",
        260 to "260 تن (Borche #35, #60 | FCS #40)",
        270 to "270 تن (Battenfeld #21-22, #43-46)",
        315 to "315 تن (Toshiba #41-42)",
        320 to "320 تن (FCS #39)",
        350 to "350 تن (Battenfeld #47-50, #58-59)",
        500 to "500 تن (Borche #63)",
        515 to "515 تن (Toshiba #36-38)",
        550 to "550 تن (Battenfeld #56)",
        800 to "800 تن (Battenfeld #54-55)",
        850 to "850 تن (FCS #52-53)",
        1300 to "1300 تن (Battenfeld #51)"
    )

    fun getAdjustedMeltDensity(polymer: PolymerSpec, actualMeltTemp: Double): Double {
        val deltaT = actualMeltTemp - polymer.suggestedMeltTemp
        val adjusted = polymer.meltDensityRef / (1.0 + polymer.thermalExpCoeff * deltaT)
        return adjusted.coerceIn(0.55, 1.80)
    }

    fun suggestCompanyMachine(requiredTonnage: Double): String {
        val found = hallTonnages.firstOrNull { it.first >= requiredTonnage }
        return found?.second ?: "بیش از ۱۳۰۰ تن (نیاز به بررسی ظرفیت)"
    }
}

object NumUtils {
    fun cleanDecimal(input: String): String {
        val normalized = input
            .replace('۰', '0').replace('۱', '1').replace('۲', '2')
            .replace('۳', '3').replace('۴', '4').replace('۵', '5')
            .replace('۶', '6').replace('۷', '7').replace('۸', '8')
            .replace('۹', '9')
            .replace('٫', '.')
            .replace(',', '.')
        val sb = StringBuilder()
        var hasDot = false
        for (c in normalized) {
            if (c.isDigit()) {
                sb.append(c)
            } else if (c == '.' && !hasDot) {
                sb.append(c)
                hasDot = true
            }
        }
        return sb.toString()
    }

    fun fmt1(v: Double): String = String.format(Locale.US, "%.1f", v)
    fun fmt2(v: Double): String = String.format(Locale.US, "%.2f", v)
    fun fmt3(v: Double): String = String.format(Locale.US, "%.3f", v)
}
