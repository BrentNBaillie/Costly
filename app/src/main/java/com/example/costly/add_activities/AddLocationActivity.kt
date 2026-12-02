package com.example.costly.add_activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.CostlyContext
import com.example.costly.R

class AddLocationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_location_activity)

        val db = CostlyContext(this)
        val input = findViewById<EditText>(R.id.locationInput)
        val saveButton = findViewById<Button>(R.id.saveLocationButton)

        saveButton.setOnClickListener {
            val name = input.text.toString().trim()
            if (name.isEmpty()) {
                input.error = "Enter a location"
                return@setOnClickListener
            }

            try {
                db.insertLocation(name)
                Toast.makeText(this, "Location saved", Toast.LENGTH_SHORT).show()
                finish()
            } catch (_: Exception) {
                input.error = "Location already exists"
            }
        }
    }
}