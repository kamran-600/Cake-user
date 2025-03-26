package com.cakecom.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.ClickableSpan
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.method.LinkMovementMethodCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityOtpBinding
import com.cakecom.request.LoginRequest
import com.cakecom.request.OtpRequest
import com.cakecom.request.OtpResquest
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.LoginViewModel
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.google.gson.Gson
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity
import retrofit2.adapter.rxjava2.HttpException
import java.util.Locale

class OtpActivity : BaseActivity() {
    lateinit var binding: ActivityOtpBinding
    lateinit var timer: CountDownTimer
    var accessToken: String? = null

    private val viewModel: LoginViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        registerDeviceForToken()
        initView()
        initControl()
        startTimer()
        observer()


    }

    private fun observer() {


        viewModel.sendOTPtoChangePhoneNoApiResponse.observe(this) {
            showToast(getString(R.string.otp_resend_successfully))
            startTimer()
        }

        viewModel.verifyOTPtoChangePhoneNoApiResponse.observe(this) {
            showToast(getString(R.string.phone_number_updated_successfully))
            sharedPreference.countryCode = intent.getStringExtra("ccp") ?: ""
            sharedPreference.phoneNo = intent.getStringExtra("phoneNo") ?: ""
            startActivity(Intent(this, EditProfileActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            })
        }

        viewModel.resendOtpResponse.observe(this) {
            accessToken = it.data?.accessToken ?: ""
            startTimer()
        }
        viewModel.otpResponse.observe(this) {

            // SharedPreference.get(this).profileComplete =   it.data?.isProfileCompleted.toString()




            if (it.data?.isProfileCompleted == false) {

                sharedPreference.accessToken = it.data?.accessToken ?: ""
                sharedPreference.countryCode = it.data?.countryCode ?: ""
                sharedPreference.phoneNo = it.data?.phoneNumber ?: ""

                // showToast("Registration  Successfully")
                startActivity(Intent(this, ProfileActivity::class.java))
                finishAffinity()
            } else {

                sharedPreference.accessToken = it.data?.accessToken ?: ""
                sharedPreference.countryCode = it.data?.countryCode ?: ""
                sharedPreference.phoneNo = it.data?.phoneNumber ?: ""
                sharedPreference.firstName = it.data?.firstName ?: ""
                sharedPreference.lastName = it.data?.lastName ?: ""
                sharedPreference.email = it.data?.email ?: ""
                sharedPreference.profileImage = it.data?.profileImg ?: ""
                sharedPreference.notification = it.data?.notification == true

                showToast(getString(R.string.login_successfully))
                SharedPreference.get(this).profileComplete = "true"
                SharedPreference.get(this).loginIN = "true"
                startActivity(Intent(this, HomeActivity::class.java))
                finishAffinity()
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

            (it as HttpException).response()?.code()
            if ((it as HttpException).response()?.code() == 401) {
                showToast(it.message.toString())
            } else {
                //  showToast(it.message.toString())
            }
            (it as HttpException).response()?.code()
            if ((it as HttpException).response()?.code() == 400) {
                showToast(getString(R.string.invalid_otp))
                // ErrorUtil.DailogueSessionExpire(this)
            } else {
                showToast(it.message.toString())
            }


        }
    }

    override fun initView() {
        accessToken = intent.getStringExtra("accessToken")

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener { finish() }

        binding.tvResendOTP.setOnClickListener {
            if (intent.hasExtra("forUpdatePhoneNo")) {
                viewModel.sendOTPtoChangePhoneNoApi(
                    accessToken = sharedPreference.accessToken,
                    request = LoginRequest(
                        countryCode = intent.getStringExtra("ccp"),
                        phoneNumber = intent.getStringExtra("phoneNo")
                    )
                )
            } else hitresendOtp()
        }
        binding.tvSubmit.setOnClickListener {
            val pin = binding.pinView.text.toString().trim()
            if (pin.isNotEmpty()) {

                if (intent.hasExtra("forUpdatePhoneNo")) {
                    viewModel.verifyOTPtoChangePhoneNoApi(
                        sharedPreference.accessToken,
                        request = OtpRequest(otp = pin.toInt()),
                    )
                }

                //hit otp api
                else hitOtpApi()


            } else {
                showToast(getString(R.string.please_enter_otp))

            }

        }
    }

    private fun hitOtpApi() {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.otpAPI(
                request = OtpResquest(
                    otp = binding.pinView.text.toString().toInt(),
                    deviceToken = sharedPreference.deviceToken,
                    deviceType = 1
                ), accesstoken = accessToken ?: ""
            )

        } else {
            checkInternet()
        }
    }

    private fun hitresendOtp() {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.resendOtp(accesstoken = accessToken ?: "")

        } else {
            checkInternet()
        }
    }


    /*private fun startTimer() {
        binding.tvResendOTP.isEnabled = false

        timer = object : CountDownTimer(30000, 1000) {

            override fun onTick(millisUntilFinished: Long) {
                // time--
                val time1 = millisUntilFinished / 1000

                //makeMeTwoDigits(time, millisUntilFinished)
                makeMeTwoDigits(time1)
                //here you can have your logic to set text to edittext
            }

            override fun onFinish() {
                // binding.tvTimeClock.visibility = View.GONE
                //   binding.tvTimeClock.isVisible=false
                binding.timeValue.text="Resend OTP "
                binding.timeValue.isClickable = true
                binding.tvResendOTP.isVisible=false


            }
        }.start()
    }

    fun makeMeTwoDigits(n: Long) {
        if (n.toString().length < 2) {
            binding.timeValue.text = "00:" + "0$n" + " Sec"
        } else {

            n.let {
                binding.timeValue.text = "00:" + "$n" + " Sec"
            }

        }
    }*/


    private fun startTimer() {

        binding.pinView.clearFocus()
        binding.pinView.text = null

        binding.tvResendOTP.isEnabled = false

        timer = object : CountDownTimer(60_000, 1000) {
            override fun onTick(millisUntilFinished: Long) {

                makeMe2DigitsAndSet(millisUntilFinished)

            }

            override fun onFinish() {
                binding.tvResendOTP.text = getString(R.string.resend_otp)
                binding.tvResendOTP.setTextColor(resources.getColor(R.color.red, null))
                binding.tvResendOTP.isEnabled = true
            }

        }
        timer?.start()
    }

    private fun makeMe2DigitsAndSet(millisUntilFinished: Long) {

        val minutes = (millisUntilFinished / 1000) / 60
        val seconds = (millisUntilFinished / 1000) % 60

        val timer = String.format(
            Locale.getDefault(),
            "%02d:%02d",
            minutes,
            seconds
        )

        binding.tvResendOTP.setTextColor(Color.BLACK)

        binding.tvResendOTP.setColoredText(
            simpleText = getString(R.string.resend_otp_in),
            coloredText = getString(R.string.timer_sec, timer),
            color = R.color.red
        )

    }


    private fun registerDeviceForToken() {
        val thread = object : Thread() {
            override fun run() {
                try {
                    FirebaseMessaging.getInstance().token
                        .addOnCompleteListener(OnCompleteListener { firebaseToken ->
                            if (firebaseToken.result == null) {
                                return@OnCompleteListener
                            }

                            // Get new Instance ID token
                            sharedPreference.deviceToken = firebaseToken.result
                            Log.d("token", "observer: token - ${firebaseToken.result}")

                        })


                } catch (e1: Exception) {
                    e1.printStackTrace()
                }

                super.run()
            }
        }
        thread.start()
    }


    fun TextView.setColoredText(
        simpleText: String,
        coloredText: String,
        @ColorRes color: Int,
        onColoredTextClick: () -> Unit = {}
    ) {
        val spannableString = SpannableStringBuilder(simpleText).apply {
            append(coloredText)
                .setSpan(
                    object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            onColoredTextClick()
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            super.updateDrawState(ds)
                            ds.isUnderlineText = false
                            ds.color = this@setColoredText.context.getColor(color)
                            ds.isFakeBoldText = true
                        }
                    },
                    length - coloredText.length,
                    length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
        }

        this.apply {
            text = spannableString
            movementMethod = LinkMovementMethodCompat.getInstance()
            highlightColor = Color.TRANSPARENT
        }
    }


}