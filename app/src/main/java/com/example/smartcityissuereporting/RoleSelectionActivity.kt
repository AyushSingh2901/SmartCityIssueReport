package com.example.smartcityissuereporting

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.smartcityissuereporting.databinding.ActivityRoleSelectionBinding

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRoleSelectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRoleSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 👉 USER LOGIN
        binding.userLoginBtn.setOnClickListener {
            startActivity(Intent(this, UserLoginActivity::class.java))
        }

        // 👉 ADMIN LOGIN
        binding.adminLoginBtn.setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }
    }
}
