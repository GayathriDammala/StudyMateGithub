
package com.example.studymate.data

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

object PublicHolidayApi {

    fun getHolidays(): List<PublicHoliday> {

        val url = URL("https://www.gov.uk/bank-holidays.json")

        val connection = url.openConnection() as HttpURLConnection

        connection.requestMethod = "GET"
        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        try {
            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val jsonObject = JSONObject(response)

            val events = jsonObject
                .getJSONObject("england-and-wales")
                .getJSONArray("events")

            val holidays = mutableListOf<PublicHoliday>()

            for (i in 0 until events.length()) {

                val event = events.getJSONObject(i)

                holidays.add(
                    PublicHoliday(
                        title = event.getString("title"),
                        date = LocalDate.parse(event.getString("date")),
                        notes = event.getString("notes")
                    )
                )
            }

            return holidays

        } finally {
            connection.disconnect()
        }
    }
}
