package com.example.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

fun handleFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String?
) {
    val auth = try {
        FirebaseAuth.getInstance()
    } catch (_: Exception) {
        null
    }
    val user = auth?.currentUser
    val payload = buildString {
        append("{")
        append("\"error\":\"${(error.message ?: error.javaClass.simpleName).replace("\"", "'")}\",")
        append("\"operationType\":\"${operationType.name}\",")
        append("\"path\":\"${path.orEmpty()}\",")
        append("\"uid\":\"${user?.uid.orEmpty()}\",")
        append("\"emailVerified\":${user?.isEmailVerified ?: false}")
        append("}")
    }
    Log.e("FirestoreError", payload, error)
}
