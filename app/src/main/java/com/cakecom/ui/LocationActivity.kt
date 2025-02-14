package com.cakecom.ui

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.view.isVisible
import com.cakecom.R
import com.cakecom.databinding.ActivityLocationBinding
import com.cakecom.ui.changeRecipientLocation.ChangeRecipientLocationActivity
import com.cakecom.ui.savedAddress.SavedAddressActivity
import com.cakecom.utils.GPSTracker1
import com.cakecom.utils.statusBarTransparent
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.libraries.places.api.Places
import com.user.nuzul.base.BaseActivity
import java.io.IOException

class LocationActivity : BaseActivity(), OnMapReadyCallback,
    GoogleMap.OnMarkerClickListener {

    lateinit var binding: ActivityLocationBinding
    private var mFusedLocationClient: FusedLocationProviderClient? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var lastLocation: Location
    private var mMap: GoogleMap? = null
    private var liveLocation: GPSTracker1? = null

    private var countryName: String? = null
    private var fullAddress: String? = null
    private var postalCode: String? = null
    private var locale: String? = null
    private var state: String? = null
    private var district: String? = null
    private var locality: String? = null
    private var latitude: Double? = 0.0
    private var longitude: Double? = 0.0
    private var city: String = ""
    private var pinCode: String = ""

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()
        initView()
        initControl()

    }

    override fun initView() {
        Places.initialize(applicationContext, "AIzaSyBjxmWZmWFgU3yusr7_WZQBQFP9Sw0eFMQ")
        liveLocation = GPSTracker1(this, this)
        latitude = intent.getDoubleExtra("latitude", 0.0)
        longitude = intent.getDoubleExtra("longitude", 0.0)
        binding.tvSectorCBlock.text = intent.getStringExtra("selectedAddress")
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        mFusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        if (intent.getStringExtra("come") == "addAddress" ||
            intent.getStringExtra("comeFrom") == "savedAddress"
        ) {
            binding.selectFromSavedAddress.isVisible = false
        }

        binding.selectFromSavedAddress.setOnClickListener {
            startActivity(Intent(this, SavedAddressActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_FORWARD_RESULT
                putExtra("comeForSelectAddressForHome","comeForSelectAddressForHome")
            })
            finish()
        }

    }

    override fun initControl() {
        binding.mBackButton.setOnClickListener {
            finish()
        }
        binding.mConfirmLocation.setOnClickListener {
            mMap?.setOnMarkerClickListener(this)
            setUpMapOnCurrentLocation()
        }
        binding.btnConfirmLocation.setOnClickListener {

            if (intent.getStringExtra("comeFrom") == "savedAddress") {

                startActivity(Intent(this, ChangeRecipientLocationActivity::class.java).apply {
                    putExtra("longitude", longitude)
                    putExtra("latitude", latitude)
                    putExtra("comeFrom", "savedAddress")
                })
                finish()
            } else if (intent.getStringExtra("come") == "addAddress") {
                val mIntent = Intent().apply {
                    putExtra("countryName", countryName)
                    putExtra("state", state)
                    putExtra("fullAddress", fullAddress)
                    putExtra("postalCode", postalCode)
                    putExtra("locale", locale)
                    putExtra("locality", locality)
                    putExtra("latitude", latitude.toString())
                    putExtra("longitude", longitude.toString())
                    putExtra("district", district)
                    putExtra("pinCode", pinCode)
                    putExtra("city", city)
                    putExtra("address", fullAddress)
                    putExtra("come", "addAddress")
                }
                setResult(110, mIntent)
                finish()

            } else {
                val mIntent = Intent().apply {
                    putExtra("countryName", countryName)
                    putExtra("state", state)
                    putExtra("fullAddress", fullAddress)
                    putExtra("postalCode", postalCode)
                    putExtra("locale", locale)
                    putExtra("locality", locality)
                    putExtra("latitude", latitude.toString())
                    putExtra("longitude", longitude.toString())
                    putExtra("district", district)
                    putExtra("pinCode", pinCode)
                    putExtra("city", city)

                }
                setResult(Activity.RESULT_OK, mIntent)
                finish()
            }
        }

    }


    private fun setUpMapOnCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        mMap?.isMyLocationEnabled = true
        fusedLocationClient.lastLocation.addOnSuccessListener(this) { location ->
            // Got last known location. In some rare situations this can be null.
            if (location != null) {
                lastLocation = location
                //  latitude = location.latitude
                // longitude = location.longitude
                val currentLatLng = LatLng(location.latitude, location.longitude)
                placeMarkerOnMap(currentLatLng)
                mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 19f))

                mMap?.setOnCameraChangeListener {
                    it.target.latitude
                    placeMarkerOnMap(it.target)
                }
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap!!.uiSettings.isZoomControlsEnabled = false
        mMap!!.uiSettings.isMyLocationButtonEnabled = false
        mMap!!.setOnMarkerClickListener(this)

        setUpMap()
    }

    private fun getAddress(latLng: LatLng): String {
        // 1
        val geocoder = Geocoder(this)
        val addresses: List<Address>?
        val address: Address?
        var addressText = ""

        try {
            // 2
            addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
            // 3
            if (!addresses.isNullOrEmpty()) {
                address = addresses[0]
                binding.tvSectorCBlock.text = address.getAddressLine(0)

                for (i in 0 until address.maxAddressLineIndex) {
                    addressText += if (i == 0) address.getAddressLine(i) else "\n" + address.getAddressLine(
                        i
                    )
                }

                if (addresses.isNullOrEmpty().not()) {

                    if (addresses[0].adminArea!= null){
                        state = addresses[0].adminArea ?: ""
                    }

                    if (addresses[0].locale != null) {
                        locale = addresses[0].locale.toString () ?: ""
                    }

                    if (addresses[0].subLocality!= null){
                        locality = addresses[0].subLocality ?: ""
                    }
                    if (address.getAddressLine(0)!= null){
                        fullAddress = address.getAddressLine(0) ?: ""
                    }

                    if (addresses[0].countryName!= null){
                        countryName = addresses[0].countryName ?: ""
                    }

                    if (addresses[0].subAdminArea!= null){
                        district = addresses[0].subAdminArea ?: ""
                    }
                    if (addresses[0].locality!= null){
                        city = addresses[0].locality ?: ""
                    }

                    latitude = addresses[0].latitude ?: 0.0
                    longitude = addresses[0].longitude ?: 0.0

                    Log.i("TAG", "locale: $locale")

                    if (address.postalCode != null) {
                        pinCode = address.postalCode
                    }

                }

            }
        } catch (e: IOException) {
            e.localizedMessage?.let { Log.e("MapsActivity", it) }
        }

        return addressText
    }

    private fun setUpMap() {
        if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        mMap?.isMyLocationEnabled = true
        fusedLocationClient.lastLocation.addOnSuccessListener(this) { location ->
            // Got last known location. In some rare situations this can be null.
            if (location != null) {
                lastLocation = location
                //  latitude = location.latitude
                // longitude = location.longitude
                val currentLatLng = if (latitude == 0.0 || longitude == 0.0) {
                    LatLng(lastLocation.latitude, lastLocation.longitude)
                } else {
                    LatLng(latitude ?: 0.0, longitude ?: 0.0)
                }

                placeMarkerOnMap(currentLatLng)
                mMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 19f))

                mMap?.setOnCameraChangeListener {
                    it.target.latitude
                    placeMarkerOnMap(it.target)
                }
            }
        }
    }

    override fun onMarkerClick(p0: Marker): Boolean {
        return true
    }

    private fun placeMarkerOnMap(location: LatLng?) {

        if (location != null) {
            val markerOptions = MarkerOptions().position(location).draggable(true)
            val titleStr = getAddress(location)  // add these two lines
            markerOptions.title(titleStr)
        }
    }
}