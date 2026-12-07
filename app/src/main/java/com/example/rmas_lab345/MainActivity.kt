package com.example.rmas_lab345

import android.R.id.primary
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.RadioButton
import android.widget.Switch
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.ShortcutInfoCompat
import com.example.rmas_lab345.ui.theme.RMASlab345Theme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity()
 { override fun onCreate(savedInstanceState: Bundle?) {
     super.onCreate(savedInstanceState)
     Log.d("Lab6", "Activity onCreate")
     enableEdgeToEdge()
     setContent {
         RMASlab345Theme {
             Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                 AppNavigation(modifier = Modifier.padding(innerPadding))
             }
         }
     }
 }

     override fun onStart() {
         super.onStart()
         Log.d("Lab6", "Activity onStart")
     }

     override fun onResume() {
         super.onResume()
         Log.d("Lab6", "Activity onResume")
     }

     override fun onPause() {
         super.onPause()
         Log.d("Lab6", "Activity onPause")
     }

     override fun onStop() {
         super.onStop()
         Log.d("Lab6", "Activity onStop")
     }

     override fun onDestroy() {
         super.onDestroy()
         Log.d("Lab6", "Activity onDestroy")
     }
 }

//@Composable
//fun CheckInCard(checkIn: CheckIn, modifier: Modifier = Modifier) {
//    val statusText = when(val status = checkIn.status) {
//        CheckInStatus.OnTime -> "On time"
//        is CheckInStatus.Late -> "Late ${status.minutes} minutes"
//        CheckInStatus.Absent -> "Absent"
//    }
//    Row (modifier = modifier.padding(all = 8.dp)) {
//        Image(
//            painter = painterResource(R.drawable.maca),
//            contentDescription = "Avatar studenta ${Avatar(checkIn.student.initials())}",
//            modifier = Modifier.size(80.dp).clip(CircleShape),
//        )
//        Spacer(modifier = Modifier.width(8.dp))
//        Column{
//            Text (text = checkIn.student.name)
//            Spacer(modifier = Modifier.height(4.dp))
//            Text(text = statusText)
//        }
//    }
//}
@Preview(name = "On time", showBackground = true)
@Composable
fun CheckInRow0() {
    CheckInRow(sampleCheckIns[0])
}
@Preview(name = "Late", showBackground = true)
@Composable
fun CheckInRow1() {
    CheckInRow(sampleCheckIns[1])
}
@Preview(name = "Absent", showBackground = true)
@Composable
fun CheckInRow2() {
    CheckInRow(sampleCheckIns[4])
}

@Composable
fun AttendanceSummary(checkIns: List<CheckIn>, modifier: Modifier = Modifier) {
    val onTime = checkIns.count{it.status == CheckInStatus.OnTime}
    val late = checkIns.count{it.status is CheckInStatus.Late}
    val absent = checkIns.count{it.status == CheckInStatus.Absent}
    Row {
        Text("On time: $onTime , Late $late, Absent $absent")
    }
}
@Preview(showBackground = true)
@Composable
fun AttendanceSummaryPreview() {
    AttendanceSummary(sampleCheckIns)
}

