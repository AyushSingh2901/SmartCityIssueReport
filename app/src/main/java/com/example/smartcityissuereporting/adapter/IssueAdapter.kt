package com.example.smartcityissuereporting.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcityissuereporting.databinding.ItemIssueBinding
import com.example.smartcityissuereporting.model.Issue
import java.text.SimpleDateFormat
import java.util.*

class IssueAdapter(
    private val issueList: MutableList<Issue>,
    private val onUpdate: (Issue, String) -> Unit,
    private val onDelete: (Issue) -> Unit
) : RecyclerView.Adapter<IssueAdapter.IssueViewHolder>() {

    inner class IssueViewHolder(val binding: ItemIssueBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IssueViewHolder {
        val binding = ItemIssueBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return IssueViewHolder(binding)
    }

    override fun getItemCount(): Int = issueList.size

    override fun onBindViewHolder(holder: IssueViewHolder, position: Int) {
        val issue = issueList[position]
        val b = holder.binding

        // --------------------------
        // BASIC BINDING (Your Code)
        // --------------------------
        b.userName.text = issue.title
        b.userAddress.text = issue.location
        b.issueDesc.text = issue.description
        b.issueStatus.text = issue.status

        // --------------------------
        // NEW: STATUS COLOR + PRIORITY BAR
        //---------------------------
        when (issue.status.lowercase()) {
            "pending" -> {
                b.issueStatus.setTextColor(Color.parseColor("#FF9800"))
                b.priorityIndicator.setBackgroundColor(Color.parseColor("#FF5722"))
            }
            "resolved" -> {
                b.issueStatus.setTextColor(Color.parseColor("#4CAF50"))
                b.priorityIndicator.setBackgroundColor(Color.parseColor("#4CAF50"))
            }
            "in_progress" -> {
                b.issueStatus.setTextColor(Color.parseColor("#2196F3"))
                b.priorityIndicator.setBackgroundColor(Color.parseColor("#2196F3"))
            }
        }

        // --------------------------
        // NEW: TIMESTAMP SUPPORT
        // --------------------------
        try {
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            val date = Date(issue.timestamp)
            b.timestamp.text = sdf.format(date)
        } catch (e: Exception) {
            b.timestamp.text = "N/A"
        }

        // --------------------------
        // NEW: UPVOTE PLACEHOLDER
        // --------------------------
        b.upvoteCount.text = "0"
        b.upvoteBtn.setOnClickListener {
            // Feature coming later
        }

        // --------------------------
        // BUTTON ACTIONS (Your Logic)
        // --------------------------
        b.updateBtn.setOnClickListener {
            onUpdate(issue, "Resolved")
        }

        b.deleteBtn.setOnClickListener {
            onDelete(issue)
        }

        // NEW: Details button placeholder
        b.viewDetailsBtn.setOnClickListener {
            // Future: Open issue detail screen
        }
    }

    // UPDATE LIST
    fun updateData(newList: List<Issue>) {
        issueList.clear()
        issueList.addAll(newList)
        notifyDataSetChanged()
    }
}
