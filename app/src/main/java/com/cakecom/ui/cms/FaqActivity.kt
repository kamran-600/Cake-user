package com.cakecom.ui.cms

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import com.cakecom.R
import com.cakecom.databinding.ActivityFaqBinding
import com.cakecom.ui.adapters.FaqAdapter
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class FaqActivity : BaseActivity() {

    private lateinit var binding : ActivityFaqBinding
    private val viewModel by viewModels<M5ViewModal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusBarTransparent()
        binding = ActivityFaqBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()
    }

    override fun initView() {
        viewModel.faqApi(sharedPreference.accessToken)
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {
        viewModel.faqApiResponse.observe(this) {
            binding.rvFaq.adapter = FaqAdapter(it.data)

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