package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.ArterialAmber
import com.example.ui.theme.ArterialAmberContainer
import com.example.ui.theme.PulseRose
import com.example.ui.theme.PulseRoseContainer
import com.example.ui.theme.VitalEmerald
import com.example.ui.theme.VitalEmeraldContainer
import kotlin.math.roundToInt

enum class ClinicalStatus(
    val label: String,
    val color: Color,
    val containerColor: Color,
) {
    OPTIMAL("Optimal", VitalEmerald, VitalEmeraldContainer),
    NORMAL("Normal", VitalEmerald, VitalEmeraldContainer),
    BORDERLINE("Sedang", ArterialAmber, ArterialAmberContainer),
    ATTENTION("Perlu Perhatian", PulseRose, PulseRoseContainer),
}

enum class ScanPhase(val progressRange: ClosedFloatingPointRange<Float>, val label: String) {
    IDLE(0f..0f, "Sistem siaga untuk pemeriksaan holistik"),
    CALIBRATING(0f..0.12f, "Kalibrasi sensor optik & impedansi..."),
    ECG_WAVE(0.12f..0.28f, "Menganalisis gelombang EKG Lead II..."),
    SPO2_WAVE(0.28f..0.44f, "Memetakan oksigenasi SpO2 & perfusi PPG..."),
    ABP_WAVE(0.44f..0.60f, "Mengukur gelombang tekanan darah ABP..."),
    METABOLIC(0.60f..0.76f, "Kalkulasi asam urat, kolesterol & glukosa..."),
    ORGANS(0.76f..0.98f, "Pemindaian resonansi 12 organ tubuh..."),
    COMPLETE(1f..1f, "Pemindaian holistik selesai & terverifikasi"),
}

enum class ScanProfile(val label: String, val description: String) {
    OPTIMAL("Seimbang", "Profil fisiologis & metabolik ideal"),
    MODERATE("Waspada Ringan", "Kolesterol & asam urat sedikit meningkat"),
    ATTENTION("Perlu Evaluasi", "Tekanan darah & glukosa di atas normal"),
}

enum class DataSource(val label: String) {
    SIMULATION("Simulasi"),
    MANUAL_LAB("Input Lab"),
}

data class VitalMetrics(
    val heartRateBpm: Int = 72,
    val hrvMs: Int = 58,
    val spo2Percent: Int = 98,
    val perfusionIndex: Float = 4.2f,
    val respirationPerMin: Int = 15,
    val systolicMmHg: Int = 118,
    val diastolicMmHg: Int = 76,
) {
    val mapMmHg: Int
        get() = ((systolicMmHg + 2 * diastolicMmHg) / 3f).roundToInt()

    val rhythmLabel: String
        get() = when {
            heartRateBpm < 60 -> "Bradikardia Sinus"
            heartRateBpm <= 100 -> "Ritme Sinus Normal"
            else -> "Takikardia Sinus"
        }
}

data class MetabolicMetrics(
    val uricAcidMgDl: Float = 5.4f,
    val totalCholesterolMgDl: Int = 178,
    val ldlMgDl: Int = 104,
    val hdlMgDl: Int = 56,
    val triglyceridesMgDl: Int = 118,
    val bloodSugarMgDl: Int = 92,
) {
    val estimatedHbA1c: Float
        get() = (((bloodSugarMgDl + 46.7f) / 28.7f) * 10f).roundToInt() / 10f
}

