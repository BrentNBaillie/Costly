// CreateListActivity.kt
package com.example.costly

import android.database.sqlite.SQLiteConstraintException
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.max
import kotlin.math.min

class CreateListActivity : AppCompatActivity() {

    private lateinit var db: CostlyContext
    private lateinit var listNameInput: EditText
    private lateinit var searchItemsInput: EditText
    private lateinit var itemsContainer: LinearLayout

    private var availableItems: List<ItemRecord> = emptyList()
    private val selectedItemIds = mutableSetOf<String>()
    private var editingListId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.create_list_activity)

        db = CostlyContext(this)
        listNameInput = findViewById(R.id.listNameInput)
        searchItemsInput = findViewById(R.id.searchListItemsInput)
        itemsContainer = findViewById(R.id.createListItemsContainer)
        val saveButton = findViewById<Button>(R.id.saveListButton)

        editingListId = intent.getStringExtra(EXTRA_LIST_ID)
        if (editingListId != null) {
            listNameInput.setText(intent.getStringExtra(EXTRA_LIST_NAME).orEmpty())
        }

        val allItems = db.getAllItems()
        availableItems = allItems
            .groupBy { it.itemNameId }
            .mapNotNull { (_, group) ->
                group.filter { it.quantity > 0.0 }.minByOrNull { it.price / it.quantity }
                    ?: group.firstOrNull()
            }
            .sortedBy { it.itemName.lowercase() }

        if (editingListId != null) {
            val linkedIds = db.getListItemIds(editingListId!!)
            for (linkedId in linkedIds) {
                val matched = availableItems.find { it.id == linkedId || it.itemNameId == linkedId }
                    ?: allItems.find { it.id == linkedId }?.let { direct ->
                        availableItems.find { it.itemNameId == direct.itemNameId }
                    }
                if (matched != null) {
                    selectedItemIds.add(matched.id)
                }
            }
        }

        renderItems("")

        searchItemsInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderItems(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        saveButton.setOnClickListener {
            val listName = listNameInput.text.toString().trim()
            if (listName.isEmpty()) {
                listNameInput.error = "Enter a list name"
                return@setOnClickListener
            }

            val id = editingListId
            if (id == null) {
                try {
                    db.insertList(listName, selectedItemIds.toList())
                    Toast.makeText(this, "List saved", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: SQLiteConstraintException) {
                    val existingLists = db.getAllLists().map { "${it.name} (id=${it.id}, count=${it.itemCount})" }
                    val detail = buildString {
                        append("SQLiteConstraintException on insertList\n")
                        append("inputName='$listName'\n")
                        append("selectedItemIds=${selectedItemIds.toList()}\n")
                        append("existingLists=$existingLists\n")
                        append("exception=${e::class.java.name}\n")
                        append("message=${e.message}\n")
                        append("cause=${e.cause?.javaClass?.name}: ${e.cause?.message}\n")
                        append("stack=${Log.getStackTraceString(e).take(1200)}")
                    }
                    Log.e("CreateListActivity", detail, e)
                    listNameInput.error = detail
                    Toast.makeText(this, detail, Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    val detail = buildString {
                        append("Exception on insertList\n")
                        append("inputName='$listName'\n")
                        append("selectedItemIds=${selectedItemIds.toList()}\n")
                        append("exception=${e::class.java.name}\n")
                        append("message=${e.message}\n")
                        append("cause=${e.cause?.javaClass?.name}: ${e.cause?.message}\n")
                        append("stack=${Log.getStackTraceString(e).take(1200)}")
                    }
                    Log.e("CreateListActivity", detail, e)
                    listNameInput.error = detail
                    Toast.makeText(this, detail, Toast.LENGTH_LONG).show()
                }
            } else {
                try {
                    db.updateList(id, listName, selectedItemIds.toList())
                    Toast.makeText(this, "List updated", Toast.LENGTH_SHORT).show()
                    finish()
                } catch (e: Exception) {
                    val existingLists = db.getAllLists().map { "${it.name} (id=${it.id}, count=${it.itemCount})" }
                    val detail = buildString {
                        append("Exception on updateList (editingId=$id)\n")
                        append("inputName='$listName'\n")
                        append("selectedItemIds=${selectedItemIds.toList()}\n")
                        append("existingLists=$existingLists\n")
                        append("exception=${e::class.java.name}\n")
                        append("message=${e.message}\n")
                        append("cause=${e.cause?.javaClass?.name}: ${e.cause?.message}\n")
                        append("stack=${Log.getStackTraceString(e).take(1200)}")
                    }
                    Log.e("CreateListActivity", detail, e)
                    listNameInput.error = detail
                    Toast.makeText(this, detail, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun renderItems(query: String) {
        itemsContainer.removeAllViews()
        val trimmed = query.trim().lowercase()

        val matches = mutableListOf<Pair<Int, ItemRecord>>()
        for (entry in availableItems) {
            val score = bestFuzzyScore(trimmed, listOf(entry.itemName))
            if (score != null) {
                matches.add(score to entry)
            }
        }

        val rows = matches.sortedBy { it.first }.map { it.second }

        for (item in rows) {
            val rowContainer = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(8, 18, 8, 18)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val label = TextView(this).apply {
                text = item.itemName
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                setTextColor(0xFF0F172A.toInt())
                maxLines = Int.MAX_VALUE
                ellipsize = null
                setSingleLine(false)
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                ).apply {
                    marginEnd = 16
                }
            }

            val checkBox = CheckBox(this).apply {
                isChecked = selectedItemIds.contains(item.id)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedItemIds.add(item.id)
                    } else {
                        selectedItemIds.remove(item.id)
                    }
                }
            }

            rowContainer.addView(label)
            rowContainer.addView(checkBox)
            itemsContainer.addView(rowContainer)
        }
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
        const val EXTRA_LIST_ID = "extra_list_id"
        const val EXTRA_LIST_NAME = "extra_list_name"
    }
}