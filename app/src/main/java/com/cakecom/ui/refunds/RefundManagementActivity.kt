package com.cakecom.ui.refunds

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.isVisible
import com.cakecom.R
import com.cakecom.databinding.ActivityComplainTicketBinding
import com.cakecom.databinding.ActivityRefundManagementBinding
import com.cakecom.ui.adapters.ComplaintTickerAdapter
import com.cakecom.ui.adapters.RefundsAdapter
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class RefundManagementActivity  : BaseActivity() {

    private lateinit var binding : ActivityRefundManagementBinding
    private val viewModel by viewModels<M5ViewModal>()
    private lateinit var adapter:  RefundsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRefundManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }



    override fun initView() {
        viewModel.getRefundsListApi(sharedPreference.accessToken)

        adapter = RefundsAdapter()
        binding.rvRefunds.adapter = adapter

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {
        viewModel.getRefundsListApiResponse.observe(this) {
            binding.noData.isVisible = it.data.isNullOrEmpty()
            adapter.submitList(it.data)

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