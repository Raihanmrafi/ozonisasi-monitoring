package com.example.ozonmonitoring.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.ozonmonitoring.MainActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private var isUserLoggedIn: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Cek status login di sini
        checkUserStatus()

        // Tahan splash screen agar tetap tampil
        val content: View = findViewById(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener {
            // Cek apakah status login sudah ditentukan.
            // Jika sudah (true atau false), lanjutkan. Jika belum (null), tunggu.
            isUserLoggedIn != null
        }
    }

    private fun checkUserStatus() {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
        if (firebaseUser != null) {
            isUserLoggedIn = true
            goToMainActivity()
        } else {
            isUserLoggedIn = false
            goToWelcomeActivity()
        }
    }

    private fun goToMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun goToWelcomeActivity() {
        startActivity(Intent(this, WelcomeActivity::class.java))
        finish()
    }
}