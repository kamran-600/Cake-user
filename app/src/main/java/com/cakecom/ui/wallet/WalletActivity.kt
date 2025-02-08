package com.cakecom.ui.wallet

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.cakecom.R
import com.cakecom.databinding.ActivityWalletBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.cakecom.databinding.RatingDialogBinding
import com.cakecom.request.AddMoneyToWalletRequest
import com.cakecom.response.WalletAdapter
import com.cakecom.utils.showSuccessDialog
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
        viewModel.getWalletHistoryApi(sharedPreference.accessToken)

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

        viewModel.addMoneyToWalletApiResponse.observe(this) {
            showSuccessDialog(title = "Money Added into Wallet!")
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

        with(bindings) {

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

                if (bindings.etAmount.text?.trim().isNullOrEmpty()) {
                    showToast("Please Enter Amount")
                    return@setOnClickListener
                }

//                startActivity(Intent(this@WalletActivity, PayWithCardActivity::class.java))

                viewModel.addMoneyToWalletApi(
                    accessToken = sharedPreference.accessToken, request = AddMoneyToWalletRequest(
                        amount = bindings.etAmount.text.toString().trim().toDouble(),
                        paymentMethod = "card"
                    )
                )
            }

        }


    }


}