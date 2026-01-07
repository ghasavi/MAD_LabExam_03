package com.example.exam3

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class Home : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var btnMood: Button
    private lateinit var btnHydration: Button
    private lateinit var btnHabits: Button
    private lateinit var tvGreeting: TextView
    private lateinit var tvMessage: TextView
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        // Initialize UI
        progressBar = findViewById(R.id.habitProgressBar)
        progressText = findViewById(R.id.habitProgressText)
        btnMood = findViewById(R.id.btnMood)
        btnHydration = findViewById(R.id.btnHydration)
        btnHabits = findViewById(R.id.btnHabits)
        tvGreeting = findViewById(R.id.tvGreeting)
        tvMessage = findViewById(R.id.tvMessage)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Button navigation
        btnMood.setOnClickListener {
            startActivity(Intent(this, MoodActivity::class.java))
        }

        btnHydration.setOnClickListener {
            startActivity(Intent(this, HydrationActivity::class.java))
        }

        btnHabits.setOnClickListener {
            startActivity(Intent(this, HabitTrackerActivity::class.java))
        }

        // Bottom navigation
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true // Already on Home
                R.id.nav_mood_journal -> {
                    startActivity(Intent(this, MoodActivity::class.java))
                    true
                }
                R.id.nav_habit_tracker -> {
                    startActivity(Intent(this, HabitTrackerActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()

        // Load username from SharedPreferences
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val username = prefs.getString("username", "User")
        tvGreeting.text = "Hi, $username!"

        // Update dynamic message based on current hour
        val currentHour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val message = when (currentHour) {
            in 5..11 -> "Good Morning ☀️ Stay hydrated and start strong!"
            in 12..16 -> "Good Afternoon 🌸 Keep smiling and take a water break!"
            in 17..21 -> "Good Evening 🌙 Relax and reflect on your day!"
            else -> "Good Night 💫 Time to rest and recharge!"
        }
        tvMessage.text = message

        // Load habit progress
        val progressPrefs = getSharedPreferences("HabitPrefs", MODE_PRIVATE)
        val completedPercentage = progressPrefs.getInt("progress", 0)
        progressBar.progress = completedPercentage
        progressText.text = "$completedPercentage% completed"
    }
}
