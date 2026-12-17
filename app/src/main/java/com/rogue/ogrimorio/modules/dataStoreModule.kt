package com.rogue.ogrimorio.modules

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.rogue.ogrimorio.datastore.AppPreferences
import com.rogue.ogrimorio.util.dataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataStoreModule = module {
    single<DataStore<Preferences>> {
        androidContext().dataStore
    }

    single {
        AppPreferences(get())
    }
}