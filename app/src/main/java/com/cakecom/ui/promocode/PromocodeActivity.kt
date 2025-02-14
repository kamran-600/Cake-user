package com.cakecom.ui.promocode

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.cakecom.databinding.ActivityPromocodeBinding
import com.cakecom.response.GetAllCartAItemResponse
import com.cakecom.ui.adapters.OnClickListener
import com.cakecom.ui.adapters.PromoCodeListAdapter
import com.cakecom.viewModels.CartViewModel
import com.user.nuzul.base.BaseActivity

class PromocodeActivity : BaseActivity() {
    lateinit var viewModel: CartViewModel
    lateinit var binding: ActivityPromocodeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPromocodeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()
    }

    override fun initView() {
        viewModel = ViewModelProvider(this)[CartViewModel::class.java]
        viewModel.getPromoCode(sharedPreference.accessToken)

    }

    override fun initControl() {
        binding.mBackButton.setOnClickListener { finish() }


    }

    fun observer() {
        viewModel.responseGetPromoCode.observe(this) {
            binding.rvPromocode.adapter = PromoCodeListAdapter(this,it.data, object : OnClickListener {
                override fun onClick(position: Int, where: String, item: Int) {
                    val intent = Intent()
                    intent.putExtra("promocode", it.data?.get(position)?.promoCode)
                    intent.putExtra("promocodeName", it.data?.get(position)?._id)
                    setResult(111, intent)
                    finish()
                }

                override fun changeQty(
                    position: Int,
                    where: String,
                    item: Int,
                    data: GetAllCartAItemResponse.Data?,
                    cartId: String?
                ) {

                }
            })
        }
    }
}