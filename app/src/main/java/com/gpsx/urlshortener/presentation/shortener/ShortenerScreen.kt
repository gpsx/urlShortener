package com.gpsx.urlshortener.presentation.shortener

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gpsx.urlshortener.R
import com.gpsx.urlshortener.presentation.shortener.components.ShortenerContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun ShortenerScreen(
    viewModel: ShortenerViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val copiedMessage = stringResource(R.string.shortener_url_copied)

    LaunchedEffect(viewModel, clipboardManager, context, copiedMessage) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ShortenerUiEffect.CopyShortUrl -> {
                    clipboardManager.setPrimaryClip(
                        ClipData.newPlainText("short_url", effect.shortUrl),
                    )
                    Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ShortenerContent(
        uiState = uiState,
        onEvent = { event -> viewModel.onEvent(event) },
    )
}
