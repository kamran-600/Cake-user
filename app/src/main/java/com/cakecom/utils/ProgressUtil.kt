package com.user.chor.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import com.cakecom.R


//--------------------------------Define ProgressDialogUtils Class:: DeveloperUpendra--------------------------------//

class ProgressUtil {
    private var mDialog: Dialog? = null
    companion object {
        var progressDialog: ProgressUtil? = null
        fun getInstance(): ProgressUtil {
            if (progressDialog == null)
            {
                progressDialog = ProgressUtil()
            }
            return progressDialog as ProgressUtil
        }
    }

    fun showProgress(context: Context, cancelable: Boolean) {
        mDialog = Dialog(context)
        mDialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        mDialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        mDialog?.setContentView(R.layout.custom_progress_dailog)
        mDialog?.setCancelable(cancelable)
        mDialog?.setCanceledOnTouchOutside(cancelable)
        mDialog?.show()
    }

    fun hideProgress() {
        if (mDialog != null) {
            mDialog?.dismiss()
            mDialog = null
        }
    }

    fun dispose() {
        if (progressDialog != null) {
            progressDialog == null
        }
    }
}