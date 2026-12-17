package com.rogue.ogrimorio.modules

import androidx.credentials.CredentialManager
import com.rogue.ogrimorio.R
import com.rogue.ogrimorio.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { CredentialManager.create(androidContext()) }

    single {
        AuthRepository(
            auth = get(),
            db = get(),
            credentialManager = get(),
            // Gerado pelo plugin google-services a partir do google-services.json
            webClientId = androidContext().getString(R.string.default_web_client_id)
        )
    }
}
