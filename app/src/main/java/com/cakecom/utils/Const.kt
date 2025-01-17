import android.content.Context
import android.location.Geocoder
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
            // List of possible input formats
            val inputFormats = listOf(
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                },
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()),
                SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            )

            // Attempt to parse the date with each format
            val parsedDate = inputFormats.asSequence()
                .mapNotNull { format ->
                    try {
                        format.parse(eventDate)
                    } catch (e: Exception) {
                        null // Return null for failed formats
                    }
                }
                .firstOrNull() ?: return "" // Return empty string if no format matches

            // Define the output format
            val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            // Format the parsed date to the desired format
            outputFormat.format(parsedDate)
        } catch (e: Exception) {
            e.printStackTrace()
            "" // Return an empty string in case of an error
        }
    }

    fun combinationOfDateAndTime(inputDate: String, inputTime: String): String {
        return try {
            // Define input and output date formats
            val inputDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val outputDateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

            // Parse the input date
            val date = inputDateFormat.parse(inputDate)
            val formattedDate = if (date != null) outputDateFormat.format(date) else "Invalid date"

            // Process the input time
            val timeParts = inputTime.split("-")
            if (timeParts.size == 2) {
                val startTime = timeParts[0].trim()
                val endTime = timeParts[1].trim()

                val inputTimeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                val outputTimeFormat = SimpleDateFormat("ha", Locale.getDefault())

                val formattedStartTime =
                    inputTimeFormat.parse(startTime)?.let { outputTimeFormat.format(it) }
                val formattedEndTime =
                    inputTimeFormat.parse(endTime)?.let { outputTimeFormat.format(it) }

                if (formattedStartTime != null && formattedEndTime != null) {
                    "$formattedDate | $formattedStartTime to $formattedEndTime"
                } else {
                    "Invalid time"
                }
            } else {
                "Invalid time format"
            }
        } catch (e: Exception) {
            "Invalid input"
        }
    }

    fun getAddressFromLatLong(context: Context, latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses: MutableList<android.location.Address>? =
                geocoder.getFromLocation(latitude, longitude, 1)

            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                // Combine the address lines into a single string
                address.getAddressLine(0) ?: "Address not available"
            } else {
                "Address not found"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            "Unable to fetch address"
        }
    }

    fun getStatusByValue(statusValue: Int): String {
        val statusMap = mapOf(
            0 to "PENDING",
            1 to "CONFIRM",
            2 to "PREPARING",
            3 to "PREPARED",
            4 to "ASSIGNED",
            5 to "SHIPPED",
            6 to "PICKED_UP",
            7 to "DELIVERED",
            8 to "CANCELLED",
            9 to "REJECTED",
            10 to "GOING_TO_PICK"
        )
        return statusMap[statusValue] ?: "UNKNOWN STATUS"
    }

}