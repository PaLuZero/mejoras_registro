package com.example.clase7

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

data class Informe(
    val id: String = "",
    val curso: String = "",
    val anio: String = "",
    val semestre: String = "",
    val fecha: String = "",
    val comentarios: String = "",
    val archivoName: String? = null
)

@Composable
fun ListaInformesScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    var informes by remember { mutableStateOf(listOf<Informe>()) }
    var isLoading by remember { mutableStateOf(true) }

    // Cargar los informes de Firestore
    LaunchedEffect(Unit) {
        db.collection("informes")
            .orderBy("fechaCreacion", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    isLoading = false
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val lista = snapshot.documents.mapNotNull { doc ->
                        Informe(
                            id = doc.id,
                            curso = doc.getString("curso") ?: "",
                            anio = doc.getString("anio") ?: "",
                            semestre = doc.getString("semestre") ?: "",
                            fecha = doc.getString("fecha") ?: "",
                            comentarios = doc.getString("comentarios") ?: "",
                            archivoName = doc.getString("archivoName")
                        )
                    }
                    informes = lista
                    isLoading = false
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Informes guardados", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else if (informes.isEmpty()) {
            Text("No hay informes guardados.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(informes) { informe ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("📘 ${informe.curso}", style = MaterialTheme.typography.titleMedium)
                            Text("Año: ${informe.anio}")
                            Text("Semestre: ${informe.semestre}")
                            Text("Fecha: ${informe.fecha}")
                            if (informe.comentarios.isNotEmpty()) {
                                Text("Comentarios: ${informe.comentarios}")
                            }
                            if (informe.archivoName != null) {
                                Text("Archivo: ${informe.archivoName}")
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
