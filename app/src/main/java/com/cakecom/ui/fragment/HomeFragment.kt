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
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.cakecom.R
import com.cakecom.databinding.FragmentHomeBinding
import com.cakecom.response.BannerResponse
import com.cakecom.response.ResponseGroupByCategory
import com.cakecom.ui.AllCategoryActivity
import com.cakecom.ui.DestinationLatLng
import com.cakecom.ui.FavouriteActivity
import com.cakecom.ui.LocationActivity
import com.cakecom.ui.LoginActivity
import com.cakecom.ui.adapters.CategoryAdapter
import com.cakecom.ui.adapters.OnClick
import com.cakecom.ui.adapters.ViewPagerAdapterHomeScreen
import com.cakecom.ui.adapters.clickBanner
import com.cakecom.ui.notification.NotificationActivity
import com.cakecom.ui.productCustomization.FlowerDetailActivity
import com.cakecom.ui.productCustomization.ProductCustomizationActivity
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.checkInternet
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.Locale

@Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
class HomeFragment : Fragment(), View.OnClickListener {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var viewModel: HomeViewModel
    private var locale: String? = null
    var city: String = ""
    private var pinCode: String = ""
    private var categoryAdapter: CategoryAdapter? = null
    private var categoryGroupList = ArrayList<ResponseGroupByCategory.Data?>()
    private var selectedLatitude: Double? = 0.0
    private var selectedLongitude: Double? = 0.0
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val locationPermissionCode = 1000
    private var searchJob: Job? = null
    private var types = "cake"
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
        viewModel.offerBanners()
        binding.viewFlower.setBackgroundResource(R.drawable.dark_bg)
        binding.viewCake.setBackgroundResource(R.drawable.bg_outline_tab)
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
                    if ((selectedLatitude == 0.0) && (selectedLongitude == 0.0)) {

                        // Get latitude and longitude
                        selectedLatitude = location.latitude
                        selectedLongitude = location.longitude

                        binding.tvSectorNoida.text = getCurrentAddressFromLatLong(
                            context = requireContext(),
                            latitude = selectedLatitude ?: 0.0,
                            longitude = selectedLongitude ?: 0.0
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
                            hitCategoryApi(types, it.toString())
                        } else {
                            hitCategoryApi(types, "")
                        }
                    }
                }
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s.toString().startsWith(" ")) {
                    binding.etvSearch.setText("")
                }
            }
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
                    putExtra("latitude", selectedLatitude)
                    putExtra("longitude", selectedLongitude)
                    putExtra("selectedAddress", binding.tvSectorNoida.text.toString())
                }
                startActivityForResult(intent, 786)
            }

            R.id.ivCake -> {
                types = "cake"
                binding.ivCake.tag = "selected"
                hitCategoryApi(types, "")
                binding.viewFlower.setBackgroundResource(R.drawable.dark_bg)
                binding.viewCake.isVisible = true
                binding.viewFlower.isVisible = true
                binding.viewCake.setBackgroundResource(R.drawable.bg_outline_tab)
            }

            R.id.ivFlower -> {
                types = "flower"
                binding.ivCake.tag = "unselected"
                hitCategoryApi(types, "")
                binding.viewCake.setBackgroundResource(R.drawable.dark_bg)
                binding.viewFlower.isVisible = true
                binding.viewFlower.setBackgroundResource(R.drawable.bg_outline_tab)
            }

            R.id.ivNotification -> {
                startActivity(Intent(requireContext(), NotificationActivity::class.java))

            }
        }
    }

    private fun observer() {
        viewModel.responseActiveTab.observe(viewLifecycleOwner) {
            /*if (it.data?.flower == false && it.data.cake == false) {
                types = ""
            }

            if (it.data?.cake == false) {
                binding.ivCake.visibility = View.INVISIBLE
                binding.tvCakes.visibility = View.INVISIBLE
                binding.viewCake.visibility = View.INVISIBLE
            }
            else {
                binding.ivCake.visibility = View.VISIBLE
                binding.tvCakes.visibility = View.VISIBLE
                binding.viewCake.visibility = View.VISIBLE
                types = "cake"

            }
            if (it.data?.flower == false) {
                binding.ivFlower.visibility = View.INVISIBLE
                binding.tvFlower.visibility = View.INVISIBLE
//                binding.viewPager.visibility = View.INVISIBLE

            } else {
                if (it.data?.cake == false) {
                    types = "flower"
                }
                binding.ivFlower.visibility = View.VISIBLE
                binding.tvFlower.visibility = View.VISIBLE
//                binding.viewPager.visibility = View.VISIBLE
            }
*/

            if (it.data?.cake == true && it.data.flower == true) {


                binding.ivCake.visibility = View.VISIBLE
                binding.tvCakes.visibility = View.VISIBLE
                binding.viewCake.visibility = View.VISIBLE

                binding.ivFlower.visibility = View.VISIBLE
                binding.tvFlower.visibility = View.VISIBLE
                binding.viewFlower.visibility = View.VISIBLE

                if (binding.ivCake.tag == "selected") {
                    binding.ivCake.performClick()
                } else {
                    binding.ivFlower.performClick()
                }

            } else if (it.data?.cake == true && it.data.flower == false) {

                binding.ivCake.visibility = View.VISIBLE
                binding.tvCakes.visibility = View.VISIBLE
                binding.viewCake.visibility = View.VISIBLE

                binding.ivFlower.visibility = View.INVISIBLE
                binding.tvFlower.visibility = View.INVISIBLE
                binding.viewFlower.visibility = View.INVISIBLE

                binding.ivCake.performClick()


            } else if (it.data?.cake == false && it.data.flower == true) {

                binding.ivCake.visibility = View.INVISIBLE
                binding.tvCakes.visibility = View.INVISIBLE
                binding.viewCake.visibility = View.INVISIBLE

                binding.ivFlower.visibility = View.VISIBLE
                binding.tvFlower.visibility = View.VISIBLE
                binding.viewFlower.visibility = View.VISIBLE


                binding.ivFlower.performClick()

            } else {

                binding.ivCake.visibility = View.GONE
                binding.tvCakes.visibility = View.GONE
                binding.viewCake.visibility = View.GONE

                binding.ivFlower.visibility = View.GONE
                binding.tvFlower.visibility = View.GONE
                binding.viewFlower.visibility = View.GONE
            }


        }
        viewModel.notificationCountResponse.observe(viewLifecycleOwner)
        {
            if (it.data?.count != 0) {
                binding.tvUnreadNotifications.isVisible = true
                val count = it?.data?.count
                if (count != null) {
                    if (count >= 99)
                        binding.tvUnreadNotifications.text = "99+"
                    else {
                        binding.tvUnreadNotifications.text = count.toString()
                    }
                } else {
                    binding.tvUnreadNotifications.isVisible = false
                }

            } else {
                binding.tvUnreadNotifications.isVisible = false
            }
        }
        viewModel.responseGroupByCategory.observe(viewLifecycleOwner) {
            if (it.data.isNullOrEmpty()) {
                binding.nodata.isVisible = true
                binding.rvCategory.isVisible = false
            } else {
                binding.nodata.isVisible = false
                binding.rvCategory.isVisible = true

                categoryGroupList.clear()
                categoryGroupList.addAll(it.data)

            }

            categoryAdapter =
                CategoryAdapter(requireContext(), categoryGroupList, object : OnClick {
                    override fun seeAll(position: Int) {
                        startActivity(
                            Intent(
                                requireContext(),
                                AllCategoryActivity::class.java
                            ).apply {
                                putExtra(
                                    "idForSubCategory",
                                    categoryGroupList[position]?.categoryId
                                )
                                putExtra(
                                    "categoryName",
                                    categoryGroupList[position]?.categoryNameEn
                                )
                                putExtra("type", types.toString())
                            })
                    }

                    override fun selectProduct(productId: String) {
                        if (types == "cake") {
                            startActivity(
                                Intent(
                                    requireContext(),
                                    ProductCustomizationActivity::class.java
                                ).apply {
                                    putExtra("productId", productId)
                                })

                        } else {
                            startActivity(
                                Intent(
                                    requireContext(),
                                    FlowerDetailActivity::class.java
                                ).apply {
                                    putExtra("productId", productId)
                                })
                        }
                    }
                })
            binding.rvCategory.adapter = categoryAdapter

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

        viewModel.error.observe(viewLifecycleOwner) {
            ErrorUtil.showError(requireContext(), it)
        }
        viewModel.responseOfferBanners.observe(viewLifecycleOwner) {

            binding.viewPager.isVisible = it.data.isNullOrEmpty().not()
            binding.dotIndicator.isVisible = it.data.isNullOrEmpty().not()

            binding.viewPager.adapter = ViewPagerAdapterHomeScreen(it.data, object : clickBanner {
                override fun banner(data: BannerResponse.Data) {
                    startActivity(
                        Intent(
                            requireContext(),
                            AllCategoryActivity::class.java
                        ).apply {
                            putExtra("idForSubCategory", data.category?._id.toString())
                            putExtra("categoryName", data.category?.nameEn)
                            putExtra("type", data.type)
                        })
                }

            })
            binding.dotIndicator.attachTo(binding.viewPager)
            autoScrollViewPager()
        }
    }

    private fun autoScrollViewPager() {
        val totalCount = (binding.viewPager.adapter as ViewPagerAdapterHomeScreen).itemCount
        if (totalCount > 0) {
            lifecycleScope.launch {
                while (isActive) {
                    delay(2000) // Delay for 2 seconds

                    val nextItem = (binding.viewPager.currentItem + 1) % totalCount
                    if (nextItem == 0) {
                        binding.viewPager.setCurrentItem(nextItem, false)
                    } else binding.viewPager.currentItem = nextItem
                }
            }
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

                    selectedLatitude =
                        data.getStringExtra("latitude")?.toDouble() ?: 0.0
                    selectedLongitude =
                        data.getStringExtra("longitude")?.toDouble() ?: 0.0
                    /*    binding.etStreetNo.setText(data.getStringExtra("fullAddress") ?: "")
                        binding.etVillage.setText(data.getStringExtra("city") ?: "")
                        binding.etDistrict.setText(data.getStringExtra("district") ?: "")
                        binding.etState.setText(data.getStringExtra("state") ?: ""*/
                    getLatLng()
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
                    selectedLatitude = location.latitude
                    selectedLongitude = location.longitude
                    // Use the latitude and longitude as needed
                    println("Current location: Latitude: $selectedLatitude, Longitude: $selectedLongitude")
                    getAddress(LatLng(selectedLatitude ?: 0.0, selectedLongitude ?: 0.0))
                    getLatLng()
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
        val geocoder = Geocoder(requireActivity())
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

                /*  selectedLatitude = addresses[0].latitude
                  selectedLongitude = addresses[0].longitude*/
                /* state = addresses[0].adminArea.toString()
                 locale = addresses[0].locale.toString()
                 locality = addresses[0].subLocality
                 latitude = addresses[0].latitude.toString()
                 longitude = addresses[0].longitude.toString()
                 fullAddress = address.getAddressLine(0)
                 countryName = addresses[0].countryName
                 district = addresses[0].subAdminArea
                 city = addresses[0].locality*/


                Log.i("TAG", "locale: $locale")

                if (address.postalCode != null) {
                    pinCode = address.postalCode
                }
                getLatLng()
            }
        } catch (e: IOException) {
            e.localizedMessage?.let { Log.e("MapsActivity", it) }
        }

        return addressText
    }

    override fun onResume() {
        super.onResume()

        viewModel.httpGetActiveTab(SharedPreference.get(requireActivity()).accessToken)
        viewModel.notificationCountApi(SharedPreference.instance?.accessToken ?: "")
        checkGpsAndPromptEnable(requireContext())

//        binding.viewFlower.setBackgroundResource(R.drawable.dark_bg)
//        binding.viewCake.setBackgroundResource(R.drawable.bg_outline_tab)
    }

    private fun showEnableGpsDialog(context: Context) {
        AlertDialog.Builder(context).apply {
            setTitle(getString(R.string.enable_gps))
            setMessage(getString(R.string.gps_is_required_to_get_your_location_please_enable_gps))
            setCancelable(false)
            setPositiveButton(getString(R.string.enable)) { _, _ ->
                // Open location settings
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                context.startActivity(intent)
            }
            setNegativeButton(getString(R.string.cancel)) { dialog, _ ->
                dialog.dismiss()
            }
            show()
        }
    }

    fun getLatLng() {
        DestinationLatLng.currentLat = selectedLatitude ?: 0.0
        DestinationLatLng.currentLng = selectedLongitude ?: 0.0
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
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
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
        val geocoder = Geocoder(context, Locale.getDefault())

        try {
            val addresses: MutableList<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
            //Check if the address is found
            if (addresses?.isNotEmpty() == true) {
                val address = addresses[0]

                return address.getAddressLine(0) // or you can use address.locality, address.countryName, etc.
            } else {
                return getString(R.string.no_address_found)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(
                context,
                getString(R.string.unable_to_get_address, e.message), Toast.LENGTH_SHORT
            )
                .show()
            return getString(R.string.unable_to_get_address)
        }
    }


}