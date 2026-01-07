package com.example.exam3

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class sign_in : AppCompatActivity() {

    private lateinit var btnLogIn: Button
    private lateinit var backArrow: ImageView
    private lateinit var email: EditText
    private lateinit var password: EditText

    private lateinit var tvSignupRedirect : TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_in)

        // Initialize UI
        btnLogIn = findViewById(R.id.btnLogIn)
        backArrow = findViewById(R.id.backArrow)
        email = findViewById(R.id.email)
        password = findViewById(R.id.password)
        tvSignupRedirect = findViewById(R.id.tvSignupRedirect)


        // Go back arrow
        backArrow.setOnClickListener {
            val intent = Intent(this, signin_or_signup::class.java)
            startActivity(intent)
        }

        // Login button click
        btnLogIn.setOnClickListener {
            validateInputs()
        }

        tvSignupRedirect.setOnClickListener {
            val intent = Intent(this, sign_up::class.java)
            startActivity(intent)
        }
    }

    private fun validateInputs() {
        val mail = email.text.toString().trim()
        val pass = password.text.toString().trim()

        when {
            mail.isEmpty() -> {
                email.error = "Email is required"
                email.requestFocus()
            }

            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() -> {
                email.error = "Please enter a valid email address"
                email.requestFocus()
            }

            pass.isEmpty() -> {
                password.error = "Password is required"
                password.requestFocus()
            }

            pass.length < 6 -> {
                password.error = "Password must be at least 6 characters"
                password.requestFocus()
            }

            else -> {
                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()

                // Save login data in SharedPreferences
                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                prefs.edit()
                    .putBoolean("isLoggedIn", true)
                    .putString("username", mail.substringBefore("@")) // example: username from email
                    .putString("email", mail) // save email
                    .apply()

                // Go to Home
                val intent = Intent(this, Home::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }


        }
    }
}
