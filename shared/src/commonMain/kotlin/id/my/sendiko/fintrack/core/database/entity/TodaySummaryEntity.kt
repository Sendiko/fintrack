package id.my.sendiko.fintrack.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "today_summary")
data class TodaySummaryEntity(
    @PrimaryKey val id: String = SINGLETON_ID,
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
) {
    companion object {
        const val SINGLETON_ID = "today"
    }
}
