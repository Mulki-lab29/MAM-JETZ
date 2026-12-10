package com.example.mam_jetz.sipeka

import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mam_jetz.databinding.FragmentTabPremiBinding
import com.example.mam_jetz.sipeka.data.api.SupabaseClient
import com.example.mam_jetz.sipeka.data.model.PremiApiModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TabPremiFragment : Fragment() {

    private var _binding: FragmentTabPremiBinding? = null
    private val binding get() = _binding!!
    private var currentPremiList: List<PremiApiModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabPremiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvPremi.layoutManager = LinearLayoutManager(requireContext())

        binding.btnTambahPremi.setOnClickListener {
            showFormPremiDialog(null)
        }

        binding.btnPrintPdf.setOnClickListener {
            generateAndSharePdf()
        }
    }

    override fun onResume() {
        super.onResume()
        loadDataPremi()
    }

    private fun loadDataPremi() {
        binding.tvInfoPremi.text = "Memuat data premi..."
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseClient.apiService.getAllPremi()
                if (response.isSuccessful) {
                    currentPremiList = response.body() ?: emptyList()
                    binding.tvInfoPremi.text = "Total ${currentPremiList.size} slip premi"

                    binding.rvPremi.adapter = PremiAdapter(
                        premiList = currentPremiList,
                        onItemClick = { selectedItem ->
                            val rupiah = NumberFormat.getNumberInstance(Locale("id", "ID")).format(selectedItem.nominal_premi)
                            Toast.makeText(
                                requireContext(),
                                "Slip ${selectedItem.tanggal} • ${selectedItem.jenis_lahan}: Rp $rupiah",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onEditClick = { showFormPremiDialog(it) },
                        onDeleteClick = { confirmDeletePremi(it) }
                    )
                } else {
                    binding.tvInfoPremi.text = "Gagal memuat premi (${response.code()})"
                }
            } catch (e: Exception) {
                binding.tvInfoPremi.text = "Error koneksi: ${e.localizedMessage}"
            }
        }
    }

    // Satu dialog untuk Tambah Premi Baru (POST) & Edit Premi (PATCH)
    private fun showFormPremiDialog(existing: PremiApiModel?) {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 10)
        }

        val etLahan = EditText(requireContext()).apply {
            hint = "Jenis Lahan (Lahan Sulit / Lahan Flat)"
            setText(existing?.jenis_lahan ?: "")
        }
        val etBerat = EditText(requireContext()).apply {
            hint = "Berat Panen (Kg)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(existing?.berat_kg?.toString() ?: "")
        }
        val etNominal = EditText(requireContext()).apply {
            hint = "Nominal Premi (Rp)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(existing?.nominal_premi?.toString() ?: "")
        }
        val etStatus = EditText(requireContext()).apply {
            hint = "Status (Terverifikasi / Lunas)"
            setText(existing?.status ?: "Terverifikasi")
        }

        layout.addView(etLahan)
        layout.addView(etBerat)
        layout.addView(etNominal)
        layout.addView(etStatus)

        val isEdit = existing != null
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (isEdit) "Edit Data Premi" else "Tambah Data Premi")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val lahan = etLahan.text.toString().trim()
                val berat = etBerat.text.toString().toDoubleOrNull() ?: 0.0
                val nominal = etNominal.text.toString().toLongOrNull() ?: 0L
                val status = etStatus.text.toString().trim().ifEmpty { "Terverifikasi" }

                if (lahan.isEmpty() || berat <= 0 || nominal <= 0) {
                    Toast.makeText(requireContext(), "Isi lahan, berat, dan nominal dengan benar!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val tanggal = existing?.tanggal
                    ?: SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())

                val payload = PremiApiModel(
                    tanggal = tanggal,
                    jenis_lahan = lahan,
                    berat_kg = berat,
                    nominal_premi = nominal,
                    status = status
                )

                if (isEdit) {
                    updatePremiToSupabase(existing!!.id ?: return@setPositiveButton, payload)
                } else {
                    insertPremiToSupabase(payload)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun insertPremiToSupabase(premi: PremiApiModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val res = SupabaseClient.apiService.insertPremi(premi)
                if (res.isSuccessful) {
                    Toast.makeText(requireContext(), "Data premi ditambahkan!", Toast.LENGTH_SHORT).show()
                    loadDataPremi()
                } else {
                    Toast.makeText(requireContext(), "Gagal tambah (${res.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updatePremiToSupabase(id: Long, premi: PremiApiModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val res = SupabaseClient.apiService.updatePremi("eq.$id", premi)
                if (res.isSuccessful) {
                    Toast.makeText(requireContext(), "Data premi diperbarui!", Toast.LENGTH_SHORT).show()
                    loadDataPremi()
                } else {
                    Toast.makeText(requireContext(), "Gagal update (${res.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDeletePremi(premi: PremiApiModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Data Premi")
            .setMessage("Yakin ingin menghapus slip premi tanggal ${premi.tanggal} (Rp ${premi.nominal_premi})?")
            .setPositiveButton("Hapus") { _, _ ->
                val id = premi.id ?: return@setPositiveButton
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val res = SupabaseClient.apiService.deletePremi("eq.$id")
                        if (res.isSuccessful) {
                            Toast.makeText(requireContext(), "Data premi dihapus!", Toast.LENGTH_SHORT).show()
                            loadDataPremi()
                        } else {
                            Toast.makeText(requireContext(), "Gagal hapus (${res.code()})", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun generateAndSharePdf() {
        val pageHeight = 1120
        val pageWidth = 792
        val pdfDocument = PdfDocument()

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val myPage = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = myPage.canvas

        val titlePaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 24f
            color = Color.BLACK
            textAlign = Paint.Align.CENTER
        }

        val textPaint = Paint().apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textSize = 16f
            color = Color.DKGRAY
        }

        val linePaint = Paint().apply {
            color = Color.BLACK
            strokeWidth = 2f
        }

        val latestPremi = currentPremiList.firstOrNull()
        val totalBerat = latestPremi?.berat_kg ?: 0.0
        val totalNominal = latestPremi?.nominal_premi ?: 0L
        val statusPremi = latestPremi?.status ?: "Terverifikasi"
        val formatRupiah = NumberFormat.getNumberInstance(Locale("id", "ID")).format(totalNominal)

        canvas.drawText("SIPEKA - SLIP GAJI & PREMI PEMANEN", (pageWidth / 2).toFloat(), 80f, titlePaint)
        canvas.drawLine(50f, 100f, (pageWidth - 50).toFloat(), 100f, linePaint)

        canvas.drawText("Nama Pemanen : Mulki Ahmad", 50f, 150f, textPaint)
        canvas.drawText("Divisi       : Blok A / Kebun Sawit", 50f, 180f, textPaint)
        canvas.drawText("Hasil Panen  : $totalBerat Kg", 50f, 210f, textPaint)
        canvas.drawText("Total Premi  : Rp $formatRupiah", 50f, 240f, textPaint)
        canvas.drawText("Status       : $statusPremi", 50f, 270f, textPaint)

        pdfDocument.finishPage(myPage)

        val file = File(requireContext().cacheDir, "Slip_Gaji_SIPEKA.pdf")
        try {
            pdfDocument.writeTo(FileOutputStream(file))
            pdfDocument.close()
            Toast.makeText(requireContext(), "PDF Berhasil Dibuat", Toast.LENGTH_SHORT).show()
            shareToWhatsApp(file)
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Gagal membuat PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun shareToWhatsApp(file: File) {
        val context = requireContext()
        val pdfUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            putExtra(Intent.EXTRA_TEXT, "Halo, berikut adalah dokumen Slip Gaji Panen SIPEKA.")
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            startActivity(shareIntent)
        } catch (e: Exception) {
            val chooserIntent = Intent.createChooser(shareIntent, "Bagikan Slip Gaji via:")
            startActivity(chooserIntent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}