package com.cakecom.ui.productCustomization

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityFlowerDetailBinding
import com.cakecom.response.AddToCartRequest
import com.cakecom.ui.HomeActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarTextColor
import com.cakecom.utils.showToast
import com.cakecom.viewModels.ProductViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils

class FlowerDetailActivity : AppCompatActivity() {
    lateinit var binding: ActivityFlowerDetailBinding
    lateinit var model: ProductViewModel

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFlowerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)
        initView()
        initControl()
        observer()

    }

    private fun initControl() {
        binding.btnBack.setOnClickListener {
            finish()
        }
        binding.fav.setOnClickListener {
            model.makefavouriteUnfavourite(
                SharedPreference.get(this).accessToken,
                intent.getStringExtra("productId").toString()
            )
        }
        model.getById(
            SharedPreference.get(this).accessToken,
            intent.getStringExtra("productId").toString()
        )
        binding.addBtn.setOnClickListener {
            model.addToCart(
                accessToken = SharedPreference.get(this).accessToken,
                request = AddToCartRequest(
                    colour = null,
                    flavour = null,
                    message = null,
                    printOnCake = null,
                    productId = intent.getStringExtra("productId"),
                    shape = null,
                    toppings = arrayListOf(),
                    writeOnCake = null,
                )
            )
        }
    }

    private fun initView() {
        model = ViewModelProvider(this)[ProductViewModel::class.java]

    }

    private fun observer() {
        model.getById.observe(this) {
            if (!it.data?.product?.images.isNullOrEmpty()) {
                Glide.with(this).load(it.data?.product?.images?.get(0)).into(binding.img)
            }
            if (it.data?.product?.wishlisted == true) {
                binding.fav.setImageResource(R.drawable.un_fav)
            } else {
                binding.fav.setImageResource(R.drawable.heart)
            }
            binding.rvFlower.adapter =
                FlowerImagesAdapter(it.data?.product?.images ?: arrayListOf(), this)
            binding.name.text = it.data?.product?.titleEn.toString()
            binding.category.text = it.data?.product?.type.toString()
            binding.price.text = "KWD " + it.data?.product?.price.toString()
            binding.review.text = it.data?.product?.ratings?.count().toString() + " reviews"
            binding.rvMore.adapter = MoreOptionAdapter(
                it.data?.suggestedProducts ?: arrayListOf(),
                this,
                object : onclick {
                    override fun addItem(id: String) {
                        model.addToCart(
                            accessToken = SharedPreference.get(this@FlowerDetailActivity).accessToken,
                            request = AddToCartRequest(
                                colour = null,
                                flavour = null,
                                message = null,
                                printOnCake = null,
                                productId = id,
                                shape = null,
                                toppings = arrayListOf(),
                                writeOnCake = null,
                            )
                        )

                    }

                    override fun selectItem(id: String) {
                        model.getById(
                            SharedPreference.get(this@FlowerDetailActivity).accessToken,
                            id.toString()
                        )
                    }

                })
            binding.desContent.text = it.data?.product?.descriptionEn.toString()

        }
        model.makeFavouriteResponse.observe(this) {
            model.getById(
                SharedPreference.get(this@FlowerDetailActivity).accessToken,
                intent.getStringExtra("productId").toString()
            )

        }
        model.addToCartResponse.observe(this) {
            showToast("Item Added")
            startActivity(Intent(this, HomeActivity::class.java).putExtra("come", "cart"))
            finishAffinity()
        }
        model.progress.observe(this) {
            ProgressDialogUtils.getInstance().hideProgress()
            if (it) ProgressDialogUtils.getInstance().showProgress(this, false)
            else ProgressDialogUtils.getInstance().hideProgress()
        }

        model.error.observe(this) {
            ErrorUtil.showError(this, it)
        }
    }

}