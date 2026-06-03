package com.gpsx.urlshortener.domain.usecase

import com.gpsx.urlshortener.domain.repository.UrlRepository

class ClearHistoryUseCase(
    private val repository: UrlRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.clearHistory()
}

