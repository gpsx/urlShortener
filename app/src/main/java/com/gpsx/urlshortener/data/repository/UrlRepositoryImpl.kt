package com.gpsx.urlshortener.data.repository

import android.content.SharedPreferences
import com.gpsx.urlshortener.data.api.UrlShortenerApi
import com.gpsx.urlshortener.data.model.ShortenUrlRequestDto
import com.gpsx.urlshortener.data.model.ShortenedUrlEntity
import com.gpsx.urlshortener.data.model.toDomain
import com.gpsx.urlshortener.data.model.toEntity
import com.gpsx.urlshortener.domain.exception.UrlShortenerException
import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.domain.repository.UrlRepository
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import java.io.IOException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class UrlRepositoryImpl(
    private val api: UrlShortenerApi,
    private val sharedPreferences: SharedPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    },
) : UrlRepository {
    private val history = MutableStateFlow<List<ShortenedUrl>>(emptyList())
    private val repositoryScope = CoroutineScope(SupervisorJob() + ioDispatcher)

    init {
        repositoryScope.launch {
            history.value = loadPersistedHistory()
        }
    }

    // O catch de Throwable é intencional: toDomainException() mapeia cada subtipo
    // específico (ClientRequestException, IOException, etc.) para um domínio próprio.
    @Suppress("TooGenericExceptionCaught")
    override suspend fun shortenUrl(url: String): Result<ShortenedUrl> = withContext(ioDispatcher) {
        try {
            val shortenedUrl = api.shortenUrl(
                request = ShortenUrlRequestDto(url = url),
            ).toDomain(originalUrl = url)

            val updatedHistory = listOf(shortenedUrl) + history.value.filterNot { cachedItem ->
                cachedItem.alias == shortenedUrl.alias
            }
            history.value = updatedHistory
            persistHistory(updatedHistory)

            Result.success(shortenedUrl)
        } catch (throwable: Throwable) {
            Result.failure(throwable.toDomainException())
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun deleteUrl(alias: String): Result<Unit> = withContext(ioDispatcher) {
        try {
            val updatedHistory = history.value.filterNot { item -> item.alias == alias }
            history.value = updatedHistory
            persistHistory(updatedHistory)
            Result.success(Unit)
        } catch (throwable: Throwable) {
            Result.failure(throwable.toDomainException())
        }
    }

    @Suppress("TooGenericExceptionCaught")
    override suspend fun clearHistory(): Result<Unit> = withContext(ioDispatcher) {
        try {
            history.value = emptyList()
            persistHistory(emptyList())
            Result.success(Unit)
        } catch (throwable: Throwable) {
            Result.failure(throwable.toDomainException())
        }
    }

    override fun observeHistory(): Flow<List<ShortenedUrl>> = history.asStateFlow()

    private fun loadPersistedHistory(): List<ShortenedUrl> {
        val rawHistory = sharedPreferences.getString(HISTORY_KEY, null) ?: return emptyList()

        return runCatching {
            json.decodeFromString<List<ShortenedUrlEntity>>(rawHistory)
                .map { entity -> entity.toDomain() }
        }.getOrDefault(emptyList())
    }

    private fun persistHistory(historyToPersist: List<ShortenedUrl>) {
        val payload = json.encodeToString(historyToPersist.map { item -> item.toEntity() })
        sharedPreferences
            .edit()
            .putString(HISTORY_KEY, payload)
            .apply()
    }

    private fun Throwable.toDomainException(): UrlShortenerException = when (this) {
        is UrlShortenerException -> this
        is ClientRequestException -> {
            if (response.status == HttpStatusCode.NotFound) {
                UrlShortenerException.UrlNotFound
            } else {
                UrlShortenerException.Unexpected(message)
            }
        }
        is RedirectResponseException -> UrlShortenerException.Unexpected(message)
        is ServerResponseException -> UrlShortenerException.ServiceUnavailable
        is IOException -> UrlShortenerException.Network
        else -> UrlShortenerException.Unexpected(message)
    }

    private companion object {
        const val HISTORY_KEY = "shortener_history"
    }
}
