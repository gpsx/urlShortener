package com.gpsx.urlshortener.presentation.shortener.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.gpsx.urlshortener.presentation.theme.UrlShortenerTheme
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerPreviewData
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerTags

@Composable
fun ShortenerInputSection(
    uiState: ShortenerUiState,
    onEvent: (ShortenerUiEvent) -> Unit,
) {
    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_16)))

    OutlinedTextField(
        value = uiState.currentUrlInput,
        onValueChange = { value -> onEvent(ShortenerUiEvent.UrlInputChanged(value)) },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { testTag = ShortenerTags.URL_INPUT },
        label = { Text(text = stringResource(R.string.shortener_input_label)) },
        placeholder = { Text(text = stringResource(R.string.shortener_input_placeholder)) },
        singleLine = true,
        isError = uiState.errorMessage != null,
    )

    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_12)))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Button(
            onClick = { onEvent(ShortenerUiEvent.ShortenClicked) },
            modifier = Modifier.semantics { testTag = ShortenerTags.SHORTEN_BUTTON },
            enabled = !uiState.isLoading,
        ) {
            Text(text = stringResource(R.string.shortener_button_label))
        }
    }

    if (uiState.isLoading) {
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_12)))
        CircularProgressIndicator(
            modifier = Modifier.semantics { testTag = ShortenerTags.LOADING },
        )
    }

    uiState.errorMessage?.let { errorMessage ->
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_12)))
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.semantics { testTag = ShortenerTags.ERROR },
        )
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun ShortenerInputSectionPreview() {
    UrlShortenerTheme {
        ShortenerInputSection(
            uiState = ShortenerPreviewData.state,
            onEvent = {},
        )
    }
}

