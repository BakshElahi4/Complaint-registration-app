package com.example.appwithfirebase

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.appwithfirebase.R
import com.example.appwithfirebase.databinding.ActivityComplaintDetailBinding
import com.example.appwithfirebase.models.Complaint
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class ComplaintDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintDetailBinding
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // FIX: Initialize Firestore lazily
        db = FirebaseFirestore.getInstance()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        val complaintId = intent.getStringExtra("complaint_id") ?: run {
            finish()
            return
        }

        fetchComplaintDetails(complaintId)

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun fetchComplaintDetails(id: String) {
        db.collection("complaints").document(id).get()
            .addOnSuccessListener { document ->
                val complaint = document.toObject(Complaint::class.java)
                complaint?.let { displayDetails(it) }
            }
    }

    private fun displayDetails(complaint: Complaint) {
        binding.apply {
            tvDetailTitle.text = complaint.title
            tvDetailStudentName.text = complaint.studentName
            tvDetailRollNumber.text = complaint.rollNumber
            tvDetailCategory.text = complaint.category
            tvDetailPriority.text = complaint.priority
            tvDetailDescription.text = complaint.description

            // Status with color
            tvDetailStatus.text = "● ${complaint.status}"
            val statusColor = when (complaint.status) {
                "Pending" -> getColor(R.color.status_pending)
                "In Progress" -> getColor(R.color.status_in_progress)
                "Resolved" -> getColor(R.color.status_resolved)
                else -> getColor(R.color.text_secondary)
            }
            tvDetailStatus.setTextColor(statusColor)

            // Priority badge
            val bgRes = when (complaint.priority) {
                "Low" -> R.drawable.bg_priority_low
                "Medium" -> R.drawable.bg_priority_medium
                "High" -> R.drawable.bg_priority_high
                "Urgent" -> R.drawable.bg_priority_urgent
                else -> R.drawable.bg_priority_low
            }
            tvDetailPriority.setBackgroundResource(bgRes)

            // Date
            complaint.timestamp?.let {
                val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                tvDetailDate.text = sdf.format(it.toDate())
            }
        }
    }
}
