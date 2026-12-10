package com.example.mam_jetz.sipeka

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mam_jetz.databinding.ActivityInputPanenBinding
import com.example.mam_jetz.sipeka.data.api.SupabaseClient
import com.example.mam_jetz.sipeka.data.model.PanenModel
import com.example.mam_jetz.sipeka.data.model.PremiApiModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InputPanenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputPanenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityInputPanenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSimpanPanen.setOnClickListener {
            val blok = binding.etBlokKebun.text.toString().trim()
            val janjangStr = binding.etJumlahJanjang.text.toString().trim()
            val beratStr = binding.etBeratPanen.text.toString().trim()
            val lahan = binding.etKondisiLahan.text.toString().trim()

            if (blok.isEmpty() || janjangStr.isEmpty() || beratStr.isEmpty() || lahan.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val janjang = janjangStr.toIntOrNull() ?: 0
            val berat = beratStr.toDoubleOrNull() ?: 0.0
            val tanggalHariIni = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())

            // Hitung otomatis premi: Lahan Sulit = Rp 350/kg, Lahan Flat = Rp 300/kg
            val tarifPerKg = if (lahan.contains("sulit", ignoreCase = true)) 350 else 300
            val nominalPremi = (berat * tarifPerKg).toLong()

            simpanDataKeSupabase(tanggalHariIni, blok, janjang, berat, lahan, nominalPremi)
        }
    }

    private fun simpanDataKeSupabase(
        tanggal: String,
        blok: String,
        janjang: Int,
        berat: Double,
        lahan: String,
        nominalPremi: Long
    ) {
        binding.btnSimpanPanen.isEnabled = false
        binding.btnSimpanPanen.text = "Menyimpan ke Cloud..."

        lifecycleScope.launch {
            try {
                // 1. Insert ke tabel mobile.panen
                val dataPanen = PanenModel(
                    tanggal = tanggal,
                    blok_kebun = blok,
                    jumlah_janjang = janjang,
                    berat_kg = berat,
                    jenis_lahan = lahan
                )
                val resPanen = SupabaseClient.apiService.insertPanen(dataPanen)

                // 2. Insert otomatis hasil perhitungan ke tabel mobile.premi
                val dataPremi = PremiApiModel(
                    tanggal = tanggal,
                    jenis_lahan = lahan,
                    berat_kg = berat,
                    nominal_premi = nominalPremi,
                    status = "Terverifikasi"
                )
                val resPremi = SupabaseClient.apiService.insertPremi(dataPremi)

                if (resPanen.isSuccessful && resPremi.isSuccessful) {
                    MaterialAlertDialogBuilder(this@InputPanenActivity)
                        .setTitle("Data Panen Tersimpan")
                        .setMessage("Panen $berat Kg ($blok) berhasil disimpan ke Supabase.\n\nEstimasi Premi: Rp $nominalPremi")
                        .setCancelable(false)
                        .setPositiveButton("OK") { dialog, _ ->
                            dialog.dismiss()
                            finish()
                        }
                        .show()
                } else {
                    Toast.makeText(
                        this@InputPanenActivity,
                        "Gagal menyimpan (${resPanen.code()} / ${resPremi.code()})",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@InputPanenActivity, "Error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                binding.btnSimpanPanen.isEnabled = true
                binding.btnSimpanPanen.text = "Simpan & Hitung Premi"
            }
        }
    }
}