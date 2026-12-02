package com.example.costly.search_activities

import android.app.AlertDialog
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.CostlyContext
import com.example.costly.ItemRecord
import com.example.costly.R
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

        val matches = mutableListOf<Pair<Int, ItemRecord>>()
        for (item in db.getAllItems()) {
            val summary = "${item.itemName} - $${"%.2f".format(item.price)} (${item.quantity} ${item.unit}) @ ${item.storeName}, ${item.locationName}"
            val fields = listOf(item.itemName, item.storeName, item.locationName, item.unit, summary)
            val score = bestFuzzyScore(trimmed, fields)
            if (score != null) {
                matches.add(score to item)
            }
        }

        val rows = matches.sortedBy { it.first }.map { it.second }

        val buttonWidth = (92 * resources.displayMetrics.density).toInt()
        val buttonHeight = (44 * resources.displayMetrics.density).toInt()
        val gap = (10 * resources.displayMetrics.density).toInt()
        val radius = 6 * resources.displayMetrics.density

        for (item in rows) {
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

            val summary = "${item.itemName} - $${"%.2f".format(item.price)} (${item.quantity} ${item.unit}) @ ${item.storeName}, ${item.locationName}"
            val label = TextView(this).apply {
                text = summary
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
                setOnClickListener { showEditDialog(item) }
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
                setOnClickListener { showDeleteDialog(item) }
            }

            rowContainer.addView(label)
            rowContainer.addView(editButton)
            rowContainer.addView(deleteButton)
            resultsContainer.addView(rowContainer)
        }
    }

    private fun showEditDialog(item: ItemRecord) {
        val itemNames = db.getAllItemNames()
        val stores = db.getAllStoreNames()
        val locations = db.getAllLocations()
        val units = listOf("ea", "g", "kg", "oz", "lb", "mL", "L", "gal")

        if (itemNames.isEmpty() || stores.isEmpty() || locations.isEmpty()) {
            Toast.makeText(this, "Item names, stores, and locations are required", Toast.LENGTH_SHORT).show()
            return
        }

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        val nameSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@SearchItemActivity, android.R.layout.simple_spinner_dropdown_item, itemNames.map { it.second })
            val idx = itemNames.indexOfFirst { it.first == item.itemNameId }
            if (idx >= 0) setSelection(idx)
        }

        val priceInput = EditText(this).apply {
            setText(item.price.toString())
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Price"
        }

        val quantityInput = EditText(this).apply {
            setText(item.quantity.toString())
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Quantity"
        }

        val unitSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@SearchItemActivity, android.R.layout.simple_spinner_dropdown_item, units)
            val idx = units.indexOf(item.unit)
            if (idx >= 0) setSelection(idx)
        }

        val storeSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@SearchItemActivity, android.R.layout.simple_spinner_dropdown_item, stores.map { it.second })
            val idx = stores.indexOfFirst { it.first == item.storeNameId }
            if (idx >= 0) setSelection(idx)
        }

        val locationSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@SearchItemActivity, android.R.layout.simple_spinner_dropdown_item, locations.map { it.second })
            val idx = locations.indexOfFirst { it.first == item.locationId }
            if (idx >= 0) setSelection(idx)
        }

        form.addView(nameSpinner)
        form.addView(priceInput)
        form.addView(quantityInput)
        form.addView(unitSpinner)
        form.addView(storeSpinner)
        form.addView(locationSpinner)

        AlertDialog.Builder(this)
            .setTitle("Edit Item")
            .setView(form)
            .setPositiveButton("Save") { _, _ ->
                val price = priceInput.text.toString().trim().toDoubleOrNull()
                if (price == null || price <= 0.0) {
                    Toast.makeText(this, "Enter a valid price", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val quantity = quantityInput.text.toString().trim().toDoubleOrNull()
                if (quantity == null || quantity <= 0.0) {
                    Toast.makeText(this, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newItemNameId = itemNames[nameSpinner.selectedItemPosition].first
                val newUnit = unitSpinner.selectedItem?.toString().orEmpty()
                val newStoreId = stores[storeSpinner.selectedItemPosition].first
                val newLocationId = locations[locationSpinner.selectedItemPosition].first

                db.updateItem(item.id, newItemNameId, price, quantity, newUnit, newStoreId, newLocationId)
                Toast.makeText(this, "Item updated", Toast.LENGTH_SHORT).show()
                renderResults(searchInput.text.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()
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