package com.example.clase7

import android.app.DatePickerDialog
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

@Composable
fun InformeScreen(navController: NavController) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var curso by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("") }
    var semestre by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }           // <-- fecha visible
    var comentarios by remember { mutableStateOf("") }     // <-- comentarios
    var archivoUri by remember { mutableStateOf<Uri?>(null) }

    // Launcher para seleccionar archivo (pdf, imagen, doc, etc.)
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        archivoUri = uri
    }

    // DatePicker dialog
    val calendar = Calendar.getInstance()
    val y = calendar.get(Calendar.YEAR)
    val m = calendar.get(Calendar.MONTH)
    val d = calendar.get(Calendar.DAY_OF_MONTH)
    val datePicker = DatePickerDialog(
        context,
        { _, yy, mm, dd ->
            // Formato DD/MM/YYYY
            fecha = String.format("%02d/%02d/%04d", dd, mm + 1, yy)
        }, y, m, d
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Informe de Catedrático", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = curso,
            onValueChange = { curso = it },
            label = { Text("Curso") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = anio,
            onValueChange = { anio = it },
            label = { Text("Año") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = semestre,
            onValueChange = { semestre = it },
            label = { Text("Semestre") },
            modifier = Modifier.fillMaxWidth()
        )

        // Fecha - se muestra en campo no editable y se selecciona con el DatePicker
        OutlinedTextField(
            value = fecha,
            onValueChange = { /* read-only: se usa el datePicker */ },
            label = { Text("Fecha") },
            modifier = Modifier.fillMaxWidth(),
            readOnly = true
        )
        Button(
            onClick = { datePicker.show() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = if (fecha.isEmpty()) "Seleccionar fecha" else "Cambiar fecha: $fecha")
        }

        // Comentarios (multilínea)
        OutlinedTextField(
            value = comentarios,
            onValueChange = { comentarios = it },
            label = { Text("Comentarios") },
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
            singleLine = false,
            maxLines = 6
        )

        // Selección de archivo
        Button(
            onClick = { launcher.launch("*/*") }, // */* permite cualquier tipo de archivo
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = if (archivoUri == null) "Seleccionar archivo adjunto" else "Archivo seleccionado ✅")
        }

        // Mostrar nombre del archivo seleccionado (si hay)
        archivoUri?.let { uri ->
            val name = getFileNameFromUri(context, uri) ?: "Archivo"
            Text(text = "Adjunto: $name", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                // Validaciones básicas
                if (curso.isBlank() || anio.isBlank() || semestre.isBlank() || fecha.isBlank()) {
                    Toast.makeText(context, "Completa Curso, Año, Semestre y Fecha", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val informe = hashMapOf(
                    "curso" to curso,
                    "anio" to anio,
                    "semestre" to semestre,
                    "fecha" to fecha,
                    "comentarios" to comentarios,
                    "archivoUri" to (archivoUri?.toString()),    // guardamos la URI como string (si hay)
                    "archivoName" to (archivoUri?.let { getFileNameFromUri(context, it) }),
                    "fechaCreacion" to Timestamp.now()
                )

                db.collection("informes")
                    .add(informe)
                    .addOnSuccessListener {
                        Toast.makeText(context, "Informe guardado correctamente", Toast.LENGTH_SHORT).show()
                        // limpiar campos
                        curso = ""
                        anio = ""
                        semestre = ""
                        fecha = ""
                        comentarios = ""
                        archivoUri = null
                    }
                    .addOnFailureListener {
                        Toast.makeText(context, "Error al guardar el informe", Toast.LENGTH_SHORT).show()
                    }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Guardar informe")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { navController.popBackStack() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
        Button(
            onClick = { navController.navigate("listaInformes") },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ver informes guardados")
        }

    }
}

/**
 * Recupera el nombre del archivo a partir de su Uri (si es posible).
 */
private fun getFileNameFromUri(context: Context, uri: Uri): String? {
    var result: String? = null
    val cursor: Cursor? = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0) result = it.getString(index)
        }
    }
    if (result == null) {
        result = uri.lastPathSegment
    }
    return result
}






