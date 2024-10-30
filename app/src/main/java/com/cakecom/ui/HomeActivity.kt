package com.cakecom.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.cakecom.R
import com.cakecom.databinding.ActivityHomeBinding
import com.cakecom.ui.fragment.HomeFragment
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarBlack


class HomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHomeBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarBlack()
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        SharedPreference.get(this).loggedIn="true"
        supportFragmentManager.beginTransaction().add(R.id.fragmentFontainer, HomeFragment())
            .commit()
    }
}