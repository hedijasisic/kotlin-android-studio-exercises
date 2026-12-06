package com.example.rmas_lab345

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