

import android.content.Context
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Const {
    var lang = "en"
    fun showToast2(context: Context?, message: String?) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun formatEventDate(eventDate: String): String {
        return try {
            // Define the input date format (ISO 8601)
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Ensure the time is in UTC

            // Parse the input date string
            val parsedDate: Date = inputFormat.parse(eventDate) ?: return ""

            // Extract the day of the month
            val calendar = Calendar.getInstance()
            calendar.time = parsedDate
            val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

            // Get the ordinal suffix for the day
            val suffix = when {
                dayOfMonth % 100 in 11..13 -> "th"
                dayOfMonth % 10 == 1 -> "st"
                dayOfMonth % 10 == 2 -> "nd"
                dayOfMonth % 10 == 3 -> "rd"
                else -> "th"
            }

            // Define the output format (e.g., "October")
            val outputFormat = SimpleDateFormat("MMMM", Locale.getDefault())
            val month = outputFormat.format(parsedDate)

            // Combine the day with the suffix and month
            "$dayOfMonth$suffix $month"
        } catch (e: Exception) {
            e.printStackTrace()
            "" // Return an empty string in case of an error
        }
    }

    fun formatEventDateTODDMMYY(eventDate: String): String {
        return try {
            // Define the input date format (ISO 8601)
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")  // Ensure the time is in UTC

            // Parse the input date string
            val parsedDate: Date = inputFormat.parse(eventDate) ?: return ""

            // Define the output format (simple date)
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            // Format the parsed date to the desired format
            outputFormat.format(parsedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            ""  // Return an empty string in case of an error
        }


    }
}