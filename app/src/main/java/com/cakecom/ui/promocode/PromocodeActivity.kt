package com.cakecom.ui.promocode

import android.content.Intent
import android.os.Bundle
import com.cakecom.databinding.ActivityPromocodeBinding
import com.cakecom.ui.adapters.OnClickListener
import com.cakecom.ui.adapters.PromoCodeListAdapter
import com.user.nuzul.base.BaseActivity

class PromocodeActivity : BaseActivity() {
    lateinit var binding: ActivityPromocodeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPromocodeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
    }

    override fun initView() {
        binding.rvPromocode.adapter = PromoCodeListAdapter(this, object : OnClickListener {
            override fun onClick(position: Int, where: String, item: Int) {
              var intent = Intent()
                intent.putExtra("promocode", "test")
                intent.putExtra("promocodeName", "Ankit")
                setResult(111, intent)
                finish()
            }
        })
    }

    override fun initControl() {
        binding.mBackButton.setOnClickListener { finish() }



    }
}