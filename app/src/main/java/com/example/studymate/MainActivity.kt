package com.example.studymate

import android.R.attr.maxHeight
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.example.studymate.ui.screens.AssignmentsScreen
import com.example.studymate.ui.screens.MaterialsScreen
import com.example.studymate.ui.screens.CalendarScreen
import androidx.compose.material.icons.filled.DateRange
import com.example.studymate.ui.screens.AddAssignmentScreen
import androidx.lifecycle.lifecycleScope
import com.example.studymate.data.AssignmentEntity
import com.example.studymate.data.StudyMateDatabase
import kotlinx.coroutines.launch


val StudyMatePurple = Color(0xFF6323A5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = StudyMateDatabase.getDatabase(applicationContext)
        val assignmentDao = database.assignmentDao()


        setContent {
            MaterialTheme {
                var selectedTab by remember {
                    mutableStateOf(0)
                }
                var showAddAssignment by remember {
                    mutableStateOf(false)
                }

                var selectedAssignment by remember {
                    mutableStateOf<AssignmentEntity?>(null)
                }

                Scaffold(
                    bottomBar = {
                        StudyMateBottomNavigation(
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        if (showAddAssignment) {

                            AddAssignmentScreen(
                                assignment = selectedAssignment,

                                onSave = { title, deadline, priority ->

                                    lifecycleScope.launch {

                                        if (selectedAssignment == null) {

                                            val newAssignment = AssignmentEntity(
                                                title = title,
                                                deadline = deadline,
                                                priority = priority,
                                                isCompleted = false
                                            )

                                            assignmentDao.insertAssignment(newAssignment)

                                        } else {

                                            val updatedAssignment = selectedAssignment!!.copy(
                                                title = title,
                                                deadline = deadline,
                                                priority = priority
                                            )

                                            assignmentDao.updateAssignment(updatedAssignment)
                                        }

                                        selectedAssignment = null
                                        showAddAssignment = false
                                    }
                                },

                                onCancel = {
                                    selectedAssignment = null
                                    showAddAssignment = false
                                }
                            )

                        } else {

                            when (selectedTab) {

                                0 -> DashboardScreen()

                                1 -> AssignmentsScreen(
                                    assignmentDao = assignmentDao,

                                    onAddAssignment = {
                                        selectedAssignment = null
                                        showAddAssignment = true
                                    },

                                    onEditAssignment = { assignment ->
                                        selectedAssignment = assignment
                                        showAddAssignment = true
                                    }
                                )

                                2 -> MaterialsScreen()

                                3 -> CalendarScreen()
                            }
                        }

                    }
                }
            }
        }

    }
}


@Composable
fun DashboardScreen() {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7FC))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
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

                    backgroundColor = Color(0xFFEEE4FF)
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    number = "3",
                    title = "Upcoming",

                    backgroundColor = Color(0xFFFFF0D8)
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    number = "2",
                    title = "Completed",

                    backgroundColor = Color(0xFFE2F6E5)
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                StatCard(
                    number = "1",
                    title = "Overdue",

                    backgroundColor = Color(0xFFFDE4E6)
                )
            }
        }


        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Assignments",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF151B30)
                )

                Text(
                    text = "View All",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = StudyMatePurple
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AssignmentCard(
                title = "Mobile App Development",
                dueDate = "12 Jan 2027",
                priority = "High",
                priorityColor = Color(0xFFB42335),
                priorityBackground = Color(0xFFFDE4E6)
            )

            Spacer(modifier = Modifier.height(10.dp))

            AssignmentCard(
                title = "Artificial Intelligence",
                dueDate = "12 Jan 2027",
                priority = "Medium",
                priorityColor = Color(0xFF975A16),
                priorityBackground = Color(0xFFFFF0D8)
            )

            Spacer(modifier = Modifier.height(10.dp))

            AssignmentCard(
                title = "Big Data Modelling",
                dueDate = "20 Nov 2026",
                priority = "Low",
                priorityColor = Color(0xFF267347),
                priorityBackground = Color(0xFFE2F6E5)
            )
        }


        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = "Quick Actions",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF151B30)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .background(
                            StudyMatePurple,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {

                        }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "+",
                        fontSize = 30.sp,
                        color = Color.White
                    )

                    Text(
                        text = "Add Assignment",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }


                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(100.dp)
                        .background(
                            Color(0xFFEDE4F8),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {

                        }
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "↑",
                        fontSize = 30.sp,
                        color = StudyMatePurple
                    )

                    Text(
                        text = "Upload Materials",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StudyMatePurple,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }


            Spacer(modifier = Modifier.height(24.dp))

        }


        if (scrollState.maxValue > 0) {
            val viewportHeight = scrollState.viewportSize.toFloat()
            val contentHeight = viewportHeight + scrollState.maxValue

            val thumbFraction =
                (viewportHeight / contentHeight).coerceIn(0f, 1f)

            val scrollFraction =
                scrollState.value.toFloat() / scrollState.maxValue

            BoxWithConstraints(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(5.dp)
            ) {
                val thumbHeight = maxHeight * thumbFraction
                val travelDistance = maxHeight - thumbHeight

                Box(
                    modifier = Modifier
                        .offset(y = travelDistance * scrollFraction)
                        .width(5.dp)
                        .height(thumbHeight)
                        .background(
                            StudyMatePurple.copy(alpha = 0.65f),
                            RoundedCornerShape(10.dp)
                        )
                )
            }
        }
    }
}



@Composable
fun StatCard(
    number: String,
    title: String,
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

@Composable
fun AssignmentCard(
    title: String,
    dueDate: String,
    priority: String,
    priorityColor: Color,
    priorityBackground: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(12.dp)
            )
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF151B30),
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .background(
                        priorityBackground,
                        RoundedCornerShape(6.dp)
                    )
                    .padding(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    )
            ) {
                Text(
                    text = priority,
                    fontSize = 11.sp,
                    color = priorityColor
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Due: $dueDate",
            fontSize = 12.sp,
            color = Color(0xFF74758A)
        )
    }
}

@Composable
fun StudyMateBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    NavigationBar(
        containerColor = Color.White
    ) {
        val tabs = listOf(
            Triple("Dashboard", Icons.Default.Home, 0),
            Triple("Assignments", Icons.Default.List, 1),
            Triple("Materials", Icons.Default.Folder, 2),
            Triple("Calendar", Icons.Default.DateRange, 3)
        )

        tabs.forEach { (title, icon, index) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = title
                    )
                },
                label = {
                    Text(
                        text = title,
                        fontSize = 10.sp
                    )
                },
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = StudyMatePurple,
                    selectedTextColor = StudyMatePurple,
                    indicatorColor = Color(0xFFEDE4F8),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7FC)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = StudyMatePurple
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