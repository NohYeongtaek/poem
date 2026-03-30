package com.poem.data

import kotlinx.serialization.Serializable

@Serializable
data class RoleData(
    val id: Int,
    val role_name: String
)
