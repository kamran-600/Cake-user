package com.cakecom.ui.fragment

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.cakecom.databinding.FragmentProfileBinding
import com.cakecom.ui.LoginActivity
import com.cakecom.ui.OrderActivity
import com.cakecom.ui.OrderDetailActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.showToast
import com.cakecom.viewModels.LoginViewModel


class ProfileFragment : Fragment() {
    lateinit var model: LoginViewModel
    lateinit var binding: FragmentProfileBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentProfileBinding.inflate(layoutInflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initControl()
        observer()
    }

    private fun initControl() {
        binding.apply {
            logout.setOnClickListener {
                model.httpLogout(SharedPreference.get(requireContext()).accessToken)
            }
            myOrder.setOnClickListener {moveToActivity(OrderActivity::class.java)}
        }
    }

    private fun observer() {
        model.responseLogout.observe(viewLifecycleOwner) {
            SharedPreference.instance?.loggedIn = ""
            SharedPreference.instance?.loginIN = ""
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finishAffinity()
        }
    }

    private fun initView() {
        model = ViewModelProvider(this)[LoginViewModel::class.java]
    }

    private fun moveToActivity(destination: Class<out Activity>) {
        val intent = Intent(requireContext(), destination)
        startActivity(intent)
    }

}