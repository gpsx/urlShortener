package com.gpsx.urlshortener.presentation.shortener

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.gpsx.urlshortener.domain.model.ShortenedUrl
import com.gpsx.urlshortener.presentation.shortener.components.ShortenerContent
import com.gpsx.urlshortener.presentation.theme.UrlShortenerTheme
import com.gpsx.urlshortener.presentation.shortener.util.ShortenerTags
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ShortenerScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val sampleItem = ShortenedUrl(
        originalUrl = "https://nubank.com.br",
        alias = "nubank",
        shortUrl = "https://short.ly/nubank",
    )

    @Test
    fun displays_primary_actions_and_history() {
        composeRule.setContent {
            UrlShortenerTheme {
                ShortenerContent(
                    uiState = ShortenerUiState(history = listOf(sampleItem)),
                    onEvent = {},
                )
            }
        }

        composeRule.onNodeWithTag(ShortenerTags.URL_INPUT).assertIsDisplayed()
        composeRule.onNodeWithTag(ShortenerTags.SHORTEN_BUTTON).assertIsDisplayed()
        composeRule.onNodeWithTag(ShortenerTags.CLEAR_ALL_BUTTON).assertIsDisplayed()
        composeRule.onNodeWithTag(ShortenerTags.HISTORY_LIST).assertIsDisplayed()
        composeRule.onNodeWithTag(ShortenerTags.deleteButtonTag(sampleItem.alias)).assertIsDisplayed()
        composeRule.onNodeWithText("https://short.ly/nubank").assertIsDisplayed()
    }

    @Test
    fun displays_error_message_when_present() {
        composeRule.setContent {
            UrlShortenerTheme {
                ShortenerContent(
                    uiState = ShortenerUiState(errorMessage = "Network error"),
                    onEvent = {},
                )
            }
        }

        composeRule.onNodeWithTag(ShortenerTags.ERROR).assertIsDisplayed()
        composeRule.onNodeWithText("Network error").assertIsDisplayed()
    }

    @Test
    fun history_item_is_clickable_and_has_copy_tag() {
        composeRule.setContent {
            UrlShortenerTheme {
                ShortenerContent(
                    uiState = ShortenerUiState(history = listOf(sampleItem)),
                    onEvent = {},
                )
            }
        }

        val copyTag = ShortenerTags.copyButtonTag(sampleItem.alias)
        composeRule.onNodeWithTag(copyTag).assertIsDisplayed()
        composeRule.onNodeWithTag(copyTag).performClick()
    }

    @Test
    fun displays_loading_indicator_when_loading() {
        composeRule.setContent {
            UrlShortenerTheme {
                ShortenerContent(
                    uiState = ShortenerUiState(isLoading = true),
                    onEvent = {},
                )
            }
        }

        composeRule.onNodeWithTag(ShortenerTags.LOADING).assertIsDisplayed()
    }
}
