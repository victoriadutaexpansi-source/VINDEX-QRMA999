package com.example.data.printer

import com.example.data.ClinicalEvaluator
import com.example.data.HealthSnapshot
import com.example.data.OrganId
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class OrganGroupSummary(
    val label: String,
    val score: Int,
    val statusLabel: String,
)

data class ThermalReceiptContent(
    val plainText: String,
    val lines: List<String>,
    val digestion: OrganGroupSummary,
    val jointBone: OrganGroupSummary,
    val circulation: OrganGroupSummary,
)

/**
 * Formats a 58mm thermal printer receipt (32 columns per line, standard ESC/POS).
 */
object ThermalReceiptBuilder {
    const val COLUMNS = 32
    const val OPERATOR_NAME = "A.Istiawan"

    private val DIGESTION_ORGANS = setOf(
        OrganId.STOMACH,
        OrganId.INTESTINE,
        OrganId.LIVER,
        OrganId.GALLBLADDER,
        OrganId.PANCREAS,
    )
    private val JOINT_BONE_ORGANS = setOf(
        OrganId.KNEE_JOINT,
    )
    private val CIRCULATION_ORGANS = setOf(
        OrganId.HEART,
        OrganId.LUNGS,
        OrganId.KIDNEYS,
        OrganId.BRAIN,
        OrganId.SPLEEN,
        OrganId.BLADDER,
    )

    fun build(snapshot: HealthSnapshot): ThermalReceiptContent {
        val patient = snapshot.patient
        val vitals = snapshot.vitals
        val met = snapshot.metabolic
        val dateText = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            .format(Date(snapshot.timestampMillis))

        val digestionScore = groupAverage(snapshot, DIGESTION_ORGANS)
        val jointScore = groupAverage(snapshot, JOINT_BONE_ORGANS)
        val circScore = groupAverage(snapshot, CIRCULATION_ORGANS)

        val digestion = OrganGroupSummary(
            label = "Pencernaan",
            score = digestionScore,
            statusLabel = ClinicalEvaluator.evaluateScore(digestionScore).label,
        )
        val jointBone = OrganGroupSummary(
            label = "Sendi & Tulang",
            score = jointScore,
            statusLabel = ClinicalEvaluator.evaluateScore(jointScore).label,
        )
        val circulation = OrganGroupSummary(
            label = "Peredaran Darah",
            score = circScore,
            statusLabel = ClinicalEvaluator.evaluateScore(circScore).label,
        )

        val uaStatus = ClinicalEvaluator.evaluateUricAcid(met.uricAcidMgDl).label
        val cholStatus = ClinicalEvaluator.evaluateCholesterol(met.totalCholesterolMgDl).label
        val gluStatus = ClinicalEvaluator.evaluateBloodSugar(met.bloodSugarMgDl).label
        val bpStatus = ClinicalEvaluator.evaluateBloodPressure(vitals.systolicMmHg, vitals.diastolicMmHg).label
        val hrStatus = ClinicalEvaluator.evaluateHeartRate(vitals.heartRateBpm).label

        val divider = "-".repeat(COLUMNS)
        val doubleDivider = "=".repeat(COLUMNS)

        val lines = buildList {
            add(center("QUANTUM RESONANSI ANALYZER"))
            add(center("QRMA 999"))
            add(center("PT. VICTORIA DUTA EXPANSI"))
            add(doubleDivider)
            add(row("Tanggal", dateText))
            add(divider)
            add("DATA PASIEN")
            add(row("Nama", patient.displayName.take(20)))
            add(row("Usia / JK", "${patient.age}th / ${if (patient.gender.startsWith("L")) "L" else "P"}"))
            add(row("TB / BB", "${patient.heightCm.roundToInt()}cm / ${patient.weightKg.roundToInt()}kg"))
            add(row("IMT", String.format(Locale.US, "%.1f (%s)", patient.bmi, patient.bmiCategory)))
            if (patient.notes.isNotBlank()) {
                add("Catatan: ${patient.notes.take(23)}")
            }
            add(divider)
            add("HASIL PEMERIKSAAN")
            add(row("Tensi", "${vitals.systolicMmHg}/${vitals.diastolicMmHg} mmHg"))
            add(row("  Status", bpStatus))
            add(row("Denyut Jantung", "${vitals.heartRateBpm} BPM"))
            add(row("  Status", hrStatus))
            add(row("Asam Urat", String.format(Locale.US, "%.1f mg/dL", met.uricAcidMgDl)))
            add(row("  Status", uaStatus))
            add(row("Kolesterol", "${met.totalCholesterolMgDl} mg/dL"))
            add(row("  LDL/HDL/TG", "${met.ldlMgDl}/${met.hdlMgDl}/${met.triglyceridesMgDl}"))
            add(row("  Status", cholStatus))
            add(row("Gula Darah", "${met.bloodSugarMgDl} mg/dL"))
            add(row("  Est. HbA1c", String.format(Locale.US, "%.1f%% (%s)", met.estimatedHbA1c, gluStatus)))
            add(row("SpO2", "${vitals.spo2Percent}%"))
            add(divider)
            add("RINGKASAN ORGAN")
            add(row("Pencernaan", "${digestion.score}% ${shortStatus(digestion.statusLabel)}"))
            add(row("Sendi & Tulang", "${jointBone.score}% ${shortStatus(jointBone.statusLabel)}"))
            add(row("Peredaran Darah", "${circulation.score}% ${shortStatus(circulation.statusLabel)}"))
            add(row("Skor Holistik", "${snapshot.holisticScore} / 100"))
            add(doubleDivider)
            add("Operator pemeriksa :")
            add(OPERATOR_NAME)
        }

        return ThermalReceiptContent(
            plainText = lines.joinToString("\n"),
            lines = lines,
            digestion = digestion,
            jointBone = jointBone,
            circulation = circulation,
        )
    }