enum class OrganId(
    val displayName: String,
    val systemName: String,
    val anchorX: Float,
    val anchorY: Float,
    val frequencyMhz: Float,
    val linkedBiomarker: String,
    val description: String,
    val baseTip: String,
    @DrawableRes val imageRes: Int,
) {
    HEART(
        displayName = "Jantung",
        systemName = "Kardiovaskular Utama",
        anchorX = 0.526f,
        anchorY = 0.296f,
        frequencyMhz = 11.2f,
        linkedBiomarker = "EKG Lead II, TD & LDL",
        description = "Meninjau keteraturan kompleks PQRST EKG, variabilitas denyut jantung (HRV), serta beban tekanan sistolik dan diastolik.",
        baseTip = "Aktivitas aerobik sedang 150 menit/minggu membantu mengoptimalkan fungsi pompa jantung.",
        imageRes = R.drawable.organ_heart,
    ),
    LUNGS(
        displayName = "Paru-Paru",
        systemName = "Respirasi & Alveoli",
        anchorX = 0.440f,
        anchorY = 0.278f,
        frequencyMhz = 12.6f,
        linkedBiomarker = "SpO2 & Frekuensi Napas",
        description = "Mengukur estimasi efisiensi pertukaran gas oksigen-karbon dioksida pada alveoli serta pola laju pernapasan per menit.",
        baseTip = "Lakukan latihan pernapasan diafragma 5 menit per hari dan hindari paparan asap.",
        imageRes = R.drawable.organ_lungs,
    ),
    KIDNEYS(
        displayName = "Ginjal",
        systemName = "Filtrasi & Asam Urat",
        anchorX = 0.448f,
        anchorY = 0.440f,
        frequencyMhz = 11.9f,
        linkedBiomarker = "Asam Urat & Tekanan Darah",
        description = "Menilai estimasi efisiensi filtrasi glomerulus dalam membuang sisa metabolisme purin (asam urat) dan menjaga tekanan cairan.",
        baseTip = "Penuhi target air putih 2–2,5 liter/hari dan kurangi makanan tinggi purin seperti jeroan.",
        imageRes = R.drawable.organ_kidneys,
    ),
    GALLBLADDER(
        displayName = "Empedu",
        systemName = "Metabolisme Lemak",
        anchorX = 0.465f,
        anchorY = 0.402f,
        frequencyMhz = 13.7f,
        linkedBiomarker = "Kolesterol LDL & HDL",
        description = "Menilai keseimbangan rasio empedu yang berperan langsung dalam emulsi lemak dan ekskresi kelebihan kolesterol dari darah.",
        baseTip = "Perbanyak serat larut (oat, apel, kacang) untuk membantu mengikat kolesterol.",
        imageRes = R.drawable.organ_gallbladder,
    ),
    SPLEEN(
        displayName = "Limpa",
        systemName = "Limfatik & Imunitas",
        anchorX = 0.570f,
        anchorY = 0.352f,
        frequencyMhz = 12.9f,
        linkedBiomarker = "Perfusi & Keseimbangan Seluler",
        description = "Mewakili kapasitas filtrasi darah dan dukungan respons imun sistem limfatik berdasarkan kestabilan tanda vital sistemik.",
        baseTip = "Konsumsi sumber antioksidan alami dan kelola stres untuk mendukung sistem imun.",
        imageRes = R.drawable.organ_spleen,
    ),
    INTESTINE(
        displayName = "Usus",
        systemName = "Absorpsi & Mikrobioma",
        anchorX = 0.510f,
        anchorY = 0.495f,
        frequencyMhz = 10.4f,
        linkedBiomarker = "Hidrasi, Serat & Trigliserida",
        description = "Memperkirakan kelancaran absorpsi cairan serta keseimbangan mikrobioma usus yang memengaruhi peradangan metabolik.",
        baseTip = "Tingkatkan asupan prebiotik dan makanan fermentasi sehat seperti tempe atau yogurt tawar.",
        imageRes = R.drawable.organ_intestine,
    ),
    KNEE_JOINT(
        displayName = "Sendi Lutut",
        systemName = "Muskuloskeletal & Sendi",
        anchorX = 0.448f,
        anchorY = 0.728f,
        frequencyMhz = 15.2f,
        linkedBiomarker = "Asam Urat & Indeks Inflamasi",
        description = "Memantau indikator kenyamanan tulang rawan, meniskus, serta risiko penumpukan kristal purin (asam urat) pada ruang sendi lutut.",
        baseTip = "Jaga berat badan ideal, rutin peregangan ringan, dan batasi makanan tinggi purin agar sendi tetap lentur.",
        imageRes = R.drawable.organ_knee_joint,
    ),
    BLADDER(
        displayName = "Kandung Kemih",
        systemName = "Saluran Kemih & Cairan",
        anchorX = 0.500f,
        anchorY = 0.562f,
        frequencyMhz = 11.5f,
        linkedBiomarker = "Hidrasi, Ginjal & Asam Urat",
        description = "Mengevaluasi keseimbangan penampungan dan pengosongan cairan urine yang berkaitan erat dengan filtrasi ginjal dan kadar asam urat.",
        baseTip = "Jangan menunda buang air kecil dan minum air putih secara merata sepanjang hari.",
        imageRes = R.drawable.organ_bladder,
    ),
    STOMACH(
        displayName = "Lambung",
        systemName = "Pencernaan Atas",
        anchorX = 0.534f,
        anchorY = 0.376f,
        frequencyMhz = 10.8f,
        linkedBiomarker = "HRV & Indeks Stres Otonom",
        description = "Mengamati kestabilan koordinasi saraf vagus terhadap motilitas pencernaan awal dan kenyamanan sekresi asam lambung.",
        baseTip = "Atur jadwal makan teratur, kunyah perlahan, dan beri jeda 2–3 jam sebelum tidur.",
        imageRes = R.drawable.organ_stomach,
    ),
    PANCREAS(
        displayName = "Pankreas",
        systemName = "Endokrin Glukosa",
        anchorX = 0.506f,
        anchorY = 0.410f,
        frequencyMhz = 14.1f,
        linkedBiomarker = "Gula Darah & Est. HbA1c",
        description = "Menganalisis korelasi beban regulasi insulin terhadap kadar glukosa darah dan kestabilan energi sepanjang hari.",
        baseTip = "Batasi karbohidrat sederhana dan kombinasikan aktivitas jalan kaki ringan setelah makan.",
        imageRes = R.drawable.organ_pancreas,
    ),
    LIVER(
        displayName = "Hati",
        systemName = "Detoksifikasi & Lipid",
        anchorX = 0.442f,
        anchorY = 0.362f,
        frequencyMhz = 13.1f,
        linkedBiomarker = "Kolesterol Total & Trigliserida",
        description = "Memeriksa korelasi beban sintesis lemak hepatik terhadap profil kolesterol LDL, trigliserida, dan fungsi detoksifikasi alami.",
        baseTip = "Kurangi minuman manis tinggi fruktosa, lemak jenuh, dan utamakan sayuran hijau.",
        imageRes = R.drawable.organ_liver,
    ),
    BRAIN(
        displayName = "Otak",
        systemName = "Sistem Saraf Pusat",
        anchorX = 0.50f,
        anchorY = 0.088f,
        frequencyMhz = 18.4f,
        linkedBiomarker = "Oksigenasi SpO2 & Aliran Serebral",
        description = "Mengevaluasi perfusi mikrosirkulasi korteks, kestabilan gelombang alfa, dan kecukupan suplai oksigen ke jaringan saraf.",
        baseTip = "Jaga tidur berkualitas 7–8 jam dan hidrasi cukup untuk menjaga kejernihan kognitif.",
        imageRes = R.drawable.organ_brain,
    ),
}

