package com.cakecom.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.SingleLoyaltyPointsItemBinding
import com.cakecom.response.LoyaltyPointsHistoryResponse
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class LoyaltyPointAdapter(private val list: List<LoyaltyPointsHistoryResponse.Data.Transaction?>?) :
    RecyclerView.Adapter<LoyaltyPointAdapter.ViewHolder>() {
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
        // 0 -> Credit, 1 -> Debit, 2 -> Refund
        with(holder.binding) {
            val typeTxt = if (item?.transactionType == 0) root.context.getString(R.string.earn) else if (item?.transactionType == 1) root.context.getString(R.string.redeem) else root.context.getString(R.string.refund)
            val typeTxtColor = if (item?.transactionType == 0) R.color.green else if (item?.transactionType == 1) R.color.red else R.color.red
            val image = if (item?.transactionType == 0) R.drawable.earned else if (item?.transactionType == 1) R.drawable.redeemed else R.drawable.refund
            Glide.with(root).load(image).placeholder(R.drawable.category_placeholder).into(ivImage)

            tvTitle.text = root.context.getString(R.string.points_, item?.points.toString())
            tvDate.text = item?.createdAt?.get12thJune2025Date()

            type.apply {
                text = typeTxt
                setTextColor(resources.getColor(typeTxtColor, null))
            }

        }
    }

    private fun String?.get12thJune2025Date() : String{
        val instant = Instant.parse(this)

        // Format the Instant to a human-readable date
        val formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy")
            .withZone(ZoneId.of("UTC"))

        return formatter.format(instant)
    }

}