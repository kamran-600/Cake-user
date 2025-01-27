package com.user.nuzul.base

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.cakecom.utils.SharedPreference
import com.cakecom.utils.statusBarTransparent

abstract class BaseActivity : AppCompatActivity() {

    lateinit var sharedPreference: SharedPreference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        sharedPreference = SharedPreference.get(this)
        statusBarTransparent()

    }

    abstract fun initView()
    abstract fun initControl()


}