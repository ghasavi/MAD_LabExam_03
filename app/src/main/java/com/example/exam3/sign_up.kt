package com.example.exam3

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class sign_up : AppCompatActivity() {

    private lateinit var btnSignUp: Button
    private lateinit var backArrow: ImageView
    private lateinit var username: EditText
    private lateinit var email: EditText
    private lateinit var password: EditText
    private lateinit var tvLoginRedirect: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up)

        // Initialize all views
        btnSignUp = findViewById(R.id.btnSignUp)
        backArrow = findViewById(R.id.backArrow)
        username = findViewById(R.id.username)
        email = findViewById(R.id.email)
        password = findViewById(R.id.password)
        tvLoginRedirect = findViewById(R.id.tvLoginRedirect)

        // Back arrow → go to sign-in or sign-up choice screen
        backArrow.setOnClickListener {
            val intent = Intent(this, signin_or_signup::class.java)
            startActivity(intent)
            finish()
        }

        // Already have account → redirect to Sign In
        tvLoginRedirect.setOnClickListener {
            val intent = Intent(this, sign_in::class.java)
            startActivity(intent)
            finish()
        }

        // Sign Up Button
        btnSignUp.setOnClickListener {
            validateInputs()
        }
    }

    // Validate inputs before proceeding
    private fun validateInputs() {
        val user = username.text.toString().trim()
        val mail = email.text.toString().trim()
        val pass = password.text.toString().trim()

        when {
            user.isEmpty() -> {
                username.error = "Username is required"
                username.requestFocus()
            }

            mail.isEmpty() -> {
                email.error = "Email is required"
                email.requestFocus()
            }

            !Patterns.EMAIL_ADDRESS.matcher(mail).matches() -> {
                email.error = "Enter a valid email address"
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
                // Save user info locally
                val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)
                val editor = prefs.edit()
                editor.putString("username", user)
                editor.putString("email", mail)
                editor.apply()

                Toast.makeText(this, "Sign-up successful! Please log in.", Toast.LENGTH_SHORT).show()

                // Redirect to sign-in page
                val intent = Intent(this, sign_in::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
        }
    }
}
