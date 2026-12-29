package com.expensewidget.widget

import android.content.Context
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.*
import androidx.glance.appwidget.*
import androidx.glance.appwidget.action.*
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import com.expensewidget.data.ExpenseRepository
import com.expensewidget.ui.*
import java.text.NumberFormat
import java.util.Locale

val categoryKey = ActionParameters.Key<String>("category")
class ExpenseReceiver : GlanceAppWidgetReceiver() { override val glanceAppWidget = ExpenseWidget() }
class ExpenseWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val total = ExpenseRepository(context).monthlyTotal()
        provideContent { Content(total) }
    }
    @Composable private fun Content(total: Long) {
        Column(GlanceModifier.fillMaxSize().background(ColorProvider(Color.rgb(23,26,32))).padding(12.dp)) {
            Text("THIS MONTH", style = TextStyle(color = ColorProvider(Color.LTGRAY), fontSize = 12.sp))
            Text(NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(total.toBigDecimal().movePointLeft(2)), style = TextStyle(color = ColorProvider(Color.WHITE), fontSize = 25.sp, fontWeight = FontWeight.Bold))
            Spacer(GlanceModifier.height(8.dp))
            Row(GlanceModifier.fillMaxWidth()) { Category("Food", GlanceModifier.defaultWeight()); Category("Travel", GlanceModifier.defaultWeight()) }
            Row(GlanceModifier.fillMaxWidth()) { Category("Recharge", GlanceModifier.defaultWeight()); Category("Other", GlanceModifier.defaultWeight()) }
            Button("Tea · ₹10", actionRunCallback<AddTea>(), GlanceModifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(backgroundColor = ColorProvider(Color.rgb(35,68,54)), contentColor = ColorProvider(Color.WHITE)))
            Button("Export CSV", actionStartActivity<ExportActivity>(), GlanceModifier.fillMaxWidth())
        }
    }
    @Composable private fun Category(name: String, modifier: GlanceModifier) {
        Button(name, actionStartActivity<AmountActivity>(actionParametersOf(categoryKey to name)), modifier.padding(2.dp), colors = ButtonDefaults.buttonColors(backgroundColor = ColorProvider(Color.rgb(45,50,59)), contentColor = ColorProvider(Color.WHITE)))
    }
}
class AddTea : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        ExpenseRepository(context).add(1000, "Food")
        ExpenseWidget().updateAll(context)
    }
}
