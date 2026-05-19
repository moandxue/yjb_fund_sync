package com.yjb.sync

import android.app.Application
import timber.log.Timber

class YjbSyncApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // 初始化 Timber 日志
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("YjbSync Application started")
    }
}
