package com.example.costly

import android.content.Context
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

object ActionListRow {

    fun create(
        context: Context,
        labelText: String,
        menuTitle: String,
        onEdit: () -> Unit,
        onDelete: () -> Unit
    ): View {
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(0xFFFFFFFF.toInt())
            setPadding(32, 24, 24, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = 20
            }

            val label = TextView(context).apply {
                text = labelText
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
                    marginEnd = 16
                }
            }

            val menuButton = RowActionsMenu.createMenuButton(
                context,
                menuTitle,
                onEdit = onEdit,
                onDelete = onDelete
            )

            addView(label)
            addView(menuButton)
        }
    }
}