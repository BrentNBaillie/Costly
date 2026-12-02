package com.example.costly.add_activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.R

class AddActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_activity)

        findViewById<Button>(R.id.addItemButton).setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }

        findViewById<Button>(R.id.addItemNameButton).setOnClickListener {
            startActivity(Intent(this, AddItemNameActivity::class.java))
        }

        findViewById<Button>(R.id.addLocationButton).setOnClickListener {
            startActivity(Intent(this, AddLocationActivity::class.java))
        }

        findViewById<Button>(R.id.addStoreNameButton).setOnClickListener {
            startActivity(Intent(this, AddStoreActivity::class.java))
        }
    }
}