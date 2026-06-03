package com.gpsx.urlshortener.presentation.shortener

import com.gpsx.urlshortener.domain.model.ShortenedUrl

data class ShortenerUiState(
    val currentUrlInput: String = "",
    val isLoading: Boolean = false,
    val history: List<ShortenedUrl> = emptyList(),
    val errorMessage: String? = null,
    val showDeleteConfirmDialog: Boolean = false,
    val selectedItemToDelete: String? = null,
    val showClearAllConfirmDialog: Boolean = false,
)

