package com.cakecom.ui.notification

import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityNotificationBinding
import com.cakecom.request.ReadNotificationRequest
import com.cakecom.utils.setStatusBarTextColor
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.HomeViewModel
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity


class NotificationActivity : BaseActivity() {
    lateinit var binding: ActivityNotificationBinding

    lateinit var model: HomeViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
        observer()
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)
//        }
    }

    override fun initView() {
        model = ViewModelProvider(this)[HomeViewModel::class.java]
        model.notificationListApi(accesstoken = sharedPreference.accessToken)

    }

    override fun initControl() {
        binding.ivBack.setOnClickListener { finish() }

    }

    private fun observer() {

        model.notificationListRespone.observe(this) {
            binding.notificationRecyclerView.adapter =
                NotificationAdapter(it?.data?.notifications, object : potisionListener {
                    override fun onPotision(position: Int, notId: String, isRead: Boolean) {
                        if (!isRead) {
                            model.readNotificationApi(
                                accesstoken = sharedPreference.accessToken,
                                request = ReadNotificationRequest(id = notId)
                            )

                        }

                    }

                })


        }
        model.readNotificationResponse.observe(this) {
            showToast(it?.message.toString())
            model.notificationListApi(accesstoken = sharedPreference.accessToken)

        }
        model.progress.observe(this) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(this, false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }
        model.error.observe(this) {
            ErrorUtil.showError(this, it)
        }

    }
}

