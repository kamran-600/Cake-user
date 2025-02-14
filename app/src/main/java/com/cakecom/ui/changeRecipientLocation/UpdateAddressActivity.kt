package com.cakecom.ui.changeRecipientLocation

import ConstantsUtil
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.ActivityChangeRecipientLocationBinding
import com.cakecom.databinding.PopupLayoutBinding
import com.cakecom.response.CreateAddressRequest
import com.cakecom.ui.DestinationLatLng
import com.cakecom.ui.savedAddress.SavedAddressActivity
import com.cakecom.utils.checkInternet
import com.cakecom.utils.showToast
import com.cakecom.viewModels.AddressViewModel
import com.user.nuzul.base.BaseActivity

class UpdateAddressActivity : BaseActivity() {
    lateinit var binding: ActivityChangeRecipientLocationBinding
    lateinit var viewModel: AddressViewModel
    var type = 1
    var id = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangeRecipientLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
        observer()


    }

    override fun initView() {
        viewModel = ViewModelProvider(this)[AddressViewModel::class.java]
        if (intent.getStringExtra("come") == "edit") {
            id = intent.getStringExtra("id").toString()
            viewModel.getAddressById(
                url = ConstantsUtil.urlBase + ConstantsUtil.getByIdAddress + id,
                accessToken = sharedPreference.accessToken
            )
            binding.checkSaveThisAddress.isChecked = true
            binding.mapFragment.isVisible = false
            binding.btnSelectDropAddress.isVisible = false
            binding.tvSelectFromSavedAddress.isVisible = false
            binding.checkSaveThisAddress.isVisible = false
            binding.tvSelectYourLocation.text = getString(R.string.personal_details)
            binding.tvRecipient.text = getString(R.string.location_details)
            binding.btnConfirm.text = getString(R.string.update)
        }
    }

    override fun initControl() {
        binding.mBackButton.setOnClickListener { finish() }
        binding.btnConfirm.setOnClickListener {
            if (validation()) {
                viewModel.updateAddress(
                    url = ConstantsUtil.urlBase + ConstantsUtil.updateAddress + id,
                    accessToken = sharedPreference.accessToken, request = CreateAddressRequest(
                        additionalInfo = binding.etAdditionalDirection.text.toString(),
                        area = binding.etArea.text.toString(),
                        houseNo = binding.etFlatNumber.text.toString(),
                        countryCode = binding.etCode.selectedCountryCodeWithPlus,
                        lat = DestinationLatLng.currentLat,
                        long = DestinationLatLng.currentLng,
                        mobileNumber = binding.etAcMobileNumber.text.toString().trim(),
                        recipientName = binding.etRecipientName.text.toString().trim(),
                        residenceNumber = binding.etAcMobileNumber.text.toString().trim(),
                        save = binding.checkSaveThisAddress.isChecked,
                        street = binding.etStreet.text.toString(),
                        type = type
                    )
                )
            } else checkInternet()

        }
        binding.btnHouse.setOnClickListener {
            type = 1
            updateButtonStyles(binding.btnHouse)

        }
        binding.btnApartment.setOnClickListener {
            type = 2
            updateButtonStyles(binding.btnApartment)

        }
        binding.btnOffice.setOnClickListener {
            type = 3
            updateButtonStyles(binding.btnOffice)
        }
    }

    fun observer() {
        viewModel.getAddressByIdResponse.observe(this) {
            //showToast(it.message.toString())
            var data = it.data
            binding.etAdditionalDirection.setText(data?.additionalInfo.toString())
            binding.etArea.setText(data?.area.toString())
            binding.etFlatNumber.setText(data?.houseNo.toString())
            binding.etStreet.setText(data?.street.toString())
            binding.etAcMobileNumber.setText(data?.residenceNumber.toString())
            binding.etRecipientName.setText(data?.recipientName.toString())
            binding.etCode.setCountryForPhoneCode(data?.countryCode?.toInt() ?: 0)
            binding.checkSaveThisAddress.isChecked = data?.save == true
            when (data?.type) {
                1 -> {
                    type = 1
                    binding.btnHouse.performClick()
                }

                2 -> {
                    type = 2
                    binding.btnApartment.performClick()
                }

                3 -> {
                    type = 3
                    binding.btnOffice.performClick()
                }
            }


        }
        viewModel.createAddressResponse.observe(this) {
            addAddressSuccessful()
        }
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

    fun validation(): Boolean {
        if (binding.etRecipientName.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_recipient_name))
            return false
        } else if (binding.etAcMobileNumber.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_phone_number))
            return false
        } else if (binding.etAcMobileNumber.text?.length!! < 7) {
            showToast(getString(R.string.mobile_number_should_be_of_minimum_7_digits_long))
            return false
        } else if (binding.etFlatNumber.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_flat_number))
            return false
        } else if (binding.etStreet.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_street))
            return false
        } else if (binding.etArea.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_area))
            return false
        } else if (binding.etAdditionalDirection.text.toString().isEmpty()) {
            showToast(getString(R.string.please_enter_additional_direction))
            return false
        }
        return true

    }

    fun addAddressSuccessful() {
        val dialogBuilder = AlertDialog.Builder(this)
        var popBinding: PopupLayoutBinding =
            PopupLayoutBinding.inflate(layoutInflater)
        dialogBuilder.setView(popBinding.root)
        dialogBuilder.setCancelable(false)
        // Create and show the AlertDialog
        val alertDialog = dialogBuilder.create()
        alertDialog.show()
        // Customize the AlertDialog's background
        popBinding.tvPermissionHeading.text = getString(R.string.address_updated_successfully)
        popBinding.tvArabic.isVisible = false
        popBinding.popupImageView.setImageDrawable(this.getDrawable(R.drawable.success))
        Handler().postDelayed(Runnable {
            alertDialog.dismiss()
            var intent = Intent(this, SavedAddressActivity::class.java)
            setResult(111,intent)
            finish()
        }, 2000)

    }
}