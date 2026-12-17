package com.rogue.ogrimorio.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.rogue.ogrimorio.ui.presentation.login.LoginUI

fun NavGraphBuilder.authNavGraph(navController: NavController){
    navigation(
        startDestination = NavConstants.LOGIN,
        route = NavConstants.AUTH_GRAPH
    ){
        composable(NavConstants.LOGIN) {
            // A navegação após o login é feita pelo AppNavHost, ao observar o estado de autenticação.
            LoginUI()
        }
    }
}
