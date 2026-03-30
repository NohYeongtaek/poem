package com.poem.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReplyData(
    val id: Int,
    @SerialName("post_id")
    val postId: Int,
    @SerialName("user_id")
    val userId: String,
    val content: String,
    @SerialName("created_at")
    val createdAt: String
)

@Serializable
data class AddPoemRequest(
    val user_id: String,
    val title: String,
    val content: String
)