@Composable
fun Avatar(initials: String, modifier: Modifier = Modifier) {
    Box(modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
    contentAlignment = Alignment.Center ) {
        Text (
            text = initials,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun StatusBadge(status: CheckInStatus, modifier: Modifier = Modifier) {
    Text(
        text = status.label(),
        color = status.color(),
        modifier = modifier.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
@Composable
fun CheckInRow(checkIn: CheckIn, modifier: Modifier = Modifier) {
    Row (
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Avatar(checkIn.student.initials())
            if(checkIn.status is CheckInStatus.Late) {
                Box(
                    modifier = Modifier.size(10.dp).background(MaterialTheme.colorScheme.error, CircleShape)
                        .align(Alignment.BottomEnd)
                )
            }
        }
        Column (modifier = Modifier.weight(1f).padding(horizontal = 12.dp))
        {
            Text(
                text = checkIn.student.name,
                style = MaterialTheme.typography.titleMedium
            )
            StatusBadge(checkIn.status)
        }
        Text(text = checkIn.timeText())
    }
}
@Composable
fun CheckInStatus.color() : androidx.compose.ui.graphics.Color = when(this) {
    CheckInStatus.OnTime -> MaterialTheme.colorScheme.primary
    is CheckInStatus.Late -> MaterialTheme.colorScheme.error
    CheckInStatus.Absent -> MaterialTheme.colorScheme.outline
}

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CheckInRowPreview() {
    RMASlab345Theme{
        Surface {
            Column {
                CheckInRow(CheckIn(sampleCheckIns[0].student, sampleCheckIns[0].window, sampleCheckIns[0].minutes, sampleCheckIns[0].status))
                CheckInRow(CheckIn(sampleCheckIns[1].student, sampleCheckIns[1].window, sampleCheckIns[1].minutes, sampleCheckIns[1].status))
                CheckInRow(CheckIn(sampleCheckIns[4].student, sampleCheckIns[4].window, sampleCheckIns[4].minutes, sampleCheckIns[4].status))
            }
        }
    }
}

@Composable
fun WindowControls(openWindow: Window?,
                   onOpen: (Window) -> Unit,
                   modifier: Modifier = Modifier) {

    Column(modifier =modifier ){
        Text(text = "Open: ${openWindow?.label ?: "none"}")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Window.entries.forEach { w ->
                Button(onClick = {onOpen(w)}, enabled = openWindow !=w) {
                    Text(w.label)
                }
            }
        }
    }
}
@Composable
fun CheckInCard(checkIn: CheckIn,allCheckIns: List<CheckIn>, modifier: Modifier = Modifier) {
    var expanded by remember{mutableStateOf(false)}
    val studentCheckIns = allCheckIns.filter { it.student == checkIn.student }

    Column(
        modifier = modifier.clickable{expanded = !expanded }
    ) {
        CheckInRow(checkIn)
        if(expanded) {
            Column(modifier = Modifier.padding(start = 64.dp)) {
                sampleCheckIns.forEach { c ->
                    Text(text = "${c.window.label}: ${c.status.label()}")
                }
            }
        }
    }
}

// PREDVIDI (Dio 0): u ProfessorScreenu iz Lab 5 sam stavila openWindow u obični remember.
//   Otvorim middle, dodam ručnu prijavu za IB107 Tarik Hodžić i rotiram telefon.
//   Ostaje: pretraga (query), prekidač Only late i scroll (rememberSaveable / rememberScrollState).
//   Nestaje: otvoreni prozor (vrati se na "Open a window...") i Tarikova prijava (remember).
//   Ne mozemo sve staviti u bundle,jer je mali i služi za sitno stanje prikaza
//   (string, boolean, enum). Lista prijava nije Bundle-friendly (treba Parcelable ili vlastiti Saver),
//   kopira se u Bundle pri svakoj promjeni, ima ograničenje veličine, a poslovna logika bi ostala
//   zarobljena u UI-ju i ne bi se mogla testirati običnim unit testom.
@Composable
fun ProfessorScreen(
    state: LectureUiState,
    onOpen: (Window) -> Unit,
    onQueryChange: (String) -> Unit,
    onOnlyLateChange: (Boolean) -> Unit,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Lecture ${state.lecture.number} · ${state.lecture.title}",
            style = MaterialTheme.typography.titleLarge
        )
        WindowControls(openWindow = state.openWindow, onOpen = onOpen)

        val window = state.openWindow
        if (window == null) {
            Text("Open a window to see checkins")
        } else {
            AttendanceSummary(state.inWindow)
            SearchField(query = state.query, onQueryChange = onQueryChange)
            LateOnlySwitch(onlyLate = state.onlyLate, onOnlyLateChange = onOnlyLateChange)
            if (state.shown.isEmpty()) {
                Text("No check-ins match the filter")
            } else {
                Column {
                    state.shown.forEach { checkIn ->
                        CheckInCard(checkIn, state.checkIns)
                    }
                }
            }
            ManualCheckInForm(
                window = window,
                existing = state.inWindow,
                onSave = onSave
            )
        }
    }
}

@Preview(name = "No open window", showBackground = true)
@Composable
fun ProfessorScreenNoWindowPreview() {
    RMASlab345Theme {
        Surface {
            ProfessorScreen(
                state = LectureUiState(lecture = sampleLectures.last(), checkIns = sampleCheckIns),
                onOpen = {},
                onQueryChange = {},
                onOnlyLateChange = {},
                onSave = {}
            )
        }
    }
}

@Preview(name = "Middle + Only late", showBackground = true)
@Composable
fun ProfessorScreenMiddleOnlyLatePreview() {
    RMASlab345Theme {
        Surface {
            ProfessorScreen(
                state = LectureUiState(
                    lecture = sampleLectures.last(),
                    openWindow = Window.MIDDLE,
                    checkIns = sampleCheckIns,
                    onlyLate = true
                ),
                onOpen = {},
                onQueryChange = {},
                onOnlyLateChange = {},
                onSave = {}
            )
        }
    }
}
@Composable
fun SearchField(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
     OutlinedTextField(
         value = query,
         onValueChange = onQueryChange,
         label = {Text("Search student")},
         placeholder = {Text("e.g. Amir")},
         singleLine = true,
         modifier = modifier.fillMaxWidth()
     )
}
@Preview(showBackground = true)
@Composable
fun SearchFieldPreview() {
    RMASlab345Theme {
        Surface{
            SearchField(query = "ami", onQueryChange = {})
        // PREDVIDI: tekst se neće mijenjati. Polje uvijek prikazuje 'query',
        // onQueryChange = {} ništa ne sprema, pa nakon kucanja ostaje prazno.
        }
    }
}

@Composable
fun LateOnlySwitch(onlyLate : Boolean, onOnlyLateChange : (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = Modifier.fillMaxWidth().toggleable(value = onlyLate, role = Role.Switch, onValueChange = onOnlyLateChange    )
        .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically)
    {
        Text("Only late", Modifier.weight(1f))
        Switch(checked = onlyLate, onCheckedChange = null)
    }
}

@Preview(name = "On",showBackground = true)
@Composable
fun LateOnlySwitchOn() {
    RMASlab345Theme {
        Surface {
            LateOnlySwitch(onlyLate = true, onOnlyLateChange = {})
        }
    }
}
@Preview(name = "Off",showBackground = true)
@Composable
fun LateOnlySwitchOff() {
    RMASlab345Theme {
        Surface {
            LateOnlySwitch(onlyLate = false, onOnlyLateChange = {})
        }
    }
}

@Composable
fun StatusPicker(selected: StatusKind, onSelect: (StatusKind) -> Unit, modifier :Modifier = Modifier) {
    Column(modifier = Modifier.selectableGroup()) {
        StatusKind.entries.forEach { kind ->
            Row(
                modifier = Modifier.fillMaxWidth().selectable(
                selected = selected == kind,
                role = Role.RadioButton,
                onClick = { onSelect(kind) }
            ), verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = selected == kind, onClick = null)
                Text(text = kind.label)
            }
        }
    }
}
@Preview(name = "Status Late", showBackground = true)
@Composable
fun StatusPickerPreview() {
    RMASlab345Theme {
        Surface{
            StatusPicker(selected = StatusKind.LATE, onSelect = {})
        }
    }
} // PREDVIDI: ne bi bila radio grupa. Svaki RadioButton bi imao svoj
// 'selected', koji niko drugi ne vidi. Klik na jedan ne bi isključio
// ostale, pa bi se mogle označiti sve tri opcije odjednom.


