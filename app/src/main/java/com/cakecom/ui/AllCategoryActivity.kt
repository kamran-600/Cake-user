package com.cakecom.ui

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.annotation.RequiresApi
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityAllCatgoryBinding
import com.cakecom.ui.adapters.NameCategoryAdapter
import com.cakecom.ui.adapters.SubCategoryProductAdapter
import com.cakecom.ui.productCustomization.FlowerDetailActivity
import com.cakecom.ui.productCustomization.ProductCustomizationActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.setStatusBarTextColor
import com.cakecom.utils.showToast
import com.cakecom.viewModels.CategoryViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class AllCategoryActivity : BaseActivity(), View.OnClickListener {
    lateinit var binding: ActivityAllCatgoryBinding
    private var nameCategoryAdapter: NameCategoryAdapter? = null
    var idForSubCategory: String? = null
    private lateinit var viewModel: CategoryViewModel
    private var subCategoryProductAdapter: SubCategoryProductAdapter? = null
    var productIdd: String? = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllCatgoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)
        }
        initView()
        initControl()
        observer()
    }

    private fun observer() {
        viewModel.makeFavouriteResponse.observe(this) { response ->
            if (response.success == true) {

                val wishListedIds = response.data // This is an array of product IDs in the wishlist

                // Iterate through the products in the adapter and update their wishListed status
                subCategoryProductAdapter?.updateAllProductsWishlistedStatus(wishListedIds)

                if (wishListedIds?.contains(productIdd) == true) {
                    showToast(getString(R.string.add_to_wishlist))
                } else {
                    showToast(getString(R.string.removed_from_wishlist))
                }
            }
        }

        viewModel.productBySubCategory.observe(this) { response ->
            binding.constFilter.isVisible = false
            response.data?.let { data ->
                if (data.products.isNullOrEmpty()) {
                    binding.noData.isVisible = true
                    binding.rvSubCategoryProduct.isVisible = false
                } else {
                    binding.noData.isVisible = false
                    binding.rvSubCategoryProduct.isVisible = true

                    // Initialize the adapter with the product list
                    subCategoryProductAdapter = SubCategoryProductAdapter(
                        ArrayList(data.products),
                        object : SubCategoryProductAdapter.Click {
                            override fun addToWishList(position: Int, productId: String) {
                                productIdd = productId
                                hitFavouriteApi(productId)
                            }

                            override fun onClickProduct(position: Int, productId: String) {
                                if (intent.hasExtra("type")){
                                    if (intent.getStringExtra("type").toString()=="cake"){
                                        startActivity(
                                            Intent(
                                                this@AllCategoryActivity,
                                                ProductCustomizationActivity::class.java
                                            ).putExtra("productId", productId)
                                        )

                                    }
                                    else{
                                        startActivity(
                                            Intent(
                                                this@AllCategoryActivity,
                                                FlowerDetailActivity::class.java
                                            ).apply {
                                                putExtra("productId", productId)
                                            })

                                    }
                                }
                            }
                        }
                    )
                    binding.rvSubCategoryProduct.adapter = subCategoryProductAdapter
                }
            }
        }

        viewModel.getSubCategoryByCategory.observe(this) {
            idForSubCategory = it.data?.get(0)?.id
            hitSubCategoryProduct(
                intent.getStringExtra("idForSubCategory") ?: "",
                idForSubCategory ?: ""
            )
            nameCategoryAdapter =
                NameCategoryAdapter(this, it.data, object : NameCategoryAdapter.Click {
                    override fun onClickCat(position: Int, id: String) {
                        idForSubCategory = id
                        hitSubCategoryProduct(
                            intent.getStringExtra("idForSubCategory") ?: "",
                            idForSubCategory ?: ""
                        )
                    }
                })
            binding.rvNameCategory.adapter = nameCategoryAdapter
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

    private fun hitSubCategoryProduct(catId: String, idForSubCategory: String) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.getProductBySubCategory(
                accesstoken = sharedPreference.accessToken,
                id = catId,
                subcategory = idForSubCategory
            )
        } else {
            checkInternet()
        }
    }

    override fun initView() {
        viewModel = ViewModelProvider(this)[CategoryViewModel::class.java]
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.getSubCategoryByCategory(
                accesstoken = sharedPreference.accessToken,
                id = intent.getStringExtra("idForSubCategory") ?: ""
            )
        } else {
            checkInternet()
        }

        binding.textView.text = intent.getStringExtra("categoryName") ?: "Category"
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener(this)
        binding.ivFilter.setOnClickListener(this)
        binding.PriceHighToLow.setOnClickListener(this)
        binding.PriceLowToHigh.setOnClickListener(this)
        binding.RatingHighToLow.setOnClickListener(this)
        binding.RatingLowToHigh.setOnClickListener(this)
        binding.tvNewest.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.tvNewest -> {
                hitFilterApi("createdAt", "desc")
            }

            R.id.PriceHighToLow -> {
                hitFilterApi("discount", "desc")
            }

            R.id.PriceLowToHigh -> {
                hitFilterApi("discount", "asc")
            }

            R.id.RatingHighToLow -> {
                hitFilterApi("rating", "desc")
            }

            R.id.RatingLowToHigh -> {
                hitFilterApi("rating", "asc")
            }

            R.id.ivFilter -> {
                binding.constFilter.isVisible = !binding.constFilter.isVisible
            }

            R.id.ivBack -> {
                finish()
            }
        }
    }

    private fun hitFilterApi(sortBy: String, order: String) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.filter(
                accesstoken = SharedPreference.get(this).accessToken,
                id = intent.getStringExtra("idForSubCategory") ?: "",
                subId = idForSubCategory.toString(),
                sortBy = sortBy,
                order = order
            )
        } else {
            checkInternet()
        }
    }

    private fun hitFavouriteApi(productID: String) {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.makefavouriteUnfavourite(
                accesstoken = sharedPreference.accessToken,
                id = productID
            )
        } else {
            checkInternet()
        }
    }
}