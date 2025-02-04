package com.cakecom.ui.complainTicket

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.paging.LoadState
import com.cakecom.R
import com.cakecom.databinding.ActivityComplainTicketBinding
import com.cakecom.ui.adapters.ComplaintTickerAdapter
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.M5ViewModal
import com.user.chor.utils.ProgressDialogUtils
import com.user.nuzul.base.BaseActivity

class ComplainTicketActivity : BaseActivity() {

    private lateinit var binding: ActivityComplainTicketBinding
    private val viewModel by viewModels<M5ViewModal>()

    private lateinit var ticketAdapter : ComplaintTickerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplainTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
    }

    override fun initView() {

        ticketAdapter  =ComplaintTickerAdapter()
        binding.rvViewTickets.adapter = ticketAdapter

        ticketAdapter.addLoadStateListener{loadState ->
            ProgressDialogUtils.getInstance().hideProgress()
            when(loadState.refresh){
                is LoadState.Error -> {
                    val error = "Error : ${(loadState.refresh as LoadState.Error).error.message}"
                    showToast(error)
                }
                LoadState.Loading -> {
                    ProgressDialogUtils.getInstance().showProgress(this, false)
                }
                is LoadState.NotLoading -> {
                    // success
                    Log.d("TAG",ticketAdapter.itemCount.toString())
                    binding.tvNoDataFound.isVisible = ticketAdapter.itemCount == 0

                }
            }
        }



        binding.tvGenerateNew.setOnClickListener {

            if (binding.clGenerateNew.isVisible.not()) {

                binding.tvGenerateNew.animateTab()
                val anim1 = AnimationUtils.loadAnimation(this, R.anim.activity_slide_in_reverse)
                binding.clGenerateNew.startAnimation(anim1)

                val anim2 = AnimationUtils.loadAnimation(this, R.anim.activity_slide_out_reverse)
                binding.rvViewTickets.startAnimation(anim2)

                binding.clGenerateNew.isVisible = true
                binding.rvViewTickets.isVisible = false
                binding.tvNoDataFound.isVisible = false
            }
        }

        binding.tvViewTickets.setOnClickListener {

            if (binding.rvViewTickets.isVisible.not()) {

                binding.tvViewTickets.animateTab()

                val anim1 = AnimationUtils.loadAnimation(this, R.anim.activity_slide_in)
                binding.rvViewTickets.startAnimation(anim1)

                val anim2 = AnimationUtils.loadAnimation(this, R.anim.activity_slide_out)
                binding.clGenerateNew.startAnimation(anim2)

                binding.clGenerateNew.isVisible = false
                binding.rvViewTickets.isVisible = true

                viewModel.getComplaintsApi(sharedPreference.accessToken).observe(this){
                    ticketAdapter.submitData(lifecycle,it)

                }

            }

        }


    }

    private fun TextView.animateTab() {

        binding.tvGenerateNew.setTextColor(resources.getColor(R.color.black, null))
        binding.tvViewTickets.setTextColor(resources.getColor(R.color.black, null))

        this.setTextColor(resources.getColor(R.color.red, null))


        val fromWidth = binding.view.width
        val toWidth = this.width

        val widthAnimator = ValueAnimator.ofInt(fromWidth, toWidth)


        val fromX = binding.view.x
        val toX = this.x
        val xAnimator = ObjectAnimator.ofFloat(binding.view, View.X, fromX, toX)

        AnimatorSet().apply {
            playTogether(widthAnimator, xAnimator)
            duration = 250L
            start()
        }
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

}