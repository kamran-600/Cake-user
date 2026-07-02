package com.cakecom.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.gif.GifDrawable
import com.cakecom.MainActivity
import com.cakecom.R
import com.cakecom.databinding.ActivityLanguaugeBinding
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LanguaugeActivity : BaseActivity() {

    lateinit var binding: ActivityLanguaugeBinding
    var languageType = 1
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLanguaugeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarTransparent()
        initView()
        initControl()


    }

    override fun initView() {


        if (intent.hasExtra("forChangeLanguage")) {
            binding.ivLogo.isVisible = false
            binding.ivGif.isVisible = false
            binding.constTop.isVisible = true

            binding.ivBack.setOnClickListener {
                finish()
            }
        } else {

            CoroutineScope(Dispatchers.Main).launch {
                delay(1000L)
                binding.ivGif.alpha = 0.8F
            }

            Glide.with(this)
                .asGif()
                .load(R.drawable.animated_cc) // URL of your GIF
                .into(binding.ivLogo)
            Glide.with(this)
                .asGif()
                .load(R.drawable.animated_bg) // Your GIF URL or file path
                .into(object :
                    com.bumptech.glide.request.target.ImageViewTarget<GifDrawable>(binding.ivGif) {
                    override fun setResource(resource: GifDrawable?) {
                        binding.ivGif.setImageDrawable(resource)
                        resource?.setLoopCount(1)  // Play the GIF only once
                        resource?.start()          // Start playing the GIF
                    }
                })

        }


    }

    override fun initControl() {
        binding.constLanguageArabic.setOnClickListener {
            languageType = 2
            binding.constLanguageArabic.setBackgroundResource(R.drawable.bg_outline_red)
            binding.constLanguageEnglish.setBackgroundResource(R.drawable.bg_outline_grey)
            binding.tvArabic.setTextColor(Color.parseColor("#000000"))
            binding.tvEnglish.setTextColor(Color.parseColor("#6D6D6D"))
        }
        binding.constLanguageEnglish.setOnClickListener {
            languageType = 1
            binding.constLanguageArabic.setBackgroundResource(R.drawable.bg_outline_grey)
            binding.constLanguageEnglish.setBackgroundResource(R.drawable.bg_outline_red)

            binding.tvArabic.setTextColor(Color.parseColor("#6D6D6D"))
            binding.tvEnglish.setTextColor(Color.parseColor("#000000"))
        }
        binding.btnLanguage.setOnClickListener {
            SharedPreference.get(this).laguageSelected = "true"
            if (intent.hasExtra("forChangeLanguage")) {
                finish()
            } else startActivity(Intent(this, MainActivity::class.java))
        }
    }
}