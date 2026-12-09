package com.example.eisenia

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Locale

data class Comentario(
    @DocumentId val id: String = "",
    val userId: String = "",
    val autor: String = "",
    val texto: String = "",
    val fecha: Timestamp = Timestamp.now()
)

class ComunidadRepository {
    private val auth = FirebaseAuth.getInstance()
    private val col = FirebaseFirestore.getInstance().collection("comentarios")

    val uid get() = auth.currentUser?.uid

    suspend fun guardar(texto: String) {
        val user = auth.currentUser ?: error("Debes iniciar sesión para comentar")
        col.add(
            Comentario(
                userId = user.uid,
                autor = user.displayName
                    ?: user.email?.substringBefore("@")
                    ?: "Usuario",
                texto = texto.trim()
            )
        ).await()
    }

    suspend fun borrar(id: String) {
        col.document(id).delete().await()
    }

    fun escuchar() = callbackFlow<List<Comentario>> {
        val reg = col.orderBy("fecha", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) { close(err); return@addSnapshotListener }
                trySend(snap?.toObjects(Comentario::class.java) ?: emptyList())
            }
        awaitClose { reg.remove() }
    }
}

class ComunidadViewModel : ViewModel() {
    private val repo = ComunidadRepository()

    val comentarios = repo.escuchar()
        .catch { emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    var error by mutableStateOf<String?>(null)
        private set

    val miUid get() = repo.uid

    fun enviar(texto: String, alTerminar: () -> Unit) {
        if (texto.isBlank()) return
        viewModelScope.launch {
            runCatching { repo.guardar(texto) }
                .onSuccess { error = null; alTerminar() }
                .onFailure { error = "No se pudo guardar: ${it.message}" }
        }
    }

    fun borrar(id: String) {
        viewModelScope.launch {
            runCatching { repo.borrar(id) }
                .onFailure { error = "No se pudo borrar: ${it.message}" }
        }
    }
}

@Composable
fun ComunidadScreen(vm: ComunidadViewModel = viewModel()) {
    val comentarios by vm.comentarios.collectAsState()
    var texto by remember { mutableStateOf("") }
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Comunidad", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = texto,
                onValueChange = { if (it.length <= 500) texto = it },
                label = { Text("Escribe un comentario") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { vm.enviar(texto) { texto = "" } }) { Text("Enviar") }
        }

        vm.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(comentarios, key = { it.id }) { c ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(c.autor, style = MaterialTheme.typography.titleSmall)
                        Text(
                            formato.format(c.fecha.toDate()),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(c.texto)
                        if (c.userId == vm.miUid) {
                            TextButton(onClick = { vm.borrar(c.id) }) { Text("Borrar") }
                        }
                    }
                }
            }
        }
    }
}