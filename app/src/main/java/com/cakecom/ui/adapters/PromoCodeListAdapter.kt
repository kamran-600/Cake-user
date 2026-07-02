package com.cakecom.ui.adapters

import android.content.Context
import android.os.Build
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.R
import com.cakecom.databinding.ItemPromocodeBinding
import com.cakecom.response.GetPromoCodeList
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.util.Locale

class PromoCodeListAdapter(
    private val context: Context,
    private val promocodeList: List<GetPromoCodeList.Data?>?,
    private var onClick: OnClickListener
) :
    RecyclerView.Adapter<PromoCodeListAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPromocodeBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemPromocodeBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return promocodeList?.size ?: 0
    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        //  val categoryItem = categoryList[position]
        holder.binding.apply {
            root.setOnClickListener {
                onClick.onClick(position, promocodeList?.get(position)?._id ?: "", 0)
            }

            tvPromoCodeName.text = promocodeList?.get(position)?.promoCode
            tvPromoCodeDescription.text = promocodeList?.get(position)?.descEn
            val zonedDateTime = ZonedDateTime.parse(promocodeList?.get(position)?.endDate)
            // Get the day and month
            val day = zonedDateTime.dayOfMonth
            val month = zonedDateTime.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
            val output = root.context.getString(R.string.expire_on, day.toString(), month)
            // Format the output
            tvExpireDate.text = output
        }
    }
}