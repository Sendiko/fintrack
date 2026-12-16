package id.my.sendiko.fintrack.budget.detail.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_detail_title
import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.budget.core.presentation.components.BudgetLimitCard
import id.my.sendiko.fintrack.budget.core.presentation.components.BudgetTopBar
import id.my.sendiko.fintrack.budget.detail.presentation.components.BudgetDailyBreakdownCard
import id.my.sendiko.fintrack.budget.detail.presentation.components.BudgetPeriodOverviewCard
import id.my.sendiko.fintrack.budget.detail.presentation.components.EmptyDetailBudgetContent
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

@Composable
fun DetailBudgetScreen(
    budgetId: String,
    state: DetailBudgetState,
    onEvent: (DetailBudgetEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    LaunchedEffect(budgetId) {
        if (budgetId.isNotBlank()) {
            onEvent(DetailBudgetEvent.OnLoad(budgetId))
        }
    }

    NotificationBox(
        message = state.message.asComposableString(),
        isLoading = state.isLoading,
    ) {
        Scaffold(
            containerColor = utilityWhite,
            contentColor = secondaryBlue,
            topBar = {
                BudgetTopBar(
                    title = stringResource(Res.string.budget_detail_title),
                    onNavigateBack = onNavigateBack,
                )
            },
        ) { paddingValues ->
            PullToRefreshBox(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                isRefreshing = state.isRefreshing,
                onRefresh = { onEvent(DetailBudgetEvent.OnRefresh(state.budgetId)) },
            ) {
                val budget = state.budget
                if ((budget == null) && !state.isLoading) {
                    EmptyDetailBudgetContent(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                    )
                } else if (budget != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            top = 12.dp,
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 24.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item(key = "hero_card") {
                            BudgetLimitCard(
                                summary = budget.summary,
                                startDate = budget.startDate,
                                endDate = budget.endDate,
                            )
                        }

                        item(key = "period_overview") {
                            BudgetPeriodOverviewCard(
                                budget = budget,
                                limitAmount = state.limitAmount,
                                remainingPercentage = state.remainingPercentage,
                            )
                        }

                        if (state.showDailyBreakdown) {
                            item(key = "daily_breakdown") {
                                BudgetDailyBreakdownCard(
                                    summary = budget.summary,
                                    dailyRemainingPercentage = state.dailyRemainingPercentage,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun DetailBudgetScreenPrev() {
    FinTrackTheme {
        DetailBudgetScreen(
            budgetId = "1",
            state = DetailBudgetState(
                isLoading = false,
                budget = Budget(
                    id = "1",
                    amount = 2_000_000,
                    startDate = "2026-12-01",
                    endDate = "2026-12-31",
                    summary = Summary(
                        totalAmount = 2_000_000,
                        remainingAmount = 1_350_000,
                        spent = 650_000,
                        remainingDays = 15,
                        spentToday = 45_000,
                        remainingToday = 45_000.0,
                        isActive = true,
                        todayBudget = 90_000.0,
                        dailyPercentageUsed = 50,
                        totalPercentageUsed = 33,
                    ),
                ),
                limitAmount = 2_000_000.0,
                remainingPercentage = 67,
                dailyRemainingPercentage = 50,
                showDailyBreakdown = true,
            ),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}
