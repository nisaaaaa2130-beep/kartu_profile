package com.example.belajarmobile

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeviceActivity : AppCompatActivity() {

    companion object {
        private const val CHANNEL_ID = "kartu_profil_channel"
        private const val CHANNEL_NAME = "Notifikasi Kartu Profil"
        private const val NOTIFICATION_ID = 1001
    }

    private lateinit var ivFotoKamera: ImageView
    private lateinit var btnNotifikasi: Button
    private lateinit var btnKamera: Button
    private lateinit var btnLokasi: Button
    private lateinit var tvStatusPerangkat: TextView
    private lateinit var btnKembaliPerangkat: Button

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                tampilkanNotifikasiLokal()
            } else {
                val pesan = "Izin notifikasi ditolak. Aktifkan di Pengaturan HP jika ingin melihat notifikasi."
                tvStatusPerangkat.text = "Status: $pesan"
                Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            }
        }

    private val takePicturePreviewLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                ivFotoKamera.setImageBitmap(bitmap)
                val pesan = "Foto berhasil diambil dari kamera bawaan."
                tvStatusPerangkat.text = "Status: $pesan"
                Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            } else {
                val pesan = "Pengambilan foto dibatalkan atau tidak ada hasil foto."
                tvStatusPerangkat.text = "Status: $pesan"
                Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            }
        }

    private val requestLocationPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
            val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            if (fineGranted || coarseGranted) {
                ambilLokasiTerakhir()
            } else {
                val pesan = "Izin lokasi ditolak. Aktifkan di Pengaturan HP jika ingin melihat lokasi."
                tvStatusPerangkat.text = "Status: $pesan"
                Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device)

        ivFotoKamera = findViewById(R.id.ivFotoKamera)
        btnNotifikasi = findViewById(R.id.btnNotifikasi)
        btnKamera = findViewById(R.id.btnKamera)
        btnLokasi = findViewById(R.id.btnLokasi)
        tvStatusPerangkat = findViewById(R.id.tvStatusPerangkat)
        btnKembaliPerangkat = findViewById(R.id.btnKembaliPerangkat)

        buatChannelNotifikasi()

        btnNotifikasi.setOnClickListener {
            cekDanTampilkanNotifikasi()
        }

        btnKamera.setOnClickListener {
            bukaKameraBawaan()
        }

        btnLokasi.setOnClickListener {
            cekDanAmbilLokasi()
        }

        btnKembaliPerangkat.setOnClickListener {
            finish()
        }
    }

    private fun cekDanAmbilLokasi() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            requestLocationPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
            return
        }

        ambilLokasiTerakhir()
    }

    private fun ambilLokasiTerakhir() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            return
        }

        val locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!gpsEnabled && !networkEnabled) {
            val pesan = "Layanan lokasi / GPS mati. Nyalakan Lokasi di HP lalu coba lagi."
            tvStatusPerangkat.text = "Status: $pesan"
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val providers = listOfNotNull(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )

            var lokasiTerbaik: Location? = null
            for (provider in providers) {
                if (!locationManager.allProviders.contains(provider)) continue
                val loc = locationManager.getLastKnownLocation(provider) ?: continue
                if (lokasiTerbaik == null || loc.time > lokasiTerbaik.time) {
                    lokasiTerbaik = loc
                }
            }

            if (lokasiTerbaik != null) {
                val lat = String.format(Locale.US, "%.6f", lokasiTerbaik.latitude)
                val lng = String.format(Locale.US, "%.6f", lokasiTerbaik.longitude)
                val akurasi = if (lokasiTerbaik.hasAccuracy()) {
                    String.format(Locale.US, "%.1f m", lokasiTerbaik.accuracy)
                } else {
                    "tidak tersedia"
                }
                val waktu = if (lokasiTerbaik.time > 0L) {
                    SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(lokasiTerbaik.time))
                } else {
                    "-"
                }
                val sumber = lokasiTerbaik.provider ?: "perangkat"

                val ringkasan = "Lokasi terakhir ($sumber): $lat, $lng | Akurasi: $akurasi | Waktu: $waktu"
                tvStatusPerangkat.text = "Status: $ringkasan"
                Toast.makeText(this, "Lokasi terakhir berhasil diambil", Toast.LENGTH_SHORT).show()
            } else {
                val pesan = "Lokasi terakhir belum tersedia. Buka Google Maps sebentar lalu coba lagi."
                tvStatusPerangkat.text = "Status: $pesan"
                Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
            }
        } catch (e: SecurityException) {
            val pesan = "Akses lokasi ditolak oleh sistem keamanan."
            tvStatusPerangkat.text = "Status: $pesan"
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            val pesan = "Gagal membaca lokasi terakhir perangkat."
            tvStatusPerangkat.text = "Status: $pesan"
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
        }
    }

    private fun bukaKameraBawaan() {
        try {
            takePicturePreviewLauncher.launch(null)
        } catch (e: Exception) {
            val pesan = "Aplikasi kamera bawaan tidak tersedia di perangkat ini."
            tvStatusPerangkat.text = "Status: $pesan"
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
        }
    }

    private fun buatChannelNotifikasi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Channel notifikasi lokal untuk aplikasi Kartu Profil"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun cekDanTampilkanNotifikasi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusIzin = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (statusIzin != PackageManager.PERMISSION_GRANTED) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        tampilkanNotifikasiLokal()
    }

    private fun tampilkanNotifikasiLokal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusIzin = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (statusIzin != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val prefs = getSharedPreferences(MainActivity.PREFS_PROFIL, Context.MODE_PRIVATE)
        val namaPengguna = prefs.getString(MainActivity.KEY_NAMA_TERAKHIR, "Pengguna")
            ?.takeIf { it.isNotBlank() } ?: "Pengguna"

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Kartu Profil")
            .setContentText("Halo $namaPengguna, notifikasi lokal berhasil muncul!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build())

        val statusBaru = "Status: Notifikasi lokal berhasil dikirim untuk $namaPengguna."
        tvStatusPerangkat.text = statusBaru
        Toast.makeText(this, "Notifikasi lokal ditampilkan", Toast.LENGTH_SHORT).show()
    }
}