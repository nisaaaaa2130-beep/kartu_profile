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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Pertemuan 11 — Layar daftar pengguna dari REST API menggunakan Coroutine
// - Menggunakan lifecycleScope.launch + withContext(Dispatchers.IO)
// - Satu blok try-catch-finally untuk menangani loading, sukses, error, dan pembersihan ProgressBar
// - Pencegahan pemuatan ganda saat tombol ditekan dua kali cepat (double-click prevention)
// - Simulasi proses lama menggunakan delay(3000) yang dilanjutkan pemanggilan API sungguhan
class UserListActivity : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatusUser: TextView
    private lateinit var btnMuatUser: Button
    private lateinit var btnSimulasi: Button

    private var isLoading = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_list)

        rvUsers = findViewById(R.id.rvUsers)
        progressBar = findViewById(R.id.progressBar)
        tvStatusUser = findViewById(R.id.tvStatusUser)
        btnMuatUser = findViewById(R.id.btnMuatUser)
        btnSimulasi = findViewById(R.id.btnSimulasi)

        rvUsers.layoutManager = LinearLayoutManager(this)

        btnMuatUser.setOnClickListener {
            fetchUserData()
        }

        btnSimulasi.setOnClickListener {
            runSimulation()
        }

        // Muat data pengguna secara otomatis saat awal dibuka
        fetchUserData()
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        btnMuatUser.isEnabled = enabled
        btnSimulasi.isEnabled = enabled
    }

    private fun fetchUserData() {
        if (isLoading) return

        lifecycleScope.launch {
            try {
                isLoading = true
                setButtonsEnabled(false)
                progressBar.visibility = View.VISIBLE
                tvStatusUser.text = getString(R.string.memuat_data)
                rvUsers.adapter = null

                // Panggilan jaringan di IO thread; Main thread bebas, layar tetap responsif.
                val users = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getUsers()
                }

                // Kembali di Main thread: update adapter & UI
                rvUsers.adapter = UserAdapter(users)
                tvStatusUser.text = getString(R.string.pengguna_dimuat)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                tvStatusUser.text = getString(R.string.gagal_terhubung)
                Toast.makeText(
                    this@UserListActivity,
                    getString(R.string.gagal_terhubung),
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                progressBar.visibility = View.GONE
                setButtonsEnabled(true)
                isLoading = false
            }
        }
    }

    private fun runSimulation() {
        if (isLoading) return

        lifecycleScope.launch {
            try {
                isLoading = true
                setButtonsEnabled(false)
                progressBar.visibility = View.VISIBLE
                tvStatusUser.text = getString(R.string.simulasi_berjalan)
                rvUsers.adapter = null

                // Simulasi jeda proses lama (3 detik) lalu ambil data API sungguhan di IO thread
                val users = withContext(Dispatchers.IO) {
                    delay(3000)
                    RetrofitClient.api.getUsers()
                }

                rvUsers.adapter = UserAdapter(users)
                tvStatusUser.text = getString(R.string.pengguna_dimuat)
                Toast.makeText(
                    this@UserListActivity,
                    getString(R.string.simulasi_toast_selesai),
                    Toast.LENGTH_SHORT
                ).show()
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                tvStatusUser.text = getString(R.string.gagal_terhubung)
                Toast.makeText(
                    this@UserListActivity,
                    getString(R.string.gagal_terhubung),
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                progressBar.visibility = View.GONE
                setButtonsEnabled(true)
                isLoading = false
            }
        }
    }
}