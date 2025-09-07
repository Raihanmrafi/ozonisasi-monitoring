package com.example.ozonmonitoring.ui.profile

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.ozonmonitoring.databinding.FragmentProfileBinding
import com.example.ozonmonitoring.ui.auth.WelcomeActivity
import com.google.firebase.auth.FirebaseAuth
import com.example.ozonmonitoring.R

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ProfileViewModel

    // "pickImageLauncher" SUDAH DIHAPUS DARI SINI

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this).get(ProfileViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.fetchUserData()
        observeViewModel()
        setupClickListeners()
    }

    private fun observeViewModel() {
        viewModel.user.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.etUsername.setText(user.fullName)
                binding.etEmail.setText(user.email)
                // KODE GLIDE UNTUK MENAMPILKAN GAMBAR SUDAH DIHAPUS DARI SINI
            } else {
                Log.e("ProfileDebug", "Gagal menerima data user (user is null).")
            }
        }

        viewModel.updateResult.observe(viewLifecycleOwner) { (isSuccess, message) ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            if (isSuccess) {
                viewModel.fetchUserData()
            }
        }
    }

    private fun setupClickListeners() {
        // LISTENER UNTUK ivProfilePicture dan tvEditProfile SUDAH DIHAPUS
        // DITAMBAHKAN: Listener untuk tombol edit username
        binding.buttonEditUsername.setOnClickListener {
            startActivity(Intent(requireContext(), EditUsernameActivity::class.java))
        }
        binding.btnChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(requireActivity(), WelcomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun showChangePasswordDialog() {
        // Menggunakan layout custom yang baru dibuat
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_change_password, null)
        val etOldPassword = dialogView.findViewById<EditText>(R.id.etOldPassword)
        val etNewPassword = dialogView.findViewById<EditText>(R.id.etNewPassword)
        val etConfirmNewPassword = dialogView.findViewById<EditText>(R.id.etConfirmNewPassword)

        AlertDialog.Builder(requireContext())
            .setTitle("Ganti Password")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val oldPass = etOldPassword.text.toString()
                val newPass = etNewPassword.text.toString()
                val confirmPass = etConfirmNewPassword.text.toString()

                // Validasi input
                if (oldPass.isEmpty() || newPass.isEmpty() || confirmPass.isEmpty()) {
                    Toast.makeText(context, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (newPass.length < 6) {
                    Toast.makeText(context, "Password baru minimal 6 karakter", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (newPass != confirmPass) {
                    Toast.makeText(context, "Password baru dan konfirmasi tidak cocok", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                // Panggil fungsi ViewModel yang baru
                viewModel.reauthenticateAndChangePassword(oldPass, newPass)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchUserData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}