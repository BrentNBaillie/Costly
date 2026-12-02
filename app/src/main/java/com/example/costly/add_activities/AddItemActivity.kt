package com.example.costly.add_activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.costly.CostlyContext
import com.example.costly.R

class AddItemActivity : AppCompatActivity() {

    private lateinit var db: CostlyContext
    private lateinit var itemNameSpinner: Spinner
    private lateinit var unitSpinner: Spinner
    private lateinit var storeSpinner: Spinner
    private lateinit var locationSpinner: Spinner

    private var itemNames: List<Pair<String, String>> = emptyList()
    private var stores: List<Pair<String, String>> = emptyList()
    private var locations: List<Pair<String, String>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.add_item_activity)

        db = CostlyContext(this)

        itemNameSpinner = findViewById(R.id.itemNameSpinner)
        val itemPriceInput = findViewById<EditText>(R.id.itemPriceInput)
        val itemQuantityInput = findViewById<EditText>(R.id.itemQuantityInput)
        unitSpinner = findViewById(R.id.unitSpinner)
        storeSpinner = findViewById(R.id.storeSpinner)
        locationSpinner = findViewById(R.id.locationSpinner)
        val itemDetailsInput = findViewById<EditText>(R.id.itemDetailsInput)
        val saveItemButton = findViewById<Button>(R.id.saveItemButton)

        val units = listOf("ea", "g", "kg", "oz", "lb", "mL", "L", "gal")
        unitSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, units)

        loadSpinners()

        saveItemButton.setOnClickListener {
            val itemPos = itemNameSpinner.selectedItemPosition
            val storePos = storeSpinner.selectedItemPosition
            val locationPos = locationSpinner.selectedItemPosition

            if (itemPos <= 0 || itemPos > itemNames.size) {
                Toast.makeText(this, "Select an item name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = itemPriceInput.text.toString().trim().toDoubleOrNull()
            if (price == null || price <= 0.0) {
                itemPriceInput.error = "Enter a valid price"
                return@setOnClickListener
            }

            val quantity = itemQuantityInput.text.toString().trim().toDoubleOrNull()
            if (quantity == null || quantity <= 0.0) {
                itemQuantityInput.error = "Enter a valid number"
                return@setOnClickListener
            }

            val unit = unitSpinner.selectedItem?.toString().orEmpty()
            if (unit.isBlank()) {
                Toast.makeText(this, "Select a unit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (storePos <= 0 || storePos > stores.size) {
                Toast.makeText(this, "Select a store", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (locationPos <= 0 || locationPos > locations.size) {
                Toast.makeText(this, "Select a location", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val itemNameId = itemNames[itemPos - 1].first
            val storeNameId = stores[storePos - 1].first
            val locationId = locations[locationPos - 1].first
            val details = itemDetailsInput.text.toString().trim()

            db.insertItem(itemNameId, price, quantity, unit, storeNameId, locationId, details)
            Toast.makeText(this, "Item saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadSpinners()
    }

    private fun loadSpinners() {
        itemNames = db.getAllItemNames()
        val itemNameLabels = listOf("Select item name") + itemNames.map { it.second }
        itemNameSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, itemNameLabels)

        stores = db.getAllStoreNames()
        val storeLabels = listOf("Select store") + stores.map { it.second }
        storeSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, storeLabels)

        locations = db.getAllLocations()
        val locationLabels = listOf("Select location") + locations.map { it.second }
        locationSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, locationLabels)
    }
}