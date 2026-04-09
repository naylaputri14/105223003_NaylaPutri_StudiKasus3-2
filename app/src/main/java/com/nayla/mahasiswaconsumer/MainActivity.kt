package com.nayla.mahasiswaconsumer

import android.content.ContentValues
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: MahasiswaAdapter
    private val listMahasiswa = mutableListOf<Mahasiswa>()

    companion object {
        val CONTENT_URI: Uri = Uri.parse("content://com.nayla.mahasiswaprovider.provider/mahasiswa")
        const val COL_ID = "id"
        const val COL_NAMA = "nama"
        const val COL_NIM = "nim"
        const val COL_PRODI = "prodi"
        const val COL_IPK = "ipk"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val rvMahasiswa = findViewById<RecyclerView>(R.id.rvMahasiswa)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)

        adapter = MahasiswaAdapter(listMahasiswa) { showDeleteDialog(it) }
        rvMahasiswa.layoutManager = LinearLayoutManager(this)
        rvMahasiswa.adapter = adapter

        fabAdd.setOnClickListener { showAddDialog() }

        loadData()
    }

    private fun loadData() {
        try {
            val cursor = contentResolver.query(CONTENT_URI, null, null, null, "$COL_NAMA ASC")
            listMahasiswa.clear()
            cursor?.use { cur ->
                while (cur.moveToNext()) {
                    listMahasiswa.add(Mahasiswa(
                        cur.getInt(cur.getColumnIndexOrThrow(COL_ID)),
                        cur.getString(cur.getColumnIndexOrThrow(COL_NAMA)),
                        cur.getString(cur.getColumnIndexOrThrow(COL_NIM)),
                        cur.getString(cur.getColumnIndexOrThrow(COL_PRODI)),
                        cur.getFloat(cur.getColumnIndexOrThrow(COL_IPK))
                    ))
                }
            }
            adapter.notifyDataSetChanged()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal load: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showAddDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 20, 60, 20)
        }

        val etNama = EditText(this).apply { hint = "Nama" }
        val etNim = EditText(this).apply { hint = "NIM" }
        val etProdi = EditText(this).apply { hint = "Prodi" }
        val etIpk = EditText(this).apply { hint = "IPK" }

        layout.addView(etNama)
        layout.addView(etNim)
        layout.addView(etProdi)
        layout.addView(etIpk)

        AlertDialog.Builder(this)
            .setTitle("Tambah Mahasiswa")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val values = ContentValues().apply {
                    put(COL_NAMA, etNama.text.toString())
                    put(COL_NIM, etNim.text.toString())
                    put(COL_PRODI, etProdi.text.toString())
                    put(COL_IPK, etIpk.text.toString().toFloatOrNull() ?: 0.0f)
                }
                try {
                    contentResolver.insert(CONTENT_URI, values)
                    loadData()
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal simpan: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showDeleteDialog(mhs: Mahasiswa) {
        AlertDialog.Builder(this)
            .setTitle("Hapus")
            .setMessage("Hapus ${mhs.nama}?")
            .setPositiveButton("Ya") { _, _ ->
                val uri = Uri.withAppendedPath(CONTENT_URI, mhs.id.toString())
                contentResolver.delete(uri, null, null)
                loadData()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }
}