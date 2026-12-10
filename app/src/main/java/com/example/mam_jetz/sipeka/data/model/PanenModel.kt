package com.example.mam_jetz.sipeka.data.model

data class PanenModel(
    val id: Long? = null,
    val tanggal: String,
    val blok_kebun: String,
    val jumlah_janjang: Int,
    val berat_kg: Double,
    val jenis_lahan: String
)