package com.cakecom.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.FaqItemBinding

class FaqAdapter(/*private val list: List<FaqResponse.Data>*/) :
    RecyclerView.Adapter<FaqAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: FaqItemBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FaqAdapter.ViewHolder {
        val binding = FaqItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FaqAdapter.ViewHolder, position: Int) {
//        val item = list[position]
        holder.binding.apply {
//            if (SharedPreferenceUtil.getInstance(root.context).language == "ar") {
//                tvQuestion.text = root.context.getString(R.string.faq_heading, (position + 1).toString(), item.question.ar)
//                tvAnswer.text = item.answer.ar
//            }else{
//                tvQuestion.text = root.context.getString(R.string.faq_heading, (position + 1).toString(), item.question.en)
//                tvAnswer.text = item.answer.en
//            }
//
            tvQuestion.setOnClickListener {
                tvAnswer.isVisible = tvAnswer.isVisible.not()
                arrowIcon.rotation =( arrowIcon.rotation +180f ).mod(360f)

                root.setBackgroundResource(if (tvAnswer.isVisible) R.drawable.bg_button_with_red_with_8dp else R.drawable.bg_outline_grey_white_solid_bg)
            }

            arrowIcon.setOnClickListener {
                tvAnswer.isVisible = tvAnswer.isVisible.not()
                arrowIcon.rotation =( arrowIcon.rotation +180f ).mod(360f)
                root.setBackgroundResource(if (tvAnswer.isVisible) R.drawable.bg_button_with_red_with_8dp else R.drawable.bg_outline_grey_white_solid_bg)
            }
        }
    }

    override fun getItemCount(): Int {
        return 10
    }
}