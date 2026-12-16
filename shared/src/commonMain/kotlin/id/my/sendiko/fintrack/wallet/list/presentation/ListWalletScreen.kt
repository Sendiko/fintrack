package id.my.sendiko.fintrack.wallet.list.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.cancel
import fintrack.composeapp.generated.resources.confirm
import fintrack.composeapp.generated.resources.create_wallet_title
import fintrack.composeapp.generated.resources.delete_wallet_body
import fintrack.composeapp.generated.resources.delete_wallet_headline
import fintrack.composeapp.generated.resources.empty_wallet
import fintrack.composeapp.generated.resources.wallet_list_title
import id.my.sendiko.fintrack.core.navigation.FormWalletDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.buttons.RoundedIconButton
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.wallet.form.presentation.components.FormWalletTopBar
import id.my.sendiko.fintrack.wallet.list.presentation.components.EditableWalletCard
import id.my.sendiko.fintrack.wallet.list.presentation.components.WalletLiquidityCard
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListWalletScreen(
    state: ListWalletState,
    onEvent: (ListWalletEvent) -> Unit,
    onNavigate: (Any?) -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(ListWalletEvent.OnLoadData)
    }

    LaunchedEffect(state.message) {
        if (state.message.isNotBlank()) {
            delay(2.seconds)
            onEvent(ListWalletEvent.ClearMessage)
        }
    }

    if (state.showDeleteDialog) {
        BasicAlertDialog(
            onDismissRequest = { onEvent(ListWalletEvent.OnDismissDeleteDialog) },
            content = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.delete_wallet_headline),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = stringResource(Res.string.delete_wallet_body),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                shape = RoundedCornerShape(
                                    topEnd = 4.dp,
                                    topStart = 8.dp,
                                    bottomEnd = 4.dp,
                                    bottomStart = 8.dp
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = secondaryBlue,
                                ),
                                border = BorderStroke(1.dp, secondaryBlue),
                                onClick = { onEvent(ListWalletEvent.OnDismissDeleteDialog) },
                                modifier = Modifier.weight(2f),
                            ) {
                                Text(stringResource(Res.string.cancel))
                            }
                            Spacer(Modifier.width(2.dp))
                            Button(
                                modifier = Modifier.weight(3f),
                                shape = RoundedCornerShape(
                                    topStart = 4.dp,
                                    topEnd = 8.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 8.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = redError,
                                    contentColor = utilityWhite
                                ),
                                onClick = { onEvent(ListWalletEvent.OnDelete) }
                            ) {
                                Text(stringResource(Res.string.confirm))
                            }
                        }
                    }
                }
            }
        )
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading
    ) {
        Scaffold(
            containerColor = utilityWhite,
            topBar = {
                FormWalletTopBar(
                    title = stringResource(Res.string.wallet_list_title),
                    onNavigate = {
                        onNavigate(null)
                    },
                    actions = {
                        RoundedIconButton(
                            modifier = Modifier,
                            icon = Icons.Outlined.Add,
                            onClick = { onNavigate(FormWalletDestination()) },
                            contentDescription = stringResource(Res.string.create_wallet_title)
                        )
                    }
                )
            },
        ) { paddingValues ->
            PullToRefreshBox(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                isRefreshing = state.isLoading,
                onRefresh = { onEvent(ListWalletEvent.OnRefresh) },
            ) {
                if (state.wallets.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "wallet_liquidity_summary") {
                            WalletLiquidityCard(
                                totalBalance = state.totalBalance,
                                balanceVisible = state.balanceVisible,
                                monthlyChangePercentage = state.monthlyChangePercentage,
                                assetAllocation = state.assetAllocation,
                                onToggleBalanceVisibility = {
                                    onEvent(
                                        ListWalletEvent.OnBalanceViewChanged(!state.balanceVisible),
                                    )
                                },
                            )
                        }
                        items(state.wallets, key = { it.id }) { wallet ->
                            EditableWalletCard(
                                wallet = wallet,
                                onEdit = {
                                    onNavigate(FormWalletDestination(wallet.id))
                                },
                                onDelete = {
                                    onEvent(ListWalletEvent.OnShowDeleteDialog(wallet.id))
                                },
                                onCopyNumber = {
                                    onEvent(ListWalletEvent.OnNumberCopied)
                                },
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(Res.string.empty_wallet),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ListWalletScreenPreview() {
    FinTrackTheme {
        ListWalletScreen(
            state = ListWalletState(),
            onEvent = { },
        ) { }
    }
}
