package com.example.rmas_lab345

import androidx.compose.foundation.layout.Arrangement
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

@Composable
fun StudentsRoute(modifier: Modifier = Modifier) {
    val vm: StudentsViewModel = viewModel { StudentsViewModel() }
    val state by vm.uiState.collectAsStateWithLifecycle()
    StudentsScreen(state = state, onRetry = vm::load, modifier = modifier)
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        StudentsUiState.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is StudentsUiState.Error -> Column(
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = state.message, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onRetry) { Text("Try again") }
        }

        is StudentsUiState.Success -> Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "Students (${state.students.size})",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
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

@Preview(name = "Loading", showBackground = true)
@Composable
fun StudentsScreenLoadingPreview() {
    RMASlab345Theme {
        Surface { StudentsScreen(state = StudentsUiState.Loading, onRetry = {}) }
    }
}

@Preview(name = "Success", showBackground = true)
@Composable
fun StudentsScreenSuccessPreview() {
    RMASlab345Theme {
        Surface { StudentsScreen(state = StudentsUiState.Success(previewStudents), onRetry = {}) }
    }
}

@Preview(name = "Error", showBackground = true)
@Composable
fun StudentsScreenErrorPreview() {
    RMASlab345Theme {
        Surface {
            StudentsScreen(
                state = StudentsUiState.Error("No internet or the server is not responding."),
                onRetry = {}
            )
        }
    }
}