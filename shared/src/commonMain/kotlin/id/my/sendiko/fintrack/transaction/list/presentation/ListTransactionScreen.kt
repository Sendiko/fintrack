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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.clear_search
import fintrack.composeapp.generated.resources.empty_transaction
import fintrack.composeapp.generated.resources.list_transaction_title
import fintrack.composeapp.generated.resources.search_transaction_hint
import id.my.sendiko.fintrack.core.navigation.FormTransactionDestination
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.transaction.core.presentation.TransactionTopBar
import id.my.sendiko.fintrack.transaction.list.presentation.components.TransactionTypeFilter
import id.my.sendiko.fintrack.transaction.presentation.components.TransactionCard
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListTransactionScreen(
    state: ListTransactionState,
    onEvent: (ListTransactionEvent) -> Unit,
    onNavigate: (Any?) -> Unit
) {

    LaunchedEffect(true) {
        onEvent(ListTransactionEvent.LoadData)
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
                        TransactionTypeFilter(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            selectedType = state.selectedType,
                            onTypeSelected = { type ->
                                onEvent(ListTransactionEvent.OnTypeChanged(type))
                            },
                        )
                        Spacer(Modifier.height(16.dp))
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
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(state.transactions, key = { it.transaction.id }) { transaction ->
                                TransactionCard(
                                    transaction = transaction,
                                    onClick = { onNavigate(FormTransactionDestination(it.type.name, it.id)) }
                                )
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