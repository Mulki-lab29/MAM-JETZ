package com.example.mam_jetz.sipeka

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mam_jetz.databinding.ActivityRegisterBinding
import com.example.mam_jetz.sipeka.data.api.SupabaseClient
import com.example.mam_jetz.sipeka.data.model.UserModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val emailFromIntent = intent.getStringExtra("EXTRA_EMAIL")
        binding.editTextEmail.setText(emailFromIntent)
        binding.editTextEmail.isEnabled = false

        binding.btnRegister.setOnClickListener {
            val nama = binding.editTextNama.text.toString().trim()
            val email = binding.editTextEmail.text.toString().trim()
            val username = binding.editTextUsername.text.toString().trim()
            val password = binding.editTextPassword.text.toString().trim()

            if (nama.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                showDialog("Peringatan", "Semua field wajib diisi!")
            } else if (password.length < 6) {
                showDialog("Peringatan", "Password minimal harus 6 karakter!")
            } else if (username.contains(" ")) {
                showDialog("Peringatan", "Username tidak boleh mengandung spasi!")
            } else {
                // Kirim data user ke Supabase (POST mobile.users)
                registerToSupabase(nama, email, username, password)
            }
        }
    }

    private fun registerToSupabase(nama: String, email: String, username: String, password: String) {
        binding.btnRegister.isEnabled = false
        binding.btnRegister.text = "Menyimpan..."

        lifecycleScope.launch {
            try {
                val newUser = UserModel(
                    nama = nama,
                    email = email,
                    password = password
                )
                val response = SupabaseClient.apiService.registerUser(newUser)

                if (response.isSuccessful) {
                    // Tetap simpan cadangan ke SharedPreferences
                    val sharedPref = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                    sharedPref.edit()
                        .putString("registered_nama", nama)
                        .putString("registered_email", email)
                        .putString("registered_username", username)
                        .putString("registered_password", password)
                        .apply()

                    MaterialAlertDialogBuilder(this@RegisterActivity)
                        .setTitle("Sukses")
                        .setMessage("Registrasi Berhasil! Data akun telah tersimpan ke database Supabase.")
                        .setCancelable(false)
                        .setPositiveButton("OK") { dialog, _ ->
                            dialog.dismiss()
                            finish() // Kembali ke halaman Login
                        }
                        .show()
                } else {
                    val errMsg = response.errorBody()?.string() ?: "Email mungkin sudah terdaftar."
                    showDialog("Gagal Registrasi (${response.code()})", errMsg)
                }
            } catch (e: Exception) {
                showDialog("Koneksi Gagal", "Pastikan internet aktif: ${e.localizedMessage}")
            } finally {
                binding.btnRegister.isEnabled = true
                binding.btnRegister.text = "Register"
            }
        }
    }

    private fun showDialog(title: String, message: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}