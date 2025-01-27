package com.cakecom.ui.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.cakecom.R

class OnboardingFragment(private val imageRes: Int, private val title: String, private val description: String) : Fragment(R.layout.fragment_onboarding)
{

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.imageView).setImageResource(imageRes)
        view.findViewById<TextView>(R.id.textTitle).text = title
        view.findViewById<TextView>(R.id.textDescription).text = description
    }
}