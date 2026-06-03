package com.gpsx.urlshortener.data.model

import com.gpsx.urlshortener.domain.model.ShortenedUrl

fun ShortenUrlResponseDto.toDomain(originalUrl: String): ShortenedUrl {
    val resolvedShortUrl = links.short ?: links.self.orEmpty()

    return ShortenedUrl(
        originalUrl = originalUrl,
        alias = alias,
        shortUrl = resolvedShortUrl,
    )
}


