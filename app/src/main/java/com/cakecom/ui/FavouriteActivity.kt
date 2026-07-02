package com.cakecom.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityFavouriteBinding
import com.cakecom.ui.adapters.FavouriteAdapter
import com.cakecom.ui.productCustomization.FlowerDetailActivity
import com.cakecom.ui.productCustomization.ProductCustomizationActivity
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.CategoryViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class FavouriteActivity : BaseActivity(), View.OnClickListener {
    lateinit var binding: ActivityFavouriteBinding
    lateinit var viewModel: CategoryViewModel
    var adapter: FavouriteAdapter? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavouriteBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }

    private fun observer() {
        viewModel.makeFavouriteResponse.observe(this) {
            showToast(getString(R.string.removed_from_wishlist))
            viewModel.wishlistData(accesstoken = sharedPreference.accessToken)
        }
        viewModel.wishListDataResponse.observe(this) {
            if (it.data?.size==0){
                binding.nodata.isVisible=true
                binding.rvFavourite.isVisible=false
            }else{
                binding.nodata.isVisible=false
                binding.rvFavourite.isVisible=true
                it.data?.let {
                    adapter = FavouriteAdapter(it, object : FavouriteAdapter.Click {
                        override fun clickFav(position: Int, productID: String) {
                            hitfavouriteApi(productID)
                        }

                        override fun onItemClick(productID: String, type: String) {
                            if (type == "cake") {
                                startActivity(
                                    Intent(
                                        this@FavouriteActivity,
                                        ProductCustomizationActivity::class.java
                                    ).apply {
                                        putExtra("productId", productID)
                                    })

                            } else {
                                startActivity(
                                    Intent(
                                        this@FavouriteActivity,
                                        FlowerDetailActivity::class.java
                                    ).apply {
                                        putExtra("productId", productID)
                                    })
                            }
                        }

                    })
                    binding.rvFavourite.adapter = adapter

                }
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

    private fun hitfavouriteApi(productID: String) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.makefavouriteUnfavourite(
                accesstoken = sharedPreference.accessToken,
                id = productID
            )
        } else {
            checkInternet()
        }

    }

    override fun initView() {
        viewModel = ViewModelProvider(this).get(CategoryViewModel::class.java)
        hitFavouriteApi()


    }

    private fun hitFavouriteApi() {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.wishlistData(accesstoken = sharedPreference.accessToken)
        } else {
            checkInternet()
        }
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ivBack -> {
                finish()
            }

        }
    }
}