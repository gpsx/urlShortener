package com.gpsx.urlshortener.presentation.shortener

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gpsx.urlshortener.domain.exception.UrlShortenerException
import com.gpsx.urlshortener.domain.usecase.ClearHistoryUseCase
import com.gpsx.urlshortener.domain.usecase.DeleteUrlUseCase
import com.gpsx.urlshortener.domain.usecase.GetHistoryUseCase
import com.gpsx.urlshortener.domain.usecase.ShortenUrlUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ShortenerViewModel(
    private val shortenUrlUseCase: ShortenUrlUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val deleteUrlUseCase: DeleteUrlUseCase,
    private val clearHistoryUseCase: ClearHistoryUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(ShortenerUiState())
    val uiState: StateFlow<ShortenerUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<ShortenerUiEffect>()
    val effects: SharedFlow<ShortenerUiEffect> = _effects.asSharedFlow()

    init {
        observeHistory()
    }

    fun onEvent(event: ShortenerUiEvent) {
        when (event) {
            is ShortenerUiEvent.UrlInputChanged -> onUrlChanged(event.value)
            ShortenerUiEvent.ShortenClicked -> onShortenUrlClick()
            is ShortenerUiEvent.DeleteClicked -> onDeleteUrlClick(event.alias)
            is ShortenerUiEvent.DeleteConfirmed -> deleteUrl(event.alias)
            ShortenerUiEvent.DeleteDialogDismissed -> dismissDeleteConfirmDialog()
            ShortenerUiEvent.ClearAllClicked -> onClearAllClick()
            ShortenerUiEvent.ClearAllConfirmed -> clearAll()
            ShortenerUiEvent.ClearAllDialogDismissed -> dismissClearAllConfirmDialog()
            is ShortenerUiEvent.CopyShortUrlClicked -> onCopyShortUrlClick(event.shortUrl)
        }
    }

    private fun onUrlChanged(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                currentUrlInput = value,
                errorMessage = null,
            )
        }
    }

    private fun onShortenUrlClick() {
        val currentUrl = uiState.value.currentUrlInput
        viewModelScope.launch {
            setLoadingState(true)

            shortenUrlUseCase(currentUrl).fold(
                onSuccess = {
                    _uiState.update { currentState ->
                        currentState.copy(
                            currentUrlInput = "",
                            isLoading = false,
                            errorMessage = null,
                        )
                    }
                },
                onFailure = { throwable ->
                    setErrorState(throwable)
                },
            )
        }
    }

    private fun onDeleteUrlClick(alias: String) {
        _uiState.update { currentState ->
            currentState.copy(
                showDeleteConfirmDialog = true,
                selectedItemToDelete = alias,
            )
        }
    }

    private fun deleteUrl(alias: String) {
        viewModelScope.launch {
            setLoadingState(true)

            deleteUrlUseCase(alias).fold(
                onSuccess = {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            showDeleteConfirmDialog = false,
                            selectedItemToDelete = null,
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update { currentState ->
                        currentState.copy(
                            showDeleteConfirmDialog = false,
                            selectedItemToDelete = null,
                        )
                    }
                    setErrorState(throwable)
                },
            )
        }
    }

    private fun dismissDeleteConfirmDialog() {
        _uiState.update { currentState ->
            currentState.copy(
                showDeleteConfirmDialog = false,
                selectedItemToDelete = null,
            )
        }
    }

    private fun onClearAllClick() {
        _uiState.update { currentState ->
            currentState.copy(showClearAllConfirmDialog = true)
        }
    }

    private fun clearAll() {
        viewModelScope.launch {
            setLoadingState(true)

            clearHistoryUseCase().fold(
                onSuccess = {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            showClearAllConfirmDialog = false,
                        )
                    }
                },
                onFailure = { throwable ->
                    _uiState.update { currentState ->
                        currentState.copy(showClearAllConfirmDialog = false)
                    }
                    setErrorState(throwable)
                },
            )
        }
    }

    private fun dismissClearAllConfirmDialog() {
        _uiState.update { currentState ->
            currentState.copy(showClearAllConfirmDialog = false)
        }
    }

    private fun onCopyShortUrlClick(shortUrl: String) {
        viewModelScope.launch {
            _effects.emit(ShortenerUiEffect.CopyShortUrl(shortUrl))
        }
    }

    private fun observeHistory() {
        viewModelScope.launch {
            getHistoryUseCase().collect { history ->
                _uiState.update { currentState ->
                    currentState.copy(history = history)
                }
            }
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isLoading = isLoading,
                errorMessage = null,
            )
        }
    }

    private fun setErrorState(throwable: Throwable) {
        _uiState.update { currentState ->
            currentState.copy(
                isLoading = false,
                errorMessage = throwable.toUserMessage(),
            )
        }
    }
}

private fun Throwable.toUserMessage(): String = when (this) {
    is UrlShortenerException.EmptyUrl -> message.orEmpty()
    is UrlShortenerException.UrlNotFound -> message.orEmpty()
    is UrlShortenerException.ServiceUnavailable -> message.orEmpty()
    is UrlShortenerException.Network -> message.orEmpty()
    is UrlShortenerException.Unexpected -> message.orEmpty()
    else -> UrlShortenerException.Unexpected().message.orEmpty()
}
