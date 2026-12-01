package com.importantpeople.reportapp.util

import androidx.annotation.StringRes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import com.importantpeople.reportapp.R

/** Convierte errores (por ejemplo de Firebase) en mensajes para el usuario en su idioma. */
object ErrorMessages {

    @StringRes
    fun forAuth(error: Throwable): Int = when (error) {
        // WeakPassword hereda de InvalidCredentials, por eso va primero
        is FirebaseAuthWeakPasswordException -> R.string.error_auth_weak_password
        is FirebaseAuthInvalidCredentialsException -> R.string.error_auth_invalid_credentials
        is FirebaseAuthInvalidUserException -> R.string.error_auth_user_not_found
        is FirebaseAuthUserCollisionException -> R.string.error_auth_email_in_use
        is FirebaseTooManyRequestsException -> R.string.error_too_many_requests
        is FirebaseNetworkException -> R.string.error_network
        else -> R.string.error_generic
    }

    @StringRes
    fun forData(error: Throwable): Int = when {
        error is FirebaseNetworkException -> R.string.error_network
        error is FirebaseFirestoreException &&
            error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED -> R.string.error_permission
        error is FirebaseFirestoreException &&
            error.code == FirebaseFirestoreException.Code.UNAVAILABLE -> R.string.error_network
        else -> R.string.error_generic
    }
}
