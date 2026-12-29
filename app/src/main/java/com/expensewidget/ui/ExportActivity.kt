package com.expensewidget.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.expensewidget.data.ExpenseRepository
import kotlinx.coroutines.*
import java.time.Instant

class ExportActivity : ComponentActivity() {
    private val picker = registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri == null) { finish(); return@registerForActivityResult }
        lifecycleScope.launch {
            val result = runCatching {
                val entries = ExpenseRepository(this@ExportActivity).all()
                withContext(Dispatchers.IO) {
                    val stream = contentResolver.openOutputStream(uri, "wt") ?: error("Cannot open file")
                    stream.bufferedWriter(Charsets.UTF_8).use { writer ->
                        writer.write("amount,category,date\r\n")
                        entries.forEach { writer.write("${it.amount.toBigDecimal().movePointLeft(2).toPlainString()},${it.category},${Instant.ofEpochMilli(it.date)}\r\n") }
                    }
                }
            }
            Toast.makeText(this@ExportActivity, if (result.isSuccess) "CSV exported" else "Export failed", Toast.LENGTH_LONG).show()
            finish()
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); if (savedInstanceState == null) picker.launch("expenses.csv") }
}
