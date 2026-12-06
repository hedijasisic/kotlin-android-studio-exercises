package com.example.rmas_lab345

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

sealed interface StudentsUiState {
    data object Loading : StudentsUiState
    data class Success(val students: List<StudentDto>) : StudentsUiState
    data class Error(val message: String) : StudentsUiState
}

// PREDVIDI (Zadatak 8): kad bismo hvatali samo IOException, a JSON na GitHubu je pokvaren,
//   izuzetak bi bio SerializationException koji niko ne hvata. Neuhvaćen izuzetak u
//   viewModelScope.launch ruši aplikaciju, pa korisnik ne bi vidio poruku nego bi aplikacija pala.
class StudentsViewModel(
    private val api: StudentsApi = Network.api
) : ViewModel() {

    private val _uiState = MutableStateFlow<StudentsUiState>(StudentsUiState.Loading)
    val uiState: StateFlow<StudentsUiState> = _uiState.asStateFlow()

    init {
        Log.d("Lab7", "StudentsViewModel created")
        load()
    }

    fun load() {
        _uiState.value = StudentsUiState.Loading
        viewModelScope.launch {
            try {
                val students = api.getStudents()
                _uiState.value = StudentsUiState.Success(students)
                Log.d("Lab7", "Loaded ${students.size} students")
            } catch (e: IOException) {
                Log.e("Lab7", "Network error", e)
                _uiState.value = StudentsUiState.Error("No internet or the server is not responding.")
            } catch (e: HttpException) {
                Log.e("Lab7", "HTTP error ${e.code()}", e)
                _uiState.value = StudentsUiState.Error("Server error: ${e.code()}.")
            } catch (e: SerializationException) {
                Log.e("Lab7", "Unexpected data", e)
                _uiState.value = StudentsUiState.Error("The server sent unexpected data.")
            }
        }
    }

    override fun onCleared() {
        Log.d("Lab7", "StudentsViewModel cleared")
        super.onCleared()
    }
}