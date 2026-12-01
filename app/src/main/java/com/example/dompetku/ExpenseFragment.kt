package com.example.dompetku

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

class ExpenseFragment : Fragment() {

    private lateinit var prefHelper: PrefHelper
    private lateinit var adapter: TransaksiAdapter
    private val listExpenseTampil = mutableListOf<Transaksi>()
    private var listNamaKategoriExpense = listOf<String>()
    private var editingTransaksi: Transaksi? = null

    private lateinit var etNominal: EditText
    private lateinit var spKategori: Spinner
    private lateinit var etTanggal: EditText
    private lateinit var btnSimpan: Button
    private lateinit var btnBatal: Button
    private lateinit var rvExpense: RecyclerView

    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_expense, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefHelper = PrefHelper(requireContext())
        KategoriFragment.listKategori.clear()
        KategoriFragment.listKategori.addAll(prefHelper.getKategoriList())
        IncomeFragment.listTransaksi.clear()
        IncomeFragment.listTransaksi.addAll(prefHelper.getTransaksiList())

        etNominal = view.findViewById(R.id.etNominalExpense)
        spKategori = view.findViewById(R.id.spKategoriExpense)
        etTanggal = view.findViewById(R.id.etTanggalExpense)
        btnSimpan = view.findViewById(R.id.btnSimpanExpense)
        btnBatal = view.findViewById(R.id.btnBatalEditExpense)
        rvExpense = view.findViewById(R.id.rvExpense)

        setupSpinnerKategori()

        etTanggal.setText(dateFormat.format(calendar.time))
        etTanggal.setOnClickListener { tampilkanDatePicker() }

        adapter = TransaksiAdapter(
            listTransaksi = listExpenseTampil,
            onEditClick = { transaksi -> mulaiEdit(transaksi) },
            onDeleteClick = { transaksi -> konfirmasiHapus(transaksi) }
        )

        rvExpense.layoutManager = LinearLayoutManager(requireContext())
        rvExpense.adapter = adapter

        refreshListExpense()

        btnSimpan.setOnClickListener { simpanExpense() }
        btnBatal.setOnClickListener { resetForm() }
    }

    private fun setupSpinnerKategori() {
        val kategoriDariMaster = KategoriFragment.listKategori
            .filter { it.tipe == "Expense" }
            .map { it.nama }

        listNamaKategoriExpense = kategoriDariMaster.ifEmpty { listOf("Umum") }

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            listNamaKategoriExpense
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spKategori.adapter = spinnerAdapter
    }

    private fun tampilkanDatePicker() {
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

    private fun simpanExpense() {
        val nominalStr = etNominal.text.toString().trim()
        val nominal = nominalStr.toLongOrNull()

        if (nominal == null || nominal <= 0) {
            etNominal.error = "Masukkan nominal pengeluaran yang valid"
            return
        }

        val kategori = spKategori.selectedItem.toString()
        val tanggal = etTanggal.text.toString().trim()

        if (editingTransaksi == null) {
            val transaksiBaru = Transaksi(
                id = UUID.randomUUID().toString(),
                nominal = nominal,
                kategori = kategori,
                tanggal = tanggal,
                tipe = "Expense"
            )
            IncomeFragment.listTransaksi.add(transaksiBaru)
            Toast.makeText(requireContext(), "Pengeluaran dicatat", Toast.LENGTH_SHORT).show()
        } else {
            val index = IncomeFragment.listTransaksi.indexOfFirst { it.id == editingTransaksi!!.id }
            if (index != -1) {
                IncomeFragment.listTransaksi[index].nominal = nominal
                IncomeFragment.listTransaksi[index].kategori = kategori
                IncomeFragment.listTransaksi[index].tanggal = tanggal
                Toast.makeText(requireContext(), "Pengeluaran diperbarui", Toast.LENGTH_SHORT).show()
            }
        }

        prefHelper.saveTransaksiList(IncomeFragment.listTransaksi)
        resetForm()
        refreshListExpense()
    }

    private fun mulaiEdit(transaksi: Transaksi) {
        editingTransaksi = transaksi
        etNominal.setText(transaksi.nominal.toString())
        etTanggal.setText(transaksi.tanggal)

        val posisiKategori = listNamaKategoriExpense.indexOf(transaksi.kategori)
        if (posisiKategori != -1) {
            spKategori.setSelection(posisiKategori)
        }

        btnSimpan.text = "Update Pengeluaran"
        btnBatal.visibility = View.VISIBLE
    }

    private fun konfirmasiHapus(transaksi: Transaksi) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Pengeluaran")
            .setMessage("Yakin ingin menghapus pengeluaran kategori '${transaksi.kategori}'?")
            .setPositiveButton("Hapus") { _, _ ->
                IncomeFragment.listTransaksi.remove(transaksi)
                prefHelper.saveTransaksiList(IncomeFragment.listTransaksi)
                if (editingTransaksi?.id == transaksi.id) resetForm()
                refreshListExpense()
                Toast.makeText(requireContext(), "Pengeluaran dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun refreshListExpense() {
        listExpenseTampil.clear()
        listExpenseTampil.addAll(IncomeFragment.listTransaksi.filter { it.tipe == "Expense" })
        adapter.notifyDataSetChanged()
    }

    private fun resetForm() {
        editingTransaksi = null
        etNominal.text.clear()
        if (listNamaKategoriExpense.isNotEmpty()) spKategori.setSelection(0)
        btnSimpan.text = "Simpan Pengeluaran"
        btnBatal.visibility = View.GONE
    }
}