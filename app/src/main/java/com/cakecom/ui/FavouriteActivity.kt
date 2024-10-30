package com.cakecom.ui

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityFavouriteBinding
import com.cakecom.ui.adapters.FavouriteAdapter
import com.cakecom.utils.checkInternet
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.CategoryViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class FavouriteActivity : BaseActivity(), View.OnClickListener {
    lateinit var binding: ActivityFavouriteBinding
    lateinit var viewModel:CategoryViewModel
    var adapter: FavouriteAdapter?=null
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

    override fun initView() {
        viewModel=ViewModelProvider(this).get(CategoryViewModel::class.java)
        hitFavouriteApi()
    //    adapter=FavouriteAdapter()
        binding.rvFavourite.adapter =adapter

    }

    private fun hitFavouriteApi() {
        if (NetworkUtil.isConnectionAvailable(this)){
            //viewModel.hitFavourit()
        }else{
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