package com.swarmai.app

import android.app.Application
import com.swarmai.app.core.common.AppContainer

class SwarmApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}