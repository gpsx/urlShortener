package com.gpsx.urlshortener.data.api

import com.gpsx.urlshortener.data.model.ShortenUrlRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlShortenerApiTest {
    @Test
    fun `sends post to shorten endpoint with serialized payload and parses response`() = runTest {
        var capturedPath = ""
        var capturedMethod: HttpMethod? = null
        var capturedBody = ""

        val mockEngine = MockEngine { request ->
            capturedPath = request.url.encodedPath
            capturedMethod = request.method
            val outgoing = request.body as OutgoingContent
            capturedBody = when (outgoing) {
                is TextContent -> outgoing.text
                is OutgoingContent.ByteArrayContent -> outgoing.bytes().decodeToString()
                else -> outgoing.toString()
            }

            respond(
                content =
                    """
                    {
                      "alias": "nubank",
                      "_links": {
                        "self": "https://nubank.com.br",
                        "short": "https://short.ly/nubank"
                      }
                    }
                    """.trimIndent(),
                status = HttpStatusCode.Created,
                headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
            )
        }

        val client = HttpClient(mockEngine) {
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
            }
        }

        val api = UrlShortenerApi(client)

        val response = api.shortenUrl(ShortenUrlRequestDto(url = "https://nubank.com.br"))

        assertEquals("/api/alias", capturedPath)
        assertEquals(HttpMethod.Post, capturedMethod)
        assertTrue(capturedBody.contains("\"url\":\"https://nubank.com.br\""))
        assertEquals("nubank", response.alias)
        assertEquals("https://short.ly/nubank", response.links.short)
    }
}




