package com.cakecom.ui.cms

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.cakecom.R
import com.cakecom.databinding.ActivityHelpBinding
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity

class HelpActivity : BaseActivity() {

    private lateinit var binding : ActivityHelpBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
    }

    override fun initView() {


    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }
}