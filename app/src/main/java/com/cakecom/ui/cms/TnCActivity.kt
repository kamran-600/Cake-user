package com.cakecom.ui.cms

import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.core.text.HtmlCompat
import com.cakecom.R
import com.cakecom.databinding.ActivityTnCBinding
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class TnCActivity : BaseActivity() {

    private lateinit var binding : ActivityTnCBinding
    private val viewModel by viewModels<M5ViewModal>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTnCBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }

    override fun initView() {
        //  aboutUs, termsAndConditions, privacyPolicy, faqs, help, contactDetails

        if (intent.hasExtra("forPrivacyPolicy")){
            binding.title.text =  getString(R.string.privacy_policy)
            viewModel.cmsApi(sharedPreference.accessToken, "privacyPolicy")
        }else{
            viewModel.cmsApi(sharedPreference.accessToken,"termsAndConditions")
        }

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun observer() {
        viewModel.cmsApiResponse.observe(this) {
            val content =  if(sharedPreference.laguageSelected == "ar"){
                HtmlCompat.fromHtml(it.data?.arabic?.trim() ?: "", HtmlCompat.FROM_HTML_MODE_LEGACY)
            }else{
                HtmlCompat.fromHtml(it.data?.english?.trim() ?: "", HtmlCompat.FROM_HTML_MODE_LEGACY)
            }
            binding.content.text = content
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