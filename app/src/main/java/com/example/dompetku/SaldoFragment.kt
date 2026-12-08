package com.example.dompetku

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class SaldoFragment : Fragment() {

    private lateinit var prefHelper: PrefHelper
    private lateinit var cardSaldoUtama: LinearLayout
    private lateinit var tvSaldoSaatIni: TextView
    private lateinit var tvStatusSaldo: TextView
    private lateinit var tvPemasukanSaldo: TextView
    private lateinit var tvPengeluaranSaldo: TextView
    private lateinit var tvKosongSaldo: TextView
    private lateinit var rvSaldoKategori: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_saldo, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefHelper = PrefHelper(requireContext())

        cardSaldoUtama = view.findViewById(R.id.cardSaldoUtama)
        tvSaldoSaatIni = view.findViewById(R.id.tvSaldoSaatIni)
        tvStatusSaldo = view.findViewById(R.id.tvStatusSaldo)
        tvPemasukanSaldo = view.findViewById(R.id.tvPemasukanSaldo)
        tvPengeluaranSaldo = view.findViewById(R.id.tvPengeluaranSaldo)
        tvKosongSaldo = view.findViewById(R.id.tvKosongSaldo)
        rvSaldoKategori = view.findViewById(R.id.rvSaldoKategori)

        rvSaldoKategori.layoutManager = LinearLayoutManager(requireContext())

        hitungDanTampilkanSaldo()
    }

    private fun hitungDanTampilkanSaldo() {
        val listTransaksi = prefHelper.getTransaksiList()

        val totalIncome = listTransaksi
            .filter { it.tipe == "Income" }
            .sumOf { it.nominal }

        val totalExpense = listTransaksi
            .filter { it.tipe == "Expense" }
            .sumOf { it.nominal }

        val saldo = totalIncome - totalExpense

        tvPemasukanSaldo.text = formatRupiah(totalIncome)
        tvPengeluaranSaldo.text = formatRupiah(totalExpense)

        when {
            saldo > 0 -> {
                cardSaldoUtama.setBackgroundColor(Color.parseColor("#E8F5E9"))
                tvSaldoSaatIni.text = formatRupiah(saldo)
                tvSaldoSaatIni.setTextColor(Color.parseColor("#1B5E20"))
                tvStatusSaldo.text = "Status: Surplus (Pemasukan lebih besar)"
                tvStatusSaldo.setTextColor(Color.parseColor("#2E7D32"))
            }
            saldo < 0 -> {
                cardSaldoUtama.setBackgroundColor(Color.parseColor("#FFEBEE"))
                tvSaldoSaatIni.text = "- ${formatRupiah(abs(saldo))}"
                tvSaldoSaatIni.setTextColor(Color.parseColor("#B71C1C"))
                tvStatusSaldo.text = "Status: Defisit (Pengeluaran melebihi pemasukan)"
                tvStatusSaldo.setTextColor(Color.parseColor("#C62828"))
            }
            else -> {
                cardSaldoUtama.setBackgroundColor(Color.parseColor("#E3F2FD"))
                tvSaldoSaatIni.text = "Rp 0"
                tvSaldoSaatIni.setTextColor(Color.parseColor("#0D47A1"))
                tvStatusSaldo.text = "Status: Seimbang"
                tvStatusSaldo.setTextColor(Color.parseColor("#1565C0"))
            }
        }

        val rincianKategori = listTransaksi
            .groupBy { Pair(it.kategori, it.tipe) }
            .map { (key, transaksiList) ->
                SaldoKategori(
                    namaKategori = key.first,
                    tipe = key.second,
                    totalNominal = transaksiList.sumOf { it.nominal },
                    jumlahTransaksi = transaksiList.size
                )
            }
            .sortedByDescending { it.totalNominal }

        if (rincianKategori.isEmpty()) {
            tvKosongSaldo.visibility = View.VISIBLE
            rvSaldoKategori.visibility = View.GONE
        } else {
            tvKosongSaldo.visibility = View.GONE
            rvSaldoKategori.visibility = View.VISIBLE
            rvSaldoKategori.adapter = SaldoKategoriAdapter(rincianKategori)
        }
    }

    private fun formatRupiah(nominal: Long): String {
        val formatted = NumberFormat.getNumberInstance(Locale("in", "ID")).format(nominal)
        return "Rp $formatted"
    }
}