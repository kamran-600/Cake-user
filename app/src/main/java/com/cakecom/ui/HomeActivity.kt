package com.cakecom.ui

import android.content.Context
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cakecom.R
import com.cakecom.databinding.ActivityHomeBinding
import com.cakecom.ui.fragment.HomeFragment
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarBlack


class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var locationManager: LocationManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarBlack()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)



        SharedPreference.get(this).loggedIn="true"
        supportFragmentManager.beginTransaction().add(R.id.fragmentFontainer, HomeFragment())
            .commit()
    }
    fun getlocationManager(){
        locationManager  = getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }
}