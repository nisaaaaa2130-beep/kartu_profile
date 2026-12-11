package com.example.belajarmobile

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Pertemuan 11 — Layar daftar kutipan REST API (DummyJSON) menggunakan Coroutine.
// Menggantikan Callback / enqueue dengan lifecycleScope.launch + withContext(Dispatchers.IO).
class QuoteListActivity : AppCompatActivity() {

    private lateinit var rvQuotes: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatusQuote: TextView
    private lateinit var btnMuatKutipan: Button

    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quote_list)

        rvQuotes = findViewById(R.id.rvQuotes)
        progressBar = findViewById(R.id.progressBar)
        tvStatusQuote = findViewById(R.id.tvStatusQuote)
        btnMuatKutipan = findViewById(R.id.btnMuatKutipan)

        rvQuotes.layoutManager = LinearLayoutManager(this)

        btnMuatKutipan.setOnClickListener {
            fetchQuotes()
        }

        // Muat data kutipan secara otomatis saat awal dibuka
        fetchQuotes()
    }

    private fun fetchQuotes() {
        if (isLoading) return

        lifecycleScope.launch {
            try {
                isLoading = true
                btnMuatKutipan.isEnabled = false
                progressBar.visibility = View.VISIBLE
                tvStatusQuote.text = getString(R.string.memuat_kutipan)
                rvQuotes.adapter = null

                // Panggilan jaringan API di IO thread; Main thread bebas, layar tetap responsif.
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.quoteApi.getQuotes()
                }

                tvStatusQuote.text = ""
                rvQuotes.adapter = QuoteAdapter(response.quotes)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                tvStatusQuote.text = getString(R.string.gagal_kutipan)
                Toast.makeText(
                    this@QuoteListActivity,
                    getString(R.string.gagal_terhubung),
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                progressBar.visibility = View.GONE
                btnMuatKutipan.isEnabled = true
                isLoading = false
            }
        }
    }
}