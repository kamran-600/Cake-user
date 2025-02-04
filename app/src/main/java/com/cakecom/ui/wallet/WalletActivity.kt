package com.cakecom.ui.wallet

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.core.view.isVisible
import com.cakecom.R
import com.cakecom.databinding.ActivityComplainTicketBinding
import com.cakecom.databinding.ActivityWalletBinding
import com.cakecom.databinding.RatingDialogBinding
import com.cakecom.request.RateDeliveryBoyRequest
import com.cakecom.request.RateProductRequest
import com.cakecom.response.WalletAdapter
import com.cakecom.ui.adapters.LoyaltyPointAdapter
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class WalletActivity : BaseActivity() {

    private lateinit var binding: ActivityWalletBinding
    private val viewModel by viewModels<M5ViewModal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }


    override fun initView() {
        viewModel.getWalletHistoryApi(sharedPreference.accessToken )

        binding.addMoneyBtn.setOnClickListener {
            showAddMoneyDialog()
        }
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }



    private fun observer() {
        viewModel.getWalletHistoryApiResponse.observe(this) {
            binding.tvTotalAvailablePoints.text = it.data?.balance.toString()
            binding.noData.isVisible = it.data?.transactions.isNullOrEmpty()
            binding.rvWallet.adapter = WalletAdapter(it.data?.transactions)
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


    private fun showAddMoneyDialog() {
        val dialogBuilder = MaterialAlertDialogBuilder(this)
        val bindings = RatingDialogBinding.inflate(LayoutInflater.from(this))
        dialogBuilder.setView(bindings.root)
        val alertDialog = dialogBuilder.create()
        alertDialog.show()

        with(bindings){

            tvRating.text = "Add Money into Wallet"
            ratingBar.isVisible = false
            ratingTxt.isVisible = false
            tvReviews.isVisible = false
            etReason.isVisible = false
            etAmount.isVisible = true

            ivClose.setOnClickListener {
                alertDialog.dismiss()
            }

            btnContinue.setOnClickListener {

            }

        }


    }

}