package id.my.sendiko.fintrack.transaction.list.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.clear_search
import fintrack.composeapp.generated.resources.empty_transaction
import fintrack.composeapp.generated.resources.list_transaction_title
import fintrack.composeapp.generated.resources.search_transaction_hint
import id.my.sendiko.fintrack.category.core.domain.model.Category
import id.my.sendiko.fintrack.core.navigation.FormTransactionDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionWithCategoryAndWallet
import id.my.sendiko.fintrack.transaction.core.presentation.TransactionTopBar
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionDateDivider
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionMonth
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionSummaryCard
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionTypeFilter
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionWalletFilter
import id.my.sendiko.fintrack.transaction.presentation.components.TransactionCard
import id.my.sendiko.fintrack.wallet.core.domain.Wallet
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.Month
import org.jetbrains.compose.resources.stringResource

@Composable
fun ListTransactionScreen(
    state: ListTransactionState,
    onEvent: (ListTransactionEvent) -> Unit,
    onNavigate: (Any?) -> Unit
) {

    LaunchedEffect(true) {
        onEvent(ListTransactionEvent.LoadData)
    }

    val groupedTransactions = remember(state.transactions) {
        state.transactions.groupBy { it.transaction.createdAt.date }
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading,
        content = {
            Scaffold(
                containerColor = utilityWhite,
                contentColor = secondaryBlue,
                topBar = {
                    TransactionTopBar(
                        title = stringResource(Res.string.list_transaction_title),
                        onNavigateBack = { onNavigate(null) }
                    )
                }
            ) { paddingValues ->
                PullToRefreshBox(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    isRefreshing = state.isLoading,
                    onRefresh = { onEvent(ListTransactionEvent.OnRefresh) },
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        TransactionSummaryCard(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            selectedMonth = state.selectedMonth,
                            availableMonths = state.availableMonths,
                            totalIncome = state.totalIncome,
                            totalExpense = state.totalExpense,
                            netAmount = state.netAmount,
                            onMonthSelected = { month ->
                                onEvent(ListTransactionEvent.OnMonthSelected(month))
                            },
                        )
                        Spacer(Modifier.height(12.dp))
                        TransactionTypeFilter(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            selectedType = state.selectedType,
                            onTypeSelected = { type ->
                                onEvent(ListTransactionEvent.OnTypeChanged(type))
                            },
                        )
                        Spacer(Modifier.height(12.dp))
                        BaseTextField(
                            modifier = Modifier.fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            value = state.searchQuery,
                            onValueChange = { onEvent(ListTransactionEvent.OnSearchQueryChanged(it)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = stringResource(Res.string.search_transaction_hint)
                                )
                            },
                            hint = stringResource(Res.string.search_transaction_hint),
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onEvent(ListTransactionEvent.OnSearchQueryChanged("")) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = stringResource(Res.string.clear_search)
                                        )
                                    }
                                } else {
                                    IconButton(
                                        onClick = { }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FilterList,
                                            contentDescription = ""
                                        )
                                    }
                                }
                            }
                        )
                        if (state.wallets.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            TransactionWalletFilter(
                                wallets = state.wallets,
                                selectedWalletId = state.selectedWalletId,
                                onWalletSelected = { walletId ->
                                    onEvent(ListTransactionEvent.OnWalletSelected(walletId))
                                },
                            )
                        }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            groupedTransactions.forEach { (date, dayTransactions) ->
                                val dayTotal = dayTransactions.sumOf { item ->
                                    when (state.selectedType) {
                                        TransactionType.INCOME, TransactionType.EXPENSE ->
                                            item.transaction.amount.toDouble()
                                        null -> when (item.transaction.type) {
                                            TransactionType.INCOME -> item.transaction.amount.toDouble()
                                            TransactionType.EXPENSE -> -item.transaction.amount.toDouble()
                                        }
                                    }
                                }
                                item(key = "header_$date") {
                                    TransactionDateDivider(
                                        date = date,
                                        totalAmount = dayTotal,
                                    )
                                }
                                items(
                                    items = dayTransactions,
                                    key = { it.transaction.id },
                                ) { transaction ->
                                    TransactionCard(
                                        transaction = transaction,
                                        onClick = {
                                            onNavigate(
                                                FormTransactionDestination(it.type.name, it.id)
                                            )
                                        }
                                    )
                                }
                            }
                            if (state.transactions.isEmpty()) {
                                item {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = stringResource(Res.string.empty_transaction),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )

}

@Preview
@Composable
private fun ListTransactionScreenPreview() {
    val dec3Morning = LocalDateTime(2026, 12, 3, 9, 30)
    val dec3Afternoon = LocalDateTime(2026, 12, 3, 14, 15)
    val dec2Evening = LocalDateTime(2026, 12, 2, 19, 45)
    val mainWallet = Wallet(
        id = "w1",
        name = "Jago Main",
        purpose = "Daily",
        type = WalletType.CARD.name,
        amount = 12_500_000.0,
        number = "1023243545",
    )
    val eMoneyWallet = Wallet(
        id = "w2",
        name = "GoPay",
        purpose = "Spending",
        type = WalletType.E_MONEY.name,
        amount = 850_000.0,
        number = "08123456789",
    )
    val sampleTransactions = listOf(
        TransactionWithCategoryAndWallet(
            transaction = Transaction(
                id = "t1",
                name = "Point Coffee",
                amount = 28_000f,
                type = TransactionType.EXPENSE,
                categoryId = "c1",
                userId = "u1",
                walletId = "w2",
                createdAt = dec3Afternoon,
            ),
            category = Category(
                id = "c1",
                name = "Food & Drink",
                icon = "local_cafe",
                color = Color(0xFFEF4444),
            ),
            wallet = eMoneyWallet,
        ),
        TransactionWithCategoryAndWallet(
            transaction = Transaction(
                id = "t2",
                name = "Monthly Salary",
                amount = 8_500_000f,
                type = TransactionType.INCOME,
                categoryId = "c2",
                userId = "u1",
                walletId = "w1",
                createdAt = dec3Morning,
            ),
            category = Category(
                id = "c2",
                name = "Salary",
                icon = "payments",
                color = Color(0xFF10B981),
            ),
            wallet = mainWallet,
        ),
        TransactionWithCategoryAndWallet(
            transaction = Transaction(
                id = "t3",
                name = "Electricity Bill",
                amount = 350_000f,
                type = TransactionType.EXPENSE,
                categoryId = "c3",
                userId = "u1",
                walletId = "w1",
                createdAt = dec2Evening,
            ),
            category = Category(
                id = "c3",
                name = "Utilities & Bills",
                icon = "bolt",
                color = Color(0xFFD97706),
            ),
            wallet = mainWallet,
        ),
    )

    FinTrackTheme {
        ListTransactionScreen(
            state = ListTransactionState(
                transactions = sampleTransactions,
                wallets = listOf(mainWallet, eMoneyWallet),
                selectedMonth = TransactionMonth(2026, Month.DECEMBER),
                availableMonths = listOf(TransactionMonth(2026, Month.DECEMBER)),
                totalIncome = 8_500_000.0,
                totalExpense = 378_000.0,
                netAmount = 8_122_000.0,
            ),
            onEvent = {},
            onNavigate = {},
        )
    }
}