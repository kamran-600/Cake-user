package com.cakecom.ui.fragment

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import com.cakecom.R
import com.cakecom.databinding.FragmentHomeBinding
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.ui.AllCategoryActivity
import com.cakecom.ui.FavouriteActivity
import com.cakecom.ui.HomeActivity
import com.cakecom.ui.LocationActivity
import com.cakecom.ui.LoginActivity
import com.cakecom.ui.adapters.CategoryAdapter
import com.cakecom.ui.adapters.ViewPagerAdapterHomeScreen
import com.cakecom.ui.productCustomization.ProductCustomizationActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
import com.cakecom.utils.statusBarTransparent
import com.cakecom.viewModels.HomeViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import com.user.busbooking.utils.ErrorUtil
import com.user.chor.utils.NetworkUtil
import com.user.chor.utils.ProgressDialogUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

@Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
class HomeFragment : Fragment(), View.OnClickListener {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var viewModel: HomeViewModel
    var countryName: String? = null
    var fullAddress: String? = null
    var postalCode: String? = null
    private var locale: String? = null
    var state: String? = null
    var district: String? = null
    var locality: String? = null
    var latitude: Double? = 0.0
    var longitude: Double? = 0.0
    var city: String = ""
    private var pinCode: String = ""
    private var categoryAdapter: CategoryAdapter? = null
    private var categoryGroupList = ArrayList<ResponseGroupByCategory.Data?>()
    private var selectedLatitute: Double? = 0.0
    private var selectedLongitute: Double? = 0.0
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val locationPermissionCode = 1000
    private var searchJob: Job? = null
    private var type = "cake"
    private lateinit var locationManager: LocationManager
    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(layoutInflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
        initViews()
        initControl()
        observer()
    }

    private fun initViews() {
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        binding.viewFlower.setBackgroundResource(R.drawable.dark_bg)
        binding.viewCake.setBackgroundResource(R.drawable.bg_outline_red)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireContext())
        // locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        locationManager =
            requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager

