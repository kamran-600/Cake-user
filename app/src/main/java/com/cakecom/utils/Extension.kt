package com.cakecom.utils

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.os.Build
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.cakecom.R

fun AppCompatActivity.statusBarTransparent() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        window.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            statusBarColor = Color.TRANSPARENT
        }
    }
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


/*
 fun AppCompatActivity.showPermissionPopup(activity: Activity, imageResId: Int) {
    // Create and show the dialog
    val dialog = Dialog(activity)
    dialog.setContentView(R.layout.popup_layout)

    // Find the ImageView in the popup layout
    val popupImageView: ImageView = dialog.findViewById(R.id.popupImageView)

    // Set the image dynamically
    popupImageView.setImageResource(imageResId)

    // Show the dialog
    dialog.show()

    // You can change the image at runtime based on some event or condition
    popupImageView.setOnClickListener {
        // Change image dynamically (example: switching to another image)
        popupImageView.setImageResource(R.drawable.image_two)
    }
}*/
