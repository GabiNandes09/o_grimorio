package com.rogue.ogrimorio.repository

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

sealed interface SignInResult {
    data object Success : SignInResult
    data object Cancelled : SignInResult
    data class Error(val message: String) : SignInResult
}

class AuthRepository(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val credentialManager: CredentialManager,
    private val webClientId: String
) {
    /**
     * Registra quem usa o app (users/{uid}) para o master enxergar a pessoa na tela Usuários
     * do painel web. Não pode atrapalhar o uso do app, então falhas só vão para o log.
     */
    suspend fun touchProfile() {
        val user = auth.currentUser ?: return
        val email = user.email ?: return
        val data = mutableMapOf<String, Any>(
            "email" to email,
            "lastLoginAt" to FieldValue.serverTimestamp()
        )
        user.displayName?.let { data["displayName"] = it }
        user.photoUrl?.let { data["photoURL"] = it.toString() }

        try {
            db.collection("users").document(user.uid).set(data, SetOptions.merge()).await()
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Falha ao registrar o perfil", e)
        }
    }

    /**
     * true = logado, false = deslogado. O primeiro valor só chega quando o Firebase
     * termina de restaurar a sessão salva no aparelho.
     */
    val isSignedIn: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser != null) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    /**
     * Abre o seletor de contas do Google e autentica no Firebase.
     * [activityContext] precisa ser uma Activity, pois o seletor é uma UI do sistema.
     */
    suspend fun signInWithGoogle(activityContext: Context): SignInResult {
        return try {
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
                .build()

            val credential = credentialManager.getCredential(activityContext, request).credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(googleToken, null)).await()
                SignInResult.Success
            } else {
                SignInResult.Error("Tipo de credencial não suportado")
            }
        } catch (e: GetCredentialCancellationException) {
            SignInResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Falha ao obter credencial", e)
            SignInResult.Error("Não foi possível entrar com o Google")
        } catch (e: GoogleIdTokenParsingException) {
            Log.w(TAG, "Token do Google inválido", e)
            SignInResult.Error("Resposta inválida do Google")
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Falha ao autenticar no Firebase", e)
            SignInResult.Error("Falha ao autenticar. Verifique sua conexão")
        }
    }

    suspend fun signOut() {
        auth.signOut()
        // Limpa o estado do Credential Manager para o seletor de contas aparecer de novo.
        try {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w(TAG, "Falha ao limpar credenciais", e)
        }
    }

    private companion object {
        const val TAG = "AuthRepository"
    }
}
