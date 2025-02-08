package com.cakecom.ui.pagingSource

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.cakecom.databinding.LoaderLayoutBinding

class LoaderAdapter : LoadStateAdapter<LoaderAdapter.ViewHolder>() {
    class ViewHolder(val binding: LoaderLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onBindViewHolder(holder: ViewHolder, loadState: LoadState) {

        holder.binding.progressBar.isVisible = loadState is LoadState.Loading

    }

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState): ViewHolder {
        val binding =
            LoaderLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

}