package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cakecom.MainActivity
import com.cakecom.R
import com.cakecom.databinding.ActivitySplashBinding
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.statusBarTransparent

class SplashActivity : AppCompatActivity() {
    lateinit var binding:ActivitySplashBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
        statusBarTransparent()

    }

    private fun initViews() {

        if (SharedPreference.get(this).laguageSelected==""){
            triggerAfter3000MiliSeconds(LanguaugeActivity())
        }else if (SharedPreference.get(this).introScreen==""){
            triggerAfter3000MiliSeconds(MainActivity())
        }else if (SharedPreference.get(this).profileComplete==""){
            triggerAfter3000MiliSeconds(LoginActivity())
        }
        else if (SharedPreference.get(this).loginIN=="true"){
            triggerAfter3000MiliSeconds(HomeActivity())
        }
        else if (SharedPreference.get(this).loggedIn=="true"){
            triggerAfter3000MiliSeconds(HomeActivity())
        }
        else{
            triggerAfter3000MiliSeconds(HomeActivity())
        }

    }

    private fun triggerAfter3000MiliSeconds(activity: AppCompatActivity) {
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, activity::class.java))
            finish()
        }, 3000)
    }
}

