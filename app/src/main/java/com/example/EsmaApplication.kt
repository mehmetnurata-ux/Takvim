package com.example

import android.app.Application
import com.example.ui.screens.ReadingFilterManager
import com.example.util.MagnifierDisabler

class EsmaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            ReadingFilterManager.init(this)
            MagnifierDisabler.disableMagnifier()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }
}


