package com.example.comp3074_assignment1

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etHours: EditText
    private lateinit var etRate: EditText
    private lateinit var etTax: EditText
    private lateinit var tvPay: TextView
    private lateinit var tvOvertime: TextView
    private lateinit var tvTotalPay: TextView
    private lateinit var tvTax: TextView
    private lateinit var btnCalc: Button
    private lateinit var btnAbout: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // View refs
        etHours = findViewById(R.id.etHours)
        etRate = findViewById(R.id.etRate)
        etTax = findViewById(R.id.etTax)
        tvPay = findViewById(R.id.tvPay)
        tvOvertime = findViewById(R.id.tvOvertime)
        tvTotalPay = findViewById(R.id.tvTotalPay)
        tvTax = findViewById(R.id.tvTax)
        btnCalc = findViewById(R.id.btnCalc)
        btnAbout = findViewById(R.id.btnAbout)

        // Calculate button
        btnCalc.setOnClickListener { calculateAndShow() }

        // About button
        btnAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
    }

    private fun calculateAndShow() {
        val hoursStr = etHours.text?.toString()?.trim().orEmpty()
        val rateStr  = etRate.text?.toString()?.trim().orEmpty()
        val taxStr   = etTax.text?.toString()?.trim().orEmpty()

        // Basic empty checks using string resources
        if (hoursStr.isEmpty()) {
            etHours.error = getString(R.string.err_empty_hours)
            etHours.requestFocus()
            return
        }
        if (rateStr.isEmpty()) {
            etRate.error = getString(R.string.err_empty_rate)
            etRate.requestFocus()
            return
        }
        if (taxStr.isEmpty()) {
            etTax.error = getString(R.string.err_empty_tax)
            etTax.requestFocus()
            return
        }

        // Safe parsing
        val hours = hoursStr.toDoubleOrNull()
        val rate  = rateStr.toDoubleOrNull()
        var taxRate = taxStr.toDoubleOrNull()

        if (hours == null || rate == null || taxRate == null) {
            Toast.makeText(this, getString(R.string.err_invalid_input), Toast.LENGTH_SHORT).show()
            return
        }

        // Accept either 0.13 or 13 for 13%
        if (taxRate > 1.0) taxRate /= 100.0

        // Pay / OT
        val (pay, overtimePay) = if (hours <= 40.0) {
            hours * rate to 0.0
        } else {
            val base = 40.0 * rate
            val ot = (hours - 40.0) * rate * 1.5
            base to ot
        }
        val subtotal = pay + overtimePay
        val taxAmount = pay * taxRate
        val totalPay = subtotal - taxAmount

        // Format values
        val currency = NumberFormat.getCurrencyInstance(Locale.getDefault())
        val payStr = currency.format(pay)
        val overtimeStr = currency.format(overtimePay)
        val totalStr = currency.format(totalPay)
        val taxAmtStr = currency.format(taxAmount)

        // Use resources with placeholders
        tvPay.text      = getString(R.string.fmt_pay, payStr)
        tvOvertime.text = getString(R.string.fmt_overtime, overtimeStr)
        tvTotalPay.text = getString(R.string.fmt_total, totalStr)
        tvTax.text      = getString(R.string.fmt_tax, taxAmtStr)
    }
}
