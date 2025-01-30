package com.cakecom.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.cakecom.R
import com.cakecom.databinding.ActivityHelpBinding
import com.cakecom.databinding.ActivitySettingBinding
import com.cakecom.ui.cms.FaqActivity
import com.cakecom.ui.cms.TnCActivity
import com.user.nuzul.base.BaseActivity

class SettingActivity: BaseActivity() {

    private lateinit var binding : ActivitySettingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
    }

    override fun initView() {
        binding.tNc.setOnClickListener {
            startActivity(Intent(this, TnCActivity::class.java))
        }

        binding.privacyPolicy.setOnClickListener {
            startActivity(Intent(this, TnCActivity::class.java)
                .putExtra("forPrivacyPolicy", true))
        }
        binding.faqs.setOnClickListener {
            startActivity(Intent(this, FaqActivity::class.java))
        }

        binding.share.setOnClickListener {
            shareApp()
        }





    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun shareApp() {
        val appPackageName = applicationContext.packageName
        val shareText =
            "Check out this amazing app: https://play.google.com/store/apps/details?id=$appPackageName"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, "Share App Using"))
    }
}