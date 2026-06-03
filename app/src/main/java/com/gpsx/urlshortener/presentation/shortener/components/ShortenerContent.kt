package com.gpsx.urlshortener.presentation.shortener.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.gpsx.urlshortener.R
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiEvent
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiState
import com.gpsx.urlshortener.presentation.shortener.components.dialogs.ClearAllConfirmDialog
import com.gpsx.urlshortener.presentation.shortener.components.dialogs.DeleteConfirmDialog
import com.gpsx.urlshortener.presentation.theme.UrlShortenerTheme
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerPreviewData
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerTags

@Composable
fun ShortenerContent(
    uiState: ShortenerUiState,
    onEvent: (ShortenerUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .semantics { testTag = ShortenerTags.SCREEN },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(
                    horizontal = dimensionResource(R.dimen.spacing_16),
                    vertical = dimensionResource(R.dimen.spacing_20),
                ),
        ) {
            Text(
                text = stringResource(R.string.shortener_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            ShortenerInputSection(
                uiState = uiState,
                onEvent = onEvent,
            )
            ShortenerHistorySection(
                uiState = uiState,
                onEvent = onEvent,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (uiState.showDeleteConfirmDialog && uiState.selectedItemToDelete != null) {
        DeleteConfirmDialog(
            alias = uiState.selectedItemToDelete,
            onEvent = onEvent,
        )
    }

    if (uiState.showClearAllConfirmDialog) {
        ClearAllConfirmDialog(onEvent = onEvent)
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun ShortenerContentPreview() {
    UrlShortenerTheme {
        ShortenerContent(
            uiState = ShortenerPreviewData.state,
            onEvent = {},
        )
    }
}

