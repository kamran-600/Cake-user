package com.cakecom.ui.loyaltyPoints

import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.text.HtmlCompat
import androidx.core.view.isVisible
import com.cakecom.databinding.ActivityLoyaltyPointsBinding
import com.cakecom.ui.adapters.LoyaltyPointAdapter
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class LoyaltyPointsActivity : BaseActivity() {

    private lateinit var binding: ActivityLoyaltyPointsBinding
    private val viewModel by viewModels<M5ViewModal>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoyaltyPointsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }

    override fun initView() {
        viewModel.pointsTransactionHistoryApi(sharedPreference.accessToken, null )
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {
        viewModel.pointsTransactionHistoryApiResponse.observe(this) {
            binding.tvTotalAvailablePoints.text = it.data?.availablePoints.toString()
            binding.noData.isVisible = it.data?.transactions.isNullOrEmpty()
            binding.rvPoints.adapter = LoyaltyPointAdapter(it.data?.transactions)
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
}