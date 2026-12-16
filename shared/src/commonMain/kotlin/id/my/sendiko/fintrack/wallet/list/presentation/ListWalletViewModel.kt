package id.my.sendiko.fintrack.wallet.list.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.wallet_number_copied
import id.my.sendiko.fintrack.core.network.utils.asUiText
import id.my.sendiko.fintrack.core.network.utils.onError
import id.my.sendiko.fintrack.core.network.utils.onSuccess
import id.my.sendiko.fintrack.wallet.core.domain.WalletRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class ListWalletViewModel(
    private val repository: WalletRepository
) : ViewModel() {

    private val _token = repository.getToken()
    private val _userId = repository.getUserId()
    private val _wallets = repository.observeWallets()
    private val _state = MutableStateFlow(ListWalletState())
    val state = combine(_token, _userId, _wallets, _state) { token, userId, wallets, state ->
        state.copy(token = token, userId = userId, wallets = wallets)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ListWalletState())

    fun onEvent(event: ListWalletEvent) {
        when (event) {
            ListWalletEvent.OnLoadData -> syncData(force = false)
            ListWalletEvent.OnRefresh -> syncData(force = true)
            is ListWalletEvent.OnBalanceViewChanged -> changeBalanceView(event.isVisible)
            is ListWalletEvent.OnShowDeleteDialog -> showDeleteDialog(event.walletId)
            ListWalletEvent.OnDismissDeleteDialog -> dismissDeleteDialog()
            ListWalletEvent.OnDelete -> deleteWallet()
            ListWalletEvent.OnNumberCopied -> onNumberCopied()
            ListWalletEvent.ClearMessage -> clearMessage()
        }
    }

    private fun onNumberCopied() {
        viewModelScope.launch {
            val copiedMessage = getString(Res.string.wallet_number_copied)
            _state.update { it.copy(message = copiedMessage) }
        }
    }

    private fun clearMessage() {
        _state.update { it.copy(message = "") }
    }

    private fun setLoading(loading: Boolean) {
        _state.update { it.copy(isLoading = loading) }
    }

    private fun showDeleteDialog(walletId: String) {
        _state.update { it.copy(showDeleteDialog = true, walletId = walletId) }
    }

    private fun dismissDeleteDialog() {
        _state.update { it.copy(showDeleteDialog = false) }
    }

    private fun changeBalanceView(visible: Boolean) {
        _state.update { it.copy(balanceVisible = visible) }
    }

    private fun syncData(force: Boolean) {
        viewModelScope.launch {
            if (force || state.value.wallets.isEmpty()) {
                setLoading(true)
            }
            repository.syncWallets(force = force)
                .onError { error ->
                    _state.update {
                        it.copy(message = error.asUiText().asString())
                    }
                }
            setLoading(false)
        }
    }

    private fun deleteWallet() {
        viewModelScope.launch {
            setLoading(true)
            dismissDeleteDialog()
            repository.deleteWallet(state.value.walletId)
                .onSuccess { result ->
                    _state.update { it.copy(message = result) }
                }
                .onError { error ->
                    _state.update { it.copy(message = error.asUiText().asString()) }
                }
            setLoading(false)
        }
    }

}
