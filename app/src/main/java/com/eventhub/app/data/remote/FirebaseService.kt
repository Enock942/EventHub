package com.eventhub.app.data.remote

import android.net.Uri
import com.eventhub.app.domain.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseService {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }
    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    val isFirebaseAvailable: Boolean
        get() = try {
            auth.app != null
        } catch (e: Exception) {
            false
        }

    val currentFirebaseUser: FirebaseUser?
        get() = if (isFirebaseAvailable) auth.currentUser else null

    private fun formatAuthException(e: Exception): Exception {
        val msg = e.localizedMessage ?: e.message ?: "Authentication error"
        return if (msg.contains("API key not valid", ignoreCase = true)) {
            Exception("Firebase API key in app/google-services.json is invalid. Please replace app/google-services.json with your official file from Firebase Console.")
        } else {
            e
        }
    }

    suspend fun registerUser(user: User, password: String): Result<User> {
        return try {
            if (!isFirebaseAvailable) return Result.success(user)
            
            val authResult = auth.createUserWithEmailAndPassword(user.email, password).await()
            val firebaseUser = authResult.user ?: return Result.failure(Exception("Failed to create user account"))
            val uid = firebaseUser.uid
            val updatedUser = user.copy(userId = uid)

            firestore.collection("users").document(uid).set(updatedUser).await()
            Result.success(updatedUser)
        } catch (e: Exception) {
            Result.failure(formatAuthException(e))
        }
    }

    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            if (!isFirebaseAvailable) {
                return Result.failure(Exception("Firebase Authentication is unavailable"))
            }

            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: return Result.failure(Exception("User ID null after sign in"))

            val snapshot = firestore.collection("users").document(uid).get().await()
            val user = snapshot.toObject(User::class.java)

            if (user != null) {
                Result.success(user)
            } else {
                val defaultUser = User(
                    userId = uid,
                    fullName = authResult.user?.displayName ?: email.substringBefore("@"),
                    email = email,
                    role = UserRole.CUSTOMER
                )
                firestore.collection("users").document(uid).set(defaultUser).await()
                Result.success(defaultUser)
            }
        } catch (e: Exception) {
            Result.failure(formatAuthException(e))
        }
    }

    suspend fun sendPasswordResetEmail(email: String): Result<Boolean> {
        return try {
            if (!isFirebaseAvailable) return Result.success(true)
            auth.sendPasswordResetEmail(email).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(formatAuthException(e))
        }
    }

    suspend fun getUserProfile(uid: String): User? {
        return try {
            if (!isFirebaseAvailable) null
            else {
                val snapshot = firestore.collection("users").document(uid).get().await()
                snapshot.toObject(User::class.java)
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateUserProfile(user: User): Result<Boolean> {
        return try {
            if (!isFirebaseAvailable) return Result.success(true)
            firestore.collection("users").document(user.userId).set(user).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadImageToStorage(imageUri: Uri, storagePath: String): Result<String> {
        return try {
            if (!isFirebaseAvailable) {
                return Result.success(imageUri.toString())
            }
            val ref = storage.reference.child(storagePath)
            ref.putFile(imageUri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        try {
            if (isFirebaseAvailable) {
                auth.signOut()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getEventsFlow(): Flow<List<Event>> = callbackFlow {
        if (!isFirebaseAvailable) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = firestore.collection("events")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val events = snapshot?.documents?.mapNotNull { it.toObject(Event::class.java) } ?: emptyList()
                trySend(events)
            }

        awaitClose { listener.remove() }
    }

    suspend fun saveEvent(event: Event, tickets: List<TicketType>): Result<Boolean> {
        return try {
            if (!isFirebaseAvailable) return Result.success(true)
            firestore.collection("events").document(event.eventId).set(event).await()
            val batch = firestore.batch()
            tickets.forEach { ticket ->
                val ref = firestore.collection("events")
                    .document(event.eventId)
                    .collection("ticketTypes")
                    .document(ticket.ticketTypeId)
                batch.set(ref, ticket)
            }
            batch.commit().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBooking(booking: Booking, tickets: List<DigitalTicket>): Result<Boolean> {
        return try {
            if (!isFirebaseAvailable) return Result.success(true)
            val batch = firestore.batch()
            batch.set(firestore.collection("bookings").document(booking.bookingId), booking)
            tickets.forEach { ticket ->
                batch.set(firestore.collection("digitalTickets").document(ticket.ticketId), ticket)
            }
            batch.commit().await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
