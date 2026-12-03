package com.example.data.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?
): Exception {
    val user = runCatching { Firebase.auth.currentUser }.getOrNull()
    val payload = JSONObject().apply {
        put("error", error.message ?: "Unknown Firestore error")
        put("operationType", operationType.value)
        put("path", path ?: "")
        put("authInfo", JSONObject().apply {
            put("userId", user?.uid ?: "anonymous")
            put("email", user?.email ?: "")
            put("displayName", user?.displayName ?: "")
        })
    }.toString()
    Log.e("FirestoreError", payload, error)
    return RuntimeException(error.message ?: "Cloud sync error during ${operationType.value}", error)
}
