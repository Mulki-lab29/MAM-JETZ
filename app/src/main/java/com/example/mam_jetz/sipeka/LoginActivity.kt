package com.example.mam_jetz.sipeka

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mam_jetz.databinding.ActivityLoginBinding
import com.example.mam_jetz.sipeka.data.api.SupabaseClient
import com.example.mam_jetz.sipeka.tutorial.TutorialSipekaActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnLogin.isEnabled = false
            binding.btnLogin.text = "Memeriksa Akun..."

            lifecycleScope.launch {
                try {
                    // Query GET ke Supabase: users?email=eq.xxx&password=eq.yyy
                    val response = SupabaseClient.apiService.loginUser(
                        emailFilter = "eq.$email",
                        passwordFilter = "eq.$password"
                    )

                    if (response.isSuccessful) {
                        val userList = response.body()
                        if (!userList.isNullOrEmpty()) {
                            val user = userList[0]

                            // Simpan sesi login + nama asli dari database Supabase
                            sharedPref.edit()
                                .putBoolean("isLogin", true)
                                .putString("username", user.email)
                                .putString("registered_nama", user.nama)
                                .apply()

                            Toast.makeText(this@LoginActivity, "Selamat datang, ${user.nama}!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@LoginActivity, TutorialSipekaActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this@LoginActivity, "Email atau Password salah / belum terdaftar!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@LoginActivity, "Error Server: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@LoginActivity, "Gagal terhubung ke server: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                } finally {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Log In"
                }
            }
        }

        binding.btnRegisterGmail.setOnClickListener {
            val intent = Intent(this, RegisterEmailActivity::class.java)
            startActivity(intent)
        }
    }
}