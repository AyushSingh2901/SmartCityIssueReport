package com.example.smartcityissuereporting

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smartcityissuereporting.adapter.UserIssueAdapter
import com.example.smartcityissuereporting.databinding.ActivityUserDashboardBinding
import com.example.smartcityissuereporting.model.Issue
import com.example.smartcityissuereporting.network.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase


class UserDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserDashboardBinding
    private lateinit var adapter: UserIssueAdapter
    private val auth = FirebaseAuth.getInstance()
    private var allIssues = mutableListOf<Issue>()
    private var currentFilter: String = "ALL"
    private var searchQuery: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupAddButton()
        setupSwipeRefresh()

        loadUserIssues()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "My Issues"
    }

    private fun setupRecyclerView() {
        adapter = UserIssueAdapter(mutableListOf())
        binding.userIssuesRecycler.layoutManager = LinearLayoutManager(this)
        binding.userIssuesRecycler.adapter = adapter
    }

    private fun setupAddButton() {
        binding.addIssueBtn.setOnClickListener {
            startActivity(Intent(this, AddIssueActivity::class.java))
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            loadUserIssues()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.dashboard_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_refresh -> {
                loadUserIssues()
                true
            }

            R.id.action_logout -> {
                showLogoutDialog()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun loadUserIssues() {
        val uid = auth.currentUser?.uid ?: return

        binding.progressBar.visibility = View.VISIBLE
        binding.emptyState.visibility = View.GONE

        Firebase.firestore.collection("issues")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { snapshot: com.google.firebase.firestore.QuerySnapshot ->


            allIssues = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(Issue::class.java)
                }.toMutableList()

                updateStatistics()
                filterIssues()

                if (allIssues.isEmpty()) {
                    binding.emptyState.visibility = View.VISIBLE
                }
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to load issues", Toast.LENGTH_SHORT).show()
            }
            .addOnCompleteListener {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
            }
    }


    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                auth.signOut()
                startActivity(Intent(this, UserLoginActivity::class.java))
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    private fun updateStatistics() {
        val total = allIssues.size
        val pending = allIssues.count { it.status == "Pending" }
        val inProgress = allIssues.count { it.status == "In Progress" }
        val resolved = allIssues.count { it.status == "Resolved" }

        binding.totalCount.text = total.toString()
        binding.pendingCount.text = pending.toString()
        binding.inProgressCount.text = inProgress.toString()
        binding.resolvedCount.text = resolved.toString()
    }
    private fun filterIssues() {
        var filtered = allIssues.toList()

        if (currentFilter != "ALL") {
            filtered = filtered.filter { it.status == currentFilter }
        }

        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(searchQuery, true) ||
                        it.description.contains(searchQuery, true) ||
                        it.location.contains(searchQuery, true)
            }
        }

        adapter.updateData(filtered)

        binding.emptyState.visibility =
            if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }



    override fun onResume() {
        super.onResume()
        loadUserIssues()
    }
}
