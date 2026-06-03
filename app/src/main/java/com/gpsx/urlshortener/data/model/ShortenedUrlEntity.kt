package com.gpsx.urlshortener.data.model

import com.gpsx.urlshortener.domain.model.ShortenedUrl
import kotlinx.serialization.Serializable

@Serializable
data class ShortenedUrlEntity(
    val originalUrl: String,
    val alias: String,
    val shortUrl: String,
)

fun ShortenedUrlEntity.toDomain(): ShortenedUrl = ShortenedUrl(
    originalUrl = originalUrl,
    alias = alias,
    shortUrl = shortUrl,
)

fun ShortenedUrl.toEntity(): ShortenedUrlEntity = ShortenedUrlEntity(
    originalUrl = originalUrl,
    alias = alias,
    shortUrl = shortUrl,
)

