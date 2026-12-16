package id.my.sendiko.fintrack.budget.form.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.budget_created
import id.my.sendiko.fintrack.budget.core.domain.BudgetRepository
import id.my.sendiko.fintrack.budget.core.presentation.util.parseLocalDateOrNull
import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import id.my.sendiko.fintrack.core.presentation.UiText
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant

class FormBudgetViewModel(
    private val budgetRepository: BudgetRepository,
    private val walletRepository: WalletRepository,
) : ViewModel() {

    private val _wallets = walletRepository.observeWallets()
    private val _state = MutableStateFlow(FormBudgetState())
    val state = combine(_state, _wallets) { state, wallets ->
        state.copy(wallets = wallets)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FormBudgetState())

    fun onEvent(event: FormBudgetEvent) {
        when (event) {
            FormBudgetEvent.OnLoadWallets -> loadWallets()
            is FormBudgetEvent.OnWalletChosen -> chooseWallet(event.wallet)
            is FormBudgetEvent.OnStartDatePickerClicked -> showStartDatePicker(event.visible)
            is FormBudgetEvent.OnEndDatePickerClicked -> showEndDatePicker(event.visible)
            is FormBudgetEvent.OnStartDateConfirmed -> onStartDateConfirmed(event.date)
            is FormBudgetEvent.OnEndDateConfirmed -> onEndDateConfirmed(event.date)
            is FormBudgetEvent.OnStartDateMillisSelected -> onStartDateMillisSelected(event.millis)
            is FormBudgetEvent.OnEndDateMillisSelected -> onEndDateMillisSelected(event.millis)
            is FormBudgetEvent.OnDurationPresetSelected -> onDurationPresetSelected(event.preset)
            is FormBudgetEvent.OnAmountChanged -> onAmountChanged(event.amount)
            is FormBudgetEvent.OnAmountValueChanged -> onAmountValueChanged(event.amount)
            is FormBudgetEvent.OnNumberPressed -> handleNumberPress(event.number)
            FormBudgetEvent.OnBackspace -> handleBackspace()
            FormBudgetEvent.OnSave -> onSave()
        }
    }

    private fun chooseWallet(wallet: Wallet) = _state.update {
        it.copy(selectedWallet = wallet)
    }

    private fun setLoading(isLoading: Boolean) = _state.update {
        it.copy(isLoading = isLoading)
    }

    private fun loadWallets() = viewModelScope.launch {
        if (state.value.wallets.isEmpty()) {
            setLoading(true)
        }
        walletRepository.syncWallets(force = false)
            .onError { error ->
                if (state.value.wallets.isEmpty()) {
                    _state.update { it.copy(message = error.asUiText()) }
                }
            }
        setLoading(false)
    }

    private fun showStartDatePicker(visible: Boolean) {
        _state.update { it.copy(isStartDatePickerOpen = visible) }
    }

    private fun showEndDatePicker(visible: Boolean) {
        _state.update { it.copy(isEndDatePickerOpen = visible) }
    }

    private fun onStartDateConfirmed(date: String) {
        _state.update { current ->
            updateDateState(current.copy(startDate = date))
        }
    }

    private fun onEndDateConfirmed(date: String) {
        _state.update { current ->
            updateDateState(current.copy(endDate = date))
        }
    }

    private fun onStartDateMillisSelected(millis: Long) {
        val date = formatMillisToDate(millis)
        _state.update { current ->
            updateDateState(
                current.copy(
                    startDate = date,
                    isStartDatePickerOpen = false,
                ),
            )
        }
    }

    private fun onEndDateMillisSelected(millis: Long) {
        val date = formatMillisToDate(millis)
        _state.update { current ->
            updateDateState(
                current.copy(
                    endDate = date,
                    isEndDatePickerOpen = false,
                ),
            )
        }
    }

    private fun onDurationPresetSelected(preset: BudgetDurationPreset) {
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        val (start, end) = preset.toDateRange(today)
        _state.update { current ->
            updateDateState(
                current.copy(
                    startDate = start.toString(),
                    endDate = end.toString(),
                ),
            )
        }
    }

    private fun onAmountChanged(amount: String) {
        _state.update {
            it.copy(
                amount = amount,
                amountValue = amount.toDoubleOrNull() ?: 0.0,
            )
        }
    }

    private fun onAmountValueChanged(amount: Double) {
        val formatted = if (amount <= 0.0) "0.0" else amount.toLong().toString()
        _state.update {
            it.copy(
                amount = formatted,
                amountValue = amount.coerceAtLeast(0.0),
            )
        }
    }

    private fun handleNumberPress(number: String) {
        val updated = if (_state.value.amount == "0.0") {
            number
        } else {
            _state.value.amount + number
        }
        onAmountChanged(updated)
    }

    private fun handleBackspace() {
        val updated = if (state.value.amount != "0.0") {
            state.value.amount.dropLast(1).ifEmpty { "0.0" }
        } else {
            "0.0"
        }
        onAmountChanged(updated)
    }

    private fun onSave() = viewModelScope.launch {
        setLoading(true)
        if (state.value.selectedWallet != null) {
            budgetRepository.postBudget(
                amount = state.value.amount.toDoubleOrNull()?.toInt() ?: 0,
                startDate = state.value.startDate,
                endDate = state.value.endDate,
                walletId = state.value.selectedWallet!!.id,
            )
                .onSuccess {
                    _state.update {
                        it.copy(
                            isSuccess = true,
                            message = UiText.CmpStringResource(Res.string.budget_created),
                        )
                    }
                }
                .onError { error ->
                    _state.update {
                        it.copy(message = error.asUiText())
                    }
                }
        }
        setLoading(false)
    }

    private fun updateDateState(state: FormBudgetState): FormBudgetState {
        val start = state.startDate.parseLocalDateOrNull()
        val end = state.endDate.parseLocalDateOrNull()
        val durationDays = if ((start != null) && (end != null)) {
            (start.daysUntil(end) + 1).takeIf { it > 0 }
        } else {
            null
        }
        val today = Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .date
        val selectedPreset = if ((start != null) && (end != null)) {
            BudgetDurationPreset.entries.firstOrNull { preset ->
                val (presetStart, presetEnd) = preset.toDateRange(today)
                (start == presetStart) && (end == presetEnd)
            }
        } else {
            null
        }
        return state.copy(
            startDateMillis = start?.toEpochMillis(),
            endDateMillis = end?.toEpochMillis(),
            durationDays = durationDays,
            selectedPreset = selectedPreset,
        )
    }

    private fun BudgetDurationPreset.toDateRange(today: LocalDate): Pair<LocalDate, LocalDate> {
        return when (this) {
            BudgetDurationPreset.SEVEN_DAYS -> today to (today + DatePeriod(days = 6))
            BudgetDurationPreset.FOURTEEN_DAYS -> today to (today + DatePeriod(days = 13))
            BudgetDurationPreset.THIRTY_DAYS -> today to (today + DatePeriod(days = 29))
            BudgetDurationPreset.THIS_MONTH -> {
                val firstDay = LocalDate(today.year, today.month, 1)
                val lastDay = firstDay + DatePeriod(months = 1) - DatePeriod(days = 1)
                firstDay to lastDay
            }
        }
    }

    private fun LocalDate.toEpochMillis(): Long {
        return LocalDateTime(
            date = this,
            time = LocalTime(0, 0),
        ).toInstant(TimeZone.UTC).toEpochMilliseconds()
    }

    private fun formatMillisToDate(millis: Long): String {
        val instant = Instant.fromEpochMilliseconds(millis)
        return instant.toLocalDateTime(TimeZone.UTC).date.toString()
    }
}
