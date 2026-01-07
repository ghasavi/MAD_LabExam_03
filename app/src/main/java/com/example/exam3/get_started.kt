package com.example.exam3

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class get_started : AppCompatActivity() {

    private lateinit var btnGetStarted: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Check if user is already logged in
        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("isLoggedIn", false)
        if (isLoggedIn) {
            // User already logged in → go to Home
            val intent = Intent(this, Home::class.java)
            startActivity(intent)
            finish()
            return
        }

        // Else show normal Get Started layout
        setContentView(R.layout.activity_get_started)

        // Initialize button
        btnGetStarted = findViewById(R.id.btnGetStarted)
        btnGetStarted.setOnClickListener {
            val intent = Intent(this, signin_or_signup::class.java)
            startActivity(intent)
        }
    }
}
