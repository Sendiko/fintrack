package id.my.sendiko.fintrack.core.presentation

import androidx.compose.runtime.Composable

@Composable
expect fun rememberClipboardCopy(label: String = "wallet_number"): (String) -> Unit
