package id.my.sendiko.fintrack.category.core.domain.model

import androidx.compose.ui.graphics.Color
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction

data class CategoryWithTransactions(
    val id: String,
    val name: String,
    val icon: String,
    val color: Color,
    val transactions: List<Transaction>,
    val description: String = "",
)
