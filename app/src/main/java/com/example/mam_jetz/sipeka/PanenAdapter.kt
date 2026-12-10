package com.example.mam_jetz.sipeka

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mam_jetz.databinding.ItemPanenBinding
import com.example.mam_jetz.sipeka.data.model.PanenModel

class PanenAdapter(
    private val listPanen: List<PanenModel>,
    private val onEditClick: (PanenModel) -> Unit,
    private val onDeleteClick: (PanenModel) -> Unit
) : RecyclerView.Adapter<PanenAdapter.PanenViewHolder>() {

    inner class PanenViewHolder(val binding: ItemPanenBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanenViewHolder {
        val binding = ItemPanenBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PanenViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PanenViewHolder, position: Int) {
        val item = listPanen[position]
        holder.binding.tvTanggalBlok.text = "${item.tanggal} • ${item.blok_kebun}"
        holder.binding.tvBeratPanen.text = "${item.berat_kg} Kg (${item.jumlah_janjang} Janjang)"
        holder.binding.tvJenisLahan.text = "Kondisi Lahan: ${item.jenis_lahan}"

        holder.binding.tvEditPanen.setOnClickListener { onEditClick(item) }
        holder.binding.tvHapusPanen.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = listPanen.size
}