@Composable
fun LateMinutesSlider(minutes: Int, onMinutesChange: (Int) -> Unit, enabled:
Boolean, modifier: Modifier = Modifier) {
    Column(modifier=modifier) {
        Text(if(enabled) "Late: $minutes min" else "Late: -")
        Slider(
            value = minutes.toFloat(),
            onValueChange = {onMinutesChange(it.roundToInt())},
            valueRange = 5f..60f,
            steps = 10,
            enabled = enabled

        )
    }
}

@Preview(name = "enabled", showBackground = true)
@Composable
fun LateMinutesSliderEnabled() {
    RMASlab345Theme{
        Surface{
            LateMinutesSlider(minutes = 15, onMinutesChange  ={}, enabled = true)
        }
    }
}

@Preview(name = "disabled", showBackground = true)
@Composable
fun LateMinutesSliderDisabled() {
    RMASlab345Theme{
        Surface{
            LateMinutesSlider(minutes = 15, onMinutesChange  ={}, enabled = false)
        }
    }
}// PREDVIDI 1: za korak od 5 minuta treba steps = 10 (11 intervala, 10 tačaka).
// PREDVIDI 2: sa 5f..60f i steps = 12 ima 14 različitih vrijednosti (13 intervala).
//   Širina intervala je 55 / 13 je priblizno 4,23, pa vrijednosti nisu cijeli brojevi

