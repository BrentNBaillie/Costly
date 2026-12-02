package com.example.costly.add_activities

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.CostlyContext
import com.example.costly.R

class AddItemNameActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_item_name_activity)

        val db = CostlyContext(this)
        val input = findViewById<EditText>(R.id.itemNameFieldInput)
        val saveButton = findViewById<Button>(R.id.saveItemNameButton)

        saveButton.setOnClickListener {
            val name = input.text.toString().trim()
            if (name.isEmpty()) {
                input.error = "Enter an item name"
                return@setOnClickListener
            }

            try {
                db.insertItemName(name)
                Toast.makeText(this, "Item name saved", Toast.LENGTH_SHORT).show()
                finish()
            } catch (_: Exception) {
                input.error = "Item name already exists"
            }
        }
    }
}