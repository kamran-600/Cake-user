package com.cakecom.ui.dialogues

import android.graphics.Point
import android.os.Bundle
import android.view.Display
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.RelativeLayout
import androidx.fragment.app.DialogFragment
import com.cakecom.R
import com.cakecom.databinding.CustomDialogWithButtonBinding
import com.cakecom.databinding.FragmentPermissionDialogBinding


class CustomDialogWithButtons(private val onPermissionCheck: OnPermissionCheck) : DialogFragment() {

    lateinit var binding: CustomDialogWithButtonBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = CustomDialogWithButtonBinding.inflate(inflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.setLayout(
            RelativeLayout.LayoutParams.MATCH_PARENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT
        )
        binding.btnDiscard.setOnClickListener {
            dismiss()
            onPermissionCheck.notAllowPermission("no")
        }
        binding.btnDelete.setOnClickListener {
            dismiss()
            onPermissionCheck.tAllowPermission("yes")
        }

        try {
            // Set the dialog to not focusable (makes navigation ignore us adding the window)
            dialog!!.window!!.setFlags(
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            )

            // Show the dialog!
            dialog!!.setOnShowListener { dialogInterface ->
                // Set the dialog to immersive
                dialog!!.window!!
                    .decorView.systemUiVisibility =
                    dialog!!.ownerActivity!!.window.decorView.systemUiVisibility

                // Clear the not focusable flag from the window
                dialog!!.window!!.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        dialog?.window?.setBackgroundDrawableResource(R.drawable.bg_outline_grey_with_large_radius)
        dialog?.setCancelable(true)


    }

    override fun onStart() {

        super.onStart()

        val window: Window? = dialog!!.window
        val size = Point()

        val display: Display = window?.windowManager?.defaultDisplay!!
        display.getSize(size)

        val width: Int = size.x

        window.setLayout((width * 0.85).toInt(), WindowManager.LayoutParams.WRAP_CONTENT)
        window.setGravity(Gravity.CENTER)
    }

    interface OnPermissionCheck {
        fun notAllowPermission(isPermissonAllow: String)
        fun tAllowPermission(isPermissonAllow: String)
    }

}
