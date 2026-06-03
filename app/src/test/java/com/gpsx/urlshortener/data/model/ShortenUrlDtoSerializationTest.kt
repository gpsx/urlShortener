package com.gpsx.urlshortener.data.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortenUrlDtoSerializationTest {
    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Test
    fun `serializes shorten request with url field`() {
        val payload = json.encodeToString(
            ShortenUrlRequestDto(url = "https://nubank.com.br"),
        )

        assertTrue(payload.contains("\"url\":\"https://nubank.com.br\""))
    }

    @Test
    fun `deserializes response while ignoring unknown fields`() {
        val raw =
            """
            {
              "alias": "nubank",
              "_links": {
                "self": "https://nubank.com.br",
                "short": "https://short.ly/nubank",
                "extra": "ignored"
              },
              "another": "ignored"
            }
            """.trimIndent()

        val dto = json.decodeFromString<ShortenUrlResponseDto>(raw)

        assertEquals("nubank", dto.alias)
        assertEquals("https://short.ly/nubank", dto.links.short)
        assertEquals("https://nubank.com.br", dto.links.self)
    }
}

