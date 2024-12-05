package com.cakecom.ui.changeRecipientLocation

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import com.cakecom.R
import com.cakecom.databinding.ActivityChangeRecipientLocationBinding
import com.cakecom.ui.SharedMapFragment
import com.cakecom.ui.savedAddress.SavedAddressActivity
import com.user.nuzul.base.BaseActivity

class ChangeRecipientLocationActivity : BaseActivity() {
    lateinit var binding: ActivityChangeRecipientLocationBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeRecipientLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
    }

    override fun initView() {
        //binding.rvSavedAddress.adapter = AddAddressAdapter(this)
        supportFragmentManager
            .beginTransaction()
            .replace(com.cakecom.R.id.mapFragment, SharedMapFragment(this))
            .commit()
    }

    override fun initControl() {
        binding.btnHouse.setOnClickListener {
            updateButtonStyles(binding.btnHouse)

        }
        binding.btnApartment.setOnClickListener {
            updateButtonStyles(binding.btnApartment)

        }
        binding.btnOffice.setOnClickListener {
            updateButtonStyles(binding.btnOffice)
        }
        binding.tvSelectFromSavedAddress.setOnClickListener {
            var intent = Intent(this, SavedAddressActivity::class.java)
            startActivityForResult(intent, 110)
        }
        binding.mBackButton.setOnClickListener { finish() }

    }

    private fun updateButtonStyles(selectedButton: TextView) {
        // Reset styles for all buttons
        val buttons = listOf(binding.btnHouse, binding.btnApartment, binding.btnOffice)
        buttons.forEach { button ->
            button.setTextColor(this.getColor(R.color.black))
            button.setBackgroundResource(R.drawable.bg_round_white_border_ea)
        }

        // Set styles for the selected button
        selectedButton.setTextColor(this.getColor(R.color.red))
        selectedButton.setBackgroundResource(R.drawable.bg_round_pink_red)
    }
}