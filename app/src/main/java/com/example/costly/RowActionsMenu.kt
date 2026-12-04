package com.example.costly

import android.app.AlertDialog
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.min

object RowActionsMenu {

    fun createMenuButton(
        context: Context,
        title: String,
        onEdit: () -> Unit,
        onDelete: () -> Unit
    ): Button {
        val size = (44 * context.resources.displayMetrics.density).toInt()
        val radius = 10 * context.resources.displayMetrics.density
        val drawable = GradientDrawable().apply {
            setColor(0xFFE2E8F0.toInt())
            cornerRadius = radius
        }

        return Button(context).apply {
            text = "\u2261"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTextColor(0xFF0F172A.toInt())
            background = drawable
            minimumWidth = 0
            minWidth = 0
            minimumHeight = 0
            minHeight = 0
            setPadding(0, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(size, size)
            setOnClickListener { show(context, title, onEdit, onDelete) }
        }
    }

    fun show(
        context: Context,
        title: String,
        onEdit: () -> Unit,
        onDelete: () -> Unit
    ) {
        val displayMetrics = context.resources.displayMetrics
        val density = displayMetrics.density
        val maxWidth = (displayMetrics.widthPixels * 0.9f).toInt()
        val dialogSize = min((240 * density).toInt(), maxWidth)
        val cornerRadius = 20 * density
        val buttonRadius = 12 * density
        val buttonHeight = (48 * density).toInt()
        val buttonSpacing = (16 * density).toInt()
        val titleBottomSpacing = (36 * density).toInt()

        val popupDrawable = GradientDrawable().apply {
            setColor(0xFFF8FAFC.toInt())
            this.cornerRadius = cornerRadius
        }

        val editDrawable = GradientDrawable().apply {
            setColor(0xFFE2E8F0.toInt())
            this.cornerRadius = buttonRadius
        }

        val deleteDrawable = GradientDrawable().apply {
            setColor(0xFFDC2626.toInt())
            this.cornerRadius = buttonRadius
        }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = popupDrawable
            minimumWidth = dialogSize
            minimumHeight = dialogSize
            layoutParams = LinearLayout.LayoutParams(dialogSize, LinearLayout.LayoutParams.WRAP_CONTENT)
            setPadding(36, 36, 36, 36)
        }

        val titleView = TextView(context).apply {
            text = title
            gravity = Gravity.CENTER
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 36f)
            setTextColor(0xFF0F172A.toInt())
            maxLines = Int.MAX_VALUE
            ellipsize = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = titleBottomSpacing
            }
        }

        val editBtn = Button(context).apply {
            text = "Edit"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(0xFF0F172A.toInt())
            background = editDrawable
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                buttonHeight
            ).apply {
                bottomMargin = buttonSpacing
            }
        }

        val deleteBtn = Button(context).apply {
            text = "Delete"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            setTextColor(0xFFF8FAFC.toInt())
            background = deleteDrawable
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                buttonHeight
            )
        }

        container.addView(titleView)
        container.addView(editBtn)
        container.addView(deleteBtn)

        val dialog = AlertDialog.Builder(context)
            .setView(container)
            .create()

        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            container.measure(
                View.MeasureSpec.makeMeasureSpec(maxWidth, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            val measuredW = min(maxWidth, maxOf(dialogSize, container.measuredWidth))
            val measuredH = maxOf(dialogSize, container.measuredHeight)
            dialog.window?.setLayout(measuredW, measuredH)
        }

        editBtn.setOnClickListener {
            dialog.dismiss()
            onEdit()
        }

        deleteBtn.setOnClickListener {
            dialog.dismiss()
            onDelete()
        }

        dialog.show()
    }
}