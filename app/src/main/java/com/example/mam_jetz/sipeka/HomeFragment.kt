package com.example.mam_jetz.sipeka

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.mam_jetz.databinding.FragmentHomeBinding
import com.example.mam_jetz.sipeka.camera.KameraQrActivity
import com.example.mam_jetz.sipeka.data.api.SupabaseClient
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tampilkan nama user yang sedang login dari SharedPreferences
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val namaUser = sharedPref.getString("user_name", "Mulki Ahmad M")
        binding.tvUserName.text = namaUser

        binding.btnMenuInputPanen.setOnClickListener {
            startActivity(Intent(requireContext(), InputPanenActivity::class.java))
        }

        binding.btnMenuDeveloper.setOnClickListener {
            startActivity(Intent(requireContext(), DeveloperActivity::class.java))
        }

        binding.btnQuickRiwayat.setOnClickListener {
            startActivity(Intent(requireContext(), RiwayatPremiActivity::class.java))
        }

        binding.btnQuickSync.setOnClickListener {
            Toast.makeText(requireContext(), "Menyinkronkan data...", Toast.LENGTH_SHORT).show()
            loadSummaryFromSupabase()
        }

        binding.btnKameraQr.setOnClickListener {
            startActivity(Intent(requireContext(), KameraQrActivity::class.java))
        }

        setupBarChart()
    }

    override fun onResume() {
        super.onResume()
        loadSummaryFromSupabase()
    }

    private fun loadSummaryFromSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val res = SupabaseClient.apiService.getAllPremi()
                if (res.isSuccessful) {
                    val list = res.body() ?: emptyList()
                    val totalPremi = list.sumOf { it.nominal_premi }
                    val totalBerat = list.sumOf { it.berat_kg }
                    val rupiah = NumberFormat.getNumberInstance(Locale("id", "ID")).format(totalPremi)

                    binding.tvTotalPremiSaldo.text = "Rp $rupiah"
                    binding.tvTotalBeratInfo.text = "Total Panen: $totalBerat Kg • ${list.size} Slip Terverifikasi"
                }
            } catch (_: Exception) {
                binding.tvTotalBeratInfo.text = "Mode Offline • Periksa koneksi internet"
            }
        }
    }

    private fun setupBarChart() {
        val barChart: BarChart = binding.barChartPremi

        val entries = ArrayList<BarEntry>().apply {
            add(BarEntry(1f, 120f))
            add(BarEntry(2f, 180f))
            add(BarEntry(3f, 95f))
            add(BarEntry(4f, 210f))
            add(BarEntry(5f, 160f))
        }

        val barDataSet = BarDataSet(entries, "Premi Panen (Ribuan Rp)").apply {
            color = Color.parseColor("#10B981") // Emerald Green Payrio
            valueTextColor = Color.WHITE
            valueTextSize = 11f
        }

        barChart.apply {
            data = BarData(barDataSet).apply { barWidth = 0.55f }
            description.isEnabled = false
            legend.textColor = Color.parseColor("#A7F3D0")
            setDrawGridBackground(false)
            animateY(1000)

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                textColor = Color.parseColor("#9CA3AF")
                setDrawGridLines(false)
                granularity = 1f
            }

            axisLeft.apply {
                textColor = Color.parseColor("#9CA3AF")
                gridColor = Color.parseColor("#134538")
            }
            axisRight.isEnabled = false
            invalidate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}