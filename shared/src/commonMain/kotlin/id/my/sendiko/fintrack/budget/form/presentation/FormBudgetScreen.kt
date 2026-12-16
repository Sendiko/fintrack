package id.my.sendiko.fintrack.budget.form.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_period_label
import fintrack.composeapp.generated.resources.cancel
import fintrack.composeapp.generated.resources.choose_wallet_label
import fintrack.composeapp.generated.resources.confirm
import fintrack.composeapp.generated.resources.create
import fintrack.composeapp.generated.resources.end_form_label
import fintrack.composeapp.generated.resources.form_budget_title
import fintrack.composeapp.generated.resources.start_form_label
import id.my.sendiko.fintrack.budget.core.presentation.components.BudgetTopBar
import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetAmountCard
import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDateSelectorCard
import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationChips
import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.buttons.PrimaryButton
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityBlack
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import id.my.sendiko.fintrack.wallet.core.presentation.components.WalletDropdown
import org.jetbrains.compose.resources.stringResource

@ExperimentalMaterial3Api
@Composable
fun FormBudgetScreen(
    state: FormBudgetState,
    onEvent: (FormBudgetEvent) -> Unit,
    onNavigateBack: () -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(FormBudgetEvent.OnLoadWallets)
    }

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            onNavigateBack()
        }
    }

    if (state.isStartDatePickerOpen) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.startDateMillis,
        )
        DatePickerDialog(
            onDismissRequest = {
                onEvent(FormBudgetEvent.OnStartDatePickerClicked(visible = false))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onEvent(FormBudgetEvent.OnStartDateMillisSelected(millis))
                        } ?: onEvent(FormBudgetEvent.OnStartDatePickerClicked(visible = false))
                    },
                ) {
                    Text(stringResource(Res.string.confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onEvent(FormBudgetEvent.OnStartDatePickerClicked(visible = false))
                    },
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (state.isEndDatePickerOpen) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.endDateMillis,
        )
        DatePickerDialog(
            onDismissRequest = {
                onEvent(FormBudgetEvent.OnEndDatePickerClicked(visible = false))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onEvent(FormBudgetEvent.OnEndDateMillisSelected(millis))
                        } ?: onEvent(FormBudgetEvent.OnEndDatePickerClicked(visible = false))
                    },
                ) {
                    Text(stringResource(Res.string.confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onEvent(FormBudgetEvent.OnEndDatePickerClicked(visible = false))
                    },
                ) {
                    Text(stringResource(Res.string.cancel))
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    NotificationBox(
        message = state.message.asComposableString(),
        isLoading = state.isLoading,
        content = {
            Scaffold(
                containerColor = utilityWhite,
                contentColor = secondaryBlue,
                topBar = {
                    BudgetTopBar(
                        title = stringResource(Res.string.form_budget_title),
                        onNavigateBack = onNavigateBack,
                    )
                },
                bottomBar = {
                    PrimaryButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(16.dp),
                        onClick = { onEvent(FormBudgetEvent.OnSave) },
                        text = stringResource(Res.string.create),
                    )
                },
            ) { innerPadding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = innerPadding.calculateTopPadding() + 16.dp,
                        start = 16.dp,
                        end = 16.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    item(key = "budget_amount") {
                        BudgetAmountCard(
                            amount = state.amountValue,
                            durationDays = state.durationDays,
                            onAmountChange = { newAmount ->
                                onEvent(FormBudgetEvent.OnAmountValueChanged(newAmount))
                            },
                        )
                    }

                    item(key = "wallet_selector") {
                        Column {
                            Text(
                                text = stringResource(Res.string.choose_wallet_label),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = utilityBlack,
                                ),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            WalletDropdown(
                                wallet = state.selectedWallet,
                                wallets = state.wallets,
                                onWalletSelected = { wallet ->
                                    onEvent(FormBudgetEvent.OnWalletChosen(wallet))
                                },
                            )
                        }
                    }

                    item(key = "budget_period") {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.budget_period_label),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = utilityBlack,
                                ),
                            )

                            BudgetDurationChips(
                                selectedPreset = state.selectedPreset,
                                onPresetSelected = { preset ->
                                    onEvent(FormBudgetEvent.OnDurationPresetSelected(preset))
                                },
                            )

                            BudgetDateSelectorCard(
                                label = stringResource(Res.string.start_form_label),
                                date = state.startDate,
                                onClick = {
                                    onEvent(FormBudgetEvent.OnStartDatePickerClicked(visible = true))
                                },
                            )

                            BudgetDateSelectorCard(
                                label = stringResource(Res.string.end_form_label),
                                date = state.endDate,
                                onClick = {
                                    onEvent(FormBudgetEvent.OnEndDatePickerClicked(visible = true))
                                },
                            )
                        }
                    }
                }
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun FormBudgetScreenPrev() {
    val sampleWallet = Wallet(
        id = "1",
        name = "GoPay Wallet",
        purpose = "Daily",
        type = WalletType.E_MONEY.name,
        amount = 4_200_000.0,
        number = "08123456789",
    )
    FinTrackTheme {
        FormBudgetScreen(
            state = FormBudgetState(
                isLoading = false,
                amount = "1500000",
                amountValue = 1_500_000.0,
                startDate = "2026-12-01",
                endDate = "2026-12-31",
                durationDays = 31,
                selectedPreset = BudgetDurationPreset.THIS_MONTH,
                wallets = listOf(sampleWallet),
                selectedWallet = sampleWallet,
            ),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}
