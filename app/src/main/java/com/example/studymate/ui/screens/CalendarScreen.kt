package com.example.studymate.ui.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val CalendarPurple = Color(0xFF6323A5)
private val HolidayRed = Color(0xFFDC4545)

@Composable
fun CalendarScreen() {

    var displayedMonth by remember {
        mutableStateOf(YearMonth.now())
    }

    var selectedDate by remember {
        mutableStateOf(LocalDate.now())
    }


    val assignmentDates = setOf(
        LocalDate.of(2026, 11, 12),
        LocalDate.of(2026, 11, 20),
        LocalDate.of(2026, 11, 25)
    )

    val holidayDates = setOf(
        LocalDate.of(2026, 11, 5),
        LocalDate.of(2026, 12, 25),
        LocalDate.of(2026, 12, 28)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F7FC))
    ) {


        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(CalendarPurple),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Calendar",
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
                text = "Track deadlines and public holidays.",
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(
                    onClick = {
                        displayedMonth = displayedMonth.minusMonths(1)
                    }
                ) {
                    Text("‹", fontSize = 30.sp)
                }

                Text(
                    text = displayedMonth.format(
                        DateTimeFormatter.ofPattern(
                            "MMMM yyyy",
                            Locale.UK
                        )
                    ),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = {
                        displayedMonth = displayedMonth.plusMonths(1)
                    }
                ) {
                    Text("›", fontSize = 30.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))


            Row(modifier = Modifier.fillMaxWidth()) {
                listOf(
                    "Mon", "Tue", "Wed", "Thu",
                    "Fri", "Sat", "Sun"
                ).forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val firstDay = displayedMonth.atDay(1)
            val offset = firstDay.dayOfWeek.value - 1
            val totalDays = displayedMonth.lengthOfMonth()
            val cellCount = ((offset + totalDays + 6) / 7) * 7


            repeat(cellCount / 7) { week ->

                Row(modifier = Modifier.fillMaxWidth()) {

                    repeat(7) { weekday ->

                        val dayNumber = week * 7 + weekday - offset + 1

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            if (dayNumber in 1..totalDays) {

                                val date = displayedMonth.atDay(dayNumber)
                                val isSelected = date == selectedDate
                                val hasAssignment = date in assignmentDates
                                val isHoliday = date in holidayDates

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable {
                                            selectedDate = date
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {

                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(
                                                if (isSelected)
                                                    CalendarPurple
                                                else
                                                    Color.Transparent,
                                                RoundedCornerShape(50)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNumber.toString(),
                                            fontSize = 14.sp,
                                            color = if (isSelected)
                                                Color.White
                                            else
                                                Color(0xFF19152A)
                                        )
                                    }

                                    Row(
                                        horizontalArrangement =
                                            Arrangement.spacedBy(3.dp)
                                    ) {
                                        if (hasAssignment) {
                                            CalendarDot(CalendarPurple)
                                        }

                                        if (isHoliday) {
                                            CalendarDot(HolidayRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))


            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalendarLegend("Assignment", CalendarPurple)
                CalendarLegend("Public Holiday", HolidayRed)
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Selected Date",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = selectedDate.format(
                    DateTimeFormatter.ofPattern(
                        "dd MMMM yyyy",
                        Locale.UK
                    )
                ),
                fontSize = 15.sp,
                color = CalendarPurple
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedDate in assignmentDates) {
                Text(
                    text = "● Assignment submission deadline",
                    color = CalendarPurple
                )
            }

            if (selectedDate in holidayDates) {
                Text(
                    text = "● Public holiday",
                    color = HolidayRed
                )
            }

            if (
                selectedDate !in assignmentDates &&
                selectedDate !in holidayDates
            ) {
                Text(
                    text = "No events for this date.",
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
private fun CalendarDot(color: Color) {
    Box(
        modifier = Modifier
            .size(6.dp)
            .background(color, RoundedCornerShape(50))
    )
}

@Composable
private fun CalendarLegend(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        CalendarDot(color)
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.DarkGray
        )
    }
}
