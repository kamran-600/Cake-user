package com.cakecom.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.cakecom.R
import com.cakecom.databinding.ActivityHelpBinding
import com.cakecom.databinding.ActivitySettingBinding
import com.cakecom.databinding.CustomDialogWithButtonBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.cakecom.request.UpdateProfileRequest
import com.cakecom.ui.adapters.LoyaltyPointAdapter
import com.cakecom.ui.cms.FaqActivity
import com.cakecom.ui.cms.TnCActivity
import com.cakecom.ui.savedAddress.SavedAddressActivity
import com.cakecom.utils.showSuccessDialog
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SettingActivity : BaseActivity() {

    private lateinit var binding: ActivitySettingBinding
    private val viewModel by viewModels<M5ViewModal>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
    }

    override fun initView() {
        binding.tNc.setOnClickListener {
            startActivity(Intent(this, TnCActivity::class.java))
        }

        binding.privacyPolicy.setOnClickListener {
            startActivity(
                Intent(this, TnCActivity::class.java)
                    .putExtra("forPrivacyPolicy", true)
            )
        }
        binding.faqs.setOnClickListener {
            startActivity(Intent(this, FaqActivity::class.java))
        }
        binding.savedAddresses.setOnClickListener {
            startActivity(Intent(this, SavedAddressActivity::class.java).putExtra("comeFromSettings", true))
        }

        binding.share.setOnClickListener {
            shareApp()
        }

        binding.deleteAccount.setOnClickListener {

            val dialogBuilder = MaterialAlertDialogBuilder(this)
            val popBinding = CustomDialogWithButtonBinding.inflate(layoutInflater)
            dialogBuilder.setView(popBinding.root)
            val alertDialog = dialogBuilder.create()
            alertDialog.show()
            popBinding.tvSubtitle.text = getString(R.string.you_want_to_delete_account)

            popBinding.btnDiscard.setOnClickListener {
                alertDialog.dismiss()
            }

            popBinding.btnDelete.setOnClickListener {
                alertDialog.dismiss()
                viewModel.deleteAccountApi(sharedPreference.accessToken)
            }


        }

        binding.notification.setOnClickListener {
            if (it.tag == "unchecked") { // tag is by default set unchecked in xml
                viewModel.updateProfileApi(sharedPreference.accessToken,
                    request = UpdateProfileRequest(
                        notification = true
                    ))
            } else {
                viewModel.updateProfileApi(sharedPreference.accessToken,
                    request = UpdateProfileRequest(
                        notification = false
                    ))
            }
        }

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun shareApp() {
        val appPackageName = applicationContext.packageName
        val shareText =
            getString(
                R.string.check_out_this_amazing_app_https_play_google_com_store_apps_details_id,
                appPackageName
            )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_app_using)))
    }

    private fun observer() {
        viewModel.deleteAccountApiResponse.observe(this) {
            startActivity(Intent(this, LoginActivity::class.java))
            sharedPreference.removePreferences()
            finishAffinity()
        }

        viewModel.updateProfileApiResponse.observe(this) {
            sharedPreference.notification = it.data?.notification == true

            if (sharedPreference.notification) { // tag is by default set unchecked in xml
                binding.notification.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.notification_settings,
                    0,
                    R.drawable.toggle_on, 0
                )
                binding.notification.tag = "checked"
            } else {
                binding.notification.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.notification_settings,
                    0,
                    R.drawable.toggle_off, 0
                )

                binding.notification.tag = "unchecked"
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


    override fun onResume() {
        super.onResume()

        if (sharedPreference.notification) { // tag is by default set unchecked in xml
            binding.notification.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.notification_settings,
                0,
                R.drawable.toggle_on, 0
            )

            binding.notification.tag = "checked"
        } else {
            binding.notification.setCompoundDrawablesWithIntrinsicBounds(
                R.drawable.notification_settings,
                0,
                R.drawable.toggle_off, 0
            )

            binding.notification.tag = "unchecked"
        }
    }
}