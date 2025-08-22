package com.agr.radiolatam

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.os.Bundle

class MyApp : Application() {

    private var activityCount = 0

    override fun onCreate() {
        super.onCreate()

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(activity: Activity) {
                activityCount++
            }

            override fun onActivityStopped(activity: Activity) {
                activityCount--
                if (activityCount <= 0) {
                    // 👇 Aquí apagamos el servicio si no hay más actividades
                    stopRadioServiceIfNeeded()
                }
            }

            // No necesitamos estos, los dejamos vacíos
            override fun onActivityCreated(a: Activity, b: Bundle?) {}
            override fun onActivityResumed(a: Activity) {}
            override fun onActivityPaused(a: Activity) {}
            override fun onActivitySaveInstanceState(a: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(a: Activity) {}
        })
    }

    private fun stopRadioServiceIfNeeded() {
        val intent = Intent(this, RadioService::class.java)
        stopService(intent)
    }
}