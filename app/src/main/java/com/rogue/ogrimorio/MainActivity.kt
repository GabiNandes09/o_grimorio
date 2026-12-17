package com.rogue.ogrimorio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.rememberNavController
import com.rogue.ogrimorio.datastore.AppPreferences
import com.rogue.ogrimorio.navigation.AppNavHost
import com.rogue.ogrimorio.ui.presentation.background.BackgroundContainer
import com.rogue.ogrimorio.ui.presentation.components.DrawerDefault
import com.rogue.ogrimorio.ui.theme.OGrimorioTheme
import com.rogue.ogrimorio.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val prefs = koinInject<AppPreferences>()
            val authViewModel = koinViewModel<AuthViewModel>()

            val backgroundId by prefs.backgroundId.collectAsState(R.drawable.fundo)
            // null = Firebase ainda restaurando a sessão salva
            val isSignedIn by authViewModel.isSignedIn.collectAsState()

            // Registra o perfil (users/{uid}) sempre que há sessão: no login e ao reabrir o app.
            // É isso que faz a pessoa aparecer na tela Usuários do painel web.
            LaunchedEffect(isSignedIn) {
                if (isSignedIn == true) authViewModel.touchProfile()
            }

            OGrimorioTheme {
                BackgroundContainer(
                    backgroundRes = backgroundId
                ) {
                    DrawerDefault(
                        modifier = Modifier.wrapContentWidth(),
                        // Sem login o menu fica bloqueado, senão daria para navegar sem autenticar.
                        gesturesEnabled = isSignedIn == true,
                        onOptionClick = { route ->
                            navController.navigate(route) {
                                launchSingleTop = true
                            }
                        },
                        onLogoutClick = { authViewModel.signOut() }
                    ) { onMenuClick ->
                        Scaffold(
                            containerColor = Color.Transparent,
                            topBar = {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                                    title = { },
                                    navigationIcon = {
                                        if (isSignedIn == true) {
                                            IconButton(onClick = onMenuClick) {
                                                Image(
                                                    painter = painterResource(R.drawable.book_ico),
                                                    contentDescription = null
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        ) { padding ->
                            // Só monta a navegação quando o estado de login é conhecido,
                            // para não piscar a tela de login para quem já está logado.
                            isSignedIn?.let { signedIn ->
                                AppNavHost(
                                    navController = navController,
                                    isSignedIn = signedIn,
                                    modifier = Modifier.padding(padding)
                                )
                            }
                        }
                    }
                }
            }

        }
    }
}
