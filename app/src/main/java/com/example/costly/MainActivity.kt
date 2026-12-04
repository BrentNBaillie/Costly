// MainActivity.kt
package com.example.costly

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.search_activities.SearchItemActivity
import com.example.costly.search_activities.SearchItemNameActivity
import com.example.costly.search_activities.SearchLocationActivity
import com.example.costly.search_activities.SearchStoreActivity

class MainActivity : AppCompatActivity() {

    private lateinit var db: CostlyContext
    private lateinit var favoritesContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main_activity)

        db = CostlyContext(this)
        favoritesContainer = findViewById(R.id.favoriteListsContainer)

        findViewById<Button>(R.id.addItemButton).setOnClickListener {
            startActivity(Intent(this, SearchItemActivity::class.java))
        }

        findViewById<Button>(R.id.listsButton).setOnClickListener {
            startActivity(Intent(this, ListsActivity::class.java))
        }

        findViewById<Button>(R.id.itemNamesButton).setOnClickListener {
            startActivity(Intent(this, SearchItemNameActivity::class.java))
        }

        findViewById<Button>(R.id.storesButton).setOnClickListener {
            startActivity(Intent(this, SearchStoreActivity::class.java))
        }

        findViewById<Button>(R.id.locationsButton).setOnClickListener {
            startActivity(Intent(this, SearchLocationActivity::class.java))
        }

        renderFavoriteLists()
    }

    override fun onResume() {
        super.onResume()
        renderFavoriteLists()
    }

    private fun renderFavoriteLists() {
        favoritesContainer.removeAllViews()
        val favorites = db.getFavoriteLists()

        if (favorites.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "No favourite lists yet"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                setTextColor(0xFF475569.toInt())
                setPadding(8, 18, 8, 18)
            }
            favoritesContainer.addView(emptyView)
            return
        }

        for (entry in favorites) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(0xFFFFFFFF.toInt())
                setPadding(24, 30, 24, 30)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 16
                }
                setOnClickListener {
                    val intent = Intent(this@MainActivity, ListDetailActivity::class.java).apply {
                        putExtra(ListDetailActivity.EXTRA_LIST_ID, entry.id)
                        putExtra(ListDetailActivity.EXTRA_LIST_NAME, entry.name)
                    }
                    startActivity(intent)
                }
            }

            val title = TextView(this).apply {
                text = entry.name
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(0xFF0F172A.toInt())
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            val count = TextView(this).apply {
                text = "${entry.itemCount} items"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                setTextColor(0xFF334155.toInt())
            }

            card.addView(title)
            card.addView(count)
            favoritesContainer.addView(card)
        }
    }
}