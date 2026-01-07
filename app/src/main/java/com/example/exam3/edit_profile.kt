package com.example.exam3

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class EditProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var backArrow: ImageView

    private lateinit var btnSelectImage: ImageButton
    private lateinit var etUsername: EditText
    private lateinit var btnSave: Button

    private var selectedImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        // Initialize UI
        imgProfile = findViewById(R.id.imgProfile)
        btnSelectImage = findViewById(R.id.btnChangePhoto)
        backArrow = findViewById(R.id.backArrow)
        etUsername = findViewById(R.id.etUsername)
        btnSave = findViewById(R.id.btnSave)

        val prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE)

        // Load saved data
        val currentUsername = prefs.getString("username", "")
        val imageUriString = prefs.getString("profileImageUri", null)
        etUsername.setText(currentUsername)

        if (imageUriString != null) {
            val uri = Uri.parse(imageUriString)
            imgProfile.setImageURI(uri)
            selectedImageUri = uri
        }

        // Image picker launcher (modern way)
        val pickImageLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                selectedImageUri = result.data?.data
                imgProfile.setImageURI(selectedImageUri)
            }
        }

        // Back arrow click → go back to sign in / sign up screen
        backArrow.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            startActivity(intent)
        }

        // Select image from gallery
        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        // Save updated profile
        btnSave.setOnClickListener {
            val newUsername = etUsername.text.toString().trim()

            if (newUsername.isEmpty()) {
                Toast.makeText(this, "Please enter a username", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            with(prefs.edit()) {
                putString("username", newUsername)
                if (selectedImageUri != null) {
                    putString("profileImageUri", selectedImageUri.toString())
                }
                apply()
            }

            Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()

            // Go back to ProfileActivity
            val intent = Intent(this, ProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }
}
