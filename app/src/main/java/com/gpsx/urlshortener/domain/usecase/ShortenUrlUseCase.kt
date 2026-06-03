package com.gpsx.urlshortener.domain.usecase

import com.gpsx.urlshortener.domain.exception.UrlShortenerException
import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.domain.repository.UrlRepository

class ShortenUrlUseCase(
    private val repository: UrlRepository,
) {
    suspend operator fun invoke(url: String): Result<ShortenedUrl> {
        val sanitizedUrl = url.trim()
        if (sanitizedUrl.isBlank()) {
            return Result.failure(UrlShortenerException.EmptyUrl)
        }

        return repository.shortenUrl(sanitizedUrl)
    }
}

