package com.example.dompetku

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            replaceFragment(DashboardFragment())
        }

        findViewById<Button>(R.id.btnNavDashboard).setOnClickListener {
            replaceFragment(DashboardFragment())
        }

        findViewById<Button>(R.id.btnNavKategori).setOnClickListener {
            replaceFragment(KategoriFragment())
        }

        findViewById<Button>(R.id.btnNavTransaksi).setOnClickListener {
            replaceFragment(TransaksiFragment())
        }

        findViewById<Button>(R.id.btnNavIncome).setOnClickListener {
            replaceFragment(IncomeFragment())
        }

        findViewById<Button>(R.id.btnNavExpense).setOnClickListener {
            replaceFragment(ExpenseFragment())
        }

        findViewById<Button>(R.id.btnNavSaldo).setOnClickListener {
            replaceFragment(SaldoFragment())
        }

        findViewById<Button>(R.id.btnNavLaporan).setOnClickListener {
            replaceFragment(LaporanFragment())
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}