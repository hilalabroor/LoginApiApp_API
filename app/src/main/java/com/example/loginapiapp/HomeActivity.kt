package com.example.loginapiapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.loginapiapp.network.RetrofitClient
import kotlinx.coroutines.launch

class HomeActivity : AppCompatActivity() {
    companion object { const val EXTRA_NAME = "extra_name" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val name = intent.getStringExtra(EXTRA_NAME).orEmpty()
        findViewById<TextView>(R.id.tvName).text = name

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Logout") { _, _ -> logout() }
                .setNegativeButton("Batal", null)
                .show()
        }

        findViewById<Button>(R.id.btnTambahPasien).setOnClickListener {
            startActivity(Intent(this, AddPasienActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        fetchDataPasien()
    }

    private fun fetchDataPasien() {
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", "")

        if (token.isNullOrEmpty()) {
            logout()
            return
        }

        val rvPasien = findViewById<RecyclerView>(R.id.rvPasien)
        val pbHome = findViewById<ProgressBar>(R.id.pbHome)
        rvPasien.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            pbHome.visibility = View.VISIBLE
            try {
                val response = RetrofitClient.apiService.getPasien("Bearer $token")
                if (response.isSuccessful) {
                    val listPasien = response.body()?.data ?: emptyList()

                    rvPasien.adapter = PasienAdapter(
                        listPasien,
                        onDeleteClick = { pasien ->
                            konfirmasiHapus(pasien.id, token)
                        },
                        onEditClick = { pasien ->
                            val intent = Intent(this@HomeActivity, EditPasienActivity::class.java)
                            intent.putExtra("id", pasien.id)
                            intent.putExtra("nama", pasien.nama)
                            intent.putExtra("tanggal_lahir", pasien.tanggal_lahir)
                            intent.putExtra("jenis_kelamin", pasien.jenis_kelamin)
                            intent.putExtra("alamat", pasien.alamat)
                            intent.putExtra("no_telepon", pasien.no_telepon)
                            startActivity(intent)
                        }
                    )
                } else {
                    Toast.makeText(this@HomeActivity, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbHome.visibility = View.GONE
            }
        }
    }

    private fun konfirmasiHapus(idPasien: Int, token: String) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus pasien ini?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusPasien(idPasien, token)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusPasien(idPasien: Int, token: String) {
        val pbHome = findViewById<ProgressBar>(R.id.pbHome)

        lifecycleScope.launch {
            pbHome.visibility = View.VISIBLE
            try {
                val response = RetrofitClient.apiService.deletePasien("Bearer $token", idPasien)
                if (response.isSuccessful) {
                    Toast.makeText(this@HomeActivity, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                    fetchDataPasien()
                } else {
                    Toast.makeText(this@HomeActivity, "Gagal menghapus data", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@HomeActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbHome.visibility = View.GONE
            }
        }
    }

    private fun logout() {
        getSharedPreferences("auth", MODE_PRIVATE).edit().remove("token").apply()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}