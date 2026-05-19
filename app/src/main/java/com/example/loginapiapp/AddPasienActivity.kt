package com.example.loginapiapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.loginapiapp.model.PasienRequest
import com.example.loginapiapp.network.RetrofitClient
import kotlinx.coroutines.launch

class AddPasienActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_pasien)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        btnSimpan.setOnClickListener { simpanData() }
    }

    private fun simpanData() {
        val nama = findViewById<EditText>(R.id.etNama).text.toString()
        val tglLahir = findViewById<EditText>(R.id.etTglLahir).text.toString()
        val jk = findViewById<EditText>(R.id.etJK).text.toString()
        val alamat = findViewById<EditText>(R.id.etAlamat).text.toString()
        val noTelp = findViewById<EditText>(R.id.etNoTelp).text.toString()

        if (nama.isEmpty() || tglLahir.isEmpty() || jk.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi data wajib!", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""

        val pbAdd = findViewById<ProgressBar>(R.id.pbAdd)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)

        lifecycleScope.launch {
            pbAdd.visibility = View.VISIBLE
            btnSimpan.isEnabled = false

            try {
                val request = PasienRequest(nama, tglLahir, jk, alamat, noTelp)
                val response = RetrofitClient.apiService.addPasien("Bearer $token", request)

                if (response.isSuccessful) {
                    Toast.makeText(this@AddPasienActivity, "Berhasil menambah pasien!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@AddPasienActivity, "Gagal menambah pasien", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@AddPasienActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbAdd.visibility = View.GONE
                btnSimpan.isEnabled = true
            }
        }
    }
}