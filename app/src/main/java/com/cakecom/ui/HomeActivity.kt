package com.cakecom.ui

import android.content.Context
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cakecom.R
import com.cakecom.databinding.ActivityHomeBinding
import com.cakecom.ui.fragment.HomeFragment
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarBlack
import com.cakecom.utils.setStatusBarTextColor

class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var locationManager: LocationManager
    @RequiresApi(Build.VERSION_CODES.R)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarTextColor(false, R.color.status_bar_color, window.insetsController)
        SharedPreference.get(this).loggedIn = "true"
        supportFragmentManager.beginTransaction().add(R.id.fragmentFontainer, HomeFragment())
            .commit()
    }

    fun getLocationManager() {
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }
}