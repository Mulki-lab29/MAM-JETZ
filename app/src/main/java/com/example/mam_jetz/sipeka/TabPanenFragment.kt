package com.example.mam_jetz.sipeka

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mam_jetz.databinding.FragmentTabPanenBinding
import com.example.mam_jetz.sipeka.data.api.SupabaseClient
import com.example.mam_jetz.sipeka.data.model.PanenModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class TabPanenFragment : Fragment() {

    private var _binding: FragmentTabPanenBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabPanenBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvPanen.layoutManager = LinearLayoutManager(requireContext())

        binding.btnTambahPanen.setOnClickListener {
            startActivity(Intent(requireContext(), InputPanenActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadDataPanen()
    }

    private fun loadDataPanen() {
        binding.tvStatusPanen.text = "Memuat data panen dari Supabase..."
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseClient.apiService.getAllPanen()
                if (response.isSuccessful) {
                    val data = response.body() ?: emptyList()
                    binding.tvStatusPanen.text = "Total ${data.size} catatan panen tersimpan"
                    binding.rvPanen.adapter = PanenAdapter(
                        listPanen = data,
                        onEditClick = { showEditDialog(it) },
                        onDeleteClick = { confirmDelete(it) }
                    )
                } else {
                    binding.tvStatusPanen.text = "Gagal memuat data (${response.code()})"
                }
            } catch (e: Exception) {
                binding.tvStatusPanen.text = "Koneksi terputus: ${e.localizedMessage}"
            }
        }
    }

    private fun showEditDialog(panen: PanenModel) {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 30, 50, 10)
        }

        val etBlok = EditText(requireContext()).apply {
            hint = "Blok Kebun"
            setText(panen.blok_kebun)
        }
        val etJanjang = EditText(requireContext()).apply {
            hint = "Jumlah Janjang"
            setText(panen.jumlah_janjang.toString())
        }
        val etBerat = EditText(requireContext()).apply {
            hint = "Berat (Kg)"
            setText(panen.berat_kg.toString())
        }
        val etLahan = EditText(requireContext()).apply {
            hint = "Kondisi Lahan"
            setText(panen.jenis_lahan)
        }

        layout.addView(etBlok)
        layout.addView(etJanjang)
        layout.addView(etBerat)
        layout.addView(etLahan)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Data Panen")
            .setView(layout)
            .setPositiveButton("Simpan Perubahan") { _, _ ->
                val updated = PanenModel(
                    tanggal = panen.tanggal,
                    blok_kebun = etBlok.text.toString().trim(),
                    jumlah_janjang = etJanjang.text.toString().toIntOrNull() ?: panen.jumlah_janjang,
                    berat_kg = etBerat.text.toString().toDoubleOrNull() ?: panen.berat_kg,
                    jenis_lahan = etLahan.text.toString().trim()
                )
                updateDataPanen(panen.id ?: return@setPositiveButton, updated)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateDataPanen(id: Long, updated: PanenModel) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = SupabaseClient.apiService.updatePanen("eq.$id", updated)
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Data panen diperbarui!", Toast.LENGTH_SHORT).show()
                    loadDataPanen()
                } else {
                    Toast.makeText(requireContext(), "Gagal update (${response.code()})", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun confirmDelete(panen: PanenModel) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Data Panen")
            .setMessage("Yakin ingin menghapus data panen ${panen.blok_kebun} (${panen.berat_kg} Kg)?")
            .setPositiveButton("Hapus") { _, _ ->
                val id = panen.id ?: return@setPositiveButton
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = SupabaseClient.apiService.deletePanen("eq.$id")
                        if (response.isSuccessful) {
                            Toast.makeText(requireContext(), "Data panen dihapus!", Toast.LENGTH_SHORT).show()
                            loadDataPanen()
                        } else {
                            Toast.makeText(requireContext(), "Gagal hapus (${response.code()})", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}