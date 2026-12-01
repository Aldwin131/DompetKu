package com.example.dompetku

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

class DashboardFragment : Fragment() {

    private lateinit var prefHelper: PrefHelper
    private lateinit var tvSaldo: TextView
    private lateinit var tvTotalIncome: TextView
    private lateinit var tvTotalExpense: TextView
    private lateinit var tvInfoStatistik: TextView
    private lateinit var tvKosong: TextView
    private lateinit var rvTransaksiTerbaru: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefHelper = PrefHelper(requireContext())

        tvSaldo = view.findViewById(R.id.tvSaldoDashboard)
        tvTotalIncome = view.findViewById(R.id.tvTotalIncomeDashboard)
        tvTotalExpense = view.findViewById(R.id.tvTotalExpenseDashboard)
        tvInfoStatistik = view.findViewById(R.id.tvInfoStatistik)
        tvKosong = view.findViewById(R.id.tvKosongDashboard)
        rvTransaksiTerbaru = view.findViewById(R.id.rvTransaksiTerbaru)

        rvTransaksiTerbaru.layoutManager = LinearLayoutManager(requireContext())

        tampilkanRingkasan()
    }

    private fun tampilkanRingkasan() {
        val listKategori = prefHelper.getKategoriList()
        val listTransaksi = prefHelper.getTransaksiList()

        val totalIncome = listTransaksi
            .filter { it.tipe == "Income" }
            .sumOf { it.nominal }

        val totalExpense = listTransaksi
            .filter { it.tipe == "Expense" }
            .sumOf { it.nominal }

        val saldo = totalIncome - totalExpense

        tvTotalIncome.text = formatRupiah(totalIncome)
        tvTotalExpense.text = formatRupiah(totalExpense)

        if (saldo < 0) {
            tvSaldo.text = "- ${formatRupiah(abs(saldo))}"
            tvSaldo.setTextColor(Color.parseColor("#C62828"))
        } else {
            tvSaldo.text = formatRupiah(saldo)
            tvSaldo.setTextColor(Color.parseColor("#0D47A1"))
        }

        tvInfoStatistik.text = "Total Kategori: ${listKategori.size} • Total Transaksi: ${listTransaksi.size}"

        val transaksiTerbaru = listTransaksi.takeLast(5).reversed()
        if (transaksiTerbaru.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            rvTransaksiTerbaru.visibility = View.GONE
        } else {
            tvKosong.visibility = View.GONE
            rvTransaksiTerbaru.visibility = View.VISIBLE
            rvTransaksiTerbaru.adapter = RingkasanAdapter(transaksiTerbaru)
        }
    }

    private fun formatRupiah(nominal: Long): String {
        val formatted = NumberFormat.getNumberInstance(Locale("in", "ID")).format(nominal)
        return "Rp $formatted"
    }
}