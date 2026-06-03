package com.gpsx.urlshortener.data.api

import com.gpsx.urlshortener.data.model.ShortenUrlRequestDto
import com.gpsx.urlshortener.data.model.ShortenUrlResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class UrlShortenerApi(
    private val httpClient: HttpClient,
) {
    suspend fun shortenUrl(request: ShortenUrlRequestDto): ShortenUrlResponseDto {
        return httpClient.post(UrlShortenerEndpoints.SHORTEN) {
            setBody(request)
        }.body()
    }
}