data class OrganScanResult(
    val organ: OrganId,
    val score: Int,
    val signalQuality: Int,
    val scanned: Boolean = true,
) {
    val status: ClinicalStatus
        get() = ClinicalEvaluator.evaluateScore(score)
}

data class PatientData(
    val fullName: String = "",
    val age: Int = 32,
    val gender: String = "Laki-laki",
    val weightKg: Float = 68f,
    val heightCm: Float = 170f,
    val notes: String = "",
) {
    val displayName: String
        get() = fullName.trim().ifBlank { "Pasien Umum" }

    val bmi: Float
        get() {
            val hm = (heightCm / 100f).coerceAtLeast(0.6f)
            return (weightKg / (hm * hm)).coerceIn(10f, 60f)
        }

    val bmiCategory: String
        get() = when {
            bmi < 18.5f -> "Kurus"
            bmi < 25.0f -> "Ideal"
            bmi < 30.0f -> "Berlebih"
            else -> "Obesitas"
        }

    val bmiStatus: ClinicalStatus
        get() = when {
            bmi in 18.5f..23.9f -> ClinicalStatus.OPTIMAL
            bmi in 24.0f..24.9f -> ClinicalStatus.NORMAL
            bmi in 25.0f..29.9f || bmi in 17.0f..18.4f -> ClinicalStatus.BORDERLINE
            else -> ClinicalStatus.ATTENTION
        }

    val bmiGaugeScore: Int
        get() = when {
            bmi in 18.5f..23.9f -> 94
            bmi in 24.0f..24.9f -> 84
            bmi in 25.0f..29.9f || bmi in 17.0f..18.4f -> 68
            else -> 52
        }
}

