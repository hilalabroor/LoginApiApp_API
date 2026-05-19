package com.example.loginapiapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.loginapiapp.model.Pasien

class PasienAdapter(
    private val listPasien: List<Pasien>,
    private val onDeleteClick: (Pasien) -> Unit,
    private val onEditClick: (Pasien) -> Unit
) : RecyclerView.Adapter<PasienAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaPasien)
        val tvDetail: TextView = view.findViewById(R.id.tvDetailPasien)
        val tvAlamat: TextView = view.findViewById(R.id.tvAlamat)
        val btnHapus: Button = view.findViewById(R.id.btnHapus)
        val btnEdit: Button = view.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pasien, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pasien = listPasien[position]
        holder.tvNama.text = pasien.nama
        val jk = if (pasien.jenis_kelamin == "L") "Laki-laki" else "Perempuan"
        holder.tvDetail.text = "$jk | ${pasien.tanggal_lahir} | ${pasien.no_telepon}"
        holder.tvAlamat.text = pasien.alamat

        holder.btnHapus.setOnClickListener {
            onDeleteClick(pasien)
        }

        holder.btnEdit.setOnClickListener {
            onEditClick(pasien)
        }
    }

    override fun getItemCount(): Int = listPasien.size
}