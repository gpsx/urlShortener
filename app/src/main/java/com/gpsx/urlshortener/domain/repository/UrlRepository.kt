package com.gpsx.urlshortener.domain.repository

import com.gpsx.urlshortener.domain.model.ShortenedUrl
import kotlinx.coroutines.flow.Flow

interface UrlRepository {
    suspend fun shortenUrl(url: String): Result<ShortenedUrl>

    suspend fun deleteUrl(alias: String): Result<Unit>

    suspend fun clearHistory(): Result<Unit>

    fun observeHistory(): Flow<List<ShortenedUrl>>
}

