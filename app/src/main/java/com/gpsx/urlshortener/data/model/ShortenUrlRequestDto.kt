package com.gpsx.urlshortener.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShortenUrlRequestDto(
    @SerialName("url") val url: String,
)

