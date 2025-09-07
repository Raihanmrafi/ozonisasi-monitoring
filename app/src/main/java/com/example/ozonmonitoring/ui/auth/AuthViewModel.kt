package com.example.ozonmonitoring.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.ozonmonitoring.data.model.User
import com.example.ozonmonitoring.data.repository.MonitoringRepository
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class AuthViewModel : ViewModel() {

    private val repository = MonitoringRepository

    private val _authResult = MutableLiveData<Pair<Boolean, String?>>()
    val authResult: LiveData<Pair<Boolean, String?>> = _authResult

    fun loginUser(email: String, password: String) {
        repository.loginUser(email, password) { isSuccess, exception ->
            val finalMessage = if (!isSuccess && exception != null) {
                "Password atau Email Anda Salah"
            } else {
                null
            }
            _authResult.postValue(Pair(isSuccess, finalMessage))
        }
    }

    fun registerUser(fullName: String, email: String, password: String) {
        val user = User(fullName, email)
        repository.registerUser(user, password) { isSuccess, exception ->
            // Variabel untuk menampung pesan error
            val finalMessage: String?

            if (!isSuccess && exception != null) {
                // 'when' akan menentukan isi pesan error berdasarkan jenis exception
                finalMessage = when (exception) {
                    is FirebaseAuthUserCollisionException -> "Email sudah digunakan oleh akun lain."
                    is FirebaseAuthInvalidCredentialsException -> "Format email tidak valid atau password terlalu lemah."
                    // Untuk semua jenis error lain, ambil pesannya langsung dari exception
                    else -> exception.message
                }
            } else {
                // Jika sukses, tidak ada pesan error
                finalMessage = null
            }
            _authResult.postValue(Pair(isSuccess, finalMessage))
        }
    }
}