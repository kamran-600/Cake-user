package com.cakecom.ui

import Const
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.text.InputFilter
import android.view.View
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.AddEventActivityBinding
import com.cakecom.databinding.Example1CalendarDayBinding
import com.cakecom.request.EventRequest
import com.cakecom.response.EventResponseByID
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setTextColorRes
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class AddEventActivitity : BaseActivity() {
    lateinit var viewModel: M5ViewModal
    lateinit var binding: AddEventActivityBinding
    lateinit var monthCalendarView: com.kizitonwose.calendar.view.CalendarView
    private val selectedDates = mutableListOf<LocalDate>()
    private val autoSelectedDates = mutableSetOf<LocalDate>()
    private var isFromEdit: Boolean = false // Global variable
    private var eventKey: String = "" // Global variable
    private var eventDate: String = "" // Global variable

    private var today = LocalDate.now()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = AddEventActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        isFromEdit = intent.getBooleanExtra("isFromEdit", false)
        eventKey = intent.getStringExtra("eventID").toString()
        initView()
        initControl()
        observer()
    }

    private fun observer() {
        viewModel.createEventResponse.observe(this) {
            it.data?.let {
                showToast(getString(R.string.event_created_successfully))
                val intent = Intent().putExtra("refreshPage", true)
                setResult(Activity.RESULT_OK, intent)
                onBackPressedDispatcher.onBackPressed()

            }
        }
        viewModel.progress.observe(this) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(this, false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }
        viewModel.error.observe(this) {
            ErrorUtil.showError(this, it)
        }


        viewModel.updateEventResponse.observe(this) {
            it.data?.let {
                showToast(getString(R.string.event_updated_successfully))

                val intent = Intent().putExtra("refreshPage", true)
                setResult(Activity.RESULT_OK, intent)
                onBackPressedDispatcher.onBackPressed()

            }
        }

        viewModel.eventResponseByID.observe(this) { response ->
            response?.let {
                eventDate = Const.formatEventDateTODDMMYY(it.data.eventDate)
                setTheEventDetail(it)
            } ?: showToast(response.message)
        }

    }

    private fun setTheEventDetail(event: EventResponseByID) {
        monthCalendarView = binding.exOneCalendar
        customCalender()
        if (isFromEdit) {
            if (eventDate.isNotEmpty()) {
                val parsedDate = LocalDate.parse(eventDate) // Parse the date string to LocalDate
                selectedDates.clear()
                selectedDates.add(parsedDate)
                val eventYearMonth = YearMonth.of(parsedDate.year, parsedDate.month)
                monthCalendarView.scrollToMonth(eventYearMonth)
            }
        }
        binding.apply {
            etEventType.setText(event.data.eventType)
            etEventName.setText(event.data.title)
            otherReasonEditText.setText(event.data.message)
        }
    }

    @SuppressLint("RestrictedApi", "MissingInflatedId")
    override fun initControl() {
        binding.apply {
            ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }
        }
        binding.etEventType.setOnClickListener {
            val popupMenu = PopupMenu(this, binding.etEventType)
            popupMenu.menu.add("Anniversary")
            popupMenu.menu.add("Birthday")
            popupMenu.menu.add("Party")
            popupMenu.menu.add("Special Celebrations")
            popupMenu.menu.add("Social & Casual Gatherings")
            popupMenu.menu.add("Seasonal Events")
            popupMenu.menu.add("Festivals & Religious Events")
            popupMenu.setOnMenuItemClickListener { menuItem ->
                binding.etEventType.setText(menuItem.title)
                true
            }
            popupMenu.show()
        }
        val nameInputFilter = InputFilter { source, start, _, dest, dStart, dEnd ->
            // Check if the resulting text will exceed the maximum length of 25 characters
            val maxLength = 25
            val newTextLength = dest.length - (dEnd - dStart) + (source.length - start)

            if (newTextLength > maxLength) {
                return@InputFilter "" // Reject the input that exceeds max length
            }

            // If the text is empty and the user tries to enter a space at the start, reject it
            if (dest.isEmpty() && source.startsWith(" ")) {
                return@InputFilter "" // Reject the space
            }

            // Allow space after the first character
            if (dStart == 0 && source == " ") {
                return@InputFilter "" // Reject space at the beginning of the text
            }

            // If there's already a space at the end of the text, and the user is entering another space
            if (dest.isNotEmpty() && dest[dEnd - 1] == ' ' && source == " ") {
                return@InputFilter "" // Reject consecutive spaces
            }

            // Allow only alphabetic characters (both uppercase and lowercase) and space
            val allowedChars = Regex("^[a-zA-Z ]+$")

            // If the source matches allowed characters (either alphabets or space), accept it
            if (allowedChars.matches(source)) {
                return@InputFilter null
            }

            // Reject anything else (non-alphabetic and non-space characters)
            ""
        }
        binding.etEventName.filters = arrayOf(nameInputFilter)

        binding.confirmButton.setOnClickListener {
            val eventType = binding.etEventType.text.toString().trim()
            val eventName = binding.etEventName.text.toString().trim()
            val message = binding.otherReasonEditText.text.toString().trim().takeIf { it.isNotEmpty() } ?: " "

            // Check if the event name starts with a space (using the updated input filter logic)
            if (eventName.isEmpty() || eventName.startsWith(" ")) {
                showToast(getString(R.string.event_name_cannot_start_with_a_space))
                return@setOnClickListener
            }

            // Check if the event name is empty or too short
            if (eventName.isEmpty()) {
                showToast(getString(R.string.please_enter_the_event_name))
                return@setOnClickListener
            }
            if (eventName.length < 3) {
                showToast(getString(R.string.event_name_must_be_at_least_3_characters_long))
                return@setOnClickListener
            }

            if (selectedDates.isNullOrEmpty()) {
                showToast(getString(R.string.please_select_at_least_one_date))
                return@setOnClickListener
            }

            // Check if the event type is empty
            if (eventType.isEmpty()) {
                showToast(getString(R.string.please_select_an_event_type))
                return@setOnClickListener
            }

            // Proceed with creating or updating the event based on whether it's from edit or new
            if (!isFromEdit) {
                val createEventBody = EventRequest(
                    eventDate = selectedDates[0].toString(),
                    eventType = eventType,
                    title = eventName,
                    message = message,
                    recurring = null,
                    recurrencePattern = null
                )
                viewModel.createEvent(SharedPreference.get(this).accessToken, createEventBody)
            } else {
                val updateRequest = EventRequest(
                    eventDate = selectedDates[0].toString(),
                    eventType = eventType,
                    title = eventName,
                    message = message,
                    recurring = null,
                    recurrencePattern = null
                )
                viewModel.updateEvent(
                    SharedPreference.get(this).accessToken,
                    eventKey,
                    updateRequest
                )
            }
        }

    }

    override fun initView() {
        binding.tvScreenName.text = if (isFromEdit) "Edit Event" else "Add Event"
        viewModel = ViewModelProvider(this).get(M5ViewModal::class.java)
        monthCalendarView = binding.exOneCalendar
        customCalender()
        if (isFromEdit) {
            if (eventDate.isNotEmpty()) {
                val parsedDate = LocalDate.parse(eventDate) // Parse the date string to LocalDate
                selectedDates.clear()
                selectedDates.add(parsedDate)
                val eventYearMonth = YearMonth.of(parsedDate.year, parsedDate.month)
                monthCalendarView.scrollToMonth(eventYearMonth)
            }
        }
        getEventByID()
    }

    fun customCalender() {/*   if (sharedPreference.language.contentEquals("ar")) {
               binding.ivBack.rotation = 180F
               bindingBottomRescheduleVisit.previousMonthButton.rotation = 180F
               bindingBottomRescheduleVisit.nextMonthButton.rotation = 180F
           }*/
        val daysOfWeek = daysOfWeek()

        val legendLinearLayout =
            binding.legendLayout.root.findViewById<LinearLayout>(R.id.legendLinearLayout)
        legendLinearLayout.children.map { it as TextView }.forEachIndexed { index, textView ->
            textView.text = daysOfWeek[index].displayText()
            if (daysOfWeek[index].name == "SUNDAY") textView.setTextColorRes(R.color.red)
            else textView.setTextColorRes(R.color.black)
        }

        val currentMonth = YearMonth.now()
        val startMonth = currentMonth.minusMonths(100)
        val endMonth = currentMonth.plusMonths(100)
        setupMonthCalendar(startMonth, endMonth, currentMonth, daysOfWeek)
        binding.previousMonthButton.setOnClickListener {
            monthCalendarView.findFirstVisibleMonth()?.let {
                monthCalendarView.smoothScrollToMonth(it.yearMonth.minusMonths(1))
            }
        }

        binding.nextMonthButton.setOnClickListener {
            monthCalendarView.findFirstVisibleMonth()?.let {
                monthCalendarView.smoothScrollToMonth(it.yearMonth.plusMonths(1))
            }
        }


    }


    fun setupMonthCalendar(
        startMonth: YearMonth,
        endMonth: YearMonth,
        currentMonth: YearMonth,
        daysOfWeek: List<DayOfWeek>,
    ) {
        class DayViewContainer(view: View) : ViewContainer(view) {
            lateinit var day: CalendarDay
            val textView = Example1CalendarDayBinding.bind(view).exOneDayText

            init {
                view.setOnClickListener {
                    if (day.position == DayPosition.MonthDate && isDateSelectable(day.date)) {
                        handleDateSelection(day.date)
                    }
                }
            }
        }

        monthCalendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)

            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                bindDate(data.date, container.textView, data.position == DayPosition.MonthDate)
            }
        }

        monthCalendarView.monthScrollListener = { updateTitle() }
        monthCalendarView.setup(startMonth, endMonth, daysOfWeek.first())
        monthCalendarView.scrollToMonth(currentMonth)
    }


    fun isDateSelectable(date: LocalDate): Boolean {
        return date >= today
    }

    fun handleDateSelection(date: LocalDate) {
        // Single date selection mode
        selectedDates.clear()
        selectedDates.add(date)
        refreshCalendarView()
    }

    fun refreshCalendarView() {
        //autoSelectedDates.clear()
        monthCalendarView.notifyCalendarChanged()
    }


    fun bindDate(date: LocalDate, textView: TextView, isSelectable: Boolean) {
        textView.text = date.dayOfMonth.toString()

        if (!isSelectable || date.isBefore(today)) {
            // Gray out non-selectable dates and dates before today
            textView.setTextColorRes(R.color.inactive_text_color)
            textView.background = null
            textView.isClickable = false
        } else {
            if (autoSelectedDates.contains(date)) {
                // Highlight auto-selected dates and prevent user from deselecting
                textView.setTextColorRes(R.color.white)
                textView.setBackgroundResource(R.drawable.add_bg)
                textView.isClickable = false
            } else if (selectedDates.contains(date)) {
                // Highlight manually selected dates
                textView.setTextColorRes(R.color.white)
                textView.setBackgroundResource(R.drawable.add_bg)
                textView.isClickable = true // Allow clicks to deselect
            } else if (today == date) {
                // Highlight today's date
                textView.setTextColorRes(R.color.red)
                textView.setBackgroundResource(R.drawable.bg_round_pink_red)
                //textView.setTextColor(Color.parseColor("#00B19A"))
                textView.background = null
                textView.isClickable = true // Allow clicks on today's date if selectable
            }
            /* else if (date.dayOfWeek == DayOfWeek.SUNDAY) {
                 // Gray out Fridays if they should not be selectable
                 textView.setTextColorRes(R.color.red)
                 textView.background = null
                 textView.isClickable = false // Prevent clicks on Fridays
             }*/ else {
                // Normal selectable date style
                textView.setTextColor(Color.parseColor("#042437"))
                textView.background = null
                textView.isClickable = true // Allow clicks on other selectable dates
            }

        }

    }

    fun updateTitle() {
        val isMonthMode = true
        if (isMonthMode) {
            val month = monthCalendarView.findFirstVisibleMonth()?.yearMonth ?: return
            binding.exOneYearText.text = month.year.toString()
            binding.exOneMonthText.text = month.month.displayText(short = false)
        }
    }

    fun Month.displayText(short: Boolean = true): String {
        val textStyle = if (short) TextStyle.SHORT else TextStyle.FULL
        return this.getDisplayName(textStyle, Locale.ENGLISH)
    }

    fun DayOfWeek.displayText(): String {
        return this.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    }

    private fun moveToActivity(destination: Class<out Activity>) {
        val intent = Intent(this, destination)
        startActivity(intent)
    }

    private fun getEventByID() {
        viewModel.getEventByID(
            accessToken = SharedPreference.get(this).accessToken,
            eventId = eventKey,
        )
    }
}
