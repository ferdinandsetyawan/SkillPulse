package com.skillpulse.app

import android.app.Application
import com.skillpulse.app.di.AppContainer
import com.skillpulse.app.di.FakeAppContainer

class SkillPulseApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = FakeAppContainer()
    }
}
