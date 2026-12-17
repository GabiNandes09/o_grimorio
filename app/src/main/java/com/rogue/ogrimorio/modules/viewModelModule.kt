package com.rogue.ogrimorio.modules

import com.rogue.ogrimorio.viewmodel.AuthViewModel
import com.rogue.ogrimorio.viewmodel.HomeViewmodel
import com.rogue.ogrimorio.viewmodel.PersonalizeViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel { HomeViewmodel(get(), get(), get()) }
    viewModel { PersonalizeViewModel(get()) }
    viewModel { AuthViewModel(get()) }
}
