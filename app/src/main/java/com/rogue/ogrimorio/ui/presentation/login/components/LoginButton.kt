package com.rogue.ogrimorio.ui.presentation.login.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.rogue.ogrimorio.R

@Composable
fun LoginButton(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
    ) {
    IconButton(
        onClick = { onClick() },
        enabled = enabled,
        modifier = modifier.size(150.dp)
    ) {
        Image(
            painter = painterResource(R.drawable.open_button),
            contentDescription = "Entrar com o Google",
            modifier = Modifier.alpha(if (enabled) 1f else 0.5f)
        )
    }
}
