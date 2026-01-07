package com.example.exam3

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.util.*

class HydrationActivity : AppCompatActivity() {

    private lateinit var etInterval: EditText
    private lateinit var btnSetInterval: Button
    private lateinit var btnSetTime: Button
    private lateinit var btnCancelInterval: Button
    private lateinit var btnCancelTime: Button
    private lateinit var tvIntervalSelected: TextView
    private lateinit var tvTimeSelected: TextView
    private lateinit var alarmManager: AlarmManager
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hydration_reminder_settings)

        // Initialize Views
        etInterval = findViewById(R.id.etInterval)
        btnSetInterval = findViewById(R.id.btnSetReminder)
        btnSetTime = findViewById(R.id.btnSetTime)
        btnCancelInterval = findViewById(R.id.btnCancelInterval)
        btnCancelTime = findViewById(R.id.btnCancelTime)
        tvIntervalSelected = findViewById(R.id.tvIntervalSelected)
        tvTimeSelected = findViewById(R.id.tvTimeSelected)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Request notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        // Interval Reminder
        btnSetInterval.setOnClickListener {
            val minutes = etInterval.text.toString().toIntOrNull()
            if (minutes == null || minutes <= 0) {
                Toast.makeText(this, "Enter a valid interval!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intervalMillis = minutes * 60 * 1000L
            val intent = Intent(this, HydrationReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            scheduleNextAlarm(intervalMillis, pendingIntent)
            tvIntervalSelected.text = "Every $minutes minutes"
            Toast.makeText(this, "Reminder set every $minutes min", Toast.LENGTH_SHORT).show()
        }

        // Exact Time Reminder
        btnSetTime.setOnClickListener {
            val calendar = Calendar.getInstance()
            val timePicker = TimePickerDialog(
                this,
                { _: TimePicker, hourOfDay: Int, minute: Int ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)

                    if (calendar.timeInMillis < System.currentTimeMillis()) {
                        calendar.add(Calendar.DAY_OF_YEAR, 1)
                    }

                    val triggerMillis = calendar.timeInMillis - System.currentTimeMillis()
                    val intent = Intent(this, HydrationReceiver::class.java)
                    val pendingIntent = PendingIntent.getBroadcast(
                        this,
                        1, // Different request code for exact time
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )

                    scheduleNextAlarm(triggerMillis, pendingIntent)
                    tvTimeSelected.text = "Set for %02d:%02d".format(hourOfDay, minute)
                    Toast.makeText(
                        this,
                        "Reminder set for %02d:%02d".format(hourOfDay, minute),
                        Toast.LENGTH_SHORT
                    ).show()
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            )
            timePicker.show()
        }

        // Cancel Interval Reminder
        btnCancelInterval.setOnClickListener {
            cancelPendingAlarm(0) // Interval alarm
            tvIntervalSelected.text = ""
            Toast.makeText(this, "Interval reminder cancelled", Toast.LENGTH_SHORT).show()
        }

        // Cancel Exact Time Reminder
        btnCancelTime.setOnClickListener {
            cancelPendingAlarm(1) // Exact time alarm
            tvTimeSelected.text = ""
            Toast.makeText(this, "Exact time reminder cancelled", Toast.LENGTH_SHORT).show()
        }

        // Bottom Navigation
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> { startActivity(Intent(this, Home::class.java)); true }
                R.id.nav_mood_journal -> { startActivity(Intent(this, MoodActivity::class.java)); true }
                R.id.nav_habit_tracker -> { startActivity(Intent(this, HabitTrackerActivity::class.java)); true }
                R.id.nav_profile -> { startActivity(Intent(this, ProfileActivity::class.java)); true }
                else -> false
            }
        }
    }

    // Schedule Alarm
    private fun scheduleNextAlarm(intervalMillis: Long, pendingIntent: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            startActivity(Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            return
        }

        val triggerTime = System.currentTimeMillis() + intervalMillis
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            Toast.makeText(
                this,
                "Cannot schedule exact alarms. Enable permission in Settings.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // Cancel Alarm
    private fun cancelPendingAlarm(requestCode: Int) {
        val intent = Intent(this, HydrationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
