package com.example.moodjournalapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.EditText
import androidx.cardview.widget.CardView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue

class MainActivity : AppCompatActivity() {

    private var selectedMood: String = ""
    private var selectedMoodEmoji: String = ""
    private var selectedMoodIndex: Int = -1
    private var selectedCard: CardView? = null
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (auth.currentUser == null) {
            openLogin()
            return
        }
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnLogMood: Button = findViewById(R.id.btnLogMood)
        findViewById<Button>(R.id.btnSignOut).setOnClickListener {
            auth.signOut()
            openLogin()
        }
        val noteInput: EditText = findViewById(R.id.noteInp)

        // Get all mood card views
        val cardVerySad: CardView = findViewById(R.id.cardVerySad)
        val cardSad: CardView = findViewById(R.id.cardSad)
        val cardNeutral: CardView = findViewById(R.id.cardNeutral)
        val cardHappy: CardView = findViewById(R.id.cardHappy)
        val cardVeryHappy: CardView = findViewById(R.id.cardVeryHappy)

        // Create list of all cards for easier management
        val moodCards = listOf(cardVerySad, cardSad, cardNeutral, cardHappy, cardVeryHappy)

        // Set click listeners for each mood card
        cardVerySad.setOnClickListener {
            selectMood("Very Sad", "😢", 1, moodCards, 0)
        }

        cardSad.setOnClickListener {
            selectMood("Sad", "😔", 2, moodCards, 1)
        }

        cardNeutral.setOnClickListener {
            selectMood("Neutral", "😐", 3, moodCards, 2)
        }

        cardHappy.setOnClickListener {
            selectMood("Happy", "😊", 4, moodCards, 3)
        }

        cardVeryHappy.setOnClickListener {
            selectMood("Very Happy", "😄", 5, moodCards, 4)
        }

        // Handle Log Mood button click
        btnLogMood.setOnClickListener {
            if (selectedMood.isEmpty()) {
                Toast.makeText(this, "Please select a mood first", Toast.LENGTH_SHORT).show()
            } else {
                saveMoodToFirebase(noteInput.text.toString())
            }
        }
    }

    private fun openLogin() {
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private fun selectMood(mood: String, emoji: String, index: Int, allCards: List<CardView>, cardPosition: Int) {
        selectedMood = mood
        selectedMoodEmoji = emoji
        selectedMoodIndex = index

        // Reset all card backgrounds to white
        allCards.forEach { card ->
            card.setCardBackgroundColor(getColor(android.R.color.white))
        }

        // Highlight selected card with a different color
        selectedCard = allCards[cardPosition]
        selectedCard?.setCardBackgroundColor(getColor(android.R.color.holo_green_dark))

        // Show toast to confirm selection
        Toast.makeText(this, "Selected: $mood", Toast.LENGTH_SHORT).show()
    }

    private fun saveMoodToFirebase(note: String) {
        val user = auth.currentUser ?: return openLogin()
        val moodData = hashMapOf(
            "emoji" to selectedMoodEmoji,
            "mood" to selectedMood,
            "note" to if (note.isEmpty()) "No note added" else note,
            "timestamp" to FieldValue.serverTimestamp()
        )

        moodsOf(user)
            .add(moodData)
            .addOnSuccessListener { documentReference ->
                Toast.makeText(this, "Mood logged successfully!", Toast.LENGTH_SHORT).show()

                // Navigate to MainActivity2
                val intent = Intent(this, MainActivity2::class.java)
                intent.putExtra("MoodName", selectedMood)
                intent.putExtra("MoodEmoji", selectedMoodEmoji)
                intent.putExtra("MoodIndex", selectedMoodIndex)
                intent.putExtra("Note", if (note.isEmpty()) "No note added" else note)
                startActivity(intent)

                // Reset selection
                selectedMood = ""
                selectedMoodEmoji = ""
                selectedMoodIndex = -1
                selectedCard?.setCardBackgroundColor(getColor(android.R.color.white))
                selectedCard = null
                findViewById<EditText>(R.id.noteInp).text.clear()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error logging mood: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}