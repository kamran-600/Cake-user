package com.cakecom.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.cakecom.R
import com.cakecom.databinding.FragmentHomeBinding
import com.cakecom.ui.LoginActivity
import com.cakecom.ui.adapters.AnniversaryCollectionAdapter
import com.cakecom.ui.adapters.TrendingCollectionAdapter
import com.cakecom.ui.adapters.ValentineCollectionAdapter
import com.cakecom.ui.adapters.ViewPagerAdapterHomeScreen


class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.ivNotification.setOnClickListener {
            startActivity(Intent(requireContext(),LoginActivity::class.java))
            requireActivity().finishAffinity()

        }
        //View Pager setup
        binding.viewPager.adapter = ViewPagerAdapterHomeScreen()
        binding.dotIndicator.attachTo(binding.viewPager)

        //Selector setup
        binding.ivCake.setOnClickListener {
            binding.tvValentineCollection.text="Birthday Collection"
            binding.tvAnniversaryCollection.text="Cartoon Collection"
            binding.tvTrendingCollection.text="Retor Collection"
            binding.rvValentineCollection.adapter = ValentineCollectionAdapter(R.drawable.birthday_cake)
            binding.rvAnniversaryCollection.adapter = AnniversaryCollectionAdapter(R.drawable.image_two)
            binding.rvTrendingCollection.adapter = TrendingCollectionAdapter(R.drawable.image_two)
            binding.ivFlower.isSelected = false
            it.isSelected = true
        }
        binding.ivFlower.setOnClickListener {
            binding.tvValentineCollection.text="Valentine Collection"
            binding.tvAnniversaryCollection.text="Anniversary Collection"
            binding.tvTrendingCollection.text="Trending Collection"
            binding.rvValentineCollection.adapter = ValentineCollectionAdapter(R.drawable.image_two)
            binding.rvAnniversaryCollection.adapter = AnniversaryCollectionAdapter(R.drawable.image_two)
            binding.rvTrendingCollection.adapter = TrendingCollectionAdapter(R.drawable.image_two)
            binding.ivCake.isSelected = false
            it.isSelected = true
        }
        binding.ivCake.performClick()

    }



}