package id.my.sendiko.fintrack.analysis.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.analysis_apply
import fintrack.composeapp.generated.resources.analysis_cancel
import fintrack.composeapp.generated.resources.analysis_custom_range_title
import fintrack.composeapp.generated.resources.analysis_include_transfers
import fintrack.composeapp.generated.resources.analysis_range_custom
import fintrack.composeapp.generated.resources.analysis_range_month
import fintrack.composeapp.generated.resources.analysis_range_week
import fintrack.composeapp.generated.resources.analysis_transfer_hint
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.surface
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
fun PeriodFilterBar(
    selectedRangeType: AnalysisRangeType,
    resolvedRange: AnalysisDateRange?,
    includeTransfers: Boolean,
    onSelectRange: (AnalysisRangeType) -> Unit,
    onToggleIncludeTransfers: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
            color = surface,
            border = BorderStroke(1.dp, Color(0xFFEAE5EA)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                RangeSegmentPill(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.analysis_range_week),
                    selected = selectedRangeType == AnalysisRangeType.WEEK,
                    onClick = { onSelectRange(AnalysisRangeType.WEEK) },
                )
                RangeSegmentPill(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.analysis_range_month),
                    selected = selectedRangeType == AnalysisRangeType.MONTH,
                    onClick = { onSelectRange(AnalysisRangeType.MONTH) },
                )
                RangeSegmentPill(
                    modifier = Modifier.weight(1f),
                    label = stringResource(Res.string.analysis_range_custom),
                    selected = selectedRangeType == AnalysisRangeType.CUSTOM,
                    onClick = { onSelectRange(AnalysisRangeType.CUSTOM) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (resolvedRange != null) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = icon,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = resolvedRange.formatDisplayLabel(),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = secondaryBlue,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.width(8.dp))

            FilterChip(
                selected = includeTransfers,
                onClick = onToggleIncludeTransfers,
                label = {
                    Text(
                        text = stringResource(Res.string.analysis_include_transfers),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = secondaryBlue,
                    selectedLabelColor = utilityWhite,
                    selectedLeadingIconColor = utilityWhite,
                    containerColor = Color.White,
                    labelColor = secondaryBlue,
                    iconColor = icon,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = includeTransfers,
                    borderColor = Color(0xFFE2E8F0),
                    selectedBorderColor = secondaryBlue,
                ),
            )
        }

        Text(
            text = stringResource(Res.string.analysis_transfer_hint),
            style = MaterialTheme.typography.labelSmall.copy(
                color = icon.copy(alpha = 0.85f),
            ),
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
}

@Composable
private fun RangeSegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (selected) primaryOrange else Color.Transparent
    val textColor = if (selected) utilityWhite else utilityBlack.copy(alpha = 0.72f)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisDateRangePickerDialog(
    onApply: (startDate: LocalDate, endDate: LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState = rememberDateRangePickerState()
    val startMillis = pickerState.selectedStartDateMillis
    val endMillis = pickerState.selectedEndDateMillis
    val canApply = startMillis != null && endMillis != null && startMillis <= endMillis

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = canApply,
                onClick = {
                    val start = Instant.fromEpochMilliseconds(startMillis!!)
                        .toLocalDateTime(TimeZone.UTC).date
                    val end = Instant.fromEpochMilliseconds(endMillis!!)
                        .toLocalDateTime(TimeZone.UTC).date
                    onApply(start, end)
                },
            ) {
                Text(
                    text = stringResource(Res.string.analysis_apply),
                    fontWeight = FontWeight.Bold,
                    color = if (canApply) primaryOrange else icon.copy(alpha = 0.4f),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(Res.string.analysis_cancel),
                    color = secondaryBlue,
                )
            }
        },
    ) {
        DateRangePicker(
            state = pickerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp),
            title = {
                Text(
                    text = stringResource(Res.string.analysis_custom_range_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 24.dp),
                )
            },
            showModeToggle = false,
            colors = androidx.compose.material3.DatePickerDefaults.colors(
                containerColor = utilityWhite,
                selectedDayContainerColor = primaryOrange,
                selectedDayContentColor = utilityWhite,
                dayInSelectionRangeContainerColor = primaryOrange.copy(alpha = 0.16f),
                dayInSelectionRangeContentColor = secondaryBlue,
                todayDateBorderColor = primaryOrange,
            ),
        )
    }
}
