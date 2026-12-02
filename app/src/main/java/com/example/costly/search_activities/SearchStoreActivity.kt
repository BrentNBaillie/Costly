package com.example.costly.search_activities

import android.app.AlertDialog
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.CostlyContext
import com.example.costly.R
import kotlin.math.max
import kotlin.math.min

class SearchStoreActivity : AppCompatActivity() {

    private lateinit var db: CostlyContext
    private lateinit var searchInput: EditText
    private lateinit var resultsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.search_store_activity)

        db = CostlyContext(this)
        searchInput = findViewById(R.id.searchStoreInput)
        resultsContainer = findViewById(R.id.searchStoreResultsContainer)

        renderResults("")

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderResults(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun renderResults(query: String) {
        resultsContainer.removeAllViews()
        val trimmed = query.trim().lowercase()

        val stores = try {
            db.getAllStoreNames()
        } catch (_: Exception) {
            Toast.makeText(this, "Database schema mismatch. Reinstall app or bump DB_VERSION.", Toast.LENGTH_LONG).show()
            emptyList()
        }

        val matches = mutableListOf<Pair<Int, Pair<String, String>>>()
        for (entry in stores) {
            val score = bestFuzzyScore(trimmed, listOf(entry.second))
            if (score != null) {
                matches.add(score to entry)
            }
        }

        val rows = matches.sortedBy { it.first }.map { it.second }

        val buttonWidth = (92 * resources.displayMetrics.density).toInt()
        val buttonHeight = (44 * resources.displayMetrics.density).toInt()
        val gap = (10 * resources.displayMetrics.density).toInt()
        val radius = 6 * resources.displayMetrics.density

        for (entry in rows) {
            val rowContainer = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(0xFFFFFFFF.toInt())
                setPadding(32, 24, 24, 24)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.bottomMargin = 20
                layoutParams = params
            }

            val label = TextView(this).apply {
                text = entry.second
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setTextColor(0xFF193047.toInt())
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginEnd = 16
                }
            }

            val editDrawable = GradientDrawable().apply {
                setColor(0xFFD9D9D9.toInt())
                cornerRadius = radius
            }

            val deleteDrawable = GradientDrawable().apply {
                setColor(0xFFD32F2F.toInt())
                cornerRadius = radius
            }

            val editButton = Button(this).apply {
                text = "Edit"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                setTextColor(0xFF193047.toInt())
                background = editDrawable
                minimumWidth = 0
                minWidth = 0
                minimumHeight = 0
                minHeight = 0
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(buttonWidth, buttonHeight).apply {
                    marginEnd = gap
                }
                setOnClickListener { showEditDialog(entry.first, entry.second) }
            }

            val deleteButton = Button(this).apply {
                text = "Delete"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                setTextColor(0xFFFFFFFF.toInt())
                background = deleteDrawable
                minimumWidth = 0
                minWidth = 0
                minimumHeight = 0
                minHeight = 0
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(buttonWidth, buttonHeight)
                setOnClickListener { showDeleteDialog(entry.first, entry.second) }
            }

            rowContainer.addView(label)
            rowContainer.addView(editButton)
            rowContainer.addView(deleteButton)
            resultsContainer.addView(rowContainer)
        }
    }

    private fun showEditDialog(id: String, currentStore: String) {
        val input = EditText(this).apply {
            setText(currentStore)
            setSelection(currentStore.length)
        }

        AlertDialog.Builder(this)
            .setTitle("Edit Store")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val updated = input.text.toString().trim()
                if (updated.isEmpty()) {
                    Toast.makeText(this, "Enter a store name", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                try {
                    db.updateStoreName(id, updated)
                    Toast.makeText(this, "Store updated", Toast.LENGTH_SHORT).show()
                    renderResults(searchInput.text.toString())
                } catch (_: Exception) {
                    Toast.makeText(this, "Store name already exists", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteDialog(id: String, store: String) {
        AlertDialog.Builder(this)
            .setTitle("Delete Store")
            .setMessage("Delete '$store'?")
            .setPositiveButton("Confirm") { _, _ ->
                try {
                    db.deleteStoreName(id)
                    Toast.makeText(this, "Store deleted", Toast.LENGTH_SHORT).show()
                    renderResults(searchInput.text.toString())
                } catch (_: Exception) {
                    Toast.makeText(this, "Cannot delete store in use by an item", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun bestFuzzyScore(query: String, candidates: List<String>): Int? {
        if (query.isEmpty()) return 0
        var best: Int? = null
        val tokens = query.split(Regex("\\s+")).filter { it.isNotEmpty() }

        for (candidate in candidates) {
            val target = candidate.lowercase()
            if (target.isEmpty()) continue

            var totalScore = 0
            var allMatched = true

            for (token in tokens) {
                val tokenScore = matchToken(token, target)
                if (tokenScore == null) {
                    allMatched = false
                    break
                }
                totalScore += tokenScore
            }

            if (allMatched && (best == null || totalScore < best)) {
                best = totalScore
            }
        }
        return best
    }

    private fun matchToken(token: String, target: String): Int? {
        val substringIndex = target.indexOf(token)
        if (substringIndex >= 0) {
            return substringIndex
        }

        var tIdx = 0
        var qIdx = 0
        var gaps = 0
        while (tIdx < target.length && qIdx < token.length) {
            if (target[tIdx] == token[qIdx]) {
                qIdx++
            } else if (qIdx > 0) {
                gaps++
            }
            tIdx++
        }
        if (qIdx == token.length) {
            return 100 + gaps
        }

        val maxDistance = max(1, token.length / 3)
        val words = target.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
        for (word in words) {
            val prefix = word.take(min(word.length, token.length + maxDistance))
            val dist = levenshtein(token, prefix)
            if (dist <= maxDistance) {
                return 200 + dist
            }
        }
        return null
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = min(min(dp[j] + 1, dp[j - 1] + 1), prev + cost)
                prev = temp
            }
        }
        return dp[b.length]
    }
}