package com.cakecom.ui.complainTicket

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import com.bumptech.glide.disklrucache.DiskLruCache.Value
import com.cakecom.R
import com.cakecom.databinding.ActivityComplainTicketBinding
import com.cakecom.ui.adapters.ComplaintTickerAdapter
import com.cakecom.ui.adapters.LoyaltyPointAdapter
import com.cakecom.utils.statusBarTransparent
import com.user.nuzul.base.BaseActivity

class ComplainTicketActivity : BaseActivity() {

    private lateinit var binding : ActivityComplainTicketBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplainTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()
    }

    override fun initView() {
        binding.rvViewTickets.adapter = ComplaintTickerAdapter()

        binding.tvGenerateNew.setOnClickListener {
            binding.tvGenerateNew.animateTab()
            binding.clGenerateNew.isVisible = true
            binding.rvViewTickets.isVisible = false
        }
        binding.tvViewTickets.setOnClickListener {
            binding.tvViewTickets.animateTab()
            binding.clGenerateNew.isVisible = false
            binding.rvViewTickets.isVisible = true
        }
    }

    private fun TextView.animateTab(){

        binding.tvGenerateNew.setTextColor(resources.getColor(R.color.black, null))
        binding.tvViewTickets.setTextColor(resources.getColor(R.color.black, null))

        this.setTextColor(resources.getColor(R.color.red, null))


        val fromWidth = binding.view.width
        val toWidth = this.width

        val widthAnimator = ValueAnimator.ofInt(fromWidth , toWidth)


        val fromX = binding.view.x
        val toX = this.x
        val xAnimator = ObjectAnimator.ofFloat(binding.view, View.X, fromX, toX )

        AnimatorSet().apply {
            playTogether(widthAnimator, xAnimator)
            duration = 200L
            start()
        }
    }

    override fun initControl() {
        binding.ivBack.setOnClickListener {
            finish()
        }
    }
}