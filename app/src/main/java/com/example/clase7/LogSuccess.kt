package com.example.clase7

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuccessScreen(navController: NavController, role: String?) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.content_description_icon_exit)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        )

        Column(
            modifier = Modifier
                .padding(4.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.umglogo),
                contentDescription = null,
                modifier = Modifier.size(120.dp),
                contentScale = ContentScale.Crop
            )

            Text(
                text = stringResource(R.string.login_screen_success),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0066B3)
            )

            // Botón Ir a Usuarios
            Button(
                onClick = { navController.navigate(context.getString(R.string.screen4)) },
                modifier = Modifier.padding(10.dp)
            ) {
                Text(stringResource(R.string.login_screen_to_users))
            }

            // 🔹 NUEVO: Botón Ir a Informes si el rol es "Catedratico"
            if (role == "Catedratico") {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { navController.navigate("informes") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6A8CAF),
                        contentColor = Color.White
                    ),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Text("Ir a Informes")
                }
            }
        }
    }
}
