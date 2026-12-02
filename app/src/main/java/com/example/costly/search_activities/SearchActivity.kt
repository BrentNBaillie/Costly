package com.example.costly.search_activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.R

class SearchActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.search_activity)

        findViewById<Button>(R.id.searchItemButton).setOnClickListener {
            startActivity(Intent(this, SearchItemActivity::class.java))
        }

        findViewById<Button>(R.id.searchItemNameButton).setOnClickListener {
            startActivity(Intent(this, SearchItemNameActivity::class.java))
        }

        findViewById<Button>(R.id.searchLocationButton).setOnClickListener {
            startActivity(Intent(this, SearchLocationActivity::class.java))
        }

        findViewById<Button>(R.id.searchStoreButton).setOnClickListener {
            startActivity(Intent(this, SearchStoreActivity::class.java))
        }
    }
}