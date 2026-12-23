package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_sessions")
data class ScanSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMillis: Long,
    val sourceName: String,
    val profileName: String,
    val heartRateBpm: Int,
    val hrvMs: Int,
    val spo2Percent: Int,
    val perfusionIndex: Float,
    val respirationPerMin: Int,
    val systolicMmHg: Int,
    val diastolicMmHg: Int,
    val uricAcidMgDl: Float,
    val totalCholesterolMgDl: Int,
    val ldlMgDl: Int,
    val hdlMgDl: Int,
    val triglyceridesMgDl: Int,
    val bloodSugarMgDl: Int,
    val holisticScore: Int,
    val patientName: String = "Pasien Umum",
    val patientAge: Int = 32,
    val patientGender: String = "Laki-laki",
)
