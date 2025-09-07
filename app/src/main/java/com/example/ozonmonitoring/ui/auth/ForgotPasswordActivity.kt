package com.example.ozonmonitoring.ui.auth

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.ozonmonitoring.R // Pastikan import R benar
import com.google.firebase.auth.FirebaseAuth

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var btnSend: Button
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        // Inisialisasi Views dan Firebase Auth
        etEmail = findViewById(R.id.etEmail)
        btnSend = findViewById(R.id.btnSend)
        auth = FirebaseAuth.getInstance()

        // Atur listener untuk tombol kirim
        btnSend.setOnClickListener {
            val email = etEmail.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Silakan masukkan email Anda", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Panggil fungsi Firebase untuk mengirim email reset
            auth.sendPasswordResetEmail(email)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(this, "Email reset password telah dikirim. Silakan periksa kotak masuk Anda.", Toast.LENGTH_LONG).show()
                        // Tutup activity ini setelah email terkirim
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal mengirim email: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}