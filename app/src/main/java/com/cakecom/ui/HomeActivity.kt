package com.cakecom.ui
import android.content.Context
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.cakecom.R
import com.cakecom.databinding.ActivityHomeBinding
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarTextColor
import com.cakecom.utils.showToast

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var locationManager: LocationManager
    private lateinit var navController: NavController
    var fragmentOpened = "home"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)
        }
        SharedPreference.get(this).loggedIn = "true"
        initView()
        getFragment()
        initControl()
    }


    private fun initView() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragmentFontainer) as NavHostFragment
        navController = navHostFragment.navController
    }

    private fun initControl() {

        binding.bottomNavigationView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.home -> {
                    fragmentOpened = "home"
                    replaceFragment(R.id.homeFragment)
                }

                R.id.event -> {
                    fragmentOpened = "event"
                    replaceFragment(R.id.eventFragment)
                }

                R.id.cart -> {
                    fragmentOpened = "cart"
                    replaceFragment(R.id.cartFragment)
                }

                R.id.profile -> {
                    fragmentOpened = "Profile"
                    replaceFragment(R.id.profileFragment)
                }

            }
            true
        }


        binding.bottomNavigationView.setOnItemReselectedListener {
            true
        }


    }

    fun getFragment() {
        fragmentOpened = intent.getStringExtra("come").toString()
        when (fragmentOpened) {
            "home" -> {
                replaceFragment(R.id.homeFragment)
                binding.bottomNavigationView.selectedItemId = R.id.home
            }

            "cart" -> {
                binding.bottomNavigationView.selectedItemId = R.id.event
                replaceFragment(R.id.cartFragment)
            }
            "Profile" -> {
                binding.bottomNavigationView.selectedItemId = R.id.event
                replaceFragment(R.id.profileFragment)
            }

            else -> {
                replaceFragment(R.id.homeFragment)
                binding.bottomNavigationView.selectedItemId = R.id.home
            }
        }
    }

    fun getLocationManager() {
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    fun replaceFragment(fragment: Int) {
        navController.navigate(fragment)
    }
}