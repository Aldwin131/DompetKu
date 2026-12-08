package com.example.dompetku

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class SaldoKategoriAdapter(
    private val listSaldoKategori: List<SaldoKategori>
) : RecyclerView.Adapter<SaldoKategoriAdapter.SaldoViewHolder>() {

    class SaldoViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNamaKategori: TextView = view.findViewById(R.id.tvNamaKategoriSaldo)
        val tvJumlahTransaksi: TextView = view.findViewById(R.id.tvJumlahTransaksiSaldo)
        val tvTotalKategori: TextView = view.findViewById(R.id.tvTotalKategoriSaldo)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaldoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_saldo_kategori, parent, false)
        return SaldoViewHolder(view)
    }

    override fun onBindViewHolder(holder: SaldoViewHolder, position: Int) {
        val item = listSaldoKategori[position]
        val formattedNominal = NumberFormat.getNumberInstance(Locale("in", "ID")).format(item.totalNominal)

        holder.tvNamaKategori.text = item.namaKategori
        holder.tvJumlahTransaksi.text = "${item.tipe} • ${item.jumlahTransaksi} transaksi"

        if (item.tipe == "Income") {
            holder.tvTotalKategori.text = "+ Rp $formattedNominal"
            holder.tvTotalKategori.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            holder.tvTotalKategori.text = "- Rp $formattedNominal"
            holder.tvTotalKategori.setTextColor(Color.parseColor("#C62828"))
        }
    }

    override fun getItemCount(): Int = listSaldoKategori.size
}