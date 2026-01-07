package com.example.exam3

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class signin_or_signup : AppCompatActivity() {

    lateinit var btnSignUp: Button
    lateinit var btnLogIn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_signin_or_signup)

        btnSignUp = findViewById(/* id = */ R.id.btnSignUp)
        btnSignUp.setOnClickListener {
            val intent = Intent(this, sign_up::class.java)
            startActivity(intent)
        }

        btnLogIn = findViewById(/* id = */ R.id.btnLogIn)
        btnLogIn.setOnClickListener {
            val intent = Intent(this, sign_in::class.java)
            startActivity(intent)
        }
    }
}