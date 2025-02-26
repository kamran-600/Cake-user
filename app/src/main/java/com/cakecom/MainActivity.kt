package com.cakecom

import BundleUtils.TAG
import CustomDialogFragment
import android.Manifest
import android.content.Intent
import android.content.IntentSender.SendIntentException
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Build.VERSION
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.viewpager2.widget.ViewPager2
import com.cakecom.databinding.ActivityMainBinding
import com.cakecom.ui.LoginActivity
import com.cakecom.ui.fragment.OnboardingFragment
import com.cakecom.ui.fragment.ViewPagerAdapter
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.isPermissionGranted
import com.cakecom.utils.openAppInfo
import com.cakecom.utils.setStatusBarColor
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsResponse
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.user.nuzul.base.BaseActivity


class MainActivity : BaseActivity() {
    lateinit var binding: ActivityMainBinding
    private val CONTACT_PERMISSION_REQUEST_CODE = 100

    private var continueBtnClicked = false

    var dialog: CustomDialogFragment? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarColor(android.R.color.transparent, true)
        initView()
        initControl()

        // Create a list of fragments for each page
        val pages = listOf(
            OnboardingFragment(
                R.drawable.image_one,
                getString(R.string.titleone),
                getString(R.string.titletwo)
            ),
            OnboardingFragment(
                R.drawable.image_two,
                getString(R.string.titleone),
                getString(R.string.titletwo)
            ),

            )

        // Set the adapter
        binding.viewPager.adapter = ViewPagerAdapter(this, pages)

        // Hide the Back button initially
        binding.btnBack.visibility = ViewPager2.GONE

