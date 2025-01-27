package com.cakecom.ui.savedAddress

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.cakecom.R
import com.cakecom.databinding.ActivityAutocompleBinding
import com.cakecom.databinding.ActivitySavedAddressBinding
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.widget.AutocompleteSupportFragment
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener

class AutocompleActivity : AppCompatActivity() {
    lateinit var binding: ActivityAutocompleBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAutocompleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initControl()
    }

    private fun initControl() {

    }

    private fun initView() {
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, "AIzaSyA4L_dBeJDWuqtBT9ZOOUhjigbh6Lxi43s")
        }
        val autocompleteFragment = supportFragmentManager.findFragmentById(R.id.autocomplete_fragment)
                as AutocompleteSupportFragment

        autocompleteFragment.setPlaceFields(
            listOf(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG)
        )

        autocompleteFragment.setOnPlaceSelectedListener(object : PlaceSelectionListener {
            override fun onPlaceSelected(place: Place) {
                // Handle the selected place

                var intent = Intent()
                intent.putExtra("lat", place.latLng?.latitude.toString() )
                intent.putExtra("lng", place.latLng?.longitude.toString())
                intent.putExtra("name", place.displayName?.toString())
                setResult(111, intent)
                finish()
            }

            override fun onError(status: com.google.android.gms.common.api.Status) {
                // Handle the error
                Log.e("PlaceError", "An error occurred: $status")
            }
        })
    }

}