package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cakecom.R
import com.cakecom.databinding.ActivityOtpBinding
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent

class OtpActivity : AppCompatActivity() {
    lateinit var binding:ActivityOtpBinding
    lateinit var timer: CountDownTimer
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initViews()
        initControll()
        startTimer()


    }

    private fun initControll() {
        binding.ivBack.setOnClickListener { finish() }
        binding.timeValue.setOnClickListener{
            startTimer()
        }
        binding.tvResendOTP.setOnClickListener {
          /*  m1ViewModel.resendOtpApi(
                accessToken = SharedPreference.get(this).accessToken

            )*/
            binding.timeValue.text="Resend"
            //   binding.tvTimeClock.isVisible=true
            startTimer()

        }
        binding.tvSubmit.setOnClickListener {
            val pin = binding.pinview.text.toString().trim()
            if (pin.isNotEmpty()) {
               //hit otp api
                SharedPreference.get(this).loginIN="true"
                startActivity(Intent(this,ProfileActivity::class.java))
                finishAffinity()
            } else {
                showToast("Please Enter OTP")
                // Toast.makeText(this, R.string.enter_otp, Toast.LENGTH_SHORT).show()
            }

        }
    }

    private fun initViews() {

    }

    private fun startTimer() {
        binding.tvResendOTP.isClickable = false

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
                binding.timeValue.text="Resend "
                binding.timeValue.isClickable = true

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
    }

}