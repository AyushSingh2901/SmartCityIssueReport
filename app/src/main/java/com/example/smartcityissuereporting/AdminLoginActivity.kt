package com.example.smartcityissuereporting

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartcityissuereporting.databinding.ActivityAdminLoginBinding
import com.example.smartcityissuereporting.model.LoginRequest
import com.example.smartcityissuereporting.network.RetrofitClient
import kotlinx.coroutines.launch

class AdminLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)


        RetrofitClient.init(this)

        binding.loginBtn.setOnClickListener {
            loginAdmin()
        }
    }

    private fun loginAdmin() {
        val username = binding.usernameEt.text.toString().trim()
        val password = binding.passwordEt.text.toString().trim()

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show()
            return
        }

        val request = LoginRequest(username, password)

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.adminLogin(request)

                if (response.isSuccessful && response.body() != null) {

                    val token = response.body()!!.token

                    // Save JWT token
                    getSharedPreferences("ADMIN_PREF", MODE_PRIVATE)
                        .edit()
                        .putString("JWT_TOKEN", token)
                        .apply()

                    Toast.makeText(
                        this@AdminLoginActivity,
                        "Login Successful ✅",
                        Toast.LENGTH_SHORT
                    ).show()

                    startActivity(
                        Intent(
                            this@AdminLoginActivity,
                            AdminDashboardActivity::class.java
                        )
                    )
                    finish()

                } else {
                    Toast.makeText(
                        this@AdminLoginActivity,
                        "Invalid Login ❌",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@AdminLoginActivity,
                    e.message ?: "Network Error",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
