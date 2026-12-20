package id.my.sendiko.fintrack.category.list.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.category_spent_this_month
import fintrack.composeapp.generated.resources.delete_category_desc
import fintrack.composeapp.generated.resources.edit_category_desc
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.core.presentation.icon.CategoryIcon
import id.my.sendiko.fintrack.core.presentation.rupiah.toRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

@Composable
fun CategoryCard(
    modifier: Modifier = Modifier,
    category: CategoryWithTransactions,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val thisMonthTransactions = category.transactions.filter {
        it.createdAt.year == now.year && it.createdAt.month == now.month
    }
    val totalSpent = thisMonthTransactions.sumOf { it.amount.toDouble() }
    val transactionCount = thisMonthTransactions.size

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
        ),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = category.color.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                CategoryIcon(
                    iconKey = category.icon,
                    contentDescription = category.name,
                    tint = category.color,
                    modifier = Modifier.size(26.dp),
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = utilityBlack,
                        fontSize = 17.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = totalSpent.toRupiah(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = utilityBlack,
                        fontSize = 15.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = stringResource(Res.string.category_spent_this_month, transactionCount),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = icon,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    modifier = Modifier.size(42.dp),
                    onClick = onEdit,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(Res.string.edit_category_desc, category.name),
                        tint = icon,
                        modifier = Modifier.size(21.dp),
                    )
                }

                IconButton(
                    modifier = Modifier.size(42.dp),
                    onClick = onDelete,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(Res.string.delete_category_desc, category.name),
                        tint = icon,
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun CategoryCardPreview() {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    FinTrackTheme {
        Box(
            modifier = Modifier
                .background(Color(0xFFF8FAFC))
                .padding(16.dp),
        ) {
            CategoryCard(
                category = CategoryWithTransactions(
                    id = "1",
                    name = "Utilities & Bills",
                    icon = "bolt",
                    color = Color(0xFFD97706),
                    transactions = listOf(
                        Transaction("1", "Electricity", description = "lorem ipsum", 350000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
                        Transaction("2", "Water", description = "lorem ipsum", 150000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
                        Transaction("3", "Internet", description = "lorem ipsum", 250000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
                        Transaction("4", "Mobile", description = "lorem ipsum", 100000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
                    ),
                ),
                onEdit = {},
                onDelete = {},
            )
        }
    }
}