package com.example.appwithfirebase

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.appwithfirebase.databinding.ActivityAddComplaintBinding
import com.example.appwithfirebase.models.Complaint
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore

class AddComplaintActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddComplaintBinding
    private lateinit var db: FirebaseFirestore

    private val categories = arrayOf("IT", "Library", "Transport", "Hostel", "Accounts", "Examination", "Cafeteria", "Administration")
    private val priorities = arrayOf("Low", "Medium", "High", "Urgent")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddComplaintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = FirebaseFirestore.getInstance()

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        setupSpinners()
        binding.btnSubmit.setOnClickListener { validateAndSubmit() }
    }

    private fun setupSpinners() {
        val catAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = catAdapter

        val prioAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = prioAdapter
    }

    private fun validateAndSubmit() {
        val name = binding.etStudentName.text.toString().trim()
        val rollNo = binding.etRollNumber.text.toString().trim()
        val title = binding.etComplaintTitle.text.toString().trim()
        val category = binding.spinnerCategory.selectedItem.toString()
        val priority = binding.spinnerPriority.selectedItem.toString()
        val description = binding.etDescription.text.toString().trim()

        if (name.isEmpty() || rollNo.isEmpty() || title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        // Create complaint object
        val complaintRef = db.collection("complaints").document()
        val complaint = Complaint(
            id = complaintRef.id,
            studentName = name,
            rollNumber = rollNo,
            title = title,
            category = category,
            priority = priority,
            description = description,
            status = "Pending",
            timestamp = Timestamp.now()
        )

        Log.d("Firestore", "Submitting complaint: ${complaint.id}")

        // SNAPPY UI: We trigger the write but don't wait for server confirmation.
        // Firestore handles local persistence and will sync in the background.
        complaintRef.set(complaint).addOnFailureListener { e ->
            Log.e("Firestore", "Background sync will retry. Immediate error: ${e.message}")
        }

        // Inform user and close screen immediately
        Toast.makeText(this, "✅ Complaint Submitted Successfully!", Toast.LENGTH_SHORT).show()
        finish()
    }
}
