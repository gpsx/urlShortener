package com.gpsx.urlshortener.presentation.shortener.util

import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.presentation.shortener.ShortenerUiState

internal object ShortenerPreviewData {
    val item = ShortenedUrl(
        originalUrl = "https://www.nubank.com.br",
        alias = "nubank",
        shortUrl = "https://short.ly/nubank",
    )

    val state = ShortenerUiState(
        currentUrlInput = "https://www.nubank.com.br",
        history = listOf(item),
    )
}


