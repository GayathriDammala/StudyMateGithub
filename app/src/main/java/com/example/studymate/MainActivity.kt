package com.example.studymate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.text.style.LineHeightStyle.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studymate.ui.theme.StudyMateTheme

val StudyMatePurple = Color(0xFF6323A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DashboardScreen()
            }
        }
    }
}

@Composable
fun DashboardScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7FC))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(StudyMatePurple)
        ){
            Text(
                text = "StudyMate",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 60.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp,end=20.dp,top=18.dp)
        ){
            Text(
                text = "Hello, Student!",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF151B30)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Stay on top of your assignments and study plan.",
                fontSize = 14.sp,
                color = Color(0xFF151B30)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    number = "5",
                    title = "Assignments",
                    symbol = "▤",
                    backgroundColor = Color(0xFFEEE4FF)
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    number = "3",
                    title = "Upcoming",
                    symbol = "▦",
                    backgroundColor = Color(0xFFFFF0D8)
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    number = "2",
                    title = "Completed",
                    symbol = "✓",
                    backgroundColor = Color(0xFFE2F6E5)
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    number = "1",
                    title = "Overdue",
                    symbol = "◷",
                    backgroundColor = Color(0xFFFDE4E6)
                )
            }
        }

    }
}


@Composable
fun StatCard(
    number: String,
    title: String,
    symbol: String,
    backgroundColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(14.dp)
            )
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = symbol,
            fontSize = 25.sp,
            color = StudyMatePurple
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = number,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF151B30)
        )

        Text(
            text = title,
            fontSize = 10.sp,
            color = Color(0xFF45465B),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}


@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    MaterialTheme {
        DashboardScreen()
    }
}