package com.example.rmas_lab345

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// Zadatak 4: Ruta je jedino mjesto koje zna za ViewModel. Uzme ga sa viewModel { ... },
// čita stanje sa collectAsStateWithLifecycle() i daje ga ekranu, a događaje ekrana proslijedi ViewModelu.
// LectureViewModel(...) nikad ne zovemo sami u composableu: viewModel { } poslije rotacije vrati isti objekat.
@Composable
fun ProfessorRoute(lectureId: String, modifier: Modifier = Modifier) {
    val vm: LectureViewModel = viewModel { LectureViewModel(lectureId) }
    val state by vm.uiState.collectAsStateWithLifecycle()

    ProfessorScreen(
        state = state,
        onOpen = vm::openWindow,
        onQueryChange = vm::setQuery,
        onOnlyLateChange = vm::setOnlyLate,
        onSave = vm::addCheckIn,
        modifier = modifier
    )
}