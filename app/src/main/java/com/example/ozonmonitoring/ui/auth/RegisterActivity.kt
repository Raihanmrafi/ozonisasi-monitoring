package com.example.ozonmonitoring.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.ozonmonitoring.MainActivity
import com.example.ozonmonitoring.databinding.ActivityRegisterBinding
import com.example.ozonmonitoring.ui.auth.AuthViewModel

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this).get(AuthViewModel::class.java)

        binding.textViewGoToLogin.setOnClickListener {
            finish() // Kembali ke halaman login sebelumnya
        }

        binding.buttonRegister.setOnClickListener {
            handleRegistration()
        }

        observeViewModel()
    }

    private fun handleRegistration() {
        val email = binding.editTextEmail.text.toString().trim()
        val password = binding.editTextPassword.text.toString().trim()
        val fullName = binding.editTextFullName.text.toString().trim()

        if (email.isNotEmpty() && password.isNotEmpty() && fullName.isNotEmpty()) {
            binding.progressBar.visibility = View.VISIBLE
            viewModel.registerUser(fullName, email, password)
        } else {
            Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        viewModel.authResult.observe(this) { (isSuccess, message) ->
            binding.progressBar.visibility = View.GONE
            if (isSuccess) {
                Toast.makeText(this, "Registrasi Berhasil", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, MainActivity::class.java))
                finishAffinity() // Menutup semua activity sebelumnya
            } else {
                // Menampilkan pesan error yang sudah disederhanakan dari ViewModel
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            }
        }
    }
}
