package com.example.rmas_lab345

import kotlinx.serialization.Serializable

@Serializable
data class StudentDto(
    val id: Int,
    val name: String,
    val index: String,
    val year: Int,
    val photoUrl: String?
)