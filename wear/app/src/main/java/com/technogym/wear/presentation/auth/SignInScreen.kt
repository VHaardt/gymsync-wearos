package com.technogym.wear.presentation.auth

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.technogym.wear.BuildConfig
import com.technogym.wear.presentation.theme.NeonRed

private const val PREFS_NAME = "auth"
private const val KEY_SKIP_AUTH = "skip_auth"

@Composable
fun SignInScreen(onSignedIn: () -> Unit) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .requestEmail()
            .build()
    }
    val googleClient = remember { GoogleSignIn.getClient(context, gso) }

    fun firebaseSignIn(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        FirebaseAuth.getInstance().signInWithCredential(credential)
            .addOnSuccessListener {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit().remove(KEY_SKIP_AUTH).apply()
                onSignedIn()
            }
            .addOnFailureListener { e ->
                isLoading = false
                errorMessage = e.message ?: "Errore Firebase"
            }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val idToken = runCatching {
                GoogleSignIn.getSignedInAccountFromIntent(result.data).result?.idToken
            }.getOrNull()
            if (idToken != null) {
                firebaseSignIn(idToken)
            } else {
                isLoading = false
                errorMessage = "Errore: SHA-1 non registrato"
            }
        } else {
            isLoading = false
            errorMessage = null
        }
    }

    LaunchedEffect(Unit) {
        googleClient.silentSignIn()
            .addOnSuccessListener { account ->
                val idToken = account.idToken
                if (idToken != null) firebaseSignIn(idToken) else isLoading = false
            }
            .addOnFailureListener { isLoading = false }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "GYM",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = NeonRed,
            letterSpacing = 4.sp,
        )
        Text(
            "SYNC",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colors.onBackground,
            letterSpacing = 6.sp,
        )
        Spacer(Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                indicatorColor = NeonRed,
            )
        } else {
            Button(
                onClick = {
                    isLoading = true
                    errorMessage = null
                    launcher.launch(googleClient.signInIntent)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Accedi con Google", fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            CompactChip(
                onClick = {
                    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit().putBoolean(KEY_SKIP_AUTH, true).apply()
                    onSignedIn()
                },
                label = { Text("Usa offline", fontSize = 11.sp) },
                colors = ChipDefaults.secondaryChipColors(),
            )
            errorMessage?.let {
                Spacer(Modifier.height(6.dp))
                Text(
                    it,
                    fontSize = 9.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colors.error,
                )
            }
        }
    }
}
