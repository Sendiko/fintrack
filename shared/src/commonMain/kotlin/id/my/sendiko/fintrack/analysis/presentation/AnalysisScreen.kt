package id.my.sendiko.fintrack.analysis.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.analysis_no_data
import fintrack.composeapp.generated.resources.analysis_offline_banner
import fintrack.composeapp.generated.resources.analysis_retry
import fintrack.composeapp.generated.resources.analysis_title
import fintrack.composeapp.generated.resources.back
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisDateRange
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import id.my.sendiko.fintrack.analysis.domain.model.CashflowBucket
import id.my.sendiko.fintrack.analysis.domain.model.CashflowSummary
import id.my.sendiko.fintrack.analysis.domain.model.CategorySpending
import id.my.sendiko.fintrack.analysis.domain.model.MonthlySpendingPoint
import id.my.sendiko.fintrack.analysis.domain.model.SpendingAnalysis
import id.my.sendiko.fintrack.analysis.domain.model.SpendingHistory
import id.my.sendiko.fintrack.analysis.domain.model.WalletBreakdownItem
import id.my.sendiko.fintrack.analysis.presentation.components.AnalysisDateRangePickerDialog
import id.my.sendiko.fintrack.analysis.presentation.components.CashflowCard
import id.my.sendiko.fintrack.analysis.presentation.components.CategoryBreakdownCard
import id.my.sendiko.fintrack.analysis.presentation.components.MonthlyHistoryChartCard
import id.my.sendiko.fintrack.analysis.presentation.components.OfflineFallbackBanner
import id.my.sendiko.fintrack.analysis.presentation.components.PeriodFilterBar
import id.my.sendiko.fintrack.analysis.presentation.components.SpendingHeroCard
import id.my.sendiko.fintrack.analysis.presentation.components.TopExpensesCard
import id.my.sendiko.fintrack.analysis.presentation.components.WalletBreakdownCard
import id.my.sendiko.fintrack.core.navigation.FormTransactionDestination
import id.my.sendiko.fintrack.core.navigation.ListTransactionDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.buttons.RoundedIconButton
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.aliceBlue
import id.my.sendiko.fintrack.core.presentation.theme.icon
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalysisScreen(
    state: AnalysisState,
    onEvent: (AnalysisEvent) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigate: (Any) -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(AnalysisEvent.OnLoad)
    }

    if (state.showCustomDatePicker) {
        AnalysisDateRangePickerDialog(
            onApply = { start, end ->
                onEvent(AnalysisEvent.OnApplyCustomRange(start, end))
            },
            onDismiss = {
                onEvent(AnalysisEvent.OnDismissCustomRangePicker)
            },
        )
    }

    NotificationBox(
        message = "",
        isLoading = state.isLoading && !state.hasAnyContent,
    ) {
        Scaffold(
            containerColor = utilityWhite,
            contentColor = secondaryBlue,
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = utilityWhite,
                        titleContentColor = utilityBlack,
                        actionIconContentColor = icon,
                    ),
                    title = {
                        Text(
                            text = stringResource(Res.string.analysis_title),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    navigationIcon = {
                        RoundedIconButton(
                            modifier = Modifier.padding(start = 8.dp),
                            icon = Icons.AutoMirrored.Default.ArrowBack,
                            onClick = onNavigateBack,
                            contentDescription = stringResource(Res.string.back),
                        )
                    },
                )
            },
        ) { paddingValues ->
            PullToRefreshBox(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                isRefreshing = state.isRefreshing,
                onRefresh = { onEvent(AnalysisEvent.OnRefresh) },
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 28.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (state.isOfflineFallback) {
                        item(key = "offline_banner") {
                            OfflineFallbackBanner(
                                onRetry = { onEvent(AnalysisEvent.OnRefresh) },
                            )
                        }
                    }

                    item(key = "period_filter") {
                        PeriodFilterBar(
                            selectedRangeType = state.selectedRangeType,
                            resolvedRange = state.resolvedRange,
                            includeTransfers = state.includeTransfers,
                            onSelectRange = { onEvent(AnalysisEvent.OnSelectRange(it)) },
                            onToggleIncludeTransfers = {
                                onEvent(AnalysisEvent.OnToggleIncludeTransfers)
                            },
                        )
                    }

                    if (!state.hasAnyContent && !state.isLoading) {
                        item(key = "empty_state") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp, horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.analysis_no_data),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = icon,
                                    ),
                                    textAlign = TextAlign.Center,
                                )
                                TextButton(onClick = { onEvent(AnalysisEvent.OnRefresh) }) {
                                    Text(
                                        text = stringResource(Res.string.analysis_retry),
                                        color = primaryOrange,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    } else {
                        item(key = "spending_hero") {
                            SpendingHeroCard(
                                spending = state.spending,
                                cashflow = state.cashflow,
                            )
                        }

                        state.spending?.history?.let { history ->
                            item(key = "history_chart") {
                                MonthlyHistoryChartCard(months = history.months)
                            }
                        }

                        item(key = "cashflow_card") {
                            CashflowCard(cashflow = state.cashflow)
                        }

                        state.spending?.let { spending ->
                            item(key = "category_breakdown") {
                                CategoryBreakdownCard(
                                    categories = spending.categories,
                                    totalSpending = spending.totalSpending,
                                    showUnusedCategories = state.showUnusedCategories,
                                    onToggleUnusedCategories = {
                                        onEvent(AnalysisEvent.OnToggleUnusedCategories)
                                    },
                                )
                            }
                        }

                        item(key = "wallet_breakdown") {
                            WalletBreakdownCard(items = state.walletBreakdown)
                        }

                        item(key = "top_expenses") {
                            TopExpensesCard(
                                expenses = state.topExpenses,
                                onTransactionClick = { tx ->
                                    onNavigate(
                                        FormTransactionDestination(
                                            type = tx.type.name,
                                            id = tx.id,
                                        ),
                                    )
                                },
                                onSeeAllClick = {
                                    val range = state.resolvedRange
                                    onNavigate(
                                        ListTransactionDestination(
                                            year = range?.startDate?.year,
                                            month = range?.startDate?.month?.ordinal?.plus(1),
                                        ),
                                    )
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun AnalysisScreenPreview() {
    FinTrackTheme {
        val sampleRange = AnalysisDateRange(
            type = AnalysisRangeType.MONTH,
            startDate = LocalDate(2026, 12, 1),
            endDate = LocalDate(2026, 12, 31),
        )
        AnalysisScreen(
            state = AnalysisState(
                resolvedRange = sampleRange,
                spendingFromCache = true,
                spending = SpendingAnalysis(
                    totalSpending = 2_450_000.0,
                    range = sampleRange,
                    categories = listOf(
                        CategorySpending(
                            id = "1",
                            name = "Food",
                            colorHex = "#10B981",
                            icon = "restaurant",
                            amount = 1_600_000.0,
                            budget = 2_000_000.0,
                            percentageOfTotal = 65.3,
                            percentageOfBudget = 80.0,
                        ),
                        CategorySpending(
                            id = "2",
                            name = "Transport",
                            colorHex = "#3B82F6",
                            icon = "directions_car",
                            amount = 850_000.0,
                            budget = 1_000_000.0,
                            percentageOfTotal = 34.7,
                            percentageOfBudget = 85.0,
                        ),
                        CategorySpending(
                            id = "3",
                            name = "Shopping",
                            colorHex = "#FE7743",
                            icon = "shopping_bag",
                            amount = 0.0,
                            budget = 500_000.0,
                            percentageOfTotal = 0.0,
                            percentageOfBudget = 0.0,
                        ),
                    ),
                    history = SpendingHistory(
                        momChangePercentage = -12.5,
                        months = listOf(
                            MonthlySpendingPoint("JUL", 1_900_000.0),
                            MonthlySpendingPoint("AUG", 2_200_000.0),
                            MonthlySpendingPoint("SEP", 2_050_000.0),
                            MonthlySpendingPoint("OCT", 2_400_000.0),
                            MonthlySpendingPoint("NOV", 2_800_000.0),
                            MonthlySpendingPoint("DEC", 2_450_000.0),
                        ),
                    ),
                ),
                cashflow = CashflowSummary(
                    totalIncome = 5_000_000.0,
                    totalExpense = 2_450_000.0,
                    netAmount = 2_550_000.0,
                    buckets = listOf(
                        CashflowBucket("W1", 3_500_000.0, 600_000.0),
                        CashflowBucket("W2", 500_000.0, 750_000.0),
                        CashflowBucket("W3", 1_000_000.0, 650_000.0),
                        CashflowBucket("W4", 0.0, 450_000.0),
                    ),
                ),
                walletBreakdown = listOf(
                    WalletBreakdownItem(
                        wallet = Wallet("w1", "Main Card", "Daily", "card", 5_200_000.0, "1234"),
                        income = 4_000_000.0,
                        expense = 1_800_000.0,
                        shareOfExpensePercentage = 73.5,
                    ),
                    WalletBreakdownItem(
                        wallet = Wallet("w2", "GoPay", "Transport", "e-money", 450_000.0, "0812"),
                        income = 1_000_000.0,
                        expense = 650_000.0,
                        shareOfExpensePercentage = 26.5,
                    ),
                ),
            ),
            onEvent = {},
            onNavigateBack = {},
            onNavigate = {},
        )
    }
}
