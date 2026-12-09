package com.example.dompetku

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class LaporanFragment : Fragment() {

    private lateinit var prefHelper: PrefHelper
    private var allTransaksi = listOf<Transaksi>()
    private var daftarTahun = listOf<String>()

    private lateinit var spBulan: Spinner
    private lateinit var spTahun: Spinner
    private lateinit var tvIncome: TextView
    private lateinit var tvExpense: TextView
    private lateinit var tvSelisih: TextView
    private lateinit var tvJudulDaftar: TextView
    private lateinit var tvKosong: TextView
    private lateinit var rvLaporan: RecyclerView

    private val daftarBulan = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_laporan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefHelper = PrefHelper(requireContext())
        allTransaksi = prefHelper.getTransaksiList()

        spBulan = view.findViewById(R.id.spBulanLaporan)
        spTahun = view.findViewById(R.id.spTahunLaporan)
        tvIncome = view.findViewById(R.id.tvIncomeLaporan)
        tvExpense = view.findViewById(R.id.tvExpenseLaporan)
        tvSelisih = view.findViewById(R.id.tvSelisihLaporan)
        tvJudulDaftar = view.findViewById(R.id.tvJudulDaftarLaporan)
        tvKosong = view.findViewById(R.id.tvKosongLaporan)
        rvLaporan = view.findViewById(R.id.rvLaporanTransaksi)

        rvLaporan.layoutManager = LinearLayoutManager(requireContext())

        setupSpinners()
    }

    private fun setupSpinners() {
        val calendar = Calendar.getInstance()
        val bulanSekarangIndex = calendar.get(Calendar.MONTH)
        val tahunSekarang = calendar.get(Calendar.YEAR).toString()

        // Isi Spinner Bulan
        val bulanAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            daftarBulan
        )
        bulanAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spBulan.adapter = bulanAdapter
        spBulan.setSelection(bulanSekarangIndex)

        // Ambil daftar tahun dari data transaksi + tahun saat ini
        val tahunDariTransaksi = allTransaksi.mapNotNull { transaksi ->
            val parts = transaksi.tanggal.split("/")
            if (parts.size == 3) parts[2] else null
        }
        daftarTahun = (tahunDariTransaksi + listOf(tahunSekarang))
            .distinct()
            .sortedDescending()

        val tahunAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            daftarTahun
        )
        tahunAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spTahun.adapter = tahunAdapter

        val indexTahunSekarang = daftarTahun.indexOf(tahunSekarang)
        if (indexTahunSekarang != -1) {
            spTahun.setSelection(indexTahunSekarang)
        }

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                hitungLaporanBulanan()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spBulan.onItemSelectedListener = listener
        spTahun.onItemSelectedListener = listener

        hitungLaporanBulanan()
    }

    private fun hitungLaporanBulanan() {
        val bulanDipilih = spBulan.selectedItemPosition + 1 // 1..12
        val namaBulanDipilih = daftarBulan[spBulan.selectedItemPosition]
        val tahunDipilih = spTahun.selectedItem?.toString() ?: return

        val transaksiBulanIni = allTransaksi.filter { transaksi ->
            val parts = transaksi.tanggal.split("/")
            if (parts.size == 3) {
                val bulanTransaksi = parts[1].toIntOrNull()
                val tahunTransaksi = parts[2]
                bulanTransaksi == bulanDipilih && tahunTransaksi == tahunDipilih
            } else {
                false
            }
        }

        val totalIncome = transaksiBulanIni
            .filter { it.tipe == "Income" }
            .sumOf { it.nominal }

        val totalExpense = transaksiBulanIni
            .filter { it.tipe == "Expense" }
            .sumOf { it.nominal }

        val selisih = totalIncome - totalExpense

        tvIncome.text = formatRupiah(totalIncome)
        tvExpense.text = formatRupiah(totalExpense)

        when {
            selisih > 0 -> {
                tvSelisih.text = "+ ${formatRupiah(selisih)}"
                tvSelisih.setTextColor(Color.parseColor("#2E7D32"))
            }
            selisih < 0 -> {
                tvSelisih.text = "- ${formatRupiah(abs(selisih))}"
                tvSelisih.setTextColor(Color.parseColor("#C62828"))
            }
            else -> {
                tvSelisih.text = "Rp 0"
                tvSelisih.setTextColor(Color.parseColor("#0D47A1"))
            }
        }

        tvJudulDaftar.text = "Transaksi $namaBulanDipilih $tahunDipilih (${transaksiBulanIni.size})"

        if (transaksiBulanIni.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            rvLaporan.visibility = View.GONE
        } else {
            tvKosong.visibility = View.GONE
            rvLaporan.visibility = View.VISIBLE
            rvLaporan.adapter = RingkasanAdapter(transaksiBulanIni.reversed())
        }
    }

    private fun formatRupiah(nominal: Long): String {
        val formatted = NumberFormat.getNumberInstance(Locale("in", "ID")).format(nominal)
        return "Rp $formatted"
    }
}