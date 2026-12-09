package com.example.eisenia.ui.screens

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

// Resultado de enviar un mensaje de "Ayuda y contacto"
enum class SendResult {
    SENT,     // llegó a la base de datos
    QUEUED,   // sin internet: Firestore lo guardó y lo subirá cuando vuelva la conexión
    ERROR     // la base de datos lo rechazó (reglas, permisos, etc.)
}

// Guarda los mensajes de soporte en Firestore:
//
//   support_messages/{id}  →  subject, message, uid, email, name, createdAt, status
//
// Todos los mensajes quedan en una sola colección para que el equipo los lea desde la consola de Firebase.
object SupportMessages {
    private const val COLLECTION = "support_messages"
    private const val TIMEOUT_MS = 8_000L

    suspend fun send(subject: String, message: String): SendResult {
        val user = FirebaseAuth.getInstance().currentUser
        val data = hashMapOf<String, Any>(
            "subject" to subject.trim().take(150),
            "message" to message.trim().take(2000),
            "uid" to (user?.uid ?: ""),
            "email" to (user?.email ?: ""),
            "name" to (user?.displayName ?: ""),
            "createdAt" to FieldValue.serverTimestamp(),
            "status" to "new"
        )
        return try {
            // await() es el mismo que ya usa AuthManager.kt (mismo paquete)
            val saved = withTimeoutOrNull(TIMEOUT_MS) {
                FirebaseFirestore.getInstance().collection(COLLECTION).add(data).await()
            }
            if (saved != null) SendResult.SENT else SendResult.QUEUED
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            SendResult.ERROR
        }
    }
}
