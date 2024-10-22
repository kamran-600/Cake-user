package com.user.busbooking.utils

import Const.showToast2
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import com.cakecom.R
import com.user.chor.utils.GsonUtil.getGsonInstance
import java.net.ConnectException
import java.net.SocketTimeoutException
import retrofit2.HttpException
import java.net.UnknownHostException


//--------------------------------Define ErrorUtil Object :: DeveloperUpendra--------------------------------//

object ErrorUtil {
    fun showError(context: Context?, throwable: Throwable) {
        throwable.printStackTrace()
        if (context == null) return
        when (throwable) {
            is ConnectException -> showToast2(
                context,
                context.getString(R.string.network_error_please_try_later)
            )

            is SocketTimeoutException -> showToast2(
                context,
                context.getString(R.string.connection_lost_please_try_later)
            )

            is UnknownHostException -> showToast2(
                context,
                context.getString(R.string.server_error_please_try_later)

            )

            is HttpException -> {

                try {
                    when (throwable.code()) {

                        400 -> {
                            //displayErrorMessage(context, throwable)
                        }

                        401 -> {
                         //   showDialogBy(context)
                            Toast.makeText(context, throwable.message, Toast.LENGTH_SHORT).show()

                        }

                        in 402..499 -> {
                            Toast.makeText(context, throwable.message, Toast.LENGTH_SHORT).show()
                        }

                        in 500..599 -> {
                            Toast.makeText(context, throwable.message, Toast.LENGTH_SHORT).show()

                        }

                        else -> {
                            showToast2(context, context.getString(R.string.something_went_wrong))
                        }
                    }

                } catch (e: Exception) {
                    showToast2(context, context.getString(R.string.something_went_wrong))
                }

            }


        }
    }


    fun displayError(context: Context, exception: HttpException) {
        Log.i(TAG, "displayError()")
        try {
            val errorBody = getGsonInstance().fromJson(
                exception.response()!!.errorBody()?.charStream(),
                ErrorBean::class.java
            )
            /*   context.startActivity(Intent(context, LoginActivity::class.java))
               (context as AppCompatActivity).finishAffinity()*/

            //   Toast.makeText(context, errorBody.message, Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Log.e("MyExceptions", e.message!!)
            Toast.makeText(
                context, "error_exception",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


  /*  private fun showDialogBy(context: Context) {

        val dialogLayout =
            LayoutInflater.from(context).inflate(R.layout.force_logout_dialog, null)
        val myBuilder = AlertDialog.Builder(context, 0).create()
        myBuilder?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        myBuilder?.apply {
            setView(dialogLayout)
            setCancelable(false)
        }?.show()
        var btnok = dialogLayout.findViewById<TextView>(R.id.btnOkay)
        btnok.setOnClickListener {

            val intent = Intent(
                context,
                LoginActivity::class.java
            )
            SharedPreference.get(context).accessToken = ""
            SharedPreference.get(context).firstTIme = false
            SharedPreference.get(context).isProfileCompleted = false
            SharedPreference.get(context).isOtpVerified = false
            context.startActivity(intent)
            (context as Activity).finishAffinity()

            myBuilder.dismiss()

        }

    }*/
}

