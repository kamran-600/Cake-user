import android.content.Context
import android.location.Geocoder
import android.util.Log
import android.widget.Toast
import com.cakecom.response.AllOrderOrderData
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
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

    fun combinationOfDateAndTime(inputDate: String?, inputTime: String?): String {
        return try {
            // Define input and output date formats
            val inputDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val outputDateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

            Log.d("TAG", inputDate.toString())

            // Format the date if provided
            val formattedDate = if (!inputDate.isNullOrBlank()) {
                try {
                    val date = inputDateFormat.parse(inputDate)
                    if (date != null) outputDateFormat.format(date) else null
                } catch (e: Exception) {

                        try {
                            val dateTime = OffsetDateTime.parse(inputDate)
                            val localDateTime = dateTime.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
                            val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH)
                            localDateTime.format(formatter)
                        }catch (e: Exception){
                            null
                        }

                }
            } else {
                null
            }
            Log.d("TAG", formattedDate.toString())


            // Normalize and process the time if provided
            val formattedTime = if (!inputTime.isNullOrBlank()) {
                val normalizedInputTime =
                    inputTime.replace("\\s+".toRegex(), " ").trim() // Normalize spaces
                val timeParts =
                    normalizedInputTime.split("-").map { it.trim() } // Split by "-" and trim spaces

                if (timeParts.size == 2) {
                    val startTime = timeParts[0]
                    val endTime = timeParts[1]

                    // Input and output time formats
                    val inputTimeFormats = listOf(
                        SimpleDateFormat("h:mm a", Locale.getDefault()), // e.g., 3:30 PM
                        SimpleDateFormat("h a", Locale.getDefault())     // e.g., 3 PM
                    )
                    val outputTimeFormat =
                        SimpleDateFormat("h a", Locale.getDefault()) // Output as "3 PM"

                    // Helper function to parse and format time
                    fun parseAndFormatTime(time: String): String? {
                        for (format in inputTimeFormats) {
                            try {
                                format.parse(time)?.let {
                                    return outputTimeFormat.format(it).uppercase()
                                }
                            } catch (e: Exception) {
                                // Continue trying with the next format
                            }
                        }
                        return null // Return null if parsing fails
                    }

                    // Parse and format start and end times
                    val formattedStartTime = parseAndFormatTime(startTime)
                    val formattedEndTime = parseAndFormatTime(endTime)

                    if (formattedStartTime != null && formattedEndTime != null) {
                        "$formattedStartTime to $formattedEndTime"
                    } else {
                        null
                    }
                } else {
                    null
                }
            } else {
                null
            }

            // Combine date and time or return the available one
            when {
                formattedDate != null && formattedTime != null -> "$formattedDate | $formattedTime"
                formattedDate != null -> formattedDate
                formattedTime != null -> formattedTime
                else -> "Invalid input"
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

    fun getStatusByValue(statusValue: Int): Pair<String, String> {
        // Map to associate status with their color hex values
        val statusMap = mapOf(
            0 to Pair("PENDING", "#808080"), // Gray color
            1 to Pair("CONFIRM", "#068639"), // Green color
            2 to Pair("PREPARING", "#FFA500"), // Orange color
            3 to Pair("PREPARED", "#FE724C"), // A light orange-red color
            4 to Pair("ASSIGNED", "#0000FF"), // Blue color
            5 to Pair("SHIPPED", "#00FFFF"), // Cyan color
            6 to Pair("PICKED_UP", "#FF00FF"), // Magenta color
            7 to Pair("DELIVERED", "#068639"), // Green color
            8 to Pair("CANCELLED", "#D30000"), // Red color
            9 to Pair("REJECTED", "#D30000"), // Red color
            10 to Pair("GOING_TO_PICK", "#FF4500") // Orange-red color
        )
        return statusMap[statusValue] ?: Pair("UNKNOWN STATUS", "#000000") // Default to black
    }





    fun filterOrdersByDate(
        orders: List<AllOrderOrderData>,
        dateString: String
    ): List<AllOrderOrderData> {
        // Parse the given date string into a Date object
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        val givenDate = format.parse(dateString)

        // Filter orders based on whether their date is after or before the given date
        val filteredOrders = orders.filter { order ->
            val orderDate =
                format.parse(order.createdAt) // Assuming the order has a 'date' field of type String
            orderDate != null && orderDate.after(givenDate)
        }

        return filteredOrders
    }


    fun getStatusByValueUpdatedInLast(statusValue: Int): Pair<String, String> {
        val statusMap = mapOf(
            0 to Pair("PENDING", "#D30000"), // Gray color
            1 to Pair("CONFIRMED", "#068639"), // Green color
            2 to Pair("PREPARING", "#FFA500"), // Orange color
            3 to Pair("PREPARED", "#FE724C"), // A light orange-red color
            4 to Pair("ASSIGNED", "#0000FF"), // Blue color
            5 to Pair("SHIPPED", "#00FFFF"),// Cyan color
            6 to Pair("PICKED_UP", "#D30000"), // Magenta color
            7 to Pair("DELIVERED", "#068639"), // Green color
            8 to Pair("CANCELLED", "#D30000"), // Red color
            9 to Pair("REJECTED", "#D30000"), // Red color
            10 to Pair("GOING_TO_PICK", "#D30000") // Orange-red color
        )
        return statusMap[statusValue] ?: Pair("UNKNOWN STATUS", "#D30000") // Default to black
    }
}