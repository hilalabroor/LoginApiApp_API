package com.example.loginapiapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.loginapiapp.model.EditPasienRequest
import com.example.loginapiapp.network.RetrofitClient
import kotlinx.coroutines.launch

class EditPasienActivity : AppCompatActivity() {


    private var patientId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_pasien)

        findViewById<Button>(R.id.btnBack).setOnClickListener {
            finish()
        }

        patientId = intent.getIntExtra("id", -1)
        val nama = intent.getStringExtra("nama")
        val tglLahir = intent.getStringExtra("tanggal_lahir")
        val jk = intent.getStringExtra("jenis_kelamin")
        val alamat = intent.getStringExtra("alamat")
        val noTelp = intent.getStringExtra("no_telepon")

        if (patientId == -1) {
            Toast.makeText(this, "Error: Data pasien tidak lengkap", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<EditText>(R.id.etNama).setText(nama)
        findViewById<EditText>(R.id.etTglLahir).setText(tglLahir)
        findViewById<EditText>(R.id.etJK).setText(jk)
        findViewById<EditText>(R.id.etAlamat).setText(alamat)
        findViewById<EditText>(R.id.etNoTelp).setText(noTelp)

        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        btnUpdate.setOnClickListener {
            simpanPerubahan()
        }
    }

    private fun simpanPerubahan() {
        val namaBaru = findViewById<EditText>(R.id.etNama).text.toString().trim()
        val tglLahirBaru = findViewById<EditText>(R.id.etTglLahir).text.toString().trim()
        val jkBaru = findViewById<EditText>(R.id.etJK).text.toString().trim().uppercase()
        val alamatBaru = findViewById<EditText>(R.id.etAlamat).text.toString().trim()
        val noTelpBaru = findViewById<EditText>(R.id.etNoTelp).text.toString().trim()

        if (namaBaru.isEmpty() || tglLahirBaru.isEmpty() || jkBaru.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi nama, tanggal lahir, dan Jenis Kelamin!", Toast.LENGTH_SHORT).show()
            return
        }

        if (jkBaru != "L" && jkBaru != "P") {
            Toast.makeText(this, "Jenis Kelamin harus diisi dengan huruf 'L' atau 'P'!", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        val token = prefs.getString("token", "") ?: ""

        val pbEdit = findViewById<ProgressBar>(R.id.pbEdit)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)

        lifecycleScope.launch {
            pbEdit.visibility = View.VISIBLE
            btnUpdate.isEnabled = false

            try {
                val request = EditPasienRequest(namaBaru, tglLahirBaru, jkBaru, alamatBaru, noTelpBaru)

                val response = RetrofitClient.apiService.updatePasien("Bearer $token", patientId, request)

                if (response.isSuccessful) {
                    Toast.makeText(this@EditPasienActivity, "Data berhasil diupdate!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@EditPasienActivity, "Gagal mengupdate data server", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditPasienActivity, "Error Koneksi: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                pbEdit.visibility = View.GONE
                btnUpdate.isEnabled = true
            }
        }
    }
}