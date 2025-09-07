package com.example.ozonmonitoring.ui.profile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.data.repository.MonitoringRepository

class EditUsernameActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_username)

        val etEditUsername: EditText = findViewById(R.id.etEditUsername)
        val btnSaveChanges: Button = findViewById(R.id.btnSaveChanges)

        // Isi EditText dengan nama user saat ini
        MonitoringRepository.getUserData { user ->
            user?.let { etEditUsername.setText(it.fullName) }
        }

        btnSaveChanges.setOnClickListener {
            val newName = etEditUsername.text.toString().trim()
            if (newName.isNotEmpty()) {
                // Sesuai alur: Activity memanggil Repository untuk update
                MonitoringRepository.updateUserName(newName) { isSuccess, message ->
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                    if (isSuccess) {
                        finish() // Kembali ke halaman profil jika berhasil
                    }
                }
            } else {
                Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
    }
}