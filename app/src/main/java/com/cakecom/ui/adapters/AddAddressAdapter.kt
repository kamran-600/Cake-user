package com.cakecom.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.ItemAddAddressBinding
import com.cakecom.response.GetAllAddressResponse

class AddAddressAdapter(
    val context: Context,
    var data: List<GetAllAddressResponse.Data?>?,
    var onClickItem: onClickItem

) :
    RecyclerView.Adapter<AddAddressAdapter.ViewHolder>() {
    private var selectedItem = RecyclerView.NO_POSITION

    inner class ViewHolder(val binding: ItemAddAddressBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemAddAddressBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return data?.size ?: 0
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            clMenu.isVisible = false
            tvUserName.text = data?.get(position)?.recipientName
            tvUserPhone.text =
                data?.get(position)?.countryCode + " " + data?.get(position)?.mobileNumber
            tvUserAddress.text =
                data?.get(position)?.houseNo + ", " + data?.get(position)?.street + ", " + data?.get(
                    position
                )?.area

            btnUserMenu.setOnClickListener {
                clMenu.isVisible = !clMenu.isVisible
            }
            tvEdit.setOnClickListener {
                clMenu.isVisible = !clMenu.isVisible
                onClickItem.selectaddress(
                    position = position,
                    where = "edit",
                    item = 0
                )
            }
            tvDelete.setOnClickListener {
                clMenu.isVisible = !clMenu.isVisible
                onClickItem.selectaddress(
                    position = position,
                    where = "delete",
                    item = 0
                )
            }
            root.setOnClickListener {
                onClickItem.selectaddress(
                    position = position,
                    where = "main",
                    item = 0,
                )
            }

        }
    }
}
interface onClickItem{
    fun selectaddress(position: Int,where:String,item:Int)
}

