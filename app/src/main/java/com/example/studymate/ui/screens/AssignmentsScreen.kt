package com.example.studymate.ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.ui.Alignment

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.studymate.data.AssignmentDao
import com.example.studymate.data.AssignmentEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@Composable
fun AssignmentListCard(
    title: String,
    description: String,
    deadline: String,
    borderColor: Color,
    isCompleted: Boolean,
    onCompleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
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
        Column {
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
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = "File",
                        tint = Color(0xFF6323A5),
                        modifier = Modifier.size(26.dp)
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
                        text = deadline,
                        fontSize = 12.sp,
                        color = Color(0xFF403B50)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onCompleteClick,
                    enabled = !isCompleted
                ) {
                    Text(
                        text = if (isCompleted) "Completed" else "Mark Complete",
                        color = if (isCompleted) Color(0xFF43A047) else Color(0xFF6323A5)
                    )
                }

                TextButton(
                    onClick = onEditClick,
                    enabled = !isCompleted
                ) {
                    Text("Edit")
                }

                TextButton(
                    onClick = onDeleteClick
                ) {
                    Text(
                        text = "Delete",
                        color = Color.Red
                    )
                }
            }
        }
    }
}




@Composable
fun AssignmentsScreen(

    assignmentDao: AssignmentDao,
    onAddAssignment: () -> Unit,
    onEditAssignment: (AssignmentEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    val assignments by assignmentDao
        .getAllAssignments()
        .collectAsState(initial = emptyList())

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
                onClick = onAddAssignment,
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
                text = "My Assignments (${assignments.size})",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))


            if (assignments.isEmpty()) {

                Text(
                    text = "No assignments yet. Tap + New Assignment to get started.",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )

            } else {

                assignments.forEach { assignment ->

                    val formattedDeadline = Instant
                        .ofEpochMilli(assignment.deadline)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .format(
                            DateTimeFormatter.ofPattern("dd MMM yyyy")
                        )

                    val priorityColor = when (assignment.priority) {
                        "High" -> Color(0xFFE53935)
                        "Medium" -> Color(0xFFFFA000)
                        else -> Color(0xFF43A047)
                    }

                    AssignmentListCard(
                        title = assignment.title,
                        description = "Priority: ${assignment.priority}",
                        deadline = formattedDeadline,
                        borderColor = priorityColor,
                        isCompleted = assignment.isCompleted,

                        onCompleteClick = {
                            scope.launch {
                                assignmentDao.updateAssignment(
                                    assignment.copy(isCompleted = true)
                                )
                            }
                        },

                        onEditClick = {
                            onEditAssignment(assignment)
                        },

                        onDeleteClick = {
                            scope.launch {
                                assignmentDao.deleteAssignment(assignment)
                            }
                        }
                    )
                }
            }



        }
    }
}
