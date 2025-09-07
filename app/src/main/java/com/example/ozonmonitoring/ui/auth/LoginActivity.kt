package com.example.ozonmonitoring.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.ozonmonitoring.MainActivity
import com.example.ozonmonitoring.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        // Listener untuk pindah ke halaman Register
        binding.textViewGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // Listener untuk tombol Login
        binding.buttonLogin.setOnClickListener {
            handleLogin()
        }

        // DITAMBAHKAN: Listener untuk teks "Lupa Password?"
        binding.textViewForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }

        observeViewModel()
    }

    private fun handleLogin() {
        val email = binding.editTextEmail.text.toString().trim()
        val password = binding.editTextPassword.text.toString().trim()

        if (email.isNotEmpty() && password.isNotEmpty()) {
            binding.progressBar.visibility = View.VISIBLE
            viewModel.loginUser(email, password)
        } else {
            Toast.makeText(this, "Email dan password tidak boleh kosong", Toast.LENGTH_SHORT).show()
        }
    }

    // FUNGSI INI SUDAH BENAR: Menampilkan dialog untuk reset password
    private fun showForgotPasswordDialog() {
        val editText = EditText(this).apply {
            hint = "Masukkan email Anda"
        }
        AlertDialog.Builder(this)
            .setTitle("Reset Password")
            .setView(editText)
            .setPositiveButton("Kirim") { _, _ ->
                val email = editText.text.toString().trim()
                if (email.isNotEmpty()) {
                    FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(this, "Email reset password telah dikirim.", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this, "Gagal mengirim email: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                } else {
                    Toast.makeText(this, "Email tidak boleh kosong.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun observeViewModel() {
        viewModel.authResult.observe(this) { (isSuccess, message) ->
            binding.progressBar.visibility = View.GONE
            if (isSuccess) {
                Toast.makeText(this, "Login Berhasil", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity() // Menutup semua activity sebelumnya
            } else {
                // Menampilkan pesan error yang sudah disederhanakan dari ViewModel
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }
    }
}