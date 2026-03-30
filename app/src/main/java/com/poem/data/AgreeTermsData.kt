package com.poem.data

import kotlinx.serialization.Serializable

@Serializable
data class AgreeTermsData(
    val id: Int,
    val content: String,
    val created_at: String
)
