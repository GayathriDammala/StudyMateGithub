package com.example.studymate.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment

@Composable
fun AssignmentListCard(
    title: String,
    description: String,
    deadline: String,
    borderColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = Color(0xFFE8E1F0),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(70.dp)
                    .background(
                        borderColor,
                        RoundedCornerShape(4.dp)
                    )
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Color(0xFFF1E7FA),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "▤",
                    fontSize = 26.sp,
                    color = Color(0xFF6323A5)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF19152A)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "▦ $deadline",
                    fontSize = 12.sp,
                    color = Color(0xFF403B50)
                )
            }
        }
    }
}

@Composable
fun AssignmentsScreen() {

    val purple = Color(0xFF6323A5)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7FC))
            .verticalScroll(rememberScrollState())
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(purple),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Assignments",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 24.dp)
            )
        }

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = "Create and manage your coursework.",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = purple
                )
            ) {
                Text("+ New Assignment")
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "My Assignments (4)",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            AssignmentListCard(
                title = "Mobile App Development",
                description = "Build the StudyMate app",
                deadline = "15 Mar 2025",
                borderColor = purple
            )

            AssignmentListCard(
                title = "Database Systems",
                description = "Coursework report",
                deadline = "20 Mar 2025",
                borderColor = Color(0xFFFFC107)
            )

            AssignmentListCard(
                title = "Cyber Security",
                description = "Research and analysis",
                deadline = "28 Mar 2025",
                borderColor = Color(0xFFFF8A00)
            )

            AssignmentListCard(
                title = "Cloud Computing",
                description = "Presentation slides",
                deadline = "5 Apr 2025",
                borderColor = Color(0xFF2680EB)
            )
        }
    }
}
