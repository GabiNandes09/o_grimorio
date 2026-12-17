package com.rogue.ogrimorio.modules

import com.rogue.ogrimorio.util.SoundEffectPlayer
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val audioModule = module {
    single {
        SoundEffectPlayer(
            androidContext()
        )
    }
}