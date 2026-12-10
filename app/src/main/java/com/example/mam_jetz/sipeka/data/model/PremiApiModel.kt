package com.example.mam_jetz.sipeka.data.model

data class PremiApiModel(
    val id: Long? = null,
    val tanggal: String,
    val jenis_lahan: String,
    val berat_kg: Double,
    val nominal_premi: Long,
    val status: String = "Terverifikasi"
)