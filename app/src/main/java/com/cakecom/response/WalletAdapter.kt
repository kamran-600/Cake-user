package com.cakecom.response

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.SingleLoyaltyPointsItemBinding
import com.cakecom.utils.formatDate
import com.cakecom.utils.formatDateWithMinute
import com.cakecom.utils.toDateAndTimeFormat
import com.cakecom.utils.toFormattedDate


class WalletAdapter(private val list: List<GetWalletHistoryResponse.Data.Transaction?>?) :
    RecyclerView.Adapter<WalletAdapter.ViewHolder>() {
    class ViewHolder(val binding: SingleLoyaltyPointsItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = SingleLoyaltyPointsItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return list?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list?.get(position)
        with(holder.binding) {
            val typeTxtColor = if (item?.transactionType == "credit") R.color.green else R.color.red
            val image = if (item?.transactionType == "credit") R.drawable.earned else R.drawable.refund
            Glide.with(root).load(image).placeholder(R.drawable.category_placeholder).into(ivImage)

            type.text = "#${item?.transactionId}"
            type.setTextColor(Color.BLACK)
            tvDate.text = item?.date?.formatDateWithMinute()

            tvTitle.apply {
                text = "KWD ${item?.amount}"
                setTextColor(resources.getColor(typeTxtColor, null))
            }

        }
    }


}