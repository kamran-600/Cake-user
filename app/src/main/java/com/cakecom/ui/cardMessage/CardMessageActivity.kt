package com.cakecom.ui.cardMessage

import android.content.Intent
import android.os.Bundle
import com.cakecom.databinding.ActivityCardMessageBinding
import com.user.nuzul.base.BaseActivity

class CardMessageActivity : BaseActivity() {
    lateinit var binding: ActivityCardMessageBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCardMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()

    }

    override fun initView() {
        binding.mBackButton.setOnClickListener { finish() }
        binding.btnSubmit.setOnClickListener {
            val intent = Intent()
            intent.putExtra("data","data")
            intent.putExtra("message", binding.etAdditionalDirection.text.toString())
            intent.putExtra("from", binding.etFrom.text.toString())
            intent.putExtra("to", binding.etTo.text.toString())
            setResult(112, intent)
            finish()
        }
    }

    override fun initControl() {

    }
}