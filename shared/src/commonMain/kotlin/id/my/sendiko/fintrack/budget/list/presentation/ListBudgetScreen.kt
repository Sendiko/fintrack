package id.my.sendiko.fintrack.budget.list.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_active_section
import fintrack.composeapp.generated.resources.budget_history_section
import fintrack.composeapp.generated.resources.budget_label
import fintrack.composeapp.generated.resources.form_budget_title
import id.my.sendiko.fintrack.budget.core.domain.model.Budget
import id.my.sendiko.fintrack.budget.core.domain.model.Summary
import id.my.sendiko.fintrack.budget.core.presentation.components.BudgetLimitCard
import id.my.sendiko.fintrack.budget.core.presentation.components.BudgetTopBar
import id.my.sendiko.fintrack.budget.list.presentation.components.BudgetCard
import id.my.sendiko.fintrack.budget.list.presentation.components.BudgetSectionHeader
import id.my.sendiko.fintrack.budget.list.presentation.components.BudgetSummaryCard
import id.my.sendiko.fintrack.budget.list.presentation.components.EmptyBudgetContent
import id.my.sendiko.fintrack.core.navigation.DetailBudgetDestination
import id.my.sendiko.fintrack.core.navigation.FormBudgetDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import org.jetbrains.compose.resources.stringResource

@Composable
fun ListBudgetScreen(
    state: ListBudgetState,
    onRefresh: () -> Unit = {},
    onNavigate: (Any?) -> Unit,
) {
    NotificationBox(
        message = state.message.asComposableString(),
        isLoading = state.isLoading,
        content = {
            Scaffold(
                containerColor = utilityWhite,
                contentColor = secondaryBlue,
                topBar = {
                    BudgetTopBar(
                        title = stringResource(Res.string.budget_label),
                        onNavigateBack = { onNavigate(null) },
                    )
                },
                floatingActionButton = {
                    if (state.budgets.isNotEmpty()) {
                        FloatingActionButton(
                            onClick = { onNavigate(FormBudgetDestination) },
                            shape = RoundedCornerShape(16.dp),
                            containerColor = primaryOrange,
                            contentColor = utilityWhite,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = stringResource(Res.string.form_budget_title),
                            )
                        }
                    }
                },
            ) { paddingValues ->
                PullToRefreshBox(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    isRefreshing = state.isLoading,
                    onRefresh = onRefresh,
                ) {
                    if (state.budgets.isEmpty()) {
                        EmptyBudgetContent(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            onCreateClick = { onNavigate(FormBudgetDestination) },
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                top = 12.dp,
                                start = 16.dp,
                                end = 16.dp,
                                bottom = 96.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            item(key = "budget_summary") {
                                BudgetSummaryCard(
                                    activeCount = state.activeBudgets.size,
                                    totalLimit = state.totalLimit,
                                    totalSpent = state.totalSpent,
                                    totalRemaining = state.totalRemaining,
                                )
                            }

                            if (state.activeBudgets.isNotEmpty()) {
                                item(key = "active_header") {
                                    BudgetSectionHeader(
                                        title = stringResource(Res.string.budget_active_section),
                                        count = state.activeBudgets.size,
                                    )
                                }
                                items(state.activeBudgets, key = { "active_${it.id}" }) { budget ->
                                    BudgetLimitCard(
                                        summary = budget.summary,
                                        startDate = budget.startDate,
                                        endDate = budget.endDate,
                                        onClick = {
                                            onNavigate(DetailBudgetDestination(budget.id))
                                        },
                                    )
                                }
                            }

                            if (state.pastBudgets.isNotEmpty()) {
                                item(key = "history_header") {
                                    BudgetSectionHeader(
                                        title = stringResource(Res.string.budget_history_section),
                                        count = state.pastBudgets.size,
                                    )
                                }
                                items(state.pastBudgets, key = { "past_${it.id}" }) { budget ->
                                    BudgetCard(
                                        budget = budget,
                                        onClick = {
                                            onNavigate(DetailBudgetDestination(budget.id))
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}

@Preview
@Composable
fun ListBudgetScreenPrev() {
    val activeBudget = Budget(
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
    )
    val pastBudget = Budget(
        id = "2",
        amount = 1_500_000,
        startDate = "2026-11-01",
        endDate = "2026-11-30",
        summary = Summary(
            totalAmount = 1_500_000,
            remainingAmount = 225_000,
            spent = 1_275_000,
            remainingDays = 0,
            spentToday = 0,
            remainingToday = 0.0,
            isActive = false,
            todayBudget = 0.0,
            dailyPercentageUsed = 100,
            totalPercentageUsed = 85,
        ),
    )

    FinTrackTheme {
        ListBudgetScreen(
            state = ListBudgetState(
                isLoading = false,
                budgets = listOf(activeBudget, pastBudget),
                activeBudgets = listOf(activeBudget),
                pastBudgets = listOf(pastBudget),
                totalLimit = 2_000_000.0,
                totalSpent = 650_000.0,
                totalRemaining = 1_350_000.0,
            ),
            onNavigate = {},
        )
    }
}

@Preview
@Composable
private fun ListBudgetScreenEmptyPrev() {
    FinTrackTheme {
        ListBudgetScreen(
            state = ListBudgetState(isLoading = false),
            onNavigate = {},
        )
    }
}
