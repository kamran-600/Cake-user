package com.cakecom.utils


import android.text.InputFilter
import android.text.Spanned

class SpaceHelper : InputFilter {
    override fun filter(
        source: CharSequence,
        start: Int,
        end: Int,
        dest: Spanned,
        dstart: Int,
        dend: Int
    ): CharSequence? {
        // If the user tries to input a space at the beginning, block it
        if (source == " " && dstart == 0) {
            return "" // Disallow space as the first character
        }
        return null // Accept all other characters
    }
}