@Composable
fun ManualCheckInForm(window: Window, existing: List<CheckIn>, onSave: (CheckIn) -> Unit,
                      modifier: Modifier = Modifier) {
    var index by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(StatusKind.ON_TIME) }
    var lateMinutes by rememberSaveable { mutableStateOf(5) }
    var confirmed by rememberSaveable { mutableStateOf(false) }
    val indexValid = Regex("IB\\d{3}").matches(index)
    val nameValid = name.trim().contains(" ")
    val canSave = indexValid && nameValid && confirmed

    Column(modifier = modifier) {
        Text(
            text = "Manual check-in · ${window.label}",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = index,
            onValueChange = { index = it.uppercase() },
            label = { Text("Index") },
            isError = index.isNotEmpty() && !indexValid,
            supportingText = { Text("Format: IB + 3 digits") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("First and last name") },
            isError = name.isNotEmpty() && !nameValid,
            supportingText = { Text("e.g. Tarik Hodžić") },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        StatusPicker(selected = kind, onSelect = { kind = it })

        LateMinutesSlider(
            minutes = lateMinutes,
            onMinutesChange = { lateMinutes = it },
            enabled = kind == StatusKind.LATE
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = confirmed,
                    role = Role.Checkbox,
                    onValueChange = { confirmed = it }
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = confirmed, onCheckedChange = null)
            Text("Confirmed in person", modifier = Modifier.padding(start = 8.dp))
        }

        Button(
            enabled = canSave,
            onClick = {
                val status = kind.toStatus(lateMinutes)
                val minutes = when (status) {
                    CheckInStatus.OnTime -> window.startMinutes()
                    is CheckInStatus.Late -> window.startMinutes() + status.minutes
                    CheckInStatus.Absent -> 0
                }
                onSave(
                    CheckIn(
                        student = Student(index.trim(), name.trim()),
                        window = window,
                        status = status,
                        minutes = minutes
                    )
                )
                index = ""
                name = ""
                kind = StatusKind.ON_TIME
                lateMinutes = 5
                confirmed = false
            }
        ) {
            Text("Add check-in")
        }
    }
} // PREDVIDI: checkIns + it pravi novu listu, pa se vrijednost state-a promijeni
// i ekran se osvježi. Kod MutableList i add() ista lista ostaje isti objekat,
// state vidi istu vrijednost i ne pokreće rekompoziciju: nova kartica se ne bi
// pojavila na ekranu iako je u listi, dok nešto drugo ne izazove rekompoziciju.



