package com.example.rmas_lab345

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.rmas_lab345.ui.theme.RMASlab345Theme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.FilterChip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
// PREDVIDI (Zadatak 8): sa internetom otvorim Students (lista se učita i upiše u bazu), pa Airplane mode,
//   potpuno zatvorim aplikaciju i otvorim je ponovo. Vidim SAČUVANU listu iz baze (8 studenata) uz crvenu
//   poruku "Offline. Showing saved students.", jer ekran čita iz Rooma, a refresh() pada na IOException
//   prije upisa. Slike: vide se samo one koje je Coil već jednom prikazao (keširane); za ostale nema
//   interneta, pa je tu error boja.
@Composable
fun StudentsRoute(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val vm: StudentsViewModel = viewModel {
        StudentsViewModel(
            StudentsRepository(Network.api, AppDatabase.get(context).studentDao()),
            SettingsRepository(context.settingsDataStore)
        )
    }
    val state by vm.uiState.collectAsStateWithLifecycle()
    StudentsScreen(state = state, onRefresh = vm::refresh, onSortChange = vm::setSort, modifier = modifier)
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRefresh: () -> Unit,
    onSortChange: (SortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Students (${state.students.size})",
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onRefresh, enabled = !state.refreshing) { Text("Refresh") }
        }
        Text(text = lastSyncLabel(state.lastSync), style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortOrder.entries.forEach { order ->
                FilterChip(
                    selected = state.sort == order,
                    onClick = { onSortChange(order) },
                    label = { Text(if (order == SortOrder.NAME) "Name" else "Index") }
                )
            }
        }
        if (state.refreshing) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        state.error?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error)
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (state.students.isEmpty() && !state.refreshing) {
            Text("No saved students yet. Connect to the internet and tap Refresh.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.students, key = { it.id }) { student ->
                    StudentRow(student)
                }
            }
        }
    }
}

@Composable
fun StudentRow(student: StudentDto, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = student.photoUrl,
                contentDescription = student.name,
                placeholder = ColorPainter(Color.LightGray),
                error = ColorPainter(Color(0xFFE57373)),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = student.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${student.index} · year ${student.year}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private val previewStudents = listOf(
    StudentDto(1, "Amina Bajrektarević", "IB101", 2, "https://example.com/amina.png"),
    StudentDto(2, "Amir Imširović", "IB102", 2, "https://example.com/amir.png"),
    StudentDto(3, "Faris Ćosić", "IB103", 2, "https://example.com/faris.png")
)
@Preview(name = "List", showBackground = true)
@Composable
fun StudentsScreenListPreview() {
    RMASlab345Theme {
        Surface { StudentsScreen(state = StudentsUiState(students = previewStudents), onRefresh = {}, onSortChange = {}) }
    }
}

@Preview(name = "Offline", showBackground = true)
@Composable
fun StudentsScreenOfflinePreview() {
    RMASlab345Theme {
        Surface {
            StudentsScreen(
                state = StudentsUiState(
                    students = previewStudents,
                    error = "Offline. Showing saved students."
                ),
                onRefresh = {},
                onSortChange={}
            )
        }
    }
}

@Preview(name = "Empty", showBackground = true)
@Composable
fun StudentsScreenEmptyPreview() {
    RMASlab345Theme {
        Surface { StudentsScreen(state = StudentsUiState(refreshing = true), onRefresh = {},onSortChange={}) }
    }
}
fun lastSyncLabel(time: Long?): String =
    if (time == null) "Never synced"
    else "Last sync: " + SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(time))