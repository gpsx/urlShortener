package com.gpsx.urlshortener.domain.usecase

import com.gpsx.urlshortener.domain.repository.UrlRepository

class DeleteUrlUseCase(
    private val repository: UrlRepository,
) {
    suspend operator fun invoke(alias: String): Result<Unit> = repository.deleteUrl(alias)
}

