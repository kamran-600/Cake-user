package com.cakecom.ui.cms

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import com.cakecom.R
import com.cakecom.databinding.ActivityHelpBinding
import com.cakecom.ui.adapters.FaqAdapter
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class HelpActivity : BaseActivity() {

    private lateinit var binding : ActivityHelpBinding
    private val viewModel by viewModels<M5ViewModal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHelpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }

    override fun initView() {
        //  aboutUs, termsAndConditions, privacyPolicy, faqs, help, contactDetails
        viewModel.cmsApi(accessToken = sharedPreference.accessToken, section = "contactDetails" )

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {
        viewModel.cmsApiResponse.observe(this) {
            binding.phoneNumber.text = it.data?.phoneNumber
            binding.emailAddress.text = it.data?.email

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