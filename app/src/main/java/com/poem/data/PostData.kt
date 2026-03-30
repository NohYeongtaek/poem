package com.poem.data

import kotlinx.serialization.Serializable

@Serializable
data class PostData(
    val id: Int,
    val user_id: String,
    val image: String? ?= null,
    val title: String,
    val content: String,
    val created_at: String,
    val updated_at: String? ?= null,
    val deleted_at: String? ?= null,
    val is_block: Boolean,
    val block_at: String? ?= null,
    val suggestion: Int
)
//
//fun PostData.toPost(poemData: Map<String, Any>): PostData {
//
//    val id = poemData.get("id") as Int
//
//    return PostData(id = id)
//}

@Serializable
data class AddReplyRequest(
    val user_id: String,
    val content: String,
    val post_id: Int
)