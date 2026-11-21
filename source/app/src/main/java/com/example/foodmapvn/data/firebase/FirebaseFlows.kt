package com.example.foodmapvn.data.firebase

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "FoodMapFirestore"

/**
 * Lỗi đọc dữ liệu thời gian thực (vd. PERMISSION_DENIED khi Rules trên Console chưa Publish bản mới).
 * Trước đây chỉ ghi Logcat nên màn hình trông như "không có dữ liệu"; nay màn Admin lắng nghe để báo rõ.
 */
object FirestoreErrors {
    private val _events = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: kotlinx.coroutines.flow.SharedFlow<String> = _events

    internal fun report(where: String, error: Exception) {
        val code = (error as? com.google.firebase.firestore.FirebaseFirestoreException)?.code
        val msg = when (code) {
            com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                "Không có quyền đọc $where: kiểm tra users/{uid}.role = \"admin\" và Publish firestore.rules mới trên Firebase Console"
            com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION ->
                "Truy vấn $where cần tạo index trên Firebase Console (xem Logcat FoodMapFirestore)"
            else -> "Lỗi đọc $where: ${error.message}"
        }
        _events.tryEmit(msg)
    }
}


/** Chờ một Task của Google Play Services trong coroutine. */
suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
    addOnCanceledListener { cont.cancel() }
}

/** Lắng nghe một truy vấn theo thời gian thực. Lỗi chỉ được ghi log (xem Logcat, tag FoodMapFirestore). */
fun Query.asFlow(label: String = "dữ liệu"): Flow<QuerySnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            Log.w(TAG, "Query lỗi: ${error.message}", error)
            FirestoreErrors.report(label, error)
            return@addSnapshotListener
        }
        if (snapshot != null) trySend(snapshot)
    }
    awaitClose { registration.remove() }
}

fun DocumentReference.asFlow(): Flow<DocumentSnapshot> = callbackFlow {
    val registration = addSnapshotListener { snapshot, error ->
        if (error != null) {
            Log.w(TAG, "Document $path lỗi: ${error.message}", error)
            FirestoreErrors.report(path, error)
            return@addSnapshotListener
        }
        if (snapshot != null) trySend(snapshot)
    }
    awaitClose { registration.remove() }
}

/** uid của người đang đăng nhập; null = Khách. */
fun FirebaseAuth.uidFlow(): Flow<String?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}.distinctUntilChanged()
