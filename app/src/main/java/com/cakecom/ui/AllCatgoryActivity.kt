package com.cakecom.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityAllCatgoryBinding
import com.cakecom.ui.adapters.NameCategoryAdapter
import com.cakecom.ui.adapters.SubCategoryProductadapter
import com.cakecom.utils.checkInternet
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
    var subCategoryProductadapter: SubCategoryProductadapter? = null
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
        viewModel.productBySubCategory.observe(this) {
            it.data?.let {
                if (it.products?.size == 0) {
                    binding.nodata.isVisible = true
                    binding.rvSubCategoryProduct.isVisible = false
                } else {
                    binding.nodata.isVisible = false
                    binding.rvSubCategoryProduct.isVisible = true
                    subCategoryProductadapter = SubCategoryProductadapter(it.products)
                    binding.rvSubCategoryProduct.adapter = subCategoryProductadapter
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

    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ivBack -> {
                finish()
            }
        }

    }
}