package com.example.exam3

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.exam3.adapters.HabitAdapter
import com.example.exam3.models.Habit
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitTrackerActivity : AppCompatActivity() {

    private lateinit var progressHabits: ProgressBar
    private lateinit var tvCompletion: TextView
    private lateinit var rvHabits: RecyclerView
    private lateinit var btnAddHabit: Button
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var prefs: SharedPreferences

    private val habits = mutableListOf<Habit>()
    private lateinit var adapter: HabitAdapter
    private val gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_habit_tracker)

        prefs = getSharedPreferences("HabitPrefs", MODE_PRIVATE)

        // Only apply system bars insets to content container, not navbar
        val contentContainer = findViewById<ConstraintLayout>(R.id.contentContainer)
        ViewCompat.setOnApplyWindowInsetsListener(contentContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }


        // Initialize views
        progressHabits = findViewById(R.id.progressHabits)
        tvCompletion = findViewById(R.id.tvCompletion)
        rvHabits = findViewById(R.id.rvHabits)
        btnAddHabit = findViewById(R.id.btnAddHabit)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        // Load habits
        loadHabits()

        adapter = HabitAdapter(
            habits,
            onDelete = { position ->
                habits.removeAt(position)
                adapter.notifyItemRemoved(position)
                saveHabits()
                updateProgress()
            },
            onCheckChanged = {
                saveHabits()
                updateProgress()
            },
            onEdit = { position ->
                showEditHabitDialog(position)
            }
        )

        rvHabits.layoutManager = LinearLayoutManager(this)
        rvHabits.adapter = adapter

        btnAddHabit.setOnClickListener {
            showAddHabitDialog()
        }

        updateProgress()

        // Bottom navigation listener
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
                R.id.nav_habit_tracker -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun showAddHabitDialog() {
        val input = EditText(this)
        AlertDialog.Builder(this)
            .setTitle("Add Habit")
            .setView(input)
            .setPositiveButton("Add") { _, _ ->
                val habitName = input.text.toString().trim()
                if (habitName.isNotEmpty()) {
                    habits.add(Habit(habitName))
                    adapter.notifyItemInserted(habits.size - 1)
                    saveHabits()
                    updateProgress()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateProgress() {
        if (habits.isEmpty()) {
            progressHabits.progress = 0
            tvCompletion.text = "0% completed"
            prefs.edit().putInt("progress", 0).apply()
            return
        }
        val completed = habits.count { it.isCompleted }
        val percentage = (completed * 100) / habits.size
        progressHabits.progress = percentage
        tvCompletion.text = "$percentage% completed"
        prefs.edit().putInt("progress", percentage).apply()
    }

    private fun saveHabits() {
        val json = gson.toJson(habits)
        prefs.edit().putString("habitList", json).apply()
    }

    private fun loadHabits() {
        val json = prefs.getString("habitList", null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Habit>>() {}.type
            val savedHabits: MutableList<Habit> = gson.fromJson(json, type)
            habits.clear()
            habits.addAll(savedHabits)
        }
    }

    private fun showEditHabitDialog(position: Int) {
        val habit = habits[position]
        val input = EditText(this)
        input.setText(habit.name)
        AlertDialog.Builder(this)
            .setTitle("Edit Habit")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    habits[position].name = newName
                    adapter.notifyItemChanged(position)
                    saveHabits()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
