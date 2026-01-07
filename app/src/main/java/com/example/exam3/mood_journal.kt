package com.example.exam3

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.*

class MoodActivity : AppCompatActivity() {

    private lateinit var spinnerMood: Spinner
    private lateinit var btnSave: Button
    private lateinit var llMoodHistory: LinearLayout
    private lateinit var bottomNavigation: BottomNavigationView
    private val sharedPrefFile = "mood_prefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mood_journal)

        // Initialize views
        spinnerMood = findViewById(R.id.spinnerMood)
        btnSave = findViewById(R.id.btnSaveMood)
        llMoodHistory = findViewById(R.id.llMoodHistory)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Set up spinner moods
        val moods = arrayOf("😀 Happy", "😐 Neutral", "😞 Sad", "😡 Angry", "😴 Tired")
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            moods
        ) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.BLACK) // selected text color
                return view
            }

            override fun getDropDownView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.setTextColor(Color.BLACK) // dropdown text color
                return view
            }
        }
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerMood.adapter = adapter

        // Load saved moods
        val sharedPref = getSharedPreferences(sharedPrefFile, Context.MODE_PRIVATE)
        val savedMoods = sharedPref.getString("moods", "")?.trim() ?: ""
        if (savedMoods.isNotEmpty()) {
            savedMoods.split("\n").filter { it.isNotBlank() }.reversed().forEach { addMoodCard(it) }
        }

        // Save mood
        btnSave.setOnClickListener {
            val selectedMood = spinnerMood.selectedItem.toString()
            val time = SimpleDateFormat("hh:mm a, dd MMM", Locale.getDefault()).format(Date())
            val newEntry = "$time - $selectedMood"

            val currentMoods = sharedPref.getString("moods", "")?.split("\n")?.filter { it.isNotBlank() } ?: listOf()
            val updatedMoods = (listOf(newEntry) + currentMoods).joinToString("\n")
            sharedPref.edit().putString("moods", updatedMoods).apply()

            addMoodCard(newEntry)
            Toast.makeText(this, "Mood saved!", Toast.LENGTH_SHORT).show()
        }

        // Bottom navigation
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, Home::class.java)); true }
                R.id.nav_habit_tracker -> { startActivity(Intent(this, HabitTrackerActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }

    private fun addMoodCard(moodText: String) {
        val card = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(0, 0, 0, 24) } // more space between cards
            radius = 24f // slightly bigger corner radius
            cardElevation = 10f // more elevation
            setCardBackgroundColor(resources.getColor(R.color.colorSecondary, null)) // secondary color
        }

        val tv = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(32, 32, 32, 32) } // more padding
            text = moodText
            textSize = 20f // bigger text
            setTextColor(Color.WHITE) // make text readable on secondary color
        }

        card.addView(tv)
        llMoodHistory.addView(card, 0) // newest on top
    }
}
