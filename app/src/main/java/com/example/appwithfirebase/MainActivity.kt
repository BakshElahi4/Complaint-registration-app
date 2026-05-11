package com.example.appwithfirebase

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.appwithfirebase.adapters.ComplaintAdapter
import com.example.appwithfirebase.databinding.ActivityMainBinding
import com.example.appwithfirebase.models.Complaint
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ComplaintAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // FIX: Initialize Firestore after Firebase app is ready
        db = FirebaseFirestore.getInstance()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)

        setupRecyclerView()

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, AddComplaintActivity::class.java))
        }

        fetchComplaints()
    }

    private fun setupRecyclerView() {
        adapter = ComplaintAdapter(emptyList()) { complaint ->
            val intent = Intent(this, ComplaintDetailActivity::class.java).apply {
                putExtra("complaint_id", complaint.id)
            }
            startActivity(intent)
        }
        binding.rvComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvComplaints.adapter = adapter
    }

    private fun fetchComplaints() {
        db.collection("complaints")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val complaints = snapshot.toObjects(Complaint::class.java)
                    adapter.updateData(complaints)

                    // Update stats
                    binding.tvTotalCount.text = complaints.size.toString()
                    binding.tvPendingCount.text = complaints.count { it.status == "Pending" }.toString()
                    binding.tvResolvedCount.text = complaints.count { it.status == "Resolved" }.toString()

                    if (complaints.isEmpty()) {
                        binding.layoutEmpty.visibility = View.VISIBLE
                        binding.rvComplaints.visibility = View.GONE
                    } else {
                        binding.layoutEmpty.visibility = View.GONE
                        binding.rvComplaints.visibility = View.VISIBLE
                    }
                }
            }
    }
}
