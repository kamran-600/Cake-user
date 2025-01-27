import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.cakecom.databinding.FragmentPermissionDialogBinding


import android.graphics.Point

import android.view.Display
import android.view.Gravity
import android.view.Window
import android.view.WindowManager
import android.widget.RelativeLayout
import com.cakecom.R

class CustomDialogFragment(
    var permissionImage: Int,
    var permissionTitle: String,
    var permissionSubTitle: String,

    private val onPermissionCheck: OnPermissionCheck
) : DialogFragment() {

    lateinit var binding: FragmentPermissionDialogBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentPermissionDialogBinding.inflate(inflater)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dialog?.window?.setLayout(
            RelativeLayout.LayoutParams.MATCH_PARENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT
        )

        binding.popupImageView.setImageResource(permissionImage)
        binding.tvPermissionHeading.text = permissionTitle
        binding.tvArabic.text = permissionSubTitle

        binding.tvNotNow.setOnClickListener {
            dismiss()
            onPermissionCheck.notAllowPermission("no")
        }
        binding.tvAllow.setOnClickListener {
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

        dialog?.window?.setBackgroundDrawableResource(R.drawable.dialog_rounded_background)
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
        fun notAllowPermission(isPermissonAllow:String)
        fun tAllowPermission(isPermissonAllow:String)
    }

}


/*class CustomDialogFragment : DialogFragment() {

    private var _binding: FragmentPermissionDialogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentPermissionDialogBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Clean up the binding reference
    }
}*/
