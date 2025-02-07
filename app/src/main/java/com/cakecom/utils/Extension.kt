package com.cakecom.utils

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.location.LocationManager
import android.os.Build
import android.text.InputFilter
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.cakecom.R
import com.cakecom.databinding.CustomDialogBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.text.ParseException
import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

/*fun AppCompatActivity.statusBarTransparent() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        window.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            statusBarColor = Color.TRANSPARENT
        }
    }
}*/

fun AppCompatActivity.statusBarTransparent() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        window.apply {
            statusBarColor = Color.TRANSPARENT
            clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        }
    }

}

fun convertFormFileToMultipartBody(key: String, file: File?): MultipartBody.Part? = file?.let {
    MultipartBody.Part.createFormData(
        key, it.name,
        it.asRequestBody("image/*".toMediaTypeOrNull())
    )
}

fun AppCompatActivity.setStatusBarTextColor(
    isDark: Boolean,
    color: Int,
    insetsController: WindowInsetsController?
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        if (insetsController != null) {
            if (isDark) {
                insetsController.setSystemBarsAppearance(
                    0,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                )
            } else {
                insetsController.setSystemBarsAppearance(
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                )
            }
        }
        window.statusBarColor =
            ContextCompat.getColor(this, if (isDark) color else color)
    }
}

fun isGPSEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
}

fun AppCompatActivity.setStatusBarBlack() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        window.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            statusBarColor = Color.BLACK
        }
    }
}

fun AppCompatActivity.showToast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

fun Fragment.showToast(msg: String) {
    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}

fun AppCompatActivity.checkInternet() {
    Toast.makeText(this, "Check Internet Connection", Toast.LENGTH_SHORT).show()
}

fun Fragment.checkInternet() {
    Toast.makeText(context, "Check Internet Connection", Toast.LENGTH_SHORT).show()
}


fun showCustomDialog(context: Context, message: String) {
    // Create a Dialog instance
    val dialog = Dialog(context)

    // Inflate the custom layout using view binding
    val binding = CustomDialogBinding.inflate(LayoutInflater.from(context))

    // Set the custom layout as the dialog's content view
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
    dialog.setContentView(binding.root)

    // Set the message text using the binding
    binding.messageId.text = message
    binding.btnOk.setOnClickListener {
        dialog.dismiss()
    }

    // Optionally, set other dialog properties if needed
    dialog.setCancelable(true)

    // Show the dialog
    dialog.show()
}

internal fun Context.getColorCompat(@ColorRes color: Int) =
    ContextCompat.getColor(this, color)

internal fun TextView.setTextColorRes(@ColorRes color: Int) =
    setTextColor(context.getColorCompat(color))


fun String.toFormattedDate(): String {//
    val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    val date = inputFormat.parse(this)
    return outputFormat.format(date)
}

fun String?.toDateAndTimeFormat(): String {
    if (this.isNullOrEmpty()) return "null"
    val inputFormat = SimpleDateFormat(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        Locale.getDefault()
    ) // for "2025-02-03T10:47:22.688Z"
    val outputFormat =
        SimpleDateFormat("dd MMM yyyy | h a", Locale.ENGLISH) // for "25 June 2023 | 9 AM"
    return try {
        val date = inputFormat.parse(this) // Parsing the date
        date?.let {
            outputFormat.format(it)
        } ?: "null"
    } catch (e: Exception) {
        "null"
    }
}

fun String?.formatDate(): String {
    val dateTime = OffsetDateTime.parse(this)
    val localDateTime = dateTime.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy | h a", Locale.ENGLISH)
    return localDateTime.format(formatter)
}


fun View?.openKeyboard(){
    if (this != null) {
        val imm = this.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        this.requestFocus()
        imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
    }
}
fun AppCompatActivity.hideKeyboard(){
    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    val view = window?.currentFocus
    if (view != null) {
        imm.hideSoftInputFromWindow(view.windowToken, 0)
        view.clearFocus()
    }
}


val nameInputFilter = InputFilter { source, start, _, dest, dStart, dEnd ->
    // Check if the current text (dest) is empty and the new input starts with a space
    if (dest.isEmpty() && source.startsWith(" ")) {
        // Reject the input (don't allow space at the start)
        return@InputFilter ""
    }

    if (dest.isNotEmpty() && dEnd > 0 && dest[dEnd - 1] == ' ' && source?.startsWith(" ") == true) {
        //reject double space in between
        return@InputFilter ""
    }

    if (dest.isNotEmpty() && start == dStart && source.startsWith(" ")) {
        // Reject the input (don't allow space at the start)
        return@InputFilter ""
    }

    // Allow only alphabetic characters (both uppercase and lowercase) character and space
    val allowedChars = Regex("^[a-zA-Z ]+$")

    if (allowedChars.matches(source)) {
        // Valid character
        return@InputFilter null
    }

    // Reject invalid input
    ""


}


fun AppCompatActivity.showSuccessDialog(
    title: String,
    onDismiss: () -> Unit = { onBackPressedDispatcher.onBackPressed() }
) {
    val dialogBuilder = MaterialAlertDialogBuilder(this)
    val popBinding: PopupLayoutBinding = PopupLayoutBinding.inflate(layoutInflater)
    dialogBuilder.setView(popBinding.root)
    val alertDialog = dialogBuilder.create()
    alertDialog.show()
    popBinding.tvPermissionHeading.text = title
    popBinding.tvArabic.isVisible = false
    popBinding.popupImageView.setImageDrawable(
        AppCompatResources.getDrawable(
            this,
            R.drawable.success
        )
    )

    alertDialog.setOnDismissListener {
        onDismiss()
    }

    lifecycleScope.launch {
        delay(1500L)
        alertDialog.dismiss()
    }

}