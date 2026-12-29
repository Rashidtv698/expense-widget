package com.expensewidget.ui

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.glance.appwidget.updateAll
import com.expensewidget.data.ExpenseRepository
import com.expensewidget.widget.ExpenseWidget
import kotlinx.coroutines.launch

class AmountActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val category = intent.getStringExtra("category") ?: "Other"
        val input = EditText(this).apply { hint = "Amount in ₹"; inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL; setSingleLine() }
        val dialog = AlertDialog.Builder(this).setTitle("Add $category expense").setView(input).setNegativeButton("Cancel") { _, _ -> finish() }.setPositiveButton("Save", null).setOnCancelListener { finish() }.create()
        dialog.setOnShowListener {
            input.requestFocus()
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { button ->
                val amount = runCatching { input.text.toString().trim().toBigDecimal().movePointRight(2).longValueExact() }.getOrNull()
                if (amount == null || amount !in 1..100_000_000_000L) { input.error = "Enter a valid positive amount (up to 2 decimals)"; return@setOnClickListener }
                button.isEnabled = false
                dialog.setCancelable(false)
                dialog.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = false
                lifecycleScope.launch {
                    try { ExpenseRepository(this@AmountActivity).add(amount, category) }
                    catch (e: Exception) { input.error = "Could not save"; button.isEnabled = true; dialog.setCancelable(true); dialog.getButton(AlertDialog.BUTTON_NEGATIVE).isEnabled = true; return@launch }
                    runCatching { ExpenseWidget().updateAll(this@AmountActivity) }
                    Toast.makeText(this@AmountActivity, "Expense saved", Toast.LENGTH_SHORT).show()
                    dialog.dismiss(); finish()
                }
            }
        }
        dialog.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)
        dialog.show()
    }
}
