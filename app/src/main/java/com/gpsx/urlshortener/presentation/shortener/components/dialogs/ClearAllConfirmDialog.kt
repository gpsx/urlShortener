package com.gpsx.urlshortener.presentation.shortener.components.dialogs

import androidx.compose.runtime.Composable
import com.gpsx.urlshortener.R
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiEvent

@Composable
fun ClearAllConfirmDialog(
    onEvent: (ShortenerUiEvent) -> Unit,
) {
    ConfirmationDialog(
        text = ConfirmationDialogText(
            titleRes = R.string.shortener_confirm_clear_all,
            messageRes = R.string.shortener_confirm_clear_all_message,
            confirmLabelRes = R.string.shortener_clear_all,
            dismissLabelRes = R.string.shortener_cancel,
        ),
        onConfirm = { onEvent(ShortenerUiEvent.ClearAllConfirmed) },
        onDismiss = { onEvent(ShortenerUiEvent.ClearAllDialogDismissed) },
    )
}

