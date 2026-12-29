package com.expensewidget.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import java.time.*

@Entity(tableName = "expenses", indices = [Index("date")])
data class Expense(@PrimaryKey(autoGenerate = true) val id: Long = 0, val amount: Long, val category: String, val date: Long)

@Dao
interface ExpenseDao {
    @Insert suspend fun insert(expense: Expense): Long
    @Query("SELECT COALESCE(SUM(amount), 0) FROM expenses WHERE date >= :start AND date < :end")
    suspend fun total(start: Long, end: Long): Long
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    suspend fun all(): List<Expense>
    @Query("SELECT * FROM expenses ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<Expense>>
}

@Database(entities = [Expense::class], version = 1, exportSchema = true)
abstract class ExpenseDatabase : RoomDatabase() {
    abstract fun expenses(): ExpenseDao
    companion object {
        @Volatile private var instance: ExpenseDatabase? = null
        fun get(context: Context): ExpenseDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ExpenseDatabase::class.java, "expenses.db").build().also { instance = it }
        }
    }
}

class ExpenseRepository(context: Context) {
    private val dao = ExpenseDatabase.get(context).expenses()
    val entries = dao.observeAll()
    suspend fun add(amount: Long, category: String) {
        require(amount in 1..100_000_000_000L)
        require(category in listOf("Food", "Travel", "Recharge", "Other"))
        dao.insert(Expense(amount = amount, category = category, date = System.currentTimeMillis()))
    }
    suspend fun monthlyTotal(): Long {
        val zone = ZoneId.systemDefault()
        val month = YearMonth.now(zone)
        return dao.total(month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli(), month.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli())
    }
    suspend fun all() = dao.all()
}
