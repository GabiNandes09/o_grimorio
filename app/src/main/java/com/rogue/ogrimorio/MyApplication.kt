package com.rogue.ogrimorio

import android.app.Application
import com.rogue.ogrimorio.modules.audioModule
import com.rogue.ogrimorio.modules.dataStoreModule
import com.rogue.ogrimorio.modules.firebaseModule
import com.rogue.ogrimorio.modules.repositoryModule
import com.rogue.ogrimorio.modules.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@MyApplication)
            modules(
                firebaseModule,
                repositoryModule,
                viewModelModule,
                audioModule,
                dataStoreModule
            )
        }
    }
}
