package com.rogue.ogrimorio.modules

import com.rogue.ogrimorio.repository.CategoryRepository
import com.rogue.ogrimorio.repository.CriticalRepository
import com.rogue.ogrimorio.repository.TypeRepository
import org.koin.dsl.module

val repositoryModule = module {
    factory { TypeRepository(get()) }
    factory { CategoryRepository(get()) }
    factory { CriticalRepository(get()) }
}
