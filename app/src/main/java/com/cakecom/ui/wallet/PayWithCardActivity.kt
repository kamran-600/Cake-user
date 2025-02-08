package com.cakecom.ui.wallet

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.InputFilter
import androidx.activity.viewModels
import androidx.core.view.isVisible
import com.cakecom.R
import com.cakecom.databinding.ActivityPayWithCardBinding
import com.cakecom.response.WalletAdapter
import com.cakecom.utils.nameInputFilter
import com.cakecom.viewModels.M5ViewModal
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class PayWithCardActivity : BaseActivity() {

    private lateinit var binding: ActivityPayWithCardBinding
    private val viewModel by viewModels<M5ViewModal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPayWithCardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()

    }


    override fun initView() {
        binding.etCardHolderName.filters = arrayOf(nameInputFilter, InputFilter.LengthFilter(50))

    }

    override fun initControl() {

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

}