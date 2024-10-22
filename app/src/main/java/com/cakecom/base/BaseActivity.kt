package com.user.nuzul.base

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.cakecom.utils.SharedPreference

abstract class BaseActivity : AppCompatActivity() {

    lateinit var sharedPreference: SharedPreference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        sharedPreference = SharedPreference.get(this)

    }
    abstract fun initView()
    abstract fun initControl()


}