package com.example.ozonmonitoring.ui.profile

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ozonmonitoring.R
import com.example.ozonmonitoring.data.repository.MonitoringRepository

class EditProfileActivity : AppCompatActivity() {

    private lateinit var etEditUsername: EditText
    private lateinit var btnSaveChanges: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        etEditUsername = findViewById(R.id.etEditUsername)
        btnSaveChanges = findViewById(R.id.btnSaveChanges)

        // Isi EditText dengan nama user saat ini
        loadCurrentUserData()

        btnSaveChanges.setOnClickListener {
            val newName = etEditUsername.text.toString().trim()
            if (newName.isNotEmpty()) {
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

    private fun loadCurrentUserData() {
        MonitoringRepository.getUserData { user ->
            user?.let {
                etEditUsername.setText(it.fullName)
            }
        }
    }
}