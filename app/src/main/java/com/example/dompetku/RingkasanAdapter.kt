package com.example.dompetku

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class RingkasanAdapter(
    private val listTransaksi: List<Transaksi>
) : RecyclerView.Adapter<RingkasanAdapter.RingkasanViewHolder>() {

    class RingkasanViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvKategori: TextView = view.findViewById(R.id.tvKategoriRingkasan)
        val tvTanggal: TextView = view.findViewById(R.id.tvTanggalRingkasan)
        val tvNominal: TextView = view.findViewById(R.id.tvNominalRingkasan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RingkasanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ringkasan, parent, false)
        return RingkasanViewHolder(view)
    }

    override fun onBindViewHolder(holder: RingkasanViewHolder, position: Int) {
        val transaksi = listTransaksi[position]
        val formattedNominal = NumberFormat.getNumberInstance(Locale("in", "ID")).format(transaksi.nominal)

        holder.tvKategori.text = transaksi.kategori
        holder.tvTanggal.text = "${transaksi.tipe} • ${transaksi.tanggal}"

        if (transaksi.tipe == "Income") {
            holder.tvNominal.text = "+ Rp $formattedNominal"
            holder.tvNominal.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.tvNominal.text = "- Rp $formattedNominal"
            holder.tvNominal.setTextColor(Color.parseColor("#C62828"))
        }
    }

    override fun getItemCount(): Int = listTransaksi.size
}