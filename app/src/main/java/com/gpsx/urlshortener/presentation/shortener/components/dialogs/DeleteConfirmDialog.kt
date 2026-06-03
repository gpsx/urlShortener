package com.gpsx.urlshortener.presentation.shortener.components.dialogs

import androidx.compose.runtime.Composable
import com.gpsx.urlshortener.R
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiEvent

@Composable
fun DeleteConfirmDialog(
    alias: String,
    onEvent: (ShortenerUiEvent) -> Unit,
) {
    ConfirmationDialog(
        text = ConfirmationDialogText(
            titleRes = R.string.shortener_confirm_delete,
            messageRes = R.string.shortener_confirm_delete_message,
            confirmLabelRes = R.string.shortener_delete,
            dismissLabelRes = R.string.shortener_cancel,
        ),
        onConfirm = { onEvent(ShortenerUiEvent.DeleteConfirmed(alias)) },
        onDismiss = { onEvent(ShortenerUiEvent.DeleteDialogDismissed) },
    )
}

