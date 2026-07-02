package com.user.busbooking.utils

import Const.showToast2
import android.app.Activity
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import com.cakecom.R
import com.cakecom.ui.LoginActivity
import com.cakecom.utils.SharedPreference
import com.user.chor.utils.GsonUtil.getGsonInstance
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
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
                            displayError(context, throwable)
                        }

                        401 -> {
                            //   showDialogBy(context)
                            displayError(context, throwable)

                        }

                        in 402..499 -> {
                            displayError(context, throwable)
                        }

                        in 500..599 -> {
                            displayError(context, throwable)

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

    fun displayError(context: Context, exception: HttpException) {
        Log.i(TAG, "displayError()")
        try {
            val errorBody = getGsonInstance().fromJson(
                exception.response()?.errorBody()?.charStream(),
                ErrorBean::class.java // Make sure you have this data class
            )
            if (errorBody.message.toString().contains("Invalid Access Token") || errorBody.message.toString().contains("Invalid Token")) {

                if (SharedPreference.get(context).accessToken.isNotEmpty()){
                    showToast2(context, errorBody.message)
                }
                context.startActivity(Intent(context, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
                SharedPreference.get(context).removePreferences()
                if (context is Activity) {
                    context.finishAffinity()
                }
                return
            }
            if (errorBody.message.contains("Cart is empty", true)) {
                // don't show toast
                return
            }
            // Show the error message in a Toast
            showToast2(context, errorBody.message)

        } catch (e: Exception) {
            Log.e("MyExceptions", e.message!!)
            Toast.makeText(
                context,
                context.getString(R.string.something_went_wrong),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

