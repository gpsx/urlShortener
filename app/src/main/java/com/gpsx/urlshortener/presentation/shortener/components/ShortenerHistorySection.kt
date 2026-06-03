package com.gpsx.urlshortener.presentation.shortener.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import com.gpsx.urlshortener.R
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiEvent
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiState
import com.gpsx.urlshortener.presentation.theme.UrlShortenerTheme
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerPreviewData
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerTags

@Composable
fun ShortenerHistorySection(
    uiState: ShortenerUiState,
    onEvent: (ShortenerUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_24)))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.shortener_history_title),
            style = MaterialTheme.typography.titleLarge,
        )
        Button(
            onClick = { onEvent(ShortenerUiEvent.ClearAllClicked) },
            enabled = uiState.history.isNotEmpty() && !uiState.isLoading,
            modifier = Modifier.semantics { testTag = ShortenerTags.CLEAR_ALL_BUTTON },
        ) {
            Text(text = stringResource(R.string.shortener_clear_all))
        }
    }

    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_12)))

    if (uiState.history.isEmpty()) {
        Text(text = stringResource(R.string.shortener_empty_history))
    }

    AnimatedVisibility(
        visible = uiState.history.isNotEmpty(),
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .semantics { testTag = ShortenerTags.HISTORY_LIST },
            contentPadding = PaddingValues(
                bottom = dimensionResource(R.dimen.spacing_16),
            ),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.spacing_12),
            ),
        ) {
            items(
                items = uiState.history,
                key = { item -> item.alias },
            ) { item ->
                ShortenedUrlCard(
                    item = item,
                    onEvent = onEvent,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun ShortenerHistorySectionPreview() {
    UrlShortenerTheme {
        ShortenerHistorySection(
            uiState = ShortenerPreviewData.state,
            onEvent = {},
        )
    }
}

