package com.cakecom

import CustomDialogFragment
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.cakecom.databinding.ActivityMainBinding
import com.cakecom.ui.LoginActivity
import com.cakecom.ui.fragment.OnboardingFragment
import com.cakecom.ui.fragment.ViewPagerAdapter
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.showToast
import com.cakecom.utils.statusBarTransparent

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private val CONTACT_PERMISSION_REQUEST_CODE = 100

    var dialog: CustomDialogFragment? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        statusBarTransparent()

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

                            checkLocationPermission()


                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")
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
            SharedPreference.get(this).introScreen="true"
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finishAffinity()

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


    private fun checkLocationPermission() {
        when {
            ContextCompat.checkSelfPermission(this,android. Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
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
            ContextCompat.checkSelfPermission(this, android. Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED -> {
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
                       android. Manifest.permission.ACCESS_COARSE_LOCATION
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
                Toast.makeText(this, "Permission not granted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun checkContactPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED) {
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
                                        this@MainActivity, android.Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {
                                    // Permission is granted
                                 //   Toast.makeText(this@MainActivity, "Notification Permission Granted", Toast.LENGTH_SHORT).show()
                                    SharedPreference.get(this@MainActivity).introScreen="true"
                                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                                    finishAffinity()

                                } else {
                                    // Permission is not granted, request it
                                    requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                // For devices below Android 13, permissions are automatically granted
                              //  Toast.makeText(this@MainActivity, "Notification Permission Automatically Granted", Toast.LENGTH_SHORT).show()
                                SharedPreference.get(this@MainActivity).introScreen="true"
                                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                                finishAffinity()
                            }



                        }

                    })
                dialog?.show(supportFragmentManager, "CustomDialogFragment")

            } else {
                // Permission denied
                Toast.makeText(this, " Contact  Permission Not Granted", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
           // Toast.makeText(this, "Notification Permission Granted", Toast.LENGTH_SHORT).show()
            SharedPreference.get(this).introScreen="true"
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finishAffinity()
        } else {
            Toast.makeText(this, "Notification Permission Not Granted", Toast.LENGTH_SHORT).show()
        }
    }
}
