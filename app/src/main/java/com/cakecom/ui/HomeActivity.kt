package com.cakecom.ui

import android.app.Activity
import android.content.Context
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.cakecom.R
import com.cakecom.databinding.ActivityHomeBinding
import com.cakecom.ui.fragment.CartFragment
import com.cakecom.ui.fragment.HomeFragment
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarTextColor

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var locationManager: LocationManager
    var fragmentOpened = "home"

    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)
        SharedPreference.get(this).loggedIn = "true"
        getFragment()
        initControl()
    }

    private fun initControl() {

        binding.bottomNavigationView.setOnNavigationItemSelectedListener {
            when (it.itemId) {
                R.id.home -> {
                    fragmentOpened = "home"
                    replaceFragment(HomeFragment())
                }

                R.id.event -> {
                    fragmentOpened = "event"
                    replaceFragment(HomeFragment())
                }

                R.id.cart -> {
                    fragmentOpened = "cart"
                    replaceFragment(CartFragment())
                }

                R.id.profile -> {
                    fragmentOpened = "profile"
                    replaceFragment(HomeFragment())
                }

            }
            true
        }


    }

    fun getFragment() {
        fragmentOpened = intent.getStringExtra("come").toString()
        when (fragmentOpened) {
            "home" -> {
                replaceFragment(HomeFragment())
                binding.bottomNavigationView.selectedItemId = R.id.home
            }

            "cart" -> {
                binding.bottomNavigationView.selectedItemId = R.id.event
                replaceFragment(CartFragment())
            }

            else -> {
                replaceFragment(HomeFragment())
                binding.bottomNavigationView.selectedItemId = R.id.home
            }
        }
    }

    fun getLocationManager() {
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    fun replaceFragment(fragment: Fragment, addToBackStack: Boolean = false) {
        val tag = fragment.javaClass.simpleName
        val currentFragment = supportFragmentManager.findFragmentByTag(tag)

        if (currentFragment != null && currentFragment.isVisible) {
            // Fragment is already added and visible, no need to replace
            return
        }

        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.fragmentFontainer, fragment, tag)
        if (addToBackStack) {
            transaction.addToBackStack(null)
        }
        transaction.commit()
    }
}