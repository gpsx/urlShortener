package com.gpsx.urlshortener.presentation.shortener

sealed interface ShortenerUiEvent {
    data class UrlInputChanged(val value: String) : ShortenerUiEvent

    data object ShortenClicked : ShortenerUiEvent

    data class DeleteClicked(val alias: String) : ShortenerUiEvent

    data class DeleteConfirmed(val alias: String) : ShortenerUiEvent

    data object DeleteDialogDismissed : ShortenerUiEvent

    data object ClearAllClicked : ShortenerUiEvent

    data object ClearAllConfirmed : ShortenerUiEvent

    data object ClearAllDialogDismissed : ShortenerUiEvent

    data class CopyShortUrlClicked(val shortUrl: String) : ShortenerUiEvent
}

sealed interface ShortenerUiEffect {
    data class CopyShortUrl(val shortUrl: String) : ShortenerUiEffect
}

