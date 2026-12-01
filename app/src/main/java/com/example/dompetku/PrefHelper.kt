package com.example.dompetku

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PrefHelper(context: Context) {

    private val sharedPref = context.getSharedPreferences("DompetKuPref", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_KATEGORI = "list_kategori"
        private const val KEY_TRANSAKSI = "list_transaksi"
    }

    fun saveKategoriList(list: List<Kategori>) {
        val jsonArray = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("nama", item.nama)
            obj.put("tipe", item.tipe)
            jsonArray.put(obj)
        }
        sharedPref.edit().putString(KEY_KATEGORI, jsonArray.toString()).apply()
    }

    fun getKategoriList(): MutableList<Kategori> {
        val list = mutableListOf<Kategori>()
        val jsonString = sharedPref.getString(KEY_KATEGORI, null) ?: return list

        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                Kategori(
                    id = obj.getString("id"),
                    nama = obj.getString("nama"),
                    tipe = obj.getString("tipe")
                )
            )
        }
        return list
    }

    fun saveTransaksiList(list: List<Transaksi>) {
        val jsonArray = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("nominal", item.nominal)
            obj.put("kategori", item.kategori)
            obj.put("tanggal", item.tanggal)
            obj.put("tipe", item.tipe)
            jsonArray.put(obj)
        }
        sharedPref.edit().putString(KEY_TRANSAKSI, jsonArray.toString()).apply()
    }

    fun getTransaksiList(): MutableList<Transaksi> {
        val list = mutableListOf<Transaksi>()
        val jsonString = sharedPref.getString(KEY_TRANSAKSI, null) ?: return list

        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            list.add(
                Transaksi(
                    id = obj.getString("id"),
                    nominal = obj.getLong("nominal"),
                    kategori = obj.getString("kategori"),
                    tanggal = obj.getString("tanggal"),
                    tipe = obj.getString("tipe")
                )
            )
        }
        return list
    }
}