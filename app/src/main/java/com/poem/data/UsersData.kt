package com.poem.data

import kotlinx.serialization.Serializable

@Serializable
data class UsersData(
    val id: String,
    val nickname: String? ?= null,
    val user_role: Int,
    val created_at: String,
    val is_block: Boolean,
    val blocked_at: String? ?= null,
    val email: String? ?= null,
    val deleted_at: String? ?= null
)
