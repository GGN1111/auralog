package com.example.moodjournalapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import android.view.View
import androidx.appcompat.app.AlertDialog

class MainActivity2 : AppCompatActivity() {

    private lateinit var moods: CollectionReference
    private var historyListener: ListenerRegistration? = null
    private lateinit var adapter: MoodHistoryAdapter
    private val moodList = mutableListOf<MoodEntry>()
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoHistory: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            finish()
            return
        }
        moods = moodsOf(user)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get references to views
        val lblNote: TextView = findViewById(R.id.lblNote)
        val btnLogAnother: Button = findViewById(R.id.btnLogAnother)
        val moodEmojiTextView: TextView = findViewById(R.id.textView7)
        val moodNameTextView: TextView = findViewById(R.id.textView15)
        recyclerView = findViewById(R.id.recyclerViewHistory)
        tvNoHistory = findViewById(R.id.tvNoHistory)

        // Get data from intent
        val moodName = intent.getStringExtra("MoodName") ?: "Unknown"
        val moodEmoji = intent.getStringExtra("MoodEmoji") ?: "😐"
        val note = intent.getStringExtra("Note") ?: "No note added"

        // Display the received data
        moodEmojiTextView.text = moodEmoji
        moodNameTextView.text = moodName
        moodNameTextView.setTextColor(getColor(android.R.color.black))
        lblNote.text = if (note.isEmpty()) "No note added" else note

        // Setup RecyclerView
        setupRecyclerView()

        // Load mood history
        loadMoodHistory()

        // Handle "Log Another Mood" button click
        btnLogAnother.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        historyListener?.remove()
        super.onDestroy()
    }

    private fun setupRecyclerView() {
        adapter = MoodHistoryAdapter(moodList) { mood ->
            showDeleteConfirmation(mood)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun loadMoodHistory() {
        historyListener = moods
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    Toast.makeText(this, "Error loading history: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                moodList.clear()

                snapshots?.documents?.forEach { document ->
                    val mood = MoodEntry(
                        id = document.id,
                        emoji = document.getString("emoji") ?: "",
                        mood = document.getString("mood") ?: "",
                        note = document.getString("note") ?: "",
                        timestamp = document.getTimestamp("timestamp")
                    )
                    moodList.add(mood)
                }

                adapter.notifyDataSetChanged()

                // Show/hide empty state
                if (moodList.isEmpty()) {
                    tvNoHistory.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    tvNoHistory.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            }
    }

    private fun showDeleteConfirmation(mood: MoodEntry) {
        AlertDialog.Builder(this)
            .setTitle("Delete Mood Entry")
            .setMessage("Are you sure you want to delete this ${mood.mood} mood entry?")
            .setPositiveButton("Delete") { dialog, _ ->
                deleteMoodFromFirebase(mood)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteMoodFromFirebase(mood: MoodEntry) {
        moods
            .document(mood.id)
            .delete()
            .addOnSuccessListener {
                // The snapshot listener in loadMoodHistory() updates the list
                Toast.makeText(this, "Mood deleted successfully", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error deleting mood: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}