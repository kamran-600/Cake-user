package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityOtpBinding
import com.cakecom.request.OtpResquest
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.LoginViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class OtpActivity : BaseActivity() {
    lateinit var binding:ActivityOtpBinding
    lateinit var timer: CountDownTimer
    var accessToken:String?=null

    lateinit var viewModel:LoginViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityOtpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        startTimer()
        observer()



    }

    private fun observer() {
        viewModel.resendOtpResponse.observe(this){
            showToast(it.message.toString())
            accessToken=it.data?.accessToken?:""
        }
        viewModel.otpResponse.observe(this){

            // SharedPreference.get(this).profileComplete =   it.data?.isProfileCompleted.toString()

            sharedPreference.accessToken=it.data?.accessToken?:""

            //SharedPreference.get(this).loginIN="true"

            if (it.data?.isProfileCompleted==false){
                startActivity(Intent(this,ProfileActivity::class.java))
                finishAffinity()
            }else{
                startActivity(Intent(this,HomeActivity::class.java))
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
            ErrorUtil.showError(this, it)
        }
    }

    override fun initView() {
        viewModel=ViewModelProvider(this).get(LoginViewModel::class.java)
        accessToken=intent.getStringExtra("accessToken")

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener { finish() }
        binding.timeValue.setOnClickListener{
            hitresendOtp()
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
                hitOtpApi()
            } else {
                showToast("Please Enter OTP")

            }

        }
    }

    private fun hitOtpApi() {
        if (NetworkUtil.isConnectionAvailable(this)){
            viewModel.otpAPI(request = OtpResquest(otp = binding.pinview.text.toString().toInt()), accesstoken = accessToken?:"")

        }else{
            checkInternet()
        }
    }

      private fun hitresendOtp() {
        if (NetworkUtil.isConnectionAvailable(this)){
            viewModel.resendOtp(accesstoken = accessToken?:"")

        }else{
            checkInternet()
        }
    }



    private fun startTimer() {
        binding.tvResendOTP.isClickable = false

        timer = object : CountDownTimer(5000, 1000) {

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