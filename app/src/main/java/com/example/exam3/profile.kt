package com.example.exam3

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var btnEditProfile: ImageButton
    private lateinit var txtUsername: TextView
    private lateinit var txtEmail: TextView

    private lateinit var btnMoodHistory: TextView
    private lateinit var btnHabitList: TextView
    private lateinit var btnLogout: Button
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Initialize Views
        imgProfile = findViewById(R.id.imgProfile)
        btnEditProfile = findViewById(R.id.btnEditProfile)
        txtUsername = findViewById(R.id.txtUsername)
        txtEmail = findViewById(R.id.txtEmail)
        btnMoodHistory = findViewById(R.id.btnMoodHistory)
        btnHabitList = findViewById(R.id.btnHabitList)
        btnLogout = findViewById(R.id.btnLogout)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Load saved username and email
        loadUserData()

        // Edit Profile
        btnEditProfile.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }


        // Mood History
        btnMoodHistory.setOnClickListener {
            startActivity(Intent(this, MoodActivity::class.java))
        }

        //  Habit List
        btnHabitList.setOnClickListener {
            startActivity(Intent(this, HabitTrackerActivity::class.java))
        }

        //  Logout Confirmation
        btnLogout.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Logout")
            builder.setMessage("Are you sure you want to logout?")
            builder.setPositiveButton("Yes") { _, _ ->
                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                prefs.edit().clear().apply()

                val intent = Intent(this, sign_in::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            builder.setNegativeButton("Cancel", null)
            builder.show()
        }

        //  Bottom navigation
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, Home::class.java))
                    true
                }
                R.id.nav_mood_journal -> {
                    startActivity(Intent(this, MoodActivity::class.java))
                    true
                }
                R.id.nav_habit_tracker -> {
                    startActivity(Intent(this, HabitTrackerActivity::class.java))
                    true
                }
                R.id.nav_profile -> true // Already here
                else -> false
            }
        }
    }

    // Refresh user data whenever returning to this screen
    override fun onResume() {
        super.onResume()
        loadUserData()
    }

    // Load username, email, and profile image from SharedPreferences
    private fun loadUserData() {
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val username = prefs.getString("username", null)
        val email = prefs.getString("email", null)
        val imageUri = prefs.getString("profileImageUri", null)

        // Updated: only use default values if data is not saved
        txtUsername.text = username ?: "New User"
        txtEmail.text = email ?: "No email provided"

        if (imageUri != null) {
            imgProfile.setImageURI(Uri.parse(imageUri))
        } else {
            // Optional: use a better default placeholder image
            imgProfile.setImageResource(R.drawable.curtain_bangs_curly_hair__styling_tips___ideas)
        }
    }
}
