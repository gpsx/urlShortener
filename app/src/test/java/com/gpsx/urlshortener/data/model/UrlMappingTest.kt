package com.gpsx.urlshortener.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UrlMappingTest {
    @Test
    fun `uses short link when available`() {
        val response = ShortenUrlResponseDto(
            alias = "nubank",
            links = ShortenUrlLinksDto(
                self = "https://nubank.com.br",
                short = "https://short.ly/nubank",
            ),
        )

        val domain = response.toDomain(originalUrl = "https://nubank.com.br")

        assertEquals("https://short.ly/nubank", domain.shortUrl)
        assertEquals("nubank", domain.alias)
        assertEquals("https://nubank.com.br", domain.originalUrl)
    }

    @Test
    fun `falls back to self link when short link is null`() {
        val response = ShortenUrlResponseDto(
            alias = "nubank",
            links = ShortenUrlLinksDto(
                self = "https://nubank.com.br",
                short = null,
            ),
        )

        val domain = response.toDomain(originalUrl = "https://nubank.com.br")

        assertEquals("https://nubank.com.br", domain.shortUrl)
    }

    @Test
    fun `returns empty short url when both links are null`() {
        val response = ShortenUrlResponseDto(
            alias = "nubank",
            links = ShortenUrlLinksDto(self = null, short = null),
        )

        val domain = response.toDomain(originalUrl = "https://nubank.com.br")

        assertEquals("", domain.shortUrl)
    }
}

