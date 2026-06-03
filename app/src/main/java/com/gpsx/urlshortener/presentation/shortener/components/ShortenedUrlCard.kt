package com.gpsx.urlshortener.presentation.shortener.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.gpsx.urlshortener.R
import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiEvent
import com.gpsx.urlshortener.presentation.theme.UrlShortenerTheme
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerPreviewData
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerTags

@Composable
fun ShortenedUrlCard(
    item: ShortenedUrl,
    onEvent: (ShortenerUiEvent) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onEvent(ShortenerUiEvent.CopyShortUrlClicked(item.shortUrl))
                }
                .semantics { testTag = ShortenerTags.copyButtonTag(item.alias) }
                .padding(dimensionResource(R.dimen.spacing_16)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = item.shortUrl,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = {
                        onEvent(ShortenerUiEvent.DeleteClicked(item.alias))
                    },
                    modifier = Modifier.semantics {
                        testTag = ShortenerTags.deleteButtonTag(item.alias)
                    },
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.shortener_delete),
                    )
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_8)))

            Text(
                text = item.originalUrl,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_4)))

            Text(
                text = stringResource(R.string.shortener_tap_to_copy),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun ShortenedUrlCardPreview() {
    UrlShortenerTheme {
        ShortenedUrlCard(
            item = ShortenerPreviewData.item,
            onEvent = {},
        )
    }
}