        // Next Button Click
        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < pages.size - 1) {
                binding.viewPager.currentItem += 1
            } else {
//Location permission dialgoue


                if (isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION).not()) {

                    dialog = CustomDialogFragment(
                        R.drawable.location_access,
                        "Location Permission Required",
                        "We will need your location to give you better experience",
                        object : CustomDialogFragment.OnPermissionCheck {
                            override fun notAllowPermission(isPermissonAllow: String) {
                                // showToast(isPermissonAllow)
                            }

                            override fun tAllowPermission(isPermissonAllow: String) {
                                //  showToast(isPermissonAllow)

                                checkWhetherLocationSettingsAreSatisfied()

                                checkLocationPermission()

                            }

                        })
                    dialog?.show(supportFragmentManager, "CustomDialogFragment")
                } else if (isPermissionGranted(Manifest.permission.READ_CONTACTS).not()) {

                    dialog = CustomDialogFragment(
                        R.drawable.contact_access,
                        "Contact Permission Required",
                        "We will need your contact to give you better experience",
                        object : CustomDialogFragment.OnPermissionCheck {
                            override fun notAllowPermission(isPermissonAllow: String) {
                                // showToast(isPermissonAllow)
                            }

                            override fun tAllowPermission(isPermissonAllow: String) {
                                //   showToast(isPermissonAllow)

                                checkContactPermission()


                            }

                        })
                    dialog?.show(supportFragmentManager, "CustomDialogFragment")


                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isPermissionGranted(
                        Manifest.permission.POST_NOTIFICATIONS
                    ).not()
                ) {
                    dialog = CustomDialogFragment(
                        R.drawable.notification_access,
                        "Notification Permission Required",
                        "We will need your Notification access to give you better experience",
                        object : CustomDialogFragment.OnPermissionCheck {
                            override fun notAllowPermission(isPermissonAllow: String) {
                                //  showToast(isPermissonAllow)
                            }

                            override fun tAllowPermission(isPermissonAllow: String) {
                                //  showToast(isPermissonAllow)

                                //notification permission
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    if (ContextCompat.checkSelfPermission(
                                            this@MainActivity,
                                            android.Manifest.permission.POST_NOTIFICATIONS
                                        ) == PackageManager.PERMISSION_GRANTED
                                    ) {
                                        // Permission is granted
                                        //   Toast.makeText(this@MainActivity, "Notification Permission Granted", Toast.LENGTH_SHORT).show()
                                        SharedPreference.get(this@MainActivity).introScreen = "true"
                                        startActivity(
                                            Intent(
                                                this@MainActivity,
                                                LoginActivity::class.java
                                            )
                                        )
                                        finishAffinity()

                                    } else {
                                        // Permission is not granted, request it
                                        requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                } else {
                                    // For devices below Android 13, permissions are automatically granted
                                    //  Toast.makeText(this@MainActivity, "Notification Permission Automatically Granted", Toast.LENGTH_SHORT).show()
                                    SharedPreference.get(this@MainActivity).introScreen = "true"
                                    startActivity(
                                        Intent(
                                            this@MainActivity,
                                            LoginActivity::class.java
                                        )
                                    )
                                    finishAffinity()
                                }


                            }

                        })
                    dialog?.show(supportFragmentManager, "CustomDialogFragment")
                } else {
                    SharedPreference.get(this@MainActivity).introScreen = "true"
                    startActivity(
                        Intent(
                            this@MainActivity,
                            LoginActivity::class.java
                        )
                    )
                    finishAffinity()
                }
            }
        }

        // Back Button Click
        binding.btnBack.setOnClickListener {
            if (binding.viewPager.currentItem > 0) {
                binding.viewPager.currentItem -= 1
            }
        }

        // Skip Button Click
        binding.btnSkip.setOnClickListener {
            // Handle Skip action, maybe launch a new activity

            if (isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION).not()) {

                dialog = CustomDialogFragment(
                    R.drawable.location_access,
                    "Location Permission Required",
                    "We will need your location to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            // showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)

                            checkWhetherLocationSettingsAreSatisfied()

                            checkLocationPermission()

                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")
            } else if (isPermissionGranted(Manifest.permission.READ_CONTACTS).not()) {

                dialog = CustomDialogFragment(
                    R.drawable.contact_access,
                    "Contact Permission Required",
                    "We will need your contact to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            // showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //   showToast(isPermissonAllow)

                            checkContactPermission()


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")


            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isPermissionGranted(
                    Manifest.permission.POST_NOTIFICATIONS
                ).not()
            ) {
                dialog = CustomDialogFragment(
                    R.drawable.notification_access,
                    "Notification Permission Required",
                    "We will need your Notification access to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)

                            //notification permission
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (ContextCompat.checkSelfPermission(
                                        this@MainActivity,
                                        android.Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    // Permission is granted
                                    //   Toast.makeText(this@MainActivity, "Notification Permission Granted", Toast.LENGTH_SHORT).show()
                                    SharedPreference.get(this@MainActivity).introScreen = "true"
                                    startActivity(
                                        Intent(
                                            this@MainActivity,
                                            LoginActivity::class.java
                                        )
                                    )
                                    finishAffinity()

                                } else {
                                    // Permission is not granted, request it
                                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                // For devices below Android 13, permissions are automatically granted
                                //  Toast.makeText(this@MainActivity, "Notification Permission Automatically Granted", Toast.LENGTH_SHORT).show()
                                SharedPreference.get(this@MainActivity).introScreen = "true"
                                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                                finishAffinity()
                            }


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")
            } else {
                SharedPreference.get(this@MainActivity).introScreen = "true"
                startActivity(
                    Intent(
                        this@MainActivity,
                        LoginActivity::class.java
                    )
                )
                finishAffinity()
            }

        }

        // Listen to ViewPager2 page changes
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                // Hide the Back button on the first page
                if (position == 0) {
                    binding.btnBack.visibility = ViewPager2.GONE
                } else {
                    binding.btnBack.visibility = ViewPager2.VISIBLE
                }

                // Change "Next" button text to "Done" on the last page
                if (position == pages.size - 1) {
                    binding.btnNext.text = "Next"
                } else {
                    binding.btnNext.text = "Next"
                }
            }
        })
    }

    override fun initView() {

    }

    override fun initControl() {

    }


    private fun checkLocationPermission() {
        when {

            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Permission granted, show granted toast
                //  Toast.makeText(this, "Location Permission granted", Toast.LENGTH_SHORT).show()
                //custom dialgoue for contacts


                dialog = CustomDialogFragment(
                    R.drawable.contact_access,
                    "Contact Permission Required",
                    "We will need your contact to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            // showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //   showToast(isPermissonAllow)

                            checkContactPermission()


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")


            }

            ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Coarse location permission granted
                //   Toast.makeText(this, "Location Permission granted (coarse)", Toast.LENGTH_SHORT).show()

                dialog = CustomDialogFragment(
                    R.drawable.contact_access,
                    "Contact Permission Required",
                    "We will need your contact to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            //      showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            // showToast(isPermissonAllow)

                            checkContactPermission()


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")
            }

            else -> {
                // Request permission if not granted
                locationPermissionRequest.launch(
                    arrayOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    // Register the permission launcher
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true -> {
                // Permission is granted, show granted toast
                //  Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show()
                dialog = CustomDialogFragment(
                    R.drawable.contact_access,
                    "Contact Permission Required",
                    "We will need your contact to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            // showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //showToast(isPermissonAllow)

                            checkContactPermission()


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")
            }

            permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true -> {
                // Coarse permission is granted
                //  Toast.makeText(this, "Permission granted (coarse)", Toast.LENGTH_SHORT).show()
                dialog = CustomDialogFragment(
                    R.drawable.contact_access,
                    "Contact Permission Required",
                    "We will need your contact to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            // showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)

                            checkContactPermission()


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")
            }

            else -> {
                // Permission is not granted
                if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    dialog = CustomDialogFragment(
                        R.drawable.location_access,
                        "Location Permission Required",
                        "We will need your location to give you better experience",
                        object : CustomDialogFragment.OnPermissionCheck {
                            override fun notAllowPermission(isPermissonAllow: String) {
                                // showToast(isPermissonAllow)
                            }

                            override fun tAllowPermission(isPermissonAllow: String) {
                                //  showToast(isPermissonAllow)

                                checkWhetherLocationSettingsAreSatisfied()

                                checkLocationPermission()

                            }

                        })
                    dialog?.show(supportFragmentManager, "CustomDialogFragment")
                } else {
                    openAppInfo()
                    Toast.makeText(this, "Location Permission is Required", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }

    private fun checkContactPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            // Permission is already granted
            //  Toast.makeText(this, "Permission Granted", Toast.LENGTH_SHORT).show()
        } else {
            // Permission not granted, request it
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.READ_CONTACTS),
                CONTACT_PERMISSION_REQUEST_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == CONTACT_PERMISSION_REQUEST_CODE) {
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                // Permission granted
                //  Toast.makeText(this, "Contact Permission Granted", Toast.LENGTH_SHORT).show()
                //Notification Dialogue

                dialog = CustomDialogFragment(
                    R.drawable.notification_access,
                    "Notification Permission Required",
                    "We will need your Notification access to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)

                            //notification permission
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (ContextCompat.checkSelfPermission(
                                        this@MainActivity,
                                        android.Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    // Permission is granted
                                    //   Toast.makeText(this@MainActivity, "Notification Permission Granted", Toast.LENGTH_SHORT).show()
                                    SharedPreference.get(this@MainActivity).introScreen = "true"
                                    startActivity(
                                        Intent(
                                            this@MainActivity,
                                            LoginActivity::class.java
                                        )
                                    )
                                    finishAffinity()

                                } else {
                                    // Permission is not granted, request it
                                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                // For devices below Android 13, permissions are automatically granted
                                //  Toast.makeText(this@MainActivity, "Notification Permission Automatically Granted", Toast.LENGTH_SHORT).show()
                                SharedPreference.get(this@MainActivity).introScreen = "true"
                                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                                finishAffinity()
                            }


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")

            } else {

                if (shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS)) {
                    dialog = CustomDialogFragment(
                        R.drawable.contact_access,
                        "Contact Permission Required",
                        "We will need your contact to give you better experience",
                        object : CustomDialogFragment.OnPermissionCheck {
                            override fun notAllowPermission(isPermissonAllow: String) {
                                // showToast(isPermissonAllow)
                            }

                            override fun tAllowPermission(isPermissonAllow: String) {
                                //  showToast(isPermissonAllow)

                                checkContactPermission()


                            }

                        })
                    dialog?.show(supportFragmentManager, "CustomDialogFragment")
                }

                // Permission denied
                else {
                    openAppInfo()
                    Toast.makeText(this, "Contact Permission is Required", Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
        if (requestCode == 123) { // for notification
            if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                SharedPreference.get(this@MainActivity).introScreen = "true"
                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                finishAffinity()
            }
        }
    }

    val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Toast.makeText(this, "Notification Permission Granted", Toast.LENGTH_SHORT).show()
            SharedPreference.get(this).introScreen = "true"
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finishAffinity()
        } else {
            if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                dialog = CustomDialogFragment(
                    R.drawable.notification_access,
                    "Notification Permission Required",
                    "We will need your Notification access to give you better experience",
                    object : CustomDialogFragment.OnPermissionCheck {
                        override fun notAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)
                        }

                        override fun tAllowPermission(isPermissonAllow: String) {
                            //  showToast(isPermissonAllow)

                            //notification permission
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                if (ContextCompat.checkSelfPermission(
                                        this@MainActivity,
                                        android.Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    // Permission is granted
                                    //   Toast.makeText(this@MainActivity, "Notification Permission Granted", Toast.LENGTH_SHORT).show()
                                    SharedPreference.get(this@MainActivity).introScreen = "true"
                                    startActivity(
                                        Intent(
                                            this@MainActivity,
                                            LoginActivity::class.java
                                        )
                                    )
                                    finishAffinity()

                                } else {

                                    if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                                        ActivityCompat.requestPermissions(
                                            this@MainActivity,
                                            arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                                            123
                                        )
                                    } else {
                                        openAppInfo()
                                        showToast("Notification Permission is required")
                                    }
                                    // Permission is not granted, request it
                                }
                            } else {
                                // For devices below Android 13, permissions are automatically granted
                                //  Toast.makeText(this@MainActivity, "Notification Permission Automatically Granted", Toast.LENGTH_SHORT).show()
                                SharedPreference.get(this@MainActivity).introScreen = "true"
                                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                                finishAffinity()
                            }


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")

            } else {
                openAppInfo()
                showToast("Notification Permission is required")
            }
        }
    }


    private fun checkWhetherLocationSettingsAreSatisfied() {
        val mLocationRequest: LocationRequest = LocationRequest.create()
            .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
            .setInterval(1000)
            .setNumUpdates(2)

        val builder = LocationSettingsRequest.Builder().addLocationRequest(mLocationRequest)
        builder.setAlwaysShow(true)
        builder.setNeedBle(true)
        val client = LocationServices.getSettingsClient(this)
        val task: Task<LocationSettingsResponse> = client.checkLocationSettings(builder.build())
        task.addOnSuccessListener(
            this,
            OnSuccessListener<LocationSettingsResponse> { locationSettingsResponse ->
                Log.d(
                    TAG,
                    "onSuccess() called with: locationSettingsResponse = [$locationSettingsResponse]"
                )
                //hasLocationPermission()
            })
        task.addOnFailureListener(this, OnFailureListener { e ->
            Log.d(TAG, "onSuccess --> onFailure() called with: e = [$e]")
            if (e is ResolvableApiException) {
                // Location settings are not satisfied, but this can be fixed
                // by showing the user a dialog.
                try {
                    // Show the dialog by calling startResolutionForResult(),
                    // and check the result in onActivityResult().
                    val resolvable = e as ResolvableApiException
                    resolvable.startResolutionForResult(
                        this@MainActivity,
                        1111
                    )
                } catch (e: SendIntentException) {
                    e.printStackTrace()
                }
            }
        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1111) {

            // Make sure the request was successful
            if (resultCode == RESULT_OK) {

                checkLocationPermission();

            } else {
                //User clicks No
            }
        }
    }


}