    fun toEscPosBytes(receipt: ThermalReceiptContent): ByteArray {
        val out = ArrayList<Byte>(1024)
        fun addBytes(vararg bytes: Int) {
            bytes.forEach { out.add(it.toByte()) }
        }
        fun addText(text: String) {
            text.toByteArray(Charsets.ISO_8859_1).forEach { out.add(it) }
        }

        // ESC @ : Initialize printer
        addBytes(0x1B, 0x40)
        // Line spacing default
        addBytes(0x1B, 0x32)
        // Left align, normal font
        addBytes(0x1B, 0x61, 0x00)
        addBytes(0x1B, 0x45, 0x00)

        receipt.lines.forEachIndexed { idx, line ->
            val isBoldLine = idx <= 2 ||
                line == "DATA PASIEN" ||
                line == "HASIL PEMERIKSAAN" ||
                line == "RINGKASAN ORGAN" ||
                line.startsWith("Operator pemeriksa") ||
                line == OPERATOR_NAME
            if (isBoldLine) {
                addBytes(0x1B, 0x45, 0x01)
            }
            addText(line)
            addBytes(0x0A)
            if (isBoldLine) {
                addBytes(0x1B, 0x45, 0x00)
            }
        }

        // Feed 4 lines for easy tear-off + partial cut command (GS V 66 0)
        addBytes(0x0A, 0x0A, 0x0A, 0x0A)
        addBytes(0x1D, 0x56, 0x42, 0x00)

        return out.toByteArray()
    }

    private fun groupAverage(snapshot: HealthSnapshot, ids: Set<OrganId>): Int {
        val subset = snapshot.organs.filter { it.organ in ids }
        return if (subset.isEmpty()) 80 else subset.map { it.score }.average().roundToInt()
    }

    private fun shortStatus(label: String): String = when (label) {
        "Optimal" -> "OPT"
        "Normal" -> "NRM"
        "Sedang" -> "SDG"
        else -> "PHT"
    }

    private fun center(text: String): String {
        val trimmed = text.take(COLUMNS)
        val pad = ((COLUMNS - trimmed.length) / 2).coerceAtLeast(0)
        return " ".repeat(pad) + trimmed
    }

    private fun row(left: String, right: String): String {
        val l = left.take(18)
        val r = right.take(COLUMNS - l.length - 1)
        val spaces = (COLUMNS - l.length - r.length).coerceAtLeast(1)
        return l + " ".repeat(spaces) + r
    }
}
