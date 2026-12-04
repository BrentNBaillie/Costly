// ListsActivity.kt
package com.example.costly

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.max
import kotlin.math.min

class ListsActivity : AppCompatActivity() {

    private lateinit var db: CostlyContext
    private lateinit var searchInput: EditText
    private lateinit var resultsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.lists_activity)

        db = CostlyContext(this)
        searchInput = findViewById(R.id.searchListsInput)
        resultsContainer = findViewById(R.id.listsResultsContainer)

        findViewById<Button>(R.id.createNewListButton).setOnClickListener {
            startActivity(Intent(this, CreateListActivity::class.java))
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

        val matches = mutableListOf<Pair<Int, SavedList>>()
        for (entry in db.getAllLists()) {
            val score = bestFuzzyScore(trimmed, listOf(entry.name))
            if (score != null) {
                matches.add(score to entry)
            }
        }

        val rows = matches.sortedBy { it.first }.map { it.second }

        for (entry in rows) {
            val rowWrapper = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundColor(0xFFFFFFFF.toInt())
                setPadding(20, 16, 20, 16)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 16
                }
                setOnClickListener {
                    val intent = Intent(this@ListsActivity, ListDetailActivity::class.java).apply {
                        putExtra(ListDetailActivity.EXTRA_LIST_ID, entry.id)
                        putExtra(ListDetailActivity.EXTRA_LIST_NAME, entry.name)
                    }
                    startActivity(intent)
                }
            }

            val starIcon = ImageView(this).apply {
                setImageResource(
                    if (entry.isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                )
                contentDescription = if (entry.isFavorite) "Unfavourite list" else "Favourite list"
                setPadding(8, 8, 8, 8)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setOnClickListener {
                    if (!entry.isFavorite && db.getFavoriteLists().size >= MAX_FAVORITE_LISTS) {
                        Toast.makeText(
                            this@ListsActivity,
                            "Maximum of $MAX_FAVORITE_LISTS favourite lists allowed",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setOnClickListener
                    }
                    db.setListFavorite(entry.id, !entry.isFavorite)
                    renderResults(searchInput.text.toString())
                }
            }

            val label = TextView(this).apply {
                text = "${entry.name} (${entry.itemCount} items)"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                setTextColor(0xFF0F172A.toInt())
                maxLines = Int.MAX_VALUE
                ellipsize = null
                setSingleLine(false)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginStart = 12
                    marginEnd = 12
                }
            }

            val menuButton = RowActionsMenu.createMenuButton(
                this,
                entry.name,
                onEdit = {
                    val intent = Intent(this, CreateListActivity::class.java).apply {
                        putExtra(CreateListActivity.EXTRA_LIST_ID, entry.id)
                        putExtra(CreateListActivity.EXTRA_LIST_NAME, entry.name)
                    }
                    startActivity(intent)
                },
                onDelete = { showDeleteDialog(entry) }
            )

            rowWrapper.addView(starIcon)
            rowWrapper.addView(label)
            rowWrapper.addView(menuButton)
            resultsContainer.addView(rowWrapper)
        }
    }

    private fun showDeleteDialog(entry: SavedList) {
        AlertDialog.Builder(this)
            .setTitle("Delete List")
            .setMessage("Delete '${entry.name}'?")
            .setPositiveButton("Confirm") { _, _ ->
                db.deleteList(entry.id)
                Toast.makeText(this, "List deleted", Toast.LENGTH_SHORT).show()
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

    companion object {
        private const val MAX_FAVORITE_LISTS = 5
    }
}