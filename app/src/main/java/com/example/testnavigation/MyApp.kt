package com.example.testnavigation

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp // HiltAndroidApp 注解会自动生成 Hilt 组件，并自动注入依赖
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}