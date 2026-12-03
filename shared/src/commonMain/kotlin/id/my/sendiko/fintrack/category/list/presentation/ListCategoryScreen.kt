package id.my.sendiko.fintrack.category.list.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fintrack.composeapp.generated.resources.Res
import fintrack.composeapp.generated.resources.back
import fintrack.composeapp.generated.resources.cancel
import fintrack.composeapp.generated.resources.category_name_hint
import fintrack.composeapp.generated.resources.category_name_label
import fintrack.composeapp.generated.resources.clear_search
import fintrack.composeapp.generated.resources.confirm
import fintrack.composeapp.generated.resources.create
import fintrack.composeapp.generated.resources.delete_category_body
import fintrack.composeapp.generated.resources.delete_category_headline
import fintrack.composeapp.generated.resources.empty_category
import fintrack.composeapp.generated.resources.empty_search_category
import fintrack.composeapp.generated.resources.list_category_title
import fintrack.composeapp.generated.resources.search_category_hint
import id.my.sendiko.fintrack.category.core.domain.model.CategoryWithTransactions
import id.my.sendiko.fintrack.category.core.presentation.components.CategoryTopBar
import id.my.sendiko.fintrack.category.list.presentation.components.CategoryCard
import id.my.sendiko.fintrack.core.presentation.NotificationBox
import id.my.sendiko.fintrack.core.presentation.textfields.BaseTextField
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.primaryOrange
import id.my.sendiko.fintrack.core.presentation.theme.redError
import id.my.sendiko.fintrack.core.presentation.theme.secondaryBlue
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.transaction.core.domain.model.Transaction
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListCategoryScreen(
    state: ListCategoryState,
    onEvent: (ListCategoryEvent) -> Unit,
    onNavigateBack: () -> Unit
) {

    LaunchedEffect(true) {
        onEvent(ListCategoryEvent.OnLoadData)
    }

    if (state.showDeleteDialog) {
        BasicAlertDialog(
            onDismissRequest = { onEvent(ListCategoryEvent.OnDismissDeleteDialog) },
            content = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.delete_category_headline),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = stringResource(Res.string.delete_category_body),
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
                                onClick = { onEvent(ListCategoryEvent.OnDismissDeleteDialog) },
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
                                onClick = { onEvent(ListCategoryEvent.OnDelete) }
                            ) {
                                Text(stringResource(Res.string.confirm))
                            }
                        }
                    }
                }
            }
        )
    }

    if (state.showModalBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { onEvent(ListCategoryEvent.OnDismissModalBottomSheet) },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.category_name_label),
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(Modifier.height(4.dp))
                BaseTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.categoryName,
                    onValueChange = { onEvent(ListCategoryEvent.OnNameChanged(it)) },
                    hint = stringResource(Res.string.category_name_hint)
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    onClick = { onEvent(ListCategoryEvent.OnSave) }
                ) {
                    Text(stringResource(Res.string.create))
                }
            }
        }
    }

    NotificationBox(
        message = state.message,
        isLoading = state.isLoading,
    ) {
        Scaffold(
            containerColor = utilityWhite,
            topBar = {
                CategoryTopBar(
                    title = stringResource(Res.string.list_category_title),
                    onNavigate = onNavigateBack
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { onEvent(ListCategoryEvent.OnShowModalBottomSheet("", "")) },
                    containerColor = primaryOrange,
                    contentColor = utilityWhite
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                }
            }
        ) { paddingValues ->
            val focusManager = LocalFocusManager.current
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            ) {
                BaseTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    value = state.searchQuery,
                    onValueChange = { onEvent(ListCategoryEvent.OnSearchQueryChanged(it)) },
                    hint = stringResource(Res.string.search_category_hint),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(Res.string.search_category_hint),
                        )
                    },
                    trailingIcon = if (state.searchQuery.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onEvent(ListCategoryEvent.OnSearchQueryChanged("")) },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = stringResource(Res.string.clear_search),
                                )
                            }
                        }
                    } else null,
                    imeAction = ImeAction.Search,
                    onImeAction = { focusManager.clearFocus() },
                )

                if (state.categories.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            text = if (state.searchQuery.isNotBlank()) {
                                stringResource(Res.string.empty_search_category)
                            } else {
                                stringResource(Res.string.empty_category)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(
                            top = 8.dp,
                            bottom = 88.dp,
                            start = 16.dp,
                            end = 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.categories, key = { it.id }) { category ->
                            CategoryCard(
                                modifier = Modifier.fillMaxWidth(),
                                category = category,
                                onEdit = {
                                    onEvent(
                                        ListCategoryEvent.OnShowModalBottomSheet(
                                            category.id,
                                            category.name,
                                        ),
                                    )
                                },
                                onDelete = {
                                    onEvent(ListCategoryEvent.OnShowDeleteDialog(category.id))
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
private fun ListCategoryScreenPreview() {
    val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    val sampleCategories = listOf(
        CategoryWithTransactions(
            id = "1",
            name = "Utilities & Bills",
            icon = "bolt",
            color = Color(0xFFD97706),
            transactions = listOf(
                Transaction("1", "Electricity", 350000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
                Transaction("2", "Water", 150000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
                Transaction("3", "Internet", 250000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
                Transaction("4", "Mobile", 100000f, TransactionType.EXPENSE, "1", "u1", "w1", now),
            ),
        ),
        CategoryWithTransactions(
            id = "2",
            name = "Food & Drink",
            icon = "restaurant",
            color = Color(0xFFEF4444),
            transactions = listOf(
                Transaction("5", "Lunch", 45000f, TransactionType.EXPENSE, "2", "u1", "w1", now),
                Transaction("6", "Coffee", 28000f, TransactionType.EXPENSE, "2", "u1", "w1", now),
            ),
        ),
        CategoryWithTransactions(
            id = "3",
            name = "Transportation",
            icon = "directions_car",
            color = Color(0xFF3B82F6),
            transactions = listOf(
                Transaction("7", "Fuel", 200000f, TransactionType.EXPENSE, "3", "u1", "w1", now),
            ),
        ),
    )

    FinTrackTheme {
        ListCategoryScreen(
            state = ListCategoryState(
                categories = sampleCategories,
            ),
            onEvent = {},
            onNavigateBack = {},
        )
    }
}