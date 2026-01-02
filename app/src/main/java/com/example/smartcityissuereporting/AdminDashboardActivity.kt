package com.example.smartcityissuereporting

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcityissuereporting.adapter.IssueAdapter
import com.example.smartcityissuereporting.databinding.ActivityAdminDashboardBinding
import com.example.smartcityissuereporting.model.UpdateStatusRequest
import com.example.smartcityissuereporting.network.RetrofitClient
import kotlinx.coroutines.launch

class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var adapter: IssueAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = IssueAdapter(
            issueList = mutableListOf(),
            onUpdate = { issue, _ ->
                updateIssueStatus(issue.id, "RESOLVED")
            },
            onDelete = { issue ->
                deleteIssue(issue.id)
            }
        )

        binding.issuesRecycler.layoutManager = LinearLayoutManager(this)
        binding.issuesRecycler.adapter = adapter

        loadIssues()
    }

    // ✅ LOAD ALL ISSUES
    private fun loadIssues() {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.getAllIssues()

                if (response.isSuccessful && response.body() != null) {
                    adapter.updateData(response.body()!!)
                } else {
                    Toast.makeText(
                        this@AdminDashboardActivity,
                        "Failed to load issues",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@AdminDashboardActivity,
                    e.message,
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    // ✅ UPDATE ISSUE STATUS (RESOLVE)
    private fun updateIssueStatus(issueId: String, newStatus: String) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val request = UpdateStatusRequest(issueId, newStatus)
                val response = RetrofitClient.api.updateStatus(request)

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@AdminDashboardActivity,
                        "Status Updated ✅",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadIssues()
                } else {
                    val errorMsg = response.errorBody()?.string()
                    Toast.makeText(
                        this@AdminDashboardActivity,
                        "Update Failed ❌\n$errorMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@AdminDashboardActivity,
                    "CRASH: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    // ✅ DELETE ISSUE
    private fun deleteIssue(issueId: String) {
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val response = RetrofitClient.api.deleteIssue(issueId)

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@AdminDashboardActivity,
                        "Issue Deleted ✅",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadIssues()
                } else {
                    Toast.makeText(
                        this@AdminDashboardActivity,
                        "Delete Failed ❌",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@AdminDashboardActivity,
                    e.message,
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }
}
