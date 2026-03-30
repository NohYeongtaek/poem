package com.poem.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LikesData(
    @SerialName("user_id")
    val userId: String,
    @SerialName("post_id")
    val postId: Int
)