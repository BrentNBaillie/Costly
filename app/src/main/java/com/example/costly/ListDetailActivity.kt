// ListDetailActivity.kt
package com.example.costly

import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class ListDetailActivity : AppCompatActivity() {

    private enum class GroupMode {
        LOCATION,
        STORE
    }

    private lateinit var db: CostlyContext
    private lateinit var listId: String
    private lateinit var groupByLocationButton: Button
    private lateinit var groupByStoreButton: Button
    private lateinit var itemsContainer: LinearLayout
    private var currentGroupMode = GroupMode.LOCATION

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.list_detail_activity)

        db = CostlyContext(this)
        listId = intent.getStringExtra(EXTRA_LIST_ID).orEmpty()
        val listName = intent.getStringExtra(EXTRA_LIST_NAME).orEmpty()

        findViewById<TextView>(R.id.listDetailTitle).text = listName
        groupByLocationButton = findViewById(R.id.groupByLocationButton)
        groupByStoreButton = findViewById(R.id.groupByStoreButton)
        itemsContainer = findViewById(R.id.listDetailItemsContainer)

        groupByLocationButton.setOnClickListener {
            if (currentGroupMode != GroupMode.LOCATION) {
                currentGroupMode = GroupMode.LOCATION
                updateGroupButtons()
                renderItems()
            }
        }

        groupByStoreButton.setOnClickListener {
            if (currentGroupMode != GroupMode.STORE) {
                currentGroupMode = GroupMode.STORE
                updateGroupButtons()
                renderItems()
            }
        }

        updateGroupButtons()
        renderItems()
    }

    override fun onResume() {
        super.onResume()
        renderItems()
    }

    private fun updateGroupButtons() {
        val locationSelected = currentGroupMode == GroupMode.LOCATION
        groupByLocationButton.setBackgroundColor(
            if (locationSelected) 0xFF0F172A.toInt() else 0xFFE2E8F0.toInt()
        )
        groupByLocationButton.setTextColor(
            if (locationSelected) 0xFFFFFFFF.toInt() else 0xFF0F172A.toInt()
        )

        val storeSelected = currentGroupMode == GroupMode.STORE
        groupByStoreButton.setBackgroundColor(
            if (storeSelected) 0xFF0F172A.toInt() else 0xFFE2E8F0.toInt()
        )
        groupByStoreButton.setTextColor(
            if (storeSelected) 0xFFFFFFFF.toInt() else 0xFF0F172A.toInt()
        )
    }

    private fun renderItems() {
        itemsContainer.removeAllViews()

        val listItemIds = db.getListItemIds(listId).toSet()
        val items = db.getAllItems()
            .filter { it.id in listItemIds }
            .sortedBy { it.itemName.lowercase() }

        if (items.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "No items in this list"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                setTextColor(0xFF475569.toInt())
                setPadding(8, 12, 8, 12)
            }
            itemsContainer.addView(emptyView)
            return
        }

        val grouped = items.groupBy { item ->
            when (currentGroupMode) {
                GroupMode.LOCATION -> item.locationName
                GroupMode.STORE -> item.storeName
            }
        }.toSortedMap(String.CASE_INSENSITIVE_ORDER)

        for ((groupName, groupItems) in grouped) {
            val groupHeader = TextView(this).apply {
                text = groupName
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(0xFF0F172A.toInt())
                setPadding(4, 16, 4, 8)
            }
            itemsContainer.addView(groupHeader)

            for (item in groupItems) {
                val formattedPrice = String.format(Locale.US, "$%.2f", item.price)
                val unitLabel = item.unit.trim().ifEmpty { "unit" }
                val pricePerUnitText = if (item.quantity > 0.0) {
                    val perUnit = item.price / item.quantity
                    String.format(Locale.US, "$%.2f/%s", perUnit, unitLabel)
                } else {
                    "N/A/$unitLabel"
                }

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setBackgroundColor(0xFFFFFFFF.toInt())
                    setPadding(20, 16, 20, 16)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 12
                    }
                }

                val nameView = TextView(this).apply {
                    text = item.itemName
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(0xFF0F172A.toInt())
                }

                val metaView = TextView(this).apply {
                    text = "$formattedPrice  •  $pricePerUnitText  •  ${item.storeName}  •  ${item.locationName}"
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                    setTextColor(0xFF334155.toInt())
                    setPadding(0, 4, 0, 0)
                }

                card.addView(nameView)
                card.addView(metaView)

                if (item.details.isNotBlank()) {
                    val detailsView = TextView(this).apply {
                        text = item.details
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                        setTextColor(0xFF475569.toInt())
                        setPadding(0, 4, 0, 0)
                    }
                    card.addView(detailsView)
                }

                itemsContainer.addView(card)
            }
        }
    }

    companion object {
        const val EXTRA_LIST_ID = "extra_list_id"
        const val EXTRA_LIST_NAME = "extra_list_name"
    }
}