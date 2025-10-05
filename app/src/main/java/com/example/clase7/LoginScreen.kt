package com.example.clase7

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginScreen(navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val auth = Firebase.auth
    val db = FirebaseFirestore.getInstance()

    var stateEmail by remember { mutableStateOf("") }
    var statePassword by remember { mutableStateOf("") }
    var stateMessage by remember { mutableStateOf("") }
    var emailMessage by remember { mutableStateOf("") }
    var passwordMessage by remember { mutableStateOf("") }

    val activity = LocalView.current.context as Activity

    Column(
        modifier = Modifier
            .padding(4.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            imageVector = Icons.Filled.Person,
            contentDescription = stringResource(R.string.content_description_icon_person),
            modifier = Modifier.size(150.dp)
        )
        Text(
            text = stringResource(R.string.login_screen_text),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0066B3)
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = stateEmail,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Email,
                    contentDescription = stringResource(R.string.content_description_icon_email)
                )
            },
            onValueChange = { stateEmail = it },
            label = { Text(stringResource(R.string.fields_email)) },
            supportingText = {
                if (emailMessage.isNotEmpty()) {
                    Text(text = emailMessage, color = Color.Red)
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = statePassword,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = stringResource(R.string.content_description_icon_password)
                )
            },
            onValueChange = { statePassword = it },
            label = { Text(stringResource(R.string.fields_password)) },
            supportingText = {
                if (passwordMessage.isNotEmpty()) {
                    Text(text = passwordMessage, color = Color.Red)
                }
            },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrect = false
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                val emailValidation = validateEmail(stateEmail, context)
                val passwordValidation = validatePassword(statePassword, context)

                emailMessage = emailValidation.second
                passwordMessage = passwordValidation.second

                if (emailValidation.first && passwordValidation.first) {
                    auth.signInWithEmailAndPassword(stateEmail, statePassword)
                        .addOnCompleteListener(activity) { task ->
                            if (task.isSuccessful) {
                                db.collection("users")
                                    .whereEqualTo("email", stateEmail)
                                    .get()
                                    .addOnSuccessListener { documents ->
                                        if (!documents.isEmpty) {
                                            val doc = documents.first()
                                            val role = doc.getString("role") ?: "otro"
                                            Log.d("LOGIN", "Usuario logueado: $stateEmail con rol: $role")

                                            // Pasamos el rol a la pantalla de éxito
                                            navController.navigate("success/$role")
                                        } else {
                                            Toast.makeText(context, "Usuario no encontrado en Firestore", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .addOnFailureListener {
                                        Toast.makeText(context, "Error al leer Firestore", Toast.LENGTH_SHORT).show()
                                    }
                            } else {
                                stateMessage = context.getString(R.string.login_screen_fail)
                            }
                        }
                } else {
                    val combinedValidation = emailValidation.second + " " + passwordValidation.second
                    Toast.makeText(activity, combinedValidation, Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFC9252B),
                contentColor = Color.White
            )
        ) {
            Text(stringResource(R.string.login_screen_login_button))
        }

        Text(text = stateMessage)

        Button(
            onClick = { navController.navigate(context.getString(R.string.screen2)) },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFEAB1A7),
                contentColor = Color.White
            )
        ) {
            Text(stringResource(R.string.login_screen_register_button))
        }
    }
}





