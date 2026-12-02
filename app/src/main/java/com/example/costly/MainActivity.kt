package com.example.costly

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.add_activities.AddActivity
import com.example.costly.search_activities.SearchActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)

        findViewById<Button>(R.id.addButton).setOnClickListener {
            startActivity(Intent(this, AddActivity::class.java))
        }

        findViewById<Button>(R.id.searchButton).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        findViewById<Button>(R.id.listsButton).setOnClickListener {
            startActivity(Intent(this, ListsActivity::class.java))
        }
    }
}