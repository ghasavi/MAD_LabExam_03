package com.example.exam3

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.ImageView

class MainActivity : AppCompatActivity() {

    private lateinit var logomain: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Check if user is already logged in
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("isLoggedIn", false)

        if (isLoggedIn) {
            // User already logged in → go to Home directly
            val intent = Intent(this, Home::class.java)
            startActivity(intent)
            finish() // Close MainActivity
            return
        }

        // If first time or logged out → show MainActivity layout
        logomain = findViewById(R.id.logomain)
        logomain.setOnClickListener {
            val intent = Intent(this, on_boarding_screen_01::class.java)
            startActivity(intent)
        }
    }
}
