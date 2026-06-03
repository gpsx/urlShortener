package com.gpsx.urlshortener.domain.usecase

import com.gpsx.urlshortener.domain.exception.UrlShortenerException
import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.domain.repository.UrlRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortenUrlUseCaseTest {
    private val repository = mockk<UrlRepository>()
    private val useCase = ShortenUrlUseCase(repository)

    @Test
    fun `returns empty url failure when input is blank`() = runTest {
        val result = useCase("   ")

        assertTrue(result.isFailure)
        assertEquals(UrlShortenerException.EmptyUrl, result.exceptionOrNull())
        coVerify(exactly = 0) { repository.shortenUrl(any()) }
    }

    @Test
    fun `trims the url before delegating to repository`() = runTest {
        val expected = ShortenedUrl(
            originalUrl = "https://nubank.com.br",
            alias = "nubank",
            shortUrl = "https://short.ly/nubank",
        )
        coEvery { repository.shortenUrl("https://nubank.com.br") } returns Result.success(expected)

        val result = useCase("  https://nubank.com.br  ")

        assertEquals(expected, result.getOrNull())
        coVerify(exactly = 1) { repository.shortenUrl("https://nubank.com.br") }
    }
}

