package com.example.clase7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.clase7.ui.theme.Clase7Theme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Clase7Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        MainScreens()
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreens() {
    val context = LocalContext.current
    val navController = rememberNavController()
    var initialScreen: String = stringResource(R.string.screen1)
    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser
    if (currentUser != null) {
        initialScreen = stringResource(R.string.screen1)
    }

    NavHost(navController = navController, startDestination = initialScreen) {
        composable(context.getString(R.string.screen1)) { LoginScreen(navController) }
        composable(context.getString(R.string.screen2)) { RegisterScreen(navController) }
        composable(
            route = "success/{role}",
            arguments = listOf(navArgument("role") { type = NavType.StringType })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role")
            SuccessScreen(navController, role)
        }
        composable(context.getString(R.string.screen4)) { UserScreen(navController) }
        composable(context.getString(R.string.screen5)) { UsersFormScreen(navController) }
        composable("informes") { InformeScreen(navController) }
        composable("listaInformes") { ListaInformesScreen(navController) }

    }
}


