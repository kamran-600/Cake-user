package com.cakecom.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityAllCatgoryBinding
import com.cakecom.ui.adapters.NameCategoryAdapter
import com.cakecom.ui.adapters.SubCategoryProductAdapter
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.CategoryViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class AllCatgoryActivity : BaseActivity(), View.OnClickListener {
    lateinit var binding: ActivityAllCatgoryBinding
    var nameCategoryAdapter: NameCategoryAdapter? = null
    var idForSubCategory: String? = null
    lateinit var viewModel: CategoryViewModel
    var subCategoryProductadapter: SubCategoryProductAdapter? = null
    var productIdd:String?=null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAllCatgoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()

    }

    private fun observer() {
        viewModel.makeFavouriteResponse.observe(this) { response ->
            if (response.success == true) {

                val wishlistedIds = response.data // This is an array of product IDs in the wishlist

                // Iterate through the products in the adapter and update their wishlisted status
                subCategoryProductadapter?.updateAllProductsWishlistedStatus(wishlistedIds)

                if (wishlistedIds!!.contains(productIdd)){
                    showToast("Add to wishlist")
                }else{
                    showToast("Removed from wishlist")
                }
            }
        }

        viewModel.productBySubCategory.observe(this) { response ->
            binding.constFilter.isVisible = false
            response.data?.let { data ->
                if (data.products.isNullOrEmpty()) {
                    binding.nodata.isVisible = true
                    binding.rvSubCategoryProduct.isVisible = false
                } else {
                    binding.nodata.isVisible = false
                    binding.rvSubCategoryProduct.isVisible = true

                    // Initialize the adapter with the product list
                    subCategoryProductadapter = SubCategoryProductAdapter(
                        ArrayList(data.products),
                        object : SubCategoryProductAdapter.Click {
                            override fun onClickProduct(position: Int, productId: String) {
                                productIdd=productId
                                hitfavouriteApi(productId)
                            }
                        }
                    )
                    binding.rvSubCategoryProduct.adapter = subCategoryProductadapter
                }
            }
        }

        viewModel.getSubCategoryByCategory.observe(this) {
            it.data?.let {

                idForSubCategory = it.get(0)?.id
                hitSubCategoryProduct(
                    intent.getStringExtra("idForSubCategory") ?: "",
                    idForSubCategory ?: ""
                )
                nameCategoryAdapter = NameCategoryAdapter(it, object : NameCategoryAdapter.Click {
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
        viewModel = ViewModelProvider(this).get(CategoryViewModel::class.java)
        hitApi()


    }

    private fun hitApi() {
        if (NetworkUtil.isConnectionAvailable(this)) {
            viewModel.getSubCategoryByCategory(
                accesstoken = sharedPreference.accessToken,
                id = intent.getStringExtra("idForSubCategory") ?: ""
            )
        } else {
            checkInternet()
        }
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener(this)
        binding.ivfilter.setOnClickListener(this)
        binding.PriceHightoLow.setOnClickListener(this)
        binding.PriceLowtoHigh.setOnClickListener(this)
        binding.RationgHightoLow.setOnClickListener(this)
        binding.RationgLowtoHigh.setOnClickListener(this)
        binding.tvNewest.setOnClickListener(this)

    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.tvNewest->{
                hitFilterApi("createdAt","desc")
            }
            R.id.PriceHightoLow->{
                hitFilterApi("price","desc")
            }
            R.id.PriceLowtoHigh->{
                hitFilterApi("price","asc")
            }
            R.id.RationgHightoLow->{
                hitFilterApi("rating","desc")
            }
            R.id.RationgLowtoHigh->{
                hitFilterApi("rating","asc")
            }
            R.id.ivfilter->{
                if(binding.constFilter.isVisible==true){
                    binding.constFilter.isVisible=false
                }else{
                    binding.constFilter.isVisible=true
                }
            }
            R.id.ivBack -> {
                finish()
            }
        }

    }

    private fun hitFilterApi(sortBy: String, order: String) {
            if (NetworkUtil.isConnectionAvailable(this)){
                viewModel.filter(accesstoken =SharedPreference.get(this).accessToken, id = intent.getStringExtra("idForSubCategory") ?: "", sortBy = sortBy, order = order)
            }else{
                checkInternet()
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


}