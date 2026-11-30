package com.example.belmonte_app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.belmonte_app.ui.theme.DarkBlueHeader

@Composable
fun usuario_BottomBar(
    onHomeClick: () -> Unit = {},
    onQrScannerClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        // Barra inferior de fondo
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.dp)
                .align(Alignment.BottomCenter)
                .background(DarkBlueHeader)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.clickable { onHomeClick() },
                verticalAlignment = Alignment.CenterVertically
            ) {}
        }

        // Botón central destacado para escaneo QR
        FloatingActionButton(
            onClick = onQrScannerClick,
            shape = CircleShape,
            containerColor = Color(0xFF1976D2),
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .size(56.dp)
                .align(Alignment.TopCenter)
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = "Escanear Código QR",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun usuario_BottomBarPreview() {
    usuario_BottomBar()
}
