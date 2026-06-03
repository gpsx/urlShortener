package com.gpsx.urlshortener.domain.usecase

import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.domain.repository.UrlRepository
import kotlinx.coroutines.flow.Flow

class GetHistoryUseCase(
    private val repository: UrlRepository,
) {
    operator fun invoke(): Flow<List<ShortenedUrl>> = repository.observeHistory()
}

