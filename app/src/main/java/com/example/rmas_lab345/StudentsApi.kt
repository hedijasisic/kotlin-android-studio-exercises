package com.example.rmas_lab345

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

const val STUDENTS_PATH = "api/students.json"

interface StudentsApi {
    @GET(STUDENTS_PATH)
    suspend fun getStudents(): List<StudentDto>
}

object Network {
    private const val BASE_URL = "https://raw.githubusercontent.com/lejlasaricgt/rmas-api/main/"

    val json = Json { }

    val api: StudentsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentsApi::class.java)
}