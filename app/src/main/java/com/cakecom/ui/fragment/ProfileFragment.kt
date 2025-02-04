package com.cakecom.ui.fragment

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.cakecom.R
import com.cakecom.databinding.FragmentProfileBinding
import com.cakecom.response.WalletAdapter
import com.cakecom.ui.EditProfileActivity
import com.cakecom.ui.LanguaugeActivity
import com.cakecom.ui.LoginActivity
import com.cakecom.ui.OrderActivity
import com.cakecom.ui.OrderDetailActivity
import com.cakecom.ui.SettingActivity
import com.cakecom.ui.cms.HelpActivity
import com.cakecom.ui.complainTicket.ComplainTicketActivity
import com.cakecom.ui.loyaltyPoints.LoyaltyPointsActivity
import com.cakecom.ui.refunds.RefundManagementActivity
import com.cakecom.ui.wallet.WalletActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.showToast
import com.cakecom.viewModels.LoginViewModel
import com.hbb20.CountryCodePicker.Language


class ProfileFragment : Fragment() {
    lateinit var model: LoginViewModel
    lateinit var binding: FragmentProfileBinding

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
        with(binding) {
            logout.setOnClickListener {
                model.httpLogout(SharedPreference.get(requireContext()).accessToken)
            }
            myOrder.setOnClickListener {moveToActivity(OrderActivity::class.java)}

            clLoyalty.setOnClickListener {
                moveToActivity(LoyaltyPointsActivity::class.java)
            }
            ticket.setOnClickListener {
                moveToActivity(ComplainTicketActivity::class.java)
            }
            refund.setOnClickListener {
                moveToActivity(RefundManagementActivity::class.java)
            }
            getHelp.setOnClickListener {
                moveToActivity(HelpActivity::class.java)
            }
            setting.setOnClickListener {
                moveToActivity(SettingActivity::class.java)
            }
            go.setOnClickListener {
                moveToActivity(EditProfileActivity::class.java)
            }
            wallet.setOnClickListener {
                moveToActivity(WalletActivity::class.java)
            }

            clLanguage.setOnClickListener {
                startActivity(Intent(requireContext(), LanguaugeActivity::class.java)
                    .putExtra("forChangeLanguage", true))
            }


        }
    }

    private fun observer() {
        model.responseLogout.observe(viewLifecycleOwner) {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finishAffinity()
            SharedPreference.instance?.removePreferences()
        }
    }

    private fun initView() {
        model = ViewModelProvider(this)[LoginViewModel::class.java]


    }

    @SuppressLint("SetTextI18n")
    override fun onResume() {
        super.onResume()
        Glide.with(this).load(SharedPreference.get(requireContext()).profileImage).placeholder(R.drawable.profile_g).into(binding.img)
        binding.name.text = SharedPreference.get(requireContext()).firstName+" " +SharedPreference.get(requireContext()).lastName
        binding.number.text =  if (SharedPreference.get(requireContext()).countryCode.isNotEmpty()) {
            SharedPreference.get(requireContext()).countryCode+"-" +SharedPreference.get(requireContext()).phoneNo
        }else SharedPreference.get(requireContext()).phoneNo

    }

    private fun moveToActivity(destination: Class<out Activity>) {
        val intent = Intent(requireContext(), destination)
        startActivity(intent)
    }

}