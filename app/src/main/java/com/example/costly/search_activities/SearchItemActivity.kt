package com.example.costly.search_activities

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.ActionListRow
import com.example.costly.CostlyContext
import com.example.costly.EditItemDialog
import com.example.costly.ItemRecord
import com.example.costly.R
import com.example.costly.add_activities.AddItemActivity
import kotlin.math.max
import kotlin.math.min

class SearchItemActivity : AppCompatActivity() {

    private lateinit var db: CostlyContext
    private lateinit var searchInput: EditText
    private lateinit var resultsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.search_item_activity)

        db = CostlyContext(this)
        searchInput = findViewById(R.id.searchItemInput)
        resultsContainer = findViewById(R.id.searchItemResultsContainer)

        findViewById<Button>(R.id.addItemFromSearchButton).setOnClickListener {
            startActivity(Intent(this, AddItemActivity::class.java))
        }

        renderResults("")

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderResults(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    override fun onResume() {
        super.onResume()
        renderResults(searchInput.text.toString())
    }

    private fun renderResults(query: String) {
        resultsContainer.removeAllViews()
        val trimmed = query.trim().lowercase()

        val matches = mutableListOf<Pair<Int, ItemRecord>>()
        for (item in db.getAllItems()) {
            val unitPrice = if (item.quantity == 0.0) 0.0 else item.price / item.quantity
            val labelText = "${item.itemName}, $${"%.2f".format(unitPrice)}/${item.unit}, ${item.storeName}, ${item.locationName}"
            val fields = listOf(item.itemName, item.storeName, item.locationName, item.unit, item.details, labelText)
            val score = bestFuzzyScore(trimmed, fields)
            if (score != null) {
                matches.add(score to item)
            }
        }

        val rows = matches.sortedBy { it.first }.map { it.second }

        for (item in rows) {
            val unitPrice = if (item.quantity == 0.0) 0.0 else item.price / item.quantity
            val labelText = "${item.itemName}, $${"%.2f".format(unitPrice)}/${item.unit}, ${item.storeName}, ${item.locationName}"
            val row = ActionListRow.create(
                this,
                labelText = labelText,
                menuTitle = item.itemName,
                onEdit = {
                    EditItemDialog.show(this, db, item) {
                        renderResults(searchInput.text.toString())
                    }
                },
                onDelete = { showDeleteDialog(item) }
            )
            resultsContainer.addView(row)
        }
    }

    private fun showDeleteDialog(item: ItemRecord) {
        AlertDialog.Builder(this)
            .setTitle("Delete Item")
            .setMessage("Delete ${item.itemName}?")
            .setPositiveButton("Confirm") { _, _ ->
                db.deleteItem(item.id)
                Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show()
                renderResults(searchInput.text.toString())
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