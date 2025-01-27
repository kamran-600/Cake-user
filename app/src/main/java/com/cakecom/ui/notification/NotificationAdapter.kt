package com.cakecom.ui.notification

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.NotificationItemLayoutBinding
import com.cakecom.response.NotificationListRespone
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone


class NotificationAdapter(
    private val notificationList: ArrayList<NotificationListRespone.Data.Notification?>?,
    var onClickItemPositionListener: potisionListener,
) :
    RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    inner class NotificationViewHolder(var binding: NotificationItemLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        return NotificationViewHolder(
            NotificationItemLayoutBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return notificationList?.size ?: 0
       // return 10
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.binding.apply {
            notificationDate.text = timeAgoOrFullDate(notificationList?.get(position)?.createdAt.toString())
            notificationHeading.text = notificationList?.get(position)?.title.toString()
            notificationMessage.text = notificationList?.get(position)?.body.toString()
            if (notificationList?.get(position)?.isRead == true)
                clMain.setBackgroundColor(Color.parseColor("#FFFFFF"))
            else
                clMain.setBackgroundColor(Color.parseColor("#FEF4F8"))

            clMain.setOnClickListener {
                onClickItemPositionListener.onPotision(
                    position,
                    notificationList?.get(position)?.id.toString(), notificationList?.get(position)?.isRead!!
                )
            }

        }
    }
}

interface potisionListener {
    fun onPotision(position: Int, notId: String,isRead:Boolean)
}

fun timeAgoOrFullDate(dateString: String): String {
    val now = Calendar.getInstance().time
    val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())

    // Set the time zone to UTC (as the input date is in UTC)
    dateFormat.timeZone = TimeZone.getTimeZone("UTC")

    // Parse the date from the string
    val date: Date = dateFormat.parse(dateString) ?: return "Just now"

    // Convert the parsed date to IST (Indian Standard Time)
    val istCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
    istCalendar.time = date

    // Calculate the difference in milliseconds
    val diffInMillis = now.time - istCalendar.timeInMillis
    val diffInSeconds = diffInMillis / 1000
    val minute = 60
    val hour = 60 * minute
    val day = 24 * hour
    val month = 30 * day // Rough estimate for months
    val year = 12 * month

    return when {
        diffInSeconds < minute -> "Just now"
        diffInSeconds < 2 * minute -> "1 min ago"
        diffInSeconds < hour -> "${diffInSeconds / minute} min ago"
        diffInSeconds < 2 * hour -> "1 hr ago"
        diffInSeconds < day -> "${diffInSeconds / hour} hr ago"
        diffInSeconds < 2 * day -> "Yesterday"
        diffInSeconds < 30 * day -> "${diffInSeconds / day} days ago"
        else -> formatFullDate(istCalendar.time) // After 30 days, return the full date
    }
}

fun formatFullDate(date: Date): String {
    // Format the date in IST (Indian Standard Time) in 12-hour format
    val dayFormat = SimpleDateFormat("d", Locale.getDefault())
    val monthFormat = SimpleDateFormat("MMM", Locale.getDefault())
    val yearFormat = SimpleDateFormat("yy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault()) // 12-hour format with AM/PM

    // Set the time zone to IST (Indian Standard Time)
    dayFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    monthFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    yearFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    timeFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata")

    // Get the formatted values
    val day = dayFormat.format(date)
    val month = monthFormat.format(date)
    val year = yearFormat.format(date)
    val time = timeFormat.format(date)

    return "$day $month $year, $time" // e.g., "25 Jul 24, 05:18 PM"
}