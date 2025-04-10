package com.cakecom.utils

import android.app.Dialog
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.PackageManager.NameNotFoundException
import android.graphics.Color
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import android.text.InputFilter
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.webkit.MimeTypeMap
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.cakecom.R
import com.cakecom.databinding.CustomDialogBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.user.chor.utils.ProgressDialogUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import retrofit2.HttpException
import java.io.File
import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale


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

fun AppCompatActivity.setStatusBarColor(@ColorRes color: Int, textWillBeWhite: Boolean = false) {


    /*

    isDark: Boolean,
    color: Int,
    insetsController: WindowInsetsController?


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
    }*/

    val insetsController = WindowCompat.getInsetsController(window, window.decorView)
    insetsController.isAppearanceLightStatusBars = textWillBeWhite.not()
    window.statusBarColor = ContextCompat.getColor(this, color)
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

fun TextView.makeStrikeThrough() {
    this.text = SpannableStringBuilder(this@makeStrikeThrough.text).apply {
        setSpan(object :
            ClickableSpan() {
            override fun onClick(widget: View) {
            }

            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = false
                ds.color = Color.BLACK
                ds.isStrikeThruText = true
            }

        }, 0, this@makeStrikeThrough.text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}

fun AppCompatActivity.showToast(msg: String) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}

fun Fragment.showToast(msg: String) {
    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}

fun AppCompatActivity.checkInternet() {
    Toast.makeText(this, getString(R.string.check_internet_connection), Toast.LENGTH_SHORT).show()
}

fun Fragment.checkInternet() {
    Toast.makeText(context, getString(R.string.check_internet_connection), Toast.LENGTH_SHORT).show()
}


fun Context.isPermissionGranted(permission: String): Boolean {
    return ActivityCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
}

fun Context.hasPermissionInManifest(permissionName: String): Boolean {
    try {
        val packageInfo = packageManager
            .getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
        val declaredPermissions = packageInfo.requestedPermissions
        if (!declaredPermissions.isNullOrEmpty()) {
            return declaredPermissions.contains(permissionName)
        }
    } catch (e: NameNotFoundException) {
        return false
    }
    return false
}


fun Context.openAppInfo() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    val uri = Uri.fromParts("package", this.packageName, null)
    intent.data = uri
    this.startActivity(intent)
}

suspend fun Context.compressQualityIfNeedAndHitUploadFileApi(
    fileUri: Uri,
    key: String,
    onSuccess: (filePart: MultipartBody.Part?) -> Unit,
) {

    Log.d("TAG", fileUri.toString())

    val mimeType = contentResolver.getType(fileUri)
    val fileTypeExtension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)

    if (fileTypeExtension == "pdf" && getFileSize(fileUri) > (5 * 1024 * 1024L)) {
        Toast.makeText(this, "pdf file size will be less than 5 MB", Toast.LENGTH_SHORT).show()
        return
    }

    ProgressDialogUtils.getInstance().showProgress(this, false)

    val filePart = getFileMultiPart(contentResolver, fileUri, key)

    onSuccess(filePart)

}


suspend fun Context.getFileMultiPart(
    contentResolver: ContentResolver,
    fileUri: Uri,
    key: String,
): MultipartBody.Part? {

    val file = createLocalFileFromUri(contentResolver, fileUri) ?: return null
    Log.d("TAG", "file Uri $fileUri")
    Log.d("TAG", "file $file")

    val fileType = contentResolver.getType(fileUri)

    val fileRequestBody =
        file.asRequestBody(fileType?.toMediaTypeOrNull())
    val filePart = MultipartBody.Part.createFormData(
        key,
        file.name,
        fileRequestBody
    )
    return filePart
}


suspend fun Context.createLocalFileFromUri(
    contentResolver: ContentResolver,
    fileUri: Uri,
): File? {

    val mimeType = contentResolver.getType(fileUri)
    val fileTypeExtension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
    Log.d("TAG---", fileTypeExtension.toString())


    val file = File(
        applicationContext.getExternalFilesDir(null),
        "${getString(R.string.app_name)}_${System.currentTimeMillis()}.$fileTypeExtension"
    )


    try {

        val fileSize = getFileSize(fileUri)

        if ((fileSize < 400 * 1024L && fileTypeExtension != "pdf") || (fileTypeExtension == "pdf" && fileSize < (5 * 1024 * 1024L))) {
            // Open an InputStream for the selected/captured file Uri
            contentResolver.openInputStream(fileUri).use { inputStream ->
                file.outputStream().use {
                    inputStream?.copyTo(it)
                }
            }

        } else {
            val imageCompressor = ImageCompressor(this)

            val compressedBytes = imageCompressor.compressImage(fileUri, 400 * 1024L)
            compressedBytes?.let { bytesArray ->
                file.outputStream().use {
                    it.write(bytesArray)
                }
            }

            Log.d("TAG", "updated fileSize : ${file.length()}")

        }

    } catch (e: Exception) {
        ProgressDialogUtils.getInstance().hideProgress()
        e.printStackTrace()
        return null
    }

    return file
}


fun Context.getFileSize(uri: Uri): Long {
    var fileSize: Long = -1
    contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
        ?.use { cursor ->
            if (cursor.moveToFirst()) {
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1) {
                    fileSize = cursor.getLong(sizeIndex)
                }
            }
        }
    Log.d("TAG", "file size $fileSize")
    return fileSize
}

fun Context.createImageUri(): Uri {
    val image =
        File(
            applicationContext.getExternalFilesDir(null),
            "${getString(R.string.app_name)}_${System.currentTimeMillis()}.jpg"
        )
    return FileProvider.getUriForFile(
        this,
        "com.cakecom.fileprovider",
        image
    )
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


fun AppCompatActivity.showApiErrorToast(throwable: Throwable, showToast: Boolean = true): String {
    if (throwable is HttpException) {

        val errorBody = throwable.response()?.errorBody()  // Get error body
        try {
            val jsonError = errorBody?.charStream()?.readText()?.let { JSONObject(it) }
            val errorMessage = jsonError?.getString("message").toString()

            if (showToast) showToast(errorMessage)

            return errorMessage

        } catch (e: Exception) {
            val errorMessage = errorBody?.string().toString()
            if (showToast) showToast(errorMessage)
            return errorMessage

        }


    } else {
        if (showToast) showToast(throwable.message.toString())
        return throwable.message.toString()

    }
}


fun String.toFormattedDate(): String {//
    val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)
    val date = inputFormat.parse(this)
    return outputFormat.format(date)
}

fun String.toFormattedDate2(): String {//
    val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.ENGLISH)
    val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH)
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


fun String?.formatDateWithMinute(): String {
    val dateTime = OffsetDateTime.parse(this)
    val localDateTime = dateTime.atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy | h:mm a", Locale.ENGLISH)
    return localDateTime.format(formatter)
}


fun View?.openKeyboard() {
    if (this != null) {
        val imm = this.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        this.requestFocus()
        imm.showSoftInput(this, InputMethodManager.SHOW_IMPLICIT)
    }
}

fun AppCompatActivity.hideKeyboard() {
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
    onDismiss: () -> Unit = { }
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