        // Check for location permission
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getLastLocation()
        } else {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                locationPermissionCode
            )
        }

        // Create location request
        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000 // 5 seconds interval
        ).setMinUpdateIntervalMillis(5000) // Min update interval
            .build()
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    if ((selectedLatitute == 0.0) && (selectedLongitute == 0.0)) {

                        // Get latitude and longitude
                        selectedLatitute = location.latitude
                        selectedLongitute = location.longitude

                        binding.tvSectorNoida.text = getCurrentAddressFromLatLong(
                            context = requireContext(),
                            latitude = selectedLatitute ?: 0.0,
                            longitude = selectedLongitute ?: 0.0
                        )

                    } else {

                        fusedLocationClient.removeLocationUpdates(locationCallback)
                    }

                    // Use the location data
                    //   println("Latitude: $latitude, Longitude: $longitude")
                }
            }
        }

        binding.etvSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                // Cancel any previous job if still active
                searchJob?.cancel()

                // Start a new coroutine job with a 2-second delay
                searchJob = CoroutineScope(Dispatchers.Main).launch {
                    delay(200) // Wait for 2 seconds
                    s?.let {
                        if (it.isNotEmpty()) {
                            hitCategoryApi(type, it.toString())
                        } else {
                            hitCategoryApi(type, "")
                        }
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Check for location permission
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            getLastLocation()
        } else {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                locationPermissionCode
            )
        }

        hitCategoryApi(type, "")
        binding.viewPager.adapter = ViewPagerAdapterHomeScreen()
        binding.dotIndicator.attachTo(binding.viewPager)
    }

    private fun initControl() {
        binding.ivCake.setOnClickListener(this)
        binding.ivFlower.setOnClickListener(this)
        binding.ivNotification.setOnClickListener(this)
        binding.ivYourLocation.setOnClickListener(this)
        binding.tvSectorNoida.setOnClickListener(this)
        binding.tvSectorNoida.setOnClickListener(this)
        binding.ivAddToWishList.setOnClickListener(this)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {
            R.id.ivAddToWishList -> {
                startActivity(Intent(requireContext(), FavouriteActivity::class.java))
            }

            R.id.tvSectorNoida, R.id.ivYourLocation -> {
                val intent = Intent(requireContext(), LocationActivity::class.java).apply {
                    putExtra("ChangeLocation", "ChangeLocation")
                    putExtra("latitude", selectedLatitute)
                    putExtra("longitute", selectedLongitute)
                    putExtra("selectedAddress", binding.tvSectorNoida.text.toString())
                }
                startActivityForResult(intent, 786)
            }

            R.id.ivCake -> {
                type = "cake"
                hitCategoryApi(type, "")
                binding.viewFlower.setBackgroundResource(R.drawable.dark_bg)
                binding.viewCake.setBackgroundResource(R.drawable.bg_outline_red)
            }

            R.id.ivFlower -> {
                type = "flower"
                hitCategoryApi(type, "")
                binding.viewFlower.setBackgroundResource(R.drawable.bg_outline_red)
                binding.viewCake.setBackgroundResource(R.drawable.dark_bg)
            }

            R.id.ivNotification -> {
                startActivity(Intent(requireContext(), LoginActivity::class.java))
                requireActivity().finishAffinity()
            }
        }
    }

    private fun observer() {
        viewModel.responseGroupByCategory.observe(viewLifecycleOwner) {
            if (it.data.isNullOrEmpty()) {
                binding.nodata.isVisible = true
                binding.rvCategory.isVisible = false
            } else {
                binding.nodata.isVisible = false
                binding.rvCategory.isVisible = true

                categoryGroupList.clear()
                categoryGroupList.addAll(it.data)
                categoryAdapter?.notifyItemRangeChanged(0, categoryGroupList.size)
            }
        }
        viewModel.progress.observe(viewLifecycleOwner) {
            if (it) {
                ProgressDialogUtils.getInstance().hideProgress()
                ProgressDialogUtils.getInstance().showProgress(requireContext(), false)
            } else {
                ProgressDialogUtils.getInstance().hideProgress()
            }
        }
        viewModel.error.observe(viewLifecycleOwner) {
            ErrorUtil.showError(requireContext(), it)
        }
    }

    private fun hitCategoryApi(type: String, search: String) {
        if (NetworkUtil.isConnectionAvailable(requireContext())) {
            viewModel.groupByCategory(
                type = type,
                accesstoken = SharedPreference.get(requireContext()).accessToken, search = search
            )
        } else {
            checkInternet()
        }
    }

    private fun initAdapter() {
        categoryAdapter = CategoryAdapter(requireContext(), categoryGroupList, object : CategoryAdapter.OnClick {
            override fun seeAll(position: Int) {
                startActivity(
                    Intent(
                        requireContext(),
                        AllCategoryActivity::class.java
                    ).apply {
                        putExtra("idForSubCategory", categoryGroupList[position]?.categoryId)
                        putExtra("categoryName", categoryGroupList[position]?.categoryNameEn)
                    })
            }

            override fun selectProduct(productId: String) {
                startActivity(
                    Intent(
                        requireContext(),
                        ProductCustomizationActivity::class.java
                    ).apply {
                        putExtra("productId", productId)
                    })
            }
        })

        binding.rvCategory.adapter = categoryAdapter
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 786) {
            if (resultCode == RESULT_OK) {

                if (data != null) {
                    Log.d("data->", "onActivityResult: $data")
                }
                if (data != null) {

                    binding.tvSectorNoida.text = data.getStringExtra("fullAddress") ?: ""

                    selectedLatitute =
                        data.getStringExtra("latitude")?.toDouble() ?: 0.0
                    selectedLongitute =
                        data.getStringExtra("longitude")?.toDouble() ?: 0.0
                    /*    binding.etStreetNo.setText(data.getStringExtra("fullAddress") ?: "")
                        binding.etVillage.setText(data.getStringExtra("city") ?: "")
                        binding.etDistrict.setText(data.getStringExtra("district") ?: "")
                        binding.etState.setText(data.getStringExtra("state") ?: ""*/
                }
            }
        }
    }

    private fun getLastLocation() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    selectedLatitute = location.latitude
                    selectedLongitute = location.longitude
                    // Use the latitude and longitude as needed
                    println("Current location: Latitude: $selectedLatitute, Longitude: $selectedLongitute")
                    getAddress(LatLng(selectedLatitute ?: 0.0, selectedLongitute ?: 0.0))

                } else {
                    // Handle null location
                    println("Location not available")
                }
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == locationPermissionCode && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLastLocation()
        }
    }

    private fun getAddress(latLng: LatLng): String {
        // 1
        val geocoder = Geocoder(requireContext())
        val addresses: List<Address>?
        val address: Address?
        var addressText = ""

        try {
            // 2
            addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
            // 3
            if (!addresses.isNullOrEmpty()) {
                address = addresses[0]
                binding.tvSectorNoida.text = address.getAddressLine(0)

                for (i in 0 until address.maxAddressLineIndex) {
                    addressText += if (i == 0) address.getAddressLine(i) else "\n" + address.getAddressLine(
                        i
                    )
                }

                /*  selectedLatitute = addresses[0].latitude
                  selectedLongitute = addresses[0].longitude*/
                /* state = addresses[0].adminArea.toString()
                 locale = addresses[0].locale.toString()
                 locality = addresses[0].subLocality
                 latitude = addresses[0].latitude.toString()
                 longitude = addresses[0].longitude.toString()
                 fullAddress = address.getAddressLine(0)
                 countryName = addresses[0].countryName
                 district = addresses[0].subAdminArea
                 city = addresses[0].locality*/


                Log.i("TAG", "Manishlocale: $locale")

                if (address.postalCode != null) {
                    pinCode = address.postalCode
                }

            }
        } catch (e: IOException) {
            e.localizedMessage?.let { Log.e("MapsActivity", it) }
        }

        return addressText
    }


    override fun onResume() {
        super.onResume()
        checkGpsAndPromptEnable(requireContext())
    }

    private fun showEnableGpsDialog(context: Context) {
        AlertDialog.Builder(context).apply {
            setTitle("Enable GPS")
            setMessage("GPS is required to get your location. Please enable GPS.")
            setCancelable(false)
            setPositiveButton("Enable") { _, _ ->
                // Open location settings
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                context.startActivity(intent)
            }
            setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
            }
            show()
        }
    }


    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                requireActivity(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ),
                111
            )
            return
        }
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )
    }


    private fun checkGpsAndPromptEnable(context: Context) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            // GPS is enabled
            //Toast.makeText(context, "GPS is enabled", Toast.LENGTH_SHORT).show()

            //getCurrentLocationAddress(requireActivity(),binding.tvSectorNoida)
            startLocationUpdates()


            // Perform actions that require GPS here
        } else {
            // GPS is not enabled, show dialog
            showEnableGpsDialog(context)
        }
    }


    fun getCurrentLocationAddress(activity: Activity, addressTextView: TextView) {
        if (ActivityCompat.checkSelfPermission(
                activity, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                activity, Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Request location permissions
            ActivityCompat.requestPermissions(
                activity,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                100
            )
            return
        }
    }


    fun getCurrentAddressFromLatLong(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String {
        // Create an instance of Geocoder
        val geocoder = Geocoder(context, Locale.getDefault())

        try {
            // Get the list of addresses from the latitude and longitude
            val addresses: MutableList<Address>? = geocoder.getFromLocation(latitude, longitude, 1)

            // Check if the address is found
            if (addresses!!.isNotEmpty()) {
                // Get the first address in the list
                val address = addresses[0]
                // Return the address as a string
                return address.getAddressLine(0) // or you can use address.locality, address.countryName, etc.
            } else {
                return "No address found"
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Unable to get address: ${e.message}", Toast.LENGTH_SHORT)
                .show()
            return "Unable to get address"
        }
    }

}