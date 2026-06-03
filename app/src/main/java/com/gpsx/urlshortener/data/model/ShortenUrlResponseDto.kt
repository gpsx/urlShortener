package com.gpsx.urlshortener.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShortenUrlResponseDto(
    @SerialName("alias") val alias: String,
    @SerialName("_links") val links: ShortenUrlLinksDto,
)

@Serializable
data class ShortenUrlLinksDto(
    @SerialName("self") val self: String? = null,
    @SerialName("short") val short: String? = null,
)


