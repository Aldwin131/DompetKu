package com.example.dompetku

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TransaksiFragment : Fragment() {

    private lateinit var prefHelper: PrefHelper
    private lateinit var adapter: TransaksiAdapter

    private var allTransaksi = mutableListOf<Transaksi>()
    private val listTampil = mutableListOf<Transaksi>()
    private var listFilterKategori = listOf<String>()

    private lateinit var etSearch: EditText
    private lateinit var spFilterTipe: Spinner
    private lateinit var spFilterKategori: Spinner
    private lateinit var spSort: Spinner
    private lateinit var tvInfo: TextView
    private lateinit var rvTransaksi: RecyclerView

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_transaksi, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefHelper = PrefHelper(requireContext())
        allTransaksi = prefHelper.getTransaksiList()
        IncomeFragment.listTransaksi.clear()
        IncomeFragment.listTransaksi.addAll(allTransaksi)

        etSearch = view.findViewById(R.id.etSearchTransaksi)
        spFilterTipe = view.findViewById(R.id.spFilterTipe)
        spFilterKategori = view.findViewById(R.id.spFilterKategori)
        spSort = view.findViewById(R.id.spSortTransaksi)
        tvInfo = view.findViewById(R.id.tvInfoTransaksi)
        rvTransaksi = view.findViewById(R.id.rvSemuaTransaksi)

        adapter = TransaksiAdapter(
            listTransaksi = listTampil,
            onEditClick = { transaksi -> tampilkanDialogEdit(transaksi) },
            onDeleteClick = { transaksi -> konfirmasiHapus(transaksi) }
        )

        rvTransaksi.layoutManager = LinearLayoutManager(requireContext())
        rvTransaksi.adapter = adapter

        setupSpinners()
        setupSearchListener()
        terapkanFilterDanSort()
    }

    private fun setupSpinners() {
        val opsiTipe = listOf("Semua Tipe", "Income", "Expense")
        val tipeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, opsiTipe)
        tipeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilterTipe.adapter = tipeAdapter

        updateSpinnerKategori("Semua Tipe")

        val opsiSort = listOf(
            "Terbaru (Input)",
            "Terlama (Input)",
            "Tanggal Terbaru",
            "Tanggal Terlama",
            "Nominal Terbesar",
            "Nominal Terkecil"
        )
        val sortAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, opsiSort)
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spSort.adapter = sortAdapter

        spFilterTipe.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val tipeDipilih = opsiTipe[position]
                updateSpinnerKategori(tipeDipilih)
                terapkanFilterDanSort()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spFilterKategori.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                terapkanFilterDanSort()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                terapkanFilterDanSort()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun updateSpinnerKategori(tipeFilter: String) {
        val kategoriMaster = prefHelper.getKategoriList()
            .filter { tipeFilter == "Semua Tipe" || it.tipe == tipeFilter }
            .map { it.nama }

        val kategoriDariTransaksi = allTransaksi
            .filter { tipeFilter == "Semua Tipe" || it.tipe == tipeFilter }
            .map { it.kategori }

        val gabunganKategori = (kategoriMaster + kategoriDariTransaksi).distinct()
        listFilterKategori = listOf("Semua Kategori") + gabunganKategori

        val kategoriAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listFilterKategori
        )
        kategoriAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilterKategori.adapter = kategoriAdapter
    }

    private fun setupSearchListener() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                terapkanFilterDanSort()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun terapkanFilterDanSort() {
        val keyword = etSearch.text.toString().trim().lowercase(Locale.getDefault())
        val tipeDipilih = spFilterTipe.selectedItem?.toString() ?: "Semua Tipe"
        val kategoriDipilih = spFilterKategori.selectedItem?.toString() ?: "Semua Kategori"
        val sortDipilih = spSort.selectedItem?.toString() ?: "Terbaru (Input)"

        var hasil = allTransaksi.filter { transaksi ->
            val cocokTipe = (tipeDipilih == "Semua Tipe") || (transaksi.tipe == tipeDipilih)
            val cocokKategori = (kategoriDipilih == "Semua Kategori") || (transaksi.kategori == kategoriDipilih)
            val cocokSearch = keyword.isEmpty() ||
                    transaksi.kategori.lowercase(Locale.getDefault()).contains(keyword) ||
                    transaksi.tanggal.lowercase(Locale.getDefault()).contains(keyword) ||
                    transaksi.nominal.toString().contains(keyword) ||
                    transaksi.tipe.lowercase(Locale.getDefault()).contains(keyword)

            cocokTipe && cocokKategori && cocokSearch
        }

        hasil = when (sortDipilih) {
            "Terbaru (Input)" -> hasil.reversed()
            "Terlama (Input)" -> hasil
            "Tanggal Terbaru" -> hasil.sortedByDescending { parseTanggal(it.tanggal) }
            "Tanggal Terlama" -> hasil.sortedBy { parseTanggal(it.tanggal) }
            "Nominal Terbesar" -> hasil.sortedByDescending { it.nominal }
            "Nominal Terkecil" -> hasil.sortedBy { it.nominal }
            else -> hasil
        }

        listTampil.clear()
        listTampil.addAll(hasil)
        adapter.notifyDataSetChanged()

        tvInfo.text = if (listTampil.isEmpty()) {
            "Tidak ada transaksi yang sesuai."
        } else {
            "Menampilkan ${listTampil.size} transaksi"
        }
    }

    private fun parseTanggal(tanggalStr: String): Long {
        return try {
            dateFormat.parse(tanggalStr)?.time ?: 0L
        } catch (e: Exception) {
            0L
        }
    }

    private fun tampilkanDialogEdit(transaksi: Transaksi) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_edit_transaksi, null)

        val etNominal = dialogView.findViewById<EditText>(R.id.etEditNominal)
        val spKategori = dialogView.findViewById<Spinner>(R.id.spEditKategori)
        val etTanggal = dialogView.findViewById<EditText>(R.id.etEditTanggal)

        etNominal.setText(transaksi.nominal.toString())
        etTanggal.setText(transaksi.tanggal)

        val opsiKategori = (prefHelper.getKategoriList()
            .filter { it.tipe == transaksi.tipe }
            .map { it.nama } + listOf(transaksi.kategori))
            .distinct()

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            opsiKategori
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spKategori.adapter = spinnerAdapter

        val posisiAwal = opsiKategori.indexOf(transaksi.kategori)
        if (posisiAwal != -1) spKategori.setSelection(posisiAwal)

        val calendar = Calendar.getInstance()
        try {
            dateFormat.parse(transaksi.tanggal)?.let { calendar.time = it }
        } catch (_: Exception) {}

        etTanggal.setOnClickListener {
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    calendar.set(year, month, dayOfMonth)
                    etTanggal.setText(dateFormat.format(calendar.time))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Transaksi (${transaksi.tipe})")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val nominalBaru = etNominal.text.toString().trim().toLongOrNull()
                if (nominalBaru == null || nominalBaru <= 0) {
                    Toast.makeText(requireContext(), "Nominal tidak valid", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val index = allTransaksi.indexOfFirst { it.id == transaksi.id }
                if (index != -1) {
                    allTransaksi[index].nominal = nominalBaru
                    allTransaksi[index].kategori = spKategori.selectedItem.toString()
                    allTransaksi[index].tanggal = etTanggal.text.toString().trim()

                    simpanPerubahan()
                    Toast.makeText(requireContext(), "Transaksi diperbarui", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiHapus(transaksi: Transaksi) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Transaksi")
            .setMessage("Yakin ingin menghapus ${transaksi.tipe} kategori '${transaksi.kategori}'?")
            .setPositiveButton("Hapus") { _, _ ->
                allTransaksi.remove(transaksi)
                simpanPerubahan()
                Toast.makeText(requireContext(), "Transaksi dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun simpanPerubahan() {
        prefHelper.saveTransaksiList(allTransaksi)
        IncomeFragment.listTransaksi.clear()
        IncomeFragment.listTransaksi.addAll(allTransaksi)

        val tipeSaatIni = spFilterTipe.selectedItem?.toString() ?: "Semua Tipe"
        updateSpinnerKategori(tipeSaatIni)
        terapkanFilterDanSort()
    }
}