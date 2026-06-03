package com.gpsx.urlshortener.domain.exception

sealed class UrlShortenerException(message: String) : Exception(message) {
    data object EmptyUrl : UrlShortenerException(ERROR_EMPTY_URL)

    data object UrlNotFound : UrlShortenerException(ERROR_URL_NOT_FOUND)

    data object ServiceUnavailable : UrlShortenerException(ERROR_SERVICE_UNAVAILABLE)

    data object Network : UrlShortenerException(ERROR_NETWORK)

    data class Unexpected(private val details: String? = null) :
        UrlShortenerException(details ?: ERROR_UNEXPECTED)

    private companion object {
        const val ERROR_EMPTY_URL = "Provide a URL to shorten."
        const val ERROR_URL_NOT_FOUND = "URL shortening endpoint not found."
        const val ERROR_SERVICE_UNAVAILABLE = "Service is currently unavailable."
        const val ERROR_NETWORK = "Unable to connect to the internet."
        const val ERROR_UNEXPECTED = "An unexpected error occurred."
    }
}

