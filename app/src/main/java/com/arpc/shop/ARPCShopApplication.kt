package com.arpc.shop

import android.app.Application
import com.arpc.shop.core.di.coreModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class ARPCShopApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@ARPCShopApplication)
            modules(coreModule)
        }
    }
}
