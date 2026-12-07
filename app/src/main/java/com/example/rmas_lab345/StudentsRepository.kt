package com.example.rmas_lab345

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// PREDVIDI (Zadatak 5): ako api.getStudents() u refresh() baci IOException, izuzetak izlazi iz funkcije
//   prije upsertAll, pa se baza NE dira. U bazi ostaje zadnja dobra lista (ili prazna tabela ako
//   nikad nije bilo uspješnog osvježavanja).
class StudentsRepository(
    private val api: StudentsApi,
    private val dao: StudentDao
) {
    val students: Flow<List<StudentDto>> =
        dao.observeAll().map { list -> list.map { it.toDto() } }

    suspend fun refresh() {
        val fromApi = api.getStudents()
        dao.upsertAll(fromApi.map { it.toEntity() })
        dao.deleteAllExcept(fromApi.map { it.id })
        Log.d("Lab8", "Saved ${fromApi.size} students, in database: ${dao.count()}")
        dao.upsertAll(fromApi.map { it.toEntity() })
        Log.d("Lab8", "Saved ${fromApi.size} students, in database: ${dao.count()}")
    }
}