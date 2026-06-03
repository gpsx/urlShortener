package com.gpsx.urlshortener.presentation.shortener

import com.gpsx.urlshortener.domain.exception.UrlShortenerException
import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.domain.usecase.ClearHistoryUseCase
import com.gpsx.urlshortener.domain.usecase.DeleteUrlUseCase
import com.gpsx.urlshortener.domain.usecase.GetHistoryUseCase
import com.gpsx.urlshortener.domain.usecase.ShortenUrlUseCase
import com.gpsx.urlshortener.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShortenerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val shortenUrlUseCase = mockk<ShortenUrlUseCase>()
    private val getHistoryUseCase = mockk<GetHistoryUseCase>()
    private val deleteUrlUseCase = mockk<DeleteUrlUseCase>()
    private val clearHistoryUseCase = mockk<ClearHistoryUseCase>()
    private val historyFlow = MutableStateFlow<List<ShortenedUrl>>(emptyList())

    @Test
    fun `updates history when repository flow emits`() = runTest(mainDispatcherRule.testDispatcher) {
        every { getHistoryUseCase.invoke() } returns historyFlow
        coEvery { shortenUrlUseCase.invoke(any()) } returns Result.success(sampleShortenedUrl)
        coEvery { deleteUrlUseCase.invoke(any()) } returns Result.success(Unit)
        coEvery { clearHistoryUseCase.invoke() } returns Result.success(Unit)

        val viewModel = createViewModel()

        historyFlow.value = listOf(sampleShortenedUrl)
        advanceUntilIdle()

        assertEquals(listOf(sampleShortenedUrl), viewModel.uiState.value.history)
    }

    @Test
    fun `clears input after a successful short url creation`() = runTest(mainDispatcherRule.testDispatcher) {
        every { getHistoryUseCase.invoke() } returns historyFlow
        coEvery { shortenUrlUseCase.invoke("https://nubank.com.br") } returns Result.success(sampleShortenedUrl)
        coEvery { deleteUrlUseCase.invoke(any()) } returns Result.success(Unit)
        coEvery { clearHistoryUseCase.invoke() } returns Result.success(Unit)

        val viewModel = createViewModel()

        viewModel.onEvent(ShortenerUiEvent.UrlInputChanged("https://nubank.com.br"))
        viewModel.onEvent(ShortenerUiEvent.ShortenClicked)
        advanceUntilIdle()

        assertEquals("", viewModel.uiState.value.currentUrlInput)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `shows a friendly error when shortening fails with not found`() = runTest(mainDispatcherRule.testDispatcher) {
        every { getHistoryUseCase.invoke() } returns historyFlow
        coEvery {
            shortenUrlUseCase.invoke("https://nubank.com.br")
        } returns Result.failure(UrlShortenerException.UrlNotFound)
        coEvery { deleteUrlUseCase.invoke(any()) } returns Result.success(Unit)
        coEvery { clearHistoryUseCase.invoke() } returns Result.success(Unit)

        val viewModel = createViewModel()

        viewModel.onEvent(ShortenerUiEvent.UrlInputChanged("https://nubank.com.br"))
        viewModel.onEvent(ShortenerUiEvent.ShortenClicked)
        advanceUntilIdle()

        assertEquals(
            "URL shortening endpoint not found.",
            viewModel.uiState.value.errorMessage,
        )
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `delegates delete action to delete use case`() = runTest(mainDispatcherRule.testDispatcher) {
        every { getHistoryUseCase.invoke() } returns historyFlow
        coEvery { shortenUrlUseCase.invoke(any()) } returns Result.success(sampleShortenedUrl)
        coEvery { deleteUrlUseCase.invoke("nubank") } returns Result.success(Unit)
        coEvery { clearHistoryUseCase.invoke() } returns Result.success(Unit)

        val viewModel = createViewModel()
        viewModel.onEvent(ShortenerUiEvent.DeleteConfirmed("nubank"))
        advanceUntilIdle()

        coVerify(exactly = 1) { deleteUrlUseCase.invoke("nubank") }
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun `delegates clear all action to clear use case`() = runTest(mainDispatcherRule.testDispatcher) {
        every { getHistoryUseCase.invoke() } returns historyFlow
        coEvery { shortenUrlUseCase.invoke(any()) } returns Result.success(sampleShortenedUrl)
        coEvery { deleteUrlUseCase.invoke(any()) } returns Result.success(Unit)
        coEvery { clearHistoryUseCase.invoke() } returns Result.success(Unit)

        val viewModel = createViewModel()
        viewModel.onEvent(ShortenerUiEvent.ClearAllConfirmed)
        advanceUntilIdle()

        coVerify(exactly = 1) { clearHistoryUseCase.invoke() }
        assertFalse(viewModel.uiState.value.isLoading)
    }

    private fun createViewModel() = ShortenerViewModel(
        shortenUrlUseCase = shortenUrlUseCase,
        getHistoryUseCase = getHistoryUseCase,
        deleteUrlUseCase = deleteUrlUseCase,
        clearHistoryUseCase = clearHistoryUseCase,
    )

    private companion object {
        val sampleShortenedUrl = ShortenedUrl(
            originalUrl = "https://nubank.com.br",
            alias = "nubank",
            shortUrl = "https://short.ly/nubank",
        )
    }
}
