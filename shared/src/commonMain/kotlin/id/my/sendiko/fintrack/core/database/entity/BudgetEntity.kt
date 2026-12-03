package id.my.sendiko.fintrack.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val id: String,
    val amount: Int,
    val startDate: String,
    val endDate: String,
    val totalAmount: Int,
    val remainingAmount: Int,
    val spent: Int,
    val remainingDays: Int,
    val spentToday: Int,
    val remainingToday: Double,
    val isActive: Boolean,
    val todayBudget: Double,
    val dailyPercentageUsed: Int,
    val totalPercentageUsed: Int,
)
