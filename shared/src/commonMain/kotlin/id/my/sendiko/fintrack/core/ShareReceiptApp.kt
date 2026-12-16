package id.my.sendiko.fintrack.core

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.my.sendiko.fintrack.core.presentation.theme.FinTrackTheme
import id.my.sendiko.fintrack.core.presentation.theme.utilityWhite
import id.my.sendiko.fintrack.transaction.core.domain.model.TransactionType
import id.my.sendiko.fintrack.transaction.form.presentation.FormTransactionEvent
import id.my.sendiko.fintrack.transaction.form.presentation.FormTransactionScreen
import id.my.sendiko.fintrack.transaction.form.presentation.FormTransactionViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ShareReceiptApp(
    imageBytes: ByteArray?,
    isPreparingImage: Boolean,
    onNavigateBack: () -> Unit,
    onOcrTextCopied: () -> Unit = {},
) {
    FinTrackTheme {
        if (isPreparingImage) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = utilityWhite,
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            return@FinTrackTheme
        }

        val viewModel = koinViewModel<FormTransactionViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            viewModel.initialize(
                type = TransactionType.EXPENSE.name,
                id = "",
            )
        }

        LaunchedEffect(imageBytes) {
            if (imageBytes != null) {
                viewModel.onEvent(FormTransactionEvent.ProcessSharedImage(imageBytes))
            }
        }

        FormTransactionScreen(
            state = state,
            onEvent = viewModel::onEvent,
            onNavigateBack = onNavigateBack,
            onOcrTextCopied = onOcrTextCopied,
        )
    }
}
