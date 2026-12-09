package com.skillpulse.app.data.remote.firebase

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

fun friendlyAuthMessage(error: Throwable): String = when (error) {
    is FirebaseNetworkException ->
        "No internet connection. Check your network and try again."
    is FirebaseTooManyRequestsException ->
        "Too many attempts. Please wait a moment and try again."
    is FirebaseAuthWeakPasswordException ->
        "Password is too weak. Use a longer password."
    is FirebaseAuthInvalidCredentialsException ->
        "Incorrect email or password."
    is FirebaseAuthInvalidUserException ->
        "Account not found or disabled. Check your email or sign up."
    is FirebaseAuthUserCollisionException ->
        "An account with this email already exists. Sign in instead."
    is FirebaseAuthRecentLoginRequiredException ->
        "For security, please sign out, sign in again, then retry."
    else ->
        "Something went wrong. Please try again."
}
