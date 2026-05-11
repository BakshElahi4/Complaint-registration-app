package com.example.appwithfirebase.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.appwithfirebase.R
import com.example.appwithfirebase.databinding.ItemComplaintBinding
import com.example.appwithfirebase.models.Complaint
import java.text.SimpleDateFormat
import java.util.Locale

class ComplaintAdapter(
    private var complaints: List<Complaint>,
    private val onItemClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    inner class ComplaintViewHolder(private val binding: ItemComplaintBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(complaint: Complaint) {
            binding.tvTitle.text = complaint.title
            binding.tvStudentName.text = "👤 ${complaint.studentName}"
            binding.tvRollNumber.text = "Roll: ${complaint.rollNumber}"
            binding.tvCategory.text = "📂 ${complaint.category}"
            binding.tvPriority.text = complaint.priority

            // Priority badge background
            val bgRes = when (complaint.priority) {
                "Low" -> R.drawable.bg_priority_low
                "Medium" -> R.drawable.bg_priority_medium
                "High" -> R.drawable.bg_priority_high
                "Urgent" -> R.drawable.bg_priority_urgent
                else -> R.drawable.bg_priority_low
            }
            binding.tvPriority.setBackgroundResource(bgRes)

            // Status with color dot
            binding.tvStatus.text = "● ${complaint.status}"
            val statusColor = when (complaint.status) {
                "Pending" -> binding.root.context.getColor(R.color.priority_urgent)
                "In Progress" -> binding.root.context.getColor(R.color.priority_medium)
                "Resolved" -> binding.root.context.getColor(R.color.status_resolved)
                else -> binding.root.context.getColor(R.color.text_secondary)
            }
            binding.tvStatus.setTextColor(statusColor)

            // Date
            complaint.timestamp?.let {
                val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                binding.tvDate.text = "🕐 ${sdf.format(it.toDate())}"
            } ?: run {
                binding.tvDate.text = ""
            }

            binding.root.setOnClickListener { onItemClick(complaint) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val binding = ItemComplaintBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ComplaintViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        holder.bind(complaints[position])
    }

    override fun getItemCount(): Int = complaints.size

    fun updateData(newComplaints: List<Complaint>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = complaints.size
            override fun getNewListSize() = newComplaints.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                complaints[oldPos].id == newComplaints[newPos].id
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                complaints[oldPos] == newComplaints[newPos]
        }
        val result = DiffUtil.calculateDiff(diffCallback)
        this.complaints = newComplaints
        result.dispatchUpdatesTo(this)
    }
}
