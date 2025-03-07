package com.cakecom.ui.productCustomization

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.ActivityFlowerDetailBinding
import com.cakecom.response.AddToCartRequest
import com.cakecom.ui.HomeActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarColor
import com.cakecom.utils.showToast
import com.cakecom.viewModels.ProductViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class FlowerDetailActivity : BaseActivity() {
    lateinit var binding: ActivityFlowerDetailBinding
    lateinit var model: ProductViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFlowerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setStatusBarColor(R.color.status_bar_color)
        initView()
        initControl()
        observer()

    }

    override fun initControl() {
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
                    combinationImage = null
                )
            )
        }
    }

    override fun initView() {
        model = ViewModelProvider(this)[ProductViewModel::class.java]

    }

    private fun observer() {
        model.getById.observe(this) {
            if (!it.data?.product?.images.isNullOrEmpty()) {
                Glide.with(this).load(it.data?.product?.images?.get(0)).into(binding.img)
            }

            if (it.data?.product?.wishlisted == true) {
                binding.fav.tag = "checked"
                binding.fav.setImageResource(R.drawable.un_fav)
            } else {
                binding.fav.tag = "unchecked"
                binding.fav.setImageResource(R.drawable.heart)
            }
            binding.rvFlower.adapter =
                FlowerImagesAdapter(it.data?.product?.images ?: arrayListOf(), this)
            binding.name.text = it.data?.product?.titleEn.toString()
            binding.category.text = it.data?.product?.type.toString()



            Log.d("TAG", it.data?.product?.averageRating.toString())
            Log.d("TAG", it.data?.product?.reviews.toString())
            Log.d("TAG", it.data?.product?.reviews?.size.toString())


            binding.price.text = "KWD " + it.data?.product?.discount.toString()
            binding.review.text = it.data?.product?.reviews?.count().toString() + " reviews"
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
                                combinationImage = null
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

            if (binding.fav.tag == "unchecked"){
                showToast(getString(R.string.add_to_wishlist))
            }else{
                showToast(getString(R.string.remove_from_wishlist))
            }

        }

        model.addToCartResponse.observe(this) {
            showToast(getString(R.string.item_added))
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