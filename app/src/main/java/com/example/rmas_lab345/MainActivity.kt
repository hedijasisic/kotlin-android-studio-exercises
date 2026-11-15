package com.example.rmas_lab345

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rmas_lab345.ui.theme.RMASlab345Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RMASlab345Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val late = sampleCheckIns.filter{it.status is CheckInStatus.Late}
                    val lateCount = late.size
                    val lateNames = late.map{it.student.name}
                    Column{
                        Text(text = "Late: $lateCount" )
                        Text(text = "Late students: ${lateNames.joinToString(separator= ", ")}")
                    }
                }
            }
        }
    }
}

@Composable
fun CheckInCard(checkIn: CheckIn, modifier: Modifier = Modifier) {
    val statusText = when(val status = checkIn.status) {
        CheckInStatus.OnTime -> "On time"
        is CheckInStatus.Late -> "Late ${status.minutes} minutes"
        CheckInStatus.Absent -> "Absent"
    }
    Row (modifier = modifier.padding(all = 8.dp)) {
        Image(
            painter = painterResource(R.drawable.maca),
            contentDescription = "Avatar studenta ${checkIn.student.name}",
            modifier = Modifier.size(80.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column{
            Text (text = checkIn.student.name)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = statusText)
        }
    }
}
@Preview(name = "On time", showBackground = true)
@Composable
fun CheckInCardPreview0() {
    CheckInCard(sampleCheckIns[0])
}
@Preview(name = "Late", showBackground = true)
@Composable
fun CheckInCardPreview1() {
    CheckInCard(sampleCheckIns[1])
}
@Preview(name = "Absent", showBackground = true)
@Composable
fun CheckInCardPreview2() {
    CheckInCard(sampleCheckIns[4])
}