data class HealthSnapshot(
    val vitals: VitalMetrics = VitalMetrics(),
    val metabolic: MetabolicMetrics = MetabolicMetrics(),
    val organs: List<OrganScanResult> = ClinicalEvaluator.computeOrgans(VitalMetrics(), MetabolicMetrics()),
    val timestampMillis: Long = System.currentTimeMillis(),
    val source: DataSource = DataSource.SIMULATION,
    val profile: ScanProfile = ScanProfile.OPTIMAL,
    val patient: PatientData = PatientData(),
) {
    val holisticScore: Int
        get() {
            val organAvg = if (organs.isEmpty()) 80.0 else organs.map { it.score }.average()
            val metabolicAvg = listOf(
                ClinicalEvaluator.uricAcidScore(metabolic.uricAcidMgDl),
                ClinicalEvaluator.cholesterolScore(metabolic.totalCholesterolMgDl),
                ClinicalEvaluator.bloodSugarScore(metabolic.bloodSugarMgDl),
            ).average()
            val vitalAvg = listOf(
                ClinicalEvaluator.bpScore(vitals.systolicMmHg, vitals.diastolicMmHg),
                ClinicalEvaluator.spo2Score(vitals.spo2Percent),
                ClinicalEvaluator.hrScore(vitals.heartRateBpm),
            ).average()
            return (organAvg * 0.45 + metabolicAvg * 0.30 + vitalAvg * 0.25).roundToInt().coerceIn(30, 99)
        }
}

