package com.cakecom.ui
import android.content.Context
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.OnBackPressedDispatcher
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.cakecom.R
import com.cakecom.databinding.ActivityHomeBinding
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.setStatusBarColor
import com.user.nuzul.base.BaseActivity

class HomeActivity : BaseActivity() {
    private lateinit var binding: ActivityHomeBinding
    private lateinit var locationManager: LocationManager
    private lateinit var navController: NavController
    var fragmentOpened = "home"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if (sharedPreference.laguageSelected == "") sharedPreference.laguageSelected = "en"

        setStatusBarColor(R.color.status_bar_color, textWillBeWhite = false)
        SharedPreference.get(this).loggedIn = "true"
        initView()
        getFragment()
        initControl()

    }




    override fun initView() {
        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.fragmentFontainer) as NavHostFragment
        navController = navHostFragment.navController
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("fragmentOpened", fragmentOpened)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        fragmentOpened = savedInstanceState.getString("fragmentOpened") ?: "home"

        getFragment()
    }


    override fun initControl() {


        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (fragmentOpened == "home"){
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }else{
                    fragmentOpened = "home"
                    binding.bottomNavigationView.selectedItemId = R.id.home
                }
            }

        })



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

        }


    }

    fun getFragment() {
        fragmentOpened = intent.getStringExtra("come") ?: fragmentOpened
        when (fragmentOpened) {
            "home" -> {
                replaceFragment(R.id.homeFragment)
                binding.bottomNavigationView.selectedItemId = R.id.home
            }

            "cart" -> {
                binding.bottomNavigationView.selectedItemId = R.id.cart
                replaceFragment(R.id.cartFragment)
            }
            "event" -> {
                binding.bottomNavigationView.selectedItemId = R.id.event
                replaceFragment(R.id.eventFragment)
            }
            "Profile" -> {
                binding.bottomNavigationView.selectedItemId = R.id.profile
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