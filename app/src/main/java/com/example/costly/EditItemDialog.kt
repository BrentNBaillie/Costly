package com.example.costly

import android.app.AlertDialog
import android.content.Context
import android.graphics.Typeface
import android.text.InputType
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

object EditItemDialog {

    fun show(
        context: Context,
        db: CostlyContext,
        item: ItemRecord,
        onSaved: () -> Unit
    ) {
        val itemNames = db.getAllItemNames()
        val stores = db.getAllStoreNames()
        val locations = db.getAllLocations()
        val units = listOf("ea", "g", "kg", "oz", "lb", "mL", "L", "gal")

        if (itemNames.isEmpty() || stores.isEmpty() || locations.isEmpty()) {
            Toast.makeText(context, "Item names, stores, and locations are required", Toast.LENGTH_SHORT).show()
            return
        }

        val density = context.resources.displayMetrics.density
        val fieldHeight = (72 * density).toInt()
        val labelBottomMargin = (2 * density).toInt()
        val fieldBottomMargin = (18 * density).toInt()

        val form = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 28, 48, 16)
        }

        fun addFieldLabel(text: String) {
            val tv = TextView(context).apply {
                this.text = text
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(0xFF0F172A.toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = labelBottomMargin
                }
            }
            form.addView(tv)
        }

        fun largeSpinnerAdapter(items: List<String>): ArrayAdapter<String> {
            return object : ArrayAdapter<String>(context, android.R.layout.simple_spinner_item, items) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getView(position, convertView, parent)
                    (view as? TextView)?.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
                    return view
                }

                override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getDropDownView(position, convertView, parent)
                    (view as? TextView)?.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
                    return view
                }
            }.apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
        }

        val nameSpinner = Spinner(context).apply {
            adapter = largeSpinnerAdapter(itemNames.map { it.second })
            val idx = itemNames.indexOfFirst { it.first == item.itemNameId }
            if (idx >= 0) setSelection(idx)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                fieldHeight
            ).apply {
                bottomMargin = fieldBottomMargin
            }
        }

        val priceInput = EditText(context).apply {
            setText(item.price.toString())
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Price"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 36f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                fieldHeight
            ).apply {
                bottomMargin = fieldBottomMargin
            }
        }

        val quantityInput = EditText(context).apply {
            setText(item.quantity.toString())
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            hint = "Quantity"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 36f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                fieldHeight
            ).apply {
                bottomMargin = fieldBottomMargin
            }
        }

        val unitSpinner = Spinner(context).apply {
            adapter = largeSpinnerAdapter(units)
            val idx = units.indexOf(item.unit)
            if (idx >= 0) setSelection(idx)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                fieldHeight
            ).apply {
                bottomMargin = fieldBottomMargin
            }
        }

        val storeSpinner = Spinner(context).apply {
            adapter = largeSpinnerAdapter(stores.map { it.second })
            val idx = stores.indexOfFirst { it.first == item.storeNameId }
            if (idx >= 0) setSelection(idx)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                fieldHeight
            ).apply {
                bottomMargin = fieldBottomMargin
            }
        }

        val locationSpinner = Spinner(context).apply {
            adapter = largeSpinnerAdapter(locations.map { it.second })
            val idx = locations.indexOfFirst { it.first == item.locationId }
            if (idx >= 0) setSelection(idx)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                fieldHeight
            ).apply {
                bottomMargin = fieldBottomMargin
            }
        }

        addFieldLabel("Item Name")
        form.addView(nameSpinner)
        addFieldLabel("Price")
        form.addView(priceInput)
        addFieldLabel("Quantity")
        form.addView(quantityInput)
        addFieldLabel("Unit")
        form.addView(unitSpinner)
        addFieldLabel("Store")
        form.addView(storeSpinner)
        addFieldLabel("Location")
        form.addView(locationSpinner)

        val scrollView = ScrollView(context).apply {
            isFillViewport = true
            addView(form)
        }

        AlertDialog.Builder(context)
            .setTitle("Edit Item")
            .setView(scrollView)
            .setPositiveButton("Save") { _, _ ->
                val price = priceInput.text.toString().trim().toDoubleOrNull()
                if (price == null || price <= 0.0) {
                    Toast.makeText(context, "Enter a valid price", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val quantity = quantityInput.text.toString().trim().toDoubleOrNull()
                if (quantity == null || quantity <= 0.0) {
                    Toast.makeText(context, "Enter a valid quantity", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newItemNameId = itemNames[nameSpinner.selectedItemPosition].first
                val newUnit = unitSpinner.selectedItem?.toString().orEmpty()
                val newStoreId = stores[storeSpinner.selectedItemPosition].first
                val newLocationId = locations[locationSpinner.selectedItemPosition].first

                db.updateItem(item.id, newItemNameId, price, quantity, newUnit, newStoreId, newLocationId, item.details)
                Toast.makeText(context, "Item updated", Toast.LENGTH_SHORT).show()
                onSaved()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}