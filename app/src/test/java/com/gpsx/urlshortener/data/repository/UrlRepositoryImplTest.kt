package com.gpsx.urlshortener.data.repository

import android.content.SharedPreferences
import com.gpsx.urlshortener.data.api.UrlShortenerApi
import com.gpsx.urlshortener.domain.exception.UrlShortenerException
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UrlRepositoryImplTest {
    private val testDispatcher = StandardTestDispatcher()

    @Test
    fun `stores successful responses in memory history`() = runTest(testDispatcher) {
        val sharedPreferences = createSharedPreferencesMock(initialValue = null)
        val repository = UrlRepositoryImpl(
            api = UrlShortenerApi(createHttpClient(
                status = HttpStatusCode.Created,
                responseBody = """
                    {
                      "alias": "nubank",
                      "_links": {
                        "self": "https://nubank.com.br",
                        "short": "https://short.ly/nubank"
                      }
                    }
                """.trimIndent(),
            )),
            sharedPreferences = sharedPreferences,
            ioDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        val result = repository.shortenUrl("https://nubank.com.br")
        val history = repository.observeHistory().first()

        assertTrue(result.isSuccess)
        assertEquals("nubank", result.getOrNull()?.alias)
        assertEquals("https://short.ly/nubank", result.getOrNull()?.shortUrl)
        assertEquals(listOf(result.getOrNull()), history)
        verify(atLeast = 1) { sharedPreferences.edit() }
    }

    @Test
    fun `maps not found responses to a domain failure`() = runTest(testDispatcher) {
        val sharedPreferences = createSharedPreferencesMock(initialValue = null)
        val repository = UrlRepositoryImpl(
            api = UrlShortenerApi(createHttpClient(
                status = HttpStatusCode.NotFound,
                responseBody = """
                    {
                      "message": "not found"
                    }
                """.trimIndent(),
            )),
            sharedPreferences = sharedPreferences,
            ioDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        val result = repository.shortenUrl("https://nubank.com.br")

        assertTrue(result.isFailure)
        assertEquals(UrlShortenerException.UrlNotFound, result.exceptionOrNull())
        assertTrue(repository.observeHistory().first().isEmpty())
    }

    @Test
    fun `deletes a single item by alias`() = runTest(testDispatcher) {
        val sharedPreferences = createSharedPreferencesMock(
            initialValue = """
                [
                  {"originalUrl":"https://nubank.com.br","alias":"nubank","shortUrl":"https://short.ly/nubank"},
                  {"originalUrl":"https://nuinvest.com.br","alias":"nuinvest","shortUrl":"https://short.ly/nuinvest"}
                ]
            """.trimIndent(),
        )
        val repository = UrlRepositoryImpl(
            api = UrlShortenerApi(createHttpClient(HttpStatusCode.Created, "{}")),
            sharedPreferences = sharedPreferences,
            ioDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        val result = repository.deleteUrl("nubank")
        val history = repository.observeHistory().first()

        assertTrue(result.isSuccess)
        assertEquals(1, history.size)
        assertEquals("nuinvest", history.first().alias)
    }

    @Test
    fun `clears all history`() = runTest(testDispatcher) {
        val sharedPreferences = createSharedPreferencesMock(
            initialValue = """
                [
                  {"originalUrl":"https://nubank.com.br","alias":"nubank","shortUrl":"https://short.ly/nubank"}
                ]
            """.trimIndent(),
        )
        val repository = UrlRepositoryImpl(
            api = UrlShortenerApi(createHttpClient(HttpStatusCode.Created, "{}")),
            sharedPreferences = sharedPreferences,
            ioDispatcher = testDispatcher,
        )
        advanceUntilIdle()

        val result = repository.clearHistory()
        val history = repository.observeHistory().first()

        assertTrue(result.isSuccess)
        assertTrue(history.isEmpty())
    }

    private fun createHttpClient(
        status: HttpStatusCode,
        responseBody: String,
    ): HttpClient {
        val mockEngine = MockEngine { request ->
            if (responseBody.contains("alias")) {
                assertEquals("/api/alias", request.url.encodedPath)
            }
            respond(
                content = responseBody,
                status = status,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        return HttpClient(mockEngine) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        explicitNulls = false
                    },
                )
            }
            defaultRequest {
                url("https://example.com/")
                headers.append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                headers.append(HttpHeaders.Accept, ContentType.Application.Json.toString())
            }
        }
    }

    private fun createSharedPreferencesMock(initialValue: String?): SharedPreferences {
        val editor = mockk<SharedPreferences.Editor>(relaxed = true)
        val sharedPreferences = mockk<SharedPreferences>()

        every { sharedPreferences.getString(any(), any()) } returns initialValue
        every { sharedPreferences.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor

        return sharedPreferences
    }
}
