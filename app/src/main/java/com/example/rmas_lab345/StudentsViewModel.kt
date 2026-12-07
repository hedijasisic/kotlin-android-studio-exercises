package com.example.rmas_lab345

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

data class StudentsUiState(
    val students: List<StudentDto> = emptyList(),
    val sort: SortOrder = SortOrder.NAME,
    val lastSync: Long? = null,
    val refreshing: Boolean = false,
    val error: String? = null
)

private data class RefreshStatus(val refreshing: Boolean = false, val error: String? = null)

class StudentsViewModel(private val repository: StudentsRepository,private val settings: SettingsRepository) : ViewModel() {

    private val status = MutableStateFlow(RefreshStatus())

    val uiState: StateFlow<StudentsUiState> =
        combine(repository.students, settings.settings, status) { students, set, st ->
            StudentsUiState(
                students = when (set.sort) {
                    SortOrder.NAME -> students.sortedBy { it.name }
                    SortOrder.INDEX -> students.sortedBy { it.index }
                },
                sort = set.sort,
                lastSync = set.lastSync,
                refreshing = st.refreshing,
                error = st.error
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudentsUiState())
    init {
        Log.d("Lab8", "StudentsViewModel created")
        refresh()
    }
    // PREDVIDI (Zadatak 12): sa "api/sabotage/broken.json" i Refreshom: u Lab 7 se vidjela samo greška
    //   (cijeli ekran Error, bez liste). Sada se vidi poruka greške "The server sent unexpected data.
    //   Showing saved students." ZAJEDNO sa zadnjom dobrom listom iz baze. SerializationException je
    //   uhvaćen prije upsertAll, pa baza ostaje netaknuta, a ekran čita iz baze.
    fun refresh() {
        status.value = RefreshStatus(refreshing = true)
        viewModelScope.launch {
            try {
                repository.refresh()
                settings.setLastSync(System.currentTimeMillis())
                status.value = RefreshStatus()
            } catch (e: IOException) {
                Log.e("Lab8", "Network error", e)
                status.value = RefreshStatus(error = "Offline. Showing saved students.")
            } catch (e: HttpException) {
                Log.e("Lab8", "HTTP error ${e.code()}", e)
                status.value = RefreshStatus(error = "Server error: ${e.code()}. Showing saved students.")
            } catch (e: SerializationException) {
                Log.e("Lab8", "Unexpected data", e)
                status.value = RefreshStatus(error = "The server sent unexpected data. Showing saved students.")
            }
        }
    }
    fun setSort(sort: SortOrder) {
        viewModelScope.launch { settings.setSort(sort) }
    }

    override fun onCleared() {
        Log.d("Lab8", "StudentsViewModel cleared")
        super.onCleared()
    }
}
