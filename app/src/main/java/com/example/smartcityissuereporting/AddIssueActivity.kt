package com.example.smartcityissuereporting

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartcityissuereporting.databinding.ActivityAddIssueBinding
import com.example.smartcityissuereporting.model.Issue
import com.example.smartcityissuereporting.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class AddIssueActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddIssueBinding
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddIssueBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.submitBtn.setOnClickListener {
            submitIssue()
        }
    }

    private fun submitIssue() {
        val title = binding.titleEt.text.toString().trim()
        val location = binding.locationEt.text.toString().trim()
        val desc = binding.descEt.text.toString().trim()
        val uid = auth.currentUser?.uid

        if (title.isEmpty() || location.isEmpty() || desc.isEmpty()) {
            Toast.makeText(this, "All fields required", Toast.LENGTH_SHORT).show()
            return
        }

        if (uid == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        val issue = Issue(
            title = title,
            description = desc,
            location = location,
            status = "PENDING",
            userId = uid
        )

        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.addIssue(issue)

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@AddIssueActivity,
                        "Issue Submitted ✅",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@AddIssueActivity,
                        "Failed To Submit ❌",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@AddIssueActivity,
                    e.message ?: "Network Error",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
