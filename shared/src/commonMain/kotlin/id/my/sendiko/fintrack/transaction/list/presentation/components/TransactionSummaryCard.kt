package id.my.sendiko.fintrack.transaction.list.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.all_time_label
import fintrack.composeapp.generated.resources.select_month_desc
import fintrack.composeapp.generated.resources.summary_in_label
import fintrack.composeapp.generated.resources.summary_net_label
import fintrack.composeapp.generated.resources.summary_out_label
import id.my.sendiko.fintrack.core.presentation.rupiah.toCompactRupiah
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.greenApproved
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

private val burntOrangeAccent = Color(0xFF9C4018)
private val warmPeachSurface = Color(0xFFFFF1EA)

@Composable
fun TransactionSummaryCard(
    selectedMonth: TransactionMonth?,
    availableMonths: List<TransactionMonth>,
    totalIncome: Double,
    totalExpense: Double,
    netAmount: Double,
    onMonthSelected: (TransactionMonth?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Box {
                Surface(
                    onClick = { expanded = true },
                    shape = CircleShape,
                    color = surface,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = stringResource(Res.string.select_month_desc),
                            tint = burntOrangeAccent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = selectedMonth?.formatLabel()
                                ?: stringResource(Res.string.all_time_label),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = utilityBlack,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = icon,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(Res.string.all_time_label),
                                fontWeight = if (selectedMonth == null) FontWeight.Bold else FontWeight.Normal,
                                color = utilityBlack,
                            )
                        },
                        trailingIcon = if (selectedMonth == null) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = burntOrangeAccent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            null
                        },
                        onClick = {
                            expanded = false
                            onMonthSelected(null)
                        },
                    )
                    availableMonths.forEach { month ->
                        val isSelected = month == selectedMonth
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = month.formatLabel(),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = utilityBlack,
                                )
                            },
                            trailingIcon = if (isSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = burntOrangeAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            } else {
                                null
                            },
                            onClick = {
                                expanded = false
                                onMonthSelected(month)
                            },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SummaryMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.summary_in_label),
                    amountText = totalIncome.toCompactRupiah(showPositiveSign = true),
                    icon = Icons.Rounded.SouthWest,
                    iconColor = greenApproved,
                    labelColor = icon,
                    amountColor = greenApproved,
                    containerColor = surface,
                )
                SummaryMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.summary_out_label),
                    amountText = (-abs(totalExpense)).toCompactRupiah(),
                    icon = Icons.Rounded.NorthEast,
                    iconColor = redError,
                    labelColor = icon,
                    amountColor = redError,
                    containerColor = surface,
                )
                SummaryMetricTile(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.summary_net_label),
                    amountText = netAmount.toCompactRupiah(showPositiveSign = true),
                    icon = Icons.Outlined.Savings,
                    iconColor = burntOrangeAccent,
                    labelColor = burntOrangeAccent,
                    amountColor = burntOrangeAccent,
                    containerColor = warmPeachSurface,
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricTile(
    label: String,
    amountText: String,
    icon: ImageVector,
    iconColor: Color,
    labelColor: Color,
    amountColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = labelColor,
                    ),
                    maxLines = 1,
                    softWrap = false,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Preview
@Composable
private fun TransactionSummaryCardPreview() {
    FinTrackTheme {
        Box(
            modifier = Modifier
                .background(utilityWhite)
                .padding(16.dp),
        ) {
            TransactionSummaryCard(
                selectedMonth = TransactionMonth(2024, Month.MAY),
                availableMonths = listOf(
                    TransactionMonth(2024, Month.MAY),
                    TransactionMonth(2024, Month.APRIL),
                ),
                totalIncome = 15_000_000.0,
                totalExpense = 4_550_000.0,
                netAmount = 10_450_000.0,
                onMonthSelected = {},
            )
        }
    }
}
