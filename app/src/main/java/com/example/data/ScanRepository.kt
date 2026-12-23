package com.example.data

import com.example.data.local.ScanDao
import com.example.data.local.ScanSessionEntity
import kotlinx.coroutines.flow.Flow

class ScanRepository(private val scanDao: ScanDao) {
    val sessions: Flow<List<ScanSessionEntity>> = scanDao.observeAllSessions()

    suspend fun saveSnapshot(snapshot: HealthSnapshot) {
        val entity = ScanSessionEntity(
            timestampMillis = snapshot.timestampMillis,
            sourceName = snapshot.source.name,
            profileName = snapshot.profile.name,
            heartRateBpm = snapshot.vitals.heartRateBpm,
            hrvMs = snapshot.vitals.hrvMs,
            spo2Percent = snapshot.vitals.spo2Percent,
            perfusionIndex = snapshot.vitals.perfusionIndex,
            respirationPerMin = snapshot.vitals.respirationPerMin,
            systolicMmHg = snapshot.vitals.systolicMmHg,
            diastolicMmHg = snapshot.vitals.diastolicMmHg,
            uricAcidMgDl = snapshot.metabolic.uricAcidMgDl,
            totalCholesterolMgDl = snapshot.metabolic.totalCholesterolMgDl,
            ldlMgDl = snapshot.metabolic.ldlMgDl,
            hdlMgDl = snapshot.metabolic.hdlMgDl,
            triglyceridesMgDl = snapshot.metabolic.triglyceridesMgDl,
            bloodSugarMgDl = snapshot.metabolic.bloodSugarMgDl,
            holisticScore = snapshot.holisticScore,
            patientName = snapshot.patient.displayName,
            patientAge = snapshot.patient.age,
            patientGender = snapshot.patient.gender,
        )
        scanDao.insertSession(entity)
    }

    suspend fun deleteSession(id: Long) {
        scanDao.deleteById(id)
    }

    fun toSnapshot(entity: ScanSessionEntity): HealthSnapshot {
        val vitals = VitalMetrics(
            heartRateBpm = entity.heartRateBpm,
            hrvMs = entity.hrvMs,
            spo2Percent = entity.spo2Percent,
            perfusionIndex = entity.perfusionIndex,
            respirationPerMin = entity.respirationPerMin,
            systolicMmHg = entity.systolicMmHg,
            diastolicMmHg = entity.diastolicMmHg,
        )
        val metabolic = MetabolicMetrics(
            uricAcidMgDl = entity.uricAcidMgDl,
            totalCholesterolMgDl = entity.totalCholesterolMgDl,
            ldlMgDl = entity.ldlMgDl,
            hdlMgDl = entity.hdlMgDl,
            triglyceridesMgDl = entity.triglyceridesMgDl,
            bloodSugarMgDl = entity.bloodSugarMgDl,
        )
        val source = runCatching { DataSource.valueOf(entity.sourceName) }.getOrDefault(DataSource.SIMULATION)
        val profile = runCatching { ScanProfile.valueOf(entity.profileName) }.getOrDefault(ScanProfile.OPTIMAL)
        return HealthSnapshot(
            vitals = vitals,
            metabolic = metabolic,
            organs = ClinicalEvaluator.computeOrgans(vitals, metabolic, scanned = true),
            timestampMillis = entity.timestampMillis,
            source = source,
            profile = profile,
            patient = PatientData(
                fullName = if (entity.patientName == "Pasien Umum") "" else entity.patientName,
                age = entity.patientAge,
                gender = entity.patientGender,
            ),
        )
    }
}
