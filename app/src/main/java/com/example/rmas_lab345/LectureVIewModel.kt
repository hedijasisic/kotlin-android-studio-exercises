package com.example.rmas_lab345
import android.util.Log
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
// PREDVIDI (Zadatak 2): da je shown obično polje konstruktora (val shown: List<CheckIn>) koje ViewModel
//   puni pri svakoj promjeni, mogao bi se pokvariti konzistentnost. Primjer: korisnik otvori middle,
//   a ViewModel u openWindow() promijeni samo openWindow i zaboravi osvježiti shown. Ekran bi pod
//   "middle" i dalje pokazivao svih 15 prijava, dok bi sažetak pokazivao 6. Izračunato svojstvo se
//   ne može razići s ostalim poljima, jer se računa iz njih pri svakom čitanju.
data class LectureUiState(
    val lecture: Lecture,
    val openWindow: Window? = null,
    val checkIns: List<CheckIn> = emptyList(),
    val query: String = "",
    val onlyLate: Boolean = false
) {
    val inWindow: List<CheckIn>
        get() = if (openWindow == null) checkIns else checkIns.filter { it.window == openWindow }

    val shown: List<CheckIn>
        get() = inWindow.filter {
            it.student.name.contains(query, ignoreCase = true) &&
                    (!onlyLate || it.status is CheckInStatus.Late)
        }
}
// Zadatak 3: ViewModel drži stanje ekrana. MutableStateFlow je kutija s trenutnom vrijednošću koja
// javi svima kad se promijeni, kao mutableStateOf, ali izvan Composablea. Kutija je privatna (_uiState),
// a van ide samo StateFlow za čitanje. Ekran ne mijenja stanje, nego zove funkcije ViewModela (događaje).
//
// PREDVIDI (Zadatak 3): da je kutija javna (val uiState = MutableStateFlow(...)), ekran bi mogao sam
//   pisati u nju (uiState.value = ...), pa bi stanje mijenjalo više mjesta i niko ne bi znao ko je što
//   promijenio. Logika (filtriranje, logovi, pravila) bi se razlila po UI-ju, teško bi se testirala,
//   a tok podataka (stanje dolje, događaji gore) bi bio narušen. Problem je i kad sve radi
//   "ispravno": jedino ViewModel smije biti jedini izvor istine o stanju.
class LectureViewModel(lectureId: String) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LectureUiState(
            lecture = sampleLectures.first { it.id == lectureId },
            checkIns = sampleCheckIns
        )
    )
    val uiState: StateFlow<LectureUiState> = _uiState.asStateFlow()

    init {
        Log.d("Lab6", "ViewModel created: $lectureId")
    }

    fun openWindow(window: Window) {
        _uiState.update { it.copy(openWindow = window) }
    }

    fun setQuery(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun setOnlyLate(onlyLate: Boolean) {
        _uiState.update { it.copy(onlyLate = onlyLate) }
    }

    fun addCheckIn(checkIn: CheckIn) {
        // checkIns + checkIn pravi NOVU listu, pa se stanje stvarno promijeni
        _uiState.update { it.copy(checkIns = it.checkIns + checkIn) }
    }

    override fun onCleared() {
        Log.d("Lab6", "ViewModel cleared: ${_uiState.value.lecture.id}")
        super.onCleared()
    }
}