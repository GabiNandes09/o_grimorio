package com.rogue.ogrimorio.ui.presentation.login

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.rogue.ogrimorio.ui.presentation.login.components.LoginButton
import com.rogue.ogrimorio.ui.presentation.login.components.TitleLogin
import com.rogue.ogrimorio.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginUI() {
    val viewModel = koinViewModel<AuthViewModel>()
    // Dentro da Activity, LocalContext é a própria Activity, necessária para o seletor de contas Google.
    val context = LocalContext.current
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        TitleLogin(
            Modifier.weight(0.4f)
        )
        LoginButton(
            Modifier.weight(0.6f),
            enabled = !isLoading
        ) {
            viewModel.signIn(context)
        }
    }
}
