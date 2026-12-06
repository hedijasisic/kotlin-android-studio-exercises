package com.example.rmas_lab345

import org.junit.Assert.assertEquals
import org.junit.Test

class LectureUiStateTest {
    private val base = LectureUiState(lecture = sampleLectures.last(), checkIns = sampleCheckIns)

    @Test
    fun noWindow_shownHasFifteenCheckIns() {
        assertEquals(15, base.shown.size)
    }

    @Test
    fun middle_hasSixCheckIns() {
        val state = base.copy(openWindow = Window.MIDDLE)
        assertEquals(6, state.inWindow.size)
    }

    @Test
    fun middleAndOnlyLate_givesFarisAndSelma() {
        val state = base.copy(openWindow = Window.MIDDLE, onlyLate = true)
        assertEquals(listOf("Faris Ćosić", "Selma Lugavić"), state.shown.map { it.student.name })
    }

    @Test
    fun middleAndQueryAmi_givesAminaAndAmir() {
        val state = base.copy(openWindow = Window.MIDDLE, query = "ami")
        assertEquals(listOf("Amina Bajrektarević", "Amir Imširović"), state.shown.map { it.student.name })
    }

    @Test
    fun query_ignoresUpperAndLowerCase() {
        val state = base.copy(openWindow = Window.MIDDLE, query = "AMI")
        assertEquals(2, state.shown.size)
    }
}