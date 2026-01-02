package com.example.smartcityissuereporting.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.smartcityissuereporting.databinding.ItemUserIssueBinding
import com.example.smartcityissuereporting.model.Issue

class UserIssueAdapter(
    private val issueList: MutableList<Issue>
) : RecyclerView.Adapter<UserIssueAdapter.IssueViewHolder>() {

    inner class IssueViewHolder(val binding: ItemUserIssueBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IssueViewHolder {
        val binding = ItemUserIssueBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return IssueViewHolder(binding)
    }

    override fun getItemCount(): Int = issueList.size

    override fun onBindViewHolder(holder: IssueViewHolder, position: Int) {
        val issue = issueList[position]

        holder.binding.issueTitle.text = issue.title
        holder.binding.issueDescription.text = issue.description
        holder.binding.issueLocation.text = issue.location
        holder.binding.issueStatus.text = issue.status
    }

    fun updateData(newData: List<Issue>) {
        issueList.clear()
        issueList.addAll(newData)
        notifyDataSetChanged()
    }
}