object ClinicalEvaluator {
    fun evaluateScore(score: Int): ClinicalStatus = when {
        score >= 88 -> ClinicalStatus.OPTIMAL
        score >= 76 -> ClinicalStatus.NORMAL
        score >= 62 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateHeartRate(bpm: Int): ClinicalStatus = when {
        bpm in 60..82 -> ClinicalStatus.OPTIMAL
        bpm in 55..100 -> ClinicalStatus.NORMAL
        bpm in 50..110 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateSpo2(spo2: Int): ClinicalStatus = when {
        spo2 >= 97 -> ClinicalStatus.OPTIMAL
        spo2 >= 95 -> ClinicalStatus.NORMAL
        spo2 >= 92 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateBloodPressure(sys: Int, dia: Int): ClinicalStatus = when {
        sys < 120 && dia < 80 -> ClinicalStatus.OPTIMAL
        sys in 120..129 && dia < 85 -> ClinicalStatus.NORMAL
        sys in 130..139 || dia in 85..89 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateUricAcid(value: Float): ClinicalStatus = when {
        value <= 6.0f -> ClinicalStatus.OPTIMAL
        value <= 7.0f -> ClinicalStatus.NORMAL
        value <= 8.0f -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateCholesterol(total: Int): ClinicalStatus = when {
        total < 185 -> ClinicalStatus.OPTIMAL
        total < 200 -> ClinicalStatus.NORMAL
        total < 240 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateBloodSugar(glucose: Int): ClinicalStatus = when {
        glucose in 70..99 -> ClinicalStatus.OPTIMAL
        glucose in 100..115 -> ClinicalStatus.NORMAL
        glucose in 116..140 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateLdl(ldl: Int): ClinicalStatus = when {
        ldl < 100 -> ClinicalStatus.OPTIMAL
        ldl < 130 -> ClinicalStatus.NORMAL
        ldl < 160 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateHdl(hdl: Int): ClinicalStatus = when {
        hdl >= 60 -> ClinicalStatus.OPTIMAL
        hdl >= 45 -> ClinicalStatus.NORMAL
        hdl >= 40 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun evaluateTriglycerides(tg: Int): ClinicalStatus = when {
        tg < 130 -> ClinicalStatus.OPTIMAL
        tg < 150 -> ClinicalStatus.NORMAL
        tg < 200 -> ClinicalStatus.BORDERLINE
        else -> ClinicalStatus.ATTENTION
    }

    fun uricAcidScore(value: Float): Int = when {
        value <= 6.0f -> 94
        value <= 7.0f -> 84
        value <= 8.0f -> 69
        else -> 52
    }

    fun cholesterolScore(total: Int): Int = when {
        total < 185 -> 95
        total < 200 -> 85
        total < 240 -> 68
        else -> 50
    }

    fun bloodSugarScore(glucose: Int): Int = when {
        glucose in 75..99 -> 95
        glucose in 70..115 -> 84
        glucose in 116..140 -> 68
        else -> 50
    }

    fun bpScore(sys: Int, dia: Int): Int = when {
        sys < 120 && dia < 80 -> 95
        sys < 130 && dia < 85 -> 84
        sys < 140 && dia < 90 -> 69
        else -> 52
    }

    fun spo2Score(spo2: Int): Int = when {
        spo2 >= 97 -> 96
        spo2 >= 95 -> 86
        spo2 >= 92 -> 70
        else -> 54
    }

    fun hrScore(bpm: Int): Int = when {
        bpm in 60..80 -> 94
        bpm in 55..95 -> 84
        bpm in 50..110 -> 70
        else -> 54
    }

    fun computeOrgans(
        vitals: VitalMetrics,
        metabolic: MetabolicMetrics,
        scanned: Boolean = true,
    ): List<OrganScanResult> {
        val bp = bpScore(vitals.systolicMmHg, vitals.diastolicMmHg)
        val spo2 = spo2Score(vitals.spo2Percent)
        val hr = hrScore(vitals.heartRateBpm)
        val ua = uricAcidScore(metabolic.uricAcidMgDl)
        val chol = cholesterolScore(metabolic.totalCholesterolMgDl)
        val glu = bloodSugarScore(metabolic.bloodSugarMgDl)
        val ldlPenalty = if (metabolic.ldlMgDl > 130) 8 else if (metabolic.ldlMgDl > 100) 2 else 0
        val tgPenalty = if (metabolic.triglyceridesMgDl > 170) 8 else if (metabolic.triglyceridesMgDl > 150) 3 else 0
        val hrvBonus = if (vitals.hrvMs >= 50) 3 else -4

        return OrganId.entries.map { organ ->
            val rawScore = when (organ) {
                OrganId.HEART -> (hr * 0.4 + bp * 0.4 + chol * 0.2).roundToInt() - (ldlPenalty / 2)
                OrganId.LUNGS -> spo2
                OrganId.KIDNEYS -> (ua * 0.65 + bp * 0.35).roundToInt()
                OrganId.GALLBLADDER -> chol - ldlPenalty
                OrganId.SPLEEN -> (spo2 * 0.5 + hr * 0.5).roundToInt() - 1
                OrganId.INTESTINE -> (glu * 0.4 + chol * 0.3 + spo2 * 0.3 - (tgPenalty / 2)).roundToInt()
                OrganId.KNEE_JOINT -> (ua * 0.72 + bp * 0.28).roundToInt()
                OrganId.BLADDER -> (ua * 0.55 + spo2 * 0.25 + glu * 0.20).roundToInt()
                OrganId.STOMACH -> (hr * 0.5 + glu * 0.3 + bp * 0.2 + hrvBonus).roundToInt() - 2
                OrganId.PANCREAS -> glu - (tgPenalty / 2)
                OrganId.LIVER -> chol - tgPenalty
                OrganId.BRAIN -> (spo2 * 0.6 + bp * 0.4 + hrvBonus).roundToInt()
            }.coerceIn(45, 98)

            val signal = (88 + (organ.ordinal * 3) % 10).coerceAtMost(99)
            OrganScanResult(
                organ = organ,
                score = rawScore,
                signalQuality = signal,
                scanned = scanned,
            )
        }
    }

    fun buildRecommendations(vitals: VitalMetrics, metabolic: MetabolicMetrics): List<Pair<String, String>> {
        val list = mutableListOf<Pair<String, String>>()
        if (metabolic.uricAcidMgDl > 7.0f) {
            list += "Kendalikan Asam Urat" to "Batasi jeroan, daging merah, seafood tinggi purin, serta tingkatkan air putih menjadi 2,5 L/hari."
        }
        if (metabolic.totalCholesterolMgDl >= 200 || metabolic.ldlMgDl >= 130) {
            list += "Optimalkan Profil Lipid" to "Tambahkan oat, alpukat, ikan omega-3, dan kurangi gorengan serta lemak trans harian."
        }
        if (metabolic.bloodSugarMgDl >= 115) {
            list += "Stabilkan Glukosa Darah" to "Kurangi minuman manis, pilih karbohidrat kompleks berserat tinggi, dan jalan kaki 15 menit setelah makan."
        }
        if (vitals.systolicMmHg >= 130 || vitals.diastolicMmHg >= 85) {
            list += "Kelola Tekanan Darah" to "Kurangi asupan garam (< 2.000 mg natrium/hari), lakukan relaksasi napas dalam, dan pantau TD pagi-malam."
        }
        if (vitals.spo2Percent < 95) {
            list += "Dukung Oksigenasi" to "Lakukan peregangan dada, latihan napas dalam perlahan, dan konsultasikan jika disertai sesak napas."
        }
        if (list.isEmpty()) {
            list += "Pertahankan Ritme Seimbang" to "Indikator utama berada dalam rentang baik. Lanjutkan pola tidur 7–8 jam, hidrasi optimal, dan olahraga rutin."
            list += "Kontrol Preventif Berkala" to "Lakukan pemeriksaan laboratorium darah rutin setiap 6–12 bulan sebagai pembanding akurat."
        }
        return list
    }

    fun generateProfile(profile: ScanProfile): HealthSnapshot {
        val vitals = when (profile) {
            ScanProfile.OPTIMAL -> VitalMetrics(
                heartRateBpm = 72,
                hrvMs = 61,
                spo2Percent = 98,
                perfusionIndex = 4.4f,
                respirationPerMin = 14,
                systolicMmHg = 117,
                diastolicMmHg = 75,
            )
            ScanProfile.MODERATE -> VitalMetrics(
                heartRateBpm = 84,
                hrvMs = 46,
                spo2Percent = 96,
                perfusionIndex = 3.1f,
                respirationPerMin = 18,
                systolicMmHg = 132,
                diastolicMmHg = 84,
            )
            ScanProfile.ATTENTION -> VitalMetrics(
                heartRateBpm = 96,
                hrvMs = 34,
                spo2Percent = 93,
                perfusionIndex = 2.2f,
                respirationPerMin = 21,
                systolicMmHg = 144,
                diastolicMmHg = 92,
            )
        }
        val metabolic = when (profile) {
            ScanProfile.OPTIMAL -> MetabolicMetrics(
                uricAcidMgDl = 5.2f,
                totalCholesterolMgDl = 176,
                ldlMgDl = 98,
                hdlMgDl = 58,
                triglyceridesMgDl = 112,
                bloodSugarMgDl = 91,
            )
            ScanProfile.MODERATE -> MetabolicMetrics(
                uricAcidMgDl = 7.4f,
                totalCholesterolMgDl = 224,
                ldlMgDl = 142,
                hdlMgDl = 44,
                triglyceridesMgDl = 168,
                bloodSugarMgDl = 118,
            )
            ScanProfile.ATTENTION -> MetabolicMetrics(
                uricAcidMgDl = 8.6f,
                totalCholesterolMgDl = 258,
                ldlMgDl = 168,
                hdlMgDl = 37,
                triglyceridesMgDl = 216,
                bloodSugarMgDl = 152,
            )
        }
        return HealthSnapshot(
            vitals = vitals,
            metabolic = metabolic,
            organs = computeOrgans(vitals, metabolic, scanned = true),
            timestampMillis = System.currentTimeMillis(),
            source = DataSource.SIMULATION,
            profile = profile,
        )
    }
}
