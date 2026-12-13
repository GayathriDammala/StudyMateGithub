package com.example.studymate

import android.R.attr.maxHeight
import android.os.Bundle
import com.example.studymate.ui.screens.DashboardScreen
import androidx.compose.runtime.LaunchedEffect
import com.example.studymate.data.UpcomingEvent
import java.time.Instant
import java.time.ZoneId
import com.example.studymate.ui.screens.SplashScreen
import kotlinx.coroutines.delay
import com.example.studymate.ui.screens.StudyMateBottomNavigation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.studymate.data.MaterialDao
import androidx.compose.runtime.collectAsState
import com.example.studymate.data.AssignmentDao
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
import androidx.lifecycle.lifecycleScope
import com.example.studymate.data.AssignmentEntity
import com.example.studymate.data.PublicHoliday
import com.example.studymate.data.PublicHolidayApi
import com.example.studymate.data.StudyMateDatabase
import com.example.studymate.ui.screens.AddAssignmentScreen
import kotlinx.coroutines.launch


val StudyMatePurple = Color(0xFF6323A5)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        installSplashScreen()
        super.onCreate(savedInstanceState)

        val database = StudyMateDatabase.getDatabase(applicationContext)
        val assignmentDao = database.assignmentDao()
        val materialDao = database.materialDao()

        setContent {

            MaterialTheme {

                var showSplash by remember {
                    mutableStateOf(true)
                }

                var selectedTab by remember{
                    mutableStateOf(0)
                }

                var showAddAssignment by remember {
                    mutableStateOf(false)
                }

                var selectedAssignment by remember {
                    mutableStateOf<AssignmentEntity?>(null)
                }

                LaunchedEffect(Unit) {
                    if (showSplash) {
                        delay(2000)
                        showSplash = false
                    }
                }

                if (showSplash) {

                    SplashScreen()

                } else {

                    Scaffold(
                        bottomBar = {
                            StudyMateBottomNavigation(
                                selectedTab = selectedTab,
                                onTabSelected = {
                                    selectedTab = it
                                }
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

                                                assignmentDao.insertAssignment(
                                                    newAssignment
                                                )

                                            } else {

                                                val updatedAssignment =
                                                    selectedAssignment!!.copy(
                                                        title = title,
                                                        deadline = deadline,
                                                        priority = priority
                                                    )

                                                assignmentDao.updateAssignment(
                                                    updatedAssignment
                                                )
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

                                    0 -> DashboardScreen(
                                        assignmentDao = assignmentDao
                                    )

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

                                    2 -> MaterialsScreen(
                                        materialDao = materialDao
                                    )

                                }
                            }
                        }
                    }
                }
            }
        }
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