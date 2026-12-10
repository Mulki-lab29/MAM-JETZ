package com.example.mam_jetz.sipeka

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mam_jetz.databinding.ItemPremiBinding
import com.example.mam_jetz.sipeka.data.model.PremiApiModel
import java.text.NumberFormat
import java.util.Locale

class PremiAdapter(
    private val premiList: List<PremiApiModel>,
    private val onItemClick: (PremiApiModel) -> Unit,
    private val onEditClick: (PremiApiModel) -> Unit,
    private val onDeleteClick: (PremiApiModel) -> Unit
) : RecyclerView.Adapter<PremiAdapter.PremiViewHolder>() {

    inner class PremiViewHolder(val binding: ItemPremiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PremiViewHolder {
        val binding = ItemPremiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PremiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PremiViewHolder, position: Int) {
        val item = premiList[position]
        val formatRupiah = NumberFormat.getNumberInstance(Locale("id", "ID")).format(item.nominal_premi)

        with(holder.binding) {
            tvTanggalLahan.text = "${item.tanggal.uppercase()} • ${item.jenis_lahan}"
            tvNominalPremi.text = "Rp $formatRupiah"
            tvTotalPanen.text = "Total Panen: ${item.berat_kg} Kg"
            tvStatusPremi.text = item.status

            root.setOnClickListener { onItemClick(item) }
            tvEditPremi.setOnClickListener { onEditClick(item) }
            tvHapusPremi.setOnClickListener { onDeleteClick(item) }
        }
    }

    override fun getItemCount(): Int = premiList.size
}