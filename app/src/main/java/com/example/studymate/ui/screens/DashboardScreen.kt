package com.example.studymate.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studymate.data.AssignmentDao
import com.example.studymate.data.UpcomingEvent
import com.example.studymate.data.PublicHoliday
import com.example.studymate.data.PublicHolidayApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon

private val DashboardPurple = Color(0xFF6323A5)

@Composable
fun DashboardScreen(
    assignmentDao: AssignmentDao
) {
    val assignments by assignmentDao.getAllAssignments()
        .collectAsState(initial = emptyList())

    var holidays by remember {
        mutableStateOf<List<PublicHoliday>>(emptyList())
    }

    var isLoadingHolidays by remember {
        mutableStateOf(true)
    }

    var holidayError by remember {
        mutableStateOf(false)
    }

    // Fetch public holidays
    LaunchedEffect(Unit) {
        try {
            holidays = withContext(Dispatchers.IO) {
                PublicHolidayApi.getHolidays()
            }
        } catch (e: Exception) {
            holidayError = true
        } finally {
            isLoadingHolidays = false
        }
    }

    val upcomingHolidays = holidays
        .filter { !it.date.isBefore(LocalDate.now()) }
        .sortedBy { it.date }
        .take(5)

    val today = LocalDate.now()
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

    // Assignment statistics
    val totalAssignments = assignments.size

    val completedAssignments = assignments.count {
        it.isCompleted
    }

    val upcomingAssignments = assignments.count {
        !it.isCompleted && it.deadline >= today
    }

    val overdueAssignments = assignments.count {
        !it.isCompleted && it.deadline < today
    }

    // Convert assignments into upcoming events
    val assignmentEvents = assignments
        .filter {
            !it.isCompleted && it.deadline >= today
        }
        .map { assignment ->
            UpcomingEvent(
                title = assignment.title,
                date = Instant.ofEpochMilli(assignment.deadline)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate(),
                type = "Assignment",
                priority = assignment.priority
            )
        }

    // Convert holidays into upcoming events
    val holidayEvents = upcomingHolidays.map { holiday ->
        UpcomingEvent(
            title = holiday.title,
            date = holiday.date,
            type = "Public Holiday",
            priority = "Holiday"
        )
    }

    // Combine assignments and holidays
    val upcomingEvents = (assignmentEvents + holidayEvents)
        .sortedBy { it.date }
        .take(5)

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

            // Dashboard header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(DashboardPurple)
            ) {
                Text(
                    text = "StudyMate",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 60.dp)
                )
            }

            // Welcome section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 18.dp
                    )
            ) {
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

            // Statistics section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Box(modifier = Modifier.weight(1f)) {
                    StatCard(
                        number = totalAssignments.toString(),
                        title = "Assignments",
                        backgroundColor = Color(0xFFEEE4FF)
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    StatCard(
                        number = upcomingAssignments.toString(),
                        title = "Upcoming",
                        backgroundColor = Color(0xFFFFF0D8)
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    StatCard(
                        number = completedAssignments.toString(),
                        title = "Completed",
                        backgroundColor = Color(0xFFE2F6E5)
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    StatCard(
                        number = overdueAssignments.toString(),
                        title = "Overdue",
                        backgroundColor = Color(0xFFFDE4E6)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Upcoming events section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {

                Text(
                    text = "Upcoming Events",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF151B30)
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (isLoadingHolidays) {
                    Text(
                        text = "Loading public holidays...",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                if (holidayError) {
                    Text(
                        text = "Unable to load public holidays.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                if (upcomingEvents.isEmpty()) {

                    Text(
                        text = "No upcoming events.",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                } else {

                    upcomingEvents.forEach { event ->

                        val (priorityColor, priorityBackground) =
                            when (event.priority) {

                                "Holiday" -> Pair(
                                    Color(0xFF6323A5),
                                    Color(0xFFEEE4FF)
                                )

                                "High" -> Pair(
                                    Color(0xFFB42335),
                                    Color(0xFFFDE4E6)
                                )

                                "Medium" -> Pair(
                                    Color(0xFF975A16),
                                    Color(0xFFFFF0D8)
                                )

                                else -> Pair(
                                    Color(0xFF267347),
                                    Color(0xFFE2F6E5)
                                )
                            }

                        UpcomingEventCard(
                            event = event,
                            priorityColor = priorityColor,
                            priorityBackground = priorityBackground
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Dashboard scrollbar
        if (scrollState.maxValue > 0) {

            val viewportHeight =
                scrollState.viewportSize.toFloat()

            val contentHeight =
                viewportHeight + scrollState.maxValue

            val thumbFraction =
                (viewportHeight / contentHeight)
                    .coerceIn(0f, 1f)

            val scrollFraction =
                scrollState.value.toFloat() /
                        scrollState.maxValue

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
                            DashboardPurple.copy(alpha = 0.65f),
                            RoundedCornerShape(10.dp)
                        )
                )
            }
        }
    }
}


// Reusable statistics card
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


// Reusable upcoming event card
@Composable
fun UpcomingEventCard(
    event: UpcomingEvent,
    priorityColor: Color,
    priorityBackground: Color
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(12.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Date box
        Column(
            modifier = Modifier
                .width(48.dp)
                .background(
                    Color(0xFFF1E7FA),
                    RoundedCornerShape(10.dp)
                )
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = event.date.dayOfMonth.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DashboardPurple
            )

            Text(
                text = event.date.format(
                    DateTimeFormatter.ofPattern("MMM")
                ),
                fontSize = 12.sp,
                color = DashboardPurple
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Event details
        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = event.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF151B30)
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = event.type,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Priority label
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
                text = event.priority,
                fontSize = 11.sp,
                color = priorityColor
            )
        }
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
            Triple("Materials", Icons.Default.Folder, 2)
        )

        tabs.forEach { (title, icon, index) ->

            NavigationBarItem(
                selected = selectedTab == index,

                onClick = {
                    onTabSelected(index)
                },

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

                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DashboardPurple,
                    selectedTextColor = DashboardPurple,
                    indicatorColor = Color(0xFFEDE4F8),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray
                )
            )
        }
    }
}