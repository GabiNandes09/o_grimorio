package com.rogue.ogrimorio.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost

@Composable
fun AppNavHost(
    navController: NavHostController,
    isSignedIn: Boolean,
    modifier: Modifier = Modifier
) {
    // A tela inicial é decidida uma única vez; mudanças de login depois disso
    // são tratadas pelo LaunchedEffect abaixo.
    val startDestination = remember {
        if (isSignedIn) NavConstants.MAIN_GRAPH else NavConstants.AUTH_GRAPH
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        authNavGraph(navController)
        mainNavGraph(navController)
    }

    // Login -> abre o app; logout -> volta para o login. Em ambos os casos
    // limpa a pilha para o botão voltar não retornar à tela errada.
    LaunchedEffect(isSignedIn) {
        val current = navController.currentDestination ?: return@LaunchedEffect
        val inAuthGraph = current.hierarchy.any { it.route == NavConstants.AUTH_GRAPH }

        if (isSignedIn && inAuthGraph) {
            navController.navigate(NavConstants.MAIN_GRAPH) {
                popUpTo(NavConstants.AUTH_GRAPH) { inclusive = true }
            }
        } else if (!isSignedIn && !inAuthGraph) {
            navController.navigate(NavConstants.AUTH_GRAPH) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}
