package echo.music.iad1tya.ui.screens

import android.widget.Toast
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.edit
import androidx.navigation.NavController
import echo.music.iad1tya.constants.AccountEmailKey
import echo.music.iad1tya.constants.AccountNameKey
import echo.music.iad1tya.constants.OnboardingCompletedKey
import echo.music.iad1tya.utils.dataStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.FirebaseApp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.GoogleAuthProvider
import echo.music.iad1tya.R
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@Composable
fun FirstLaunchScreen(navController: NavController) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var showEmailForm by remember { mutableStateOf(false) }
  var emailMode by remember { mutableStateOf("Sign up") }
  var showMobileForm by remember { mutableStateOf(false) }
  var phone by remember { mutableStateOf("") }
  var verificationCode by remember { mutableStateOf("") }
  var verificationId by remember { mutableStateOf<String?>(null) }
  var isSubmitting by remember { mutableStateOf(false) }

  val activity = context as? Activity

  fun firebaseAuth(): FirebaseAuth? =
    try {
      FirebaseApp.initializeApp(context)
      FirebaseAuth.getInstance()
    } catch (exception: Exception) {
      null
    }

  fun finishAccountAuth(auth: FirebaseAuth, displayName: String?) {
    val user = auth.currentUser
    scope.launch {
      context.dataStore.edit {
        it[OnboardingCompletedKey] = true
        it[AccountEmailKey] = user?.email.orEmpty()
        it[AccountNameKey] = displayName?.takeIf { name -> name.isNotBlank() }
          ?: user?.displayName?.takeIf { name -> name.isNotBlank() }
          ?: "Mapple User"
      }
    }
    Toast.makeText(context, "Welcome to Mapple Music", Toast.LENGTH_LONG).show()
    navController.navigate("home") {
      popUpTo("welcome") { inclusive = true }
      popUpTo("login") { inclusive = true }
      launchSingleTop = true
    }
  }

  val googleSignInLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
      task
        .addOnSuccessListener { account ->
          val idToken = account.idToken
          if (idToken.isNullOrBlank()) {
            Toast.makeText(context, "Google sign-in did not return an account token", Toast.LENGTH_SHORT).show()
            return@addOnSuccessListener
          }
          val auth = firebaseAuth()
          if (auth == null) {
            Toast.makeText(context, "Google sign-in is unavailable in this build", Toast.LENGTH_SHORT).show()
            return@addOnSuccessListener
          }
          isSubmitting = true
          auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
            .addOnSuccessListener { finishAccountAuth(auth, account.displayName) }
            .addOnFailureListener {
              isSubmitting = false
              Toast.makeText(context, "Google sign-in failed", Toast.LENGTH_SHORT).show()
            }
        }
        .addOnFailureListener {
          isSubmitting = false
          Toast.makeText(context, "Google sign-in was cancelled or failed", Toast.LENGTH_SHORT).show()
        }
    }

  fun submitGoogle() {
    val auth = firebaseAuth()
    if (auth == null) {
      Toast.makeText(context, "Google sign-in is unavailable in this build", Toast.LENGTH_SHORT).show()
      return
    }
    val options =
      GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestEmail()
        .requestIdToken("862308823415-97q0c0u5vtecp94s6leajf4vkt82o5u5.apps.googleusercontent.com")
        .build()
    googleSignInLauncher.launch(GoogleSignIn.getClient(context, options).signInIntent)
  }

  fun submitEmail() {
    val normalizedEmail = email.trim()
    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(normalizedEmail).matches() || password.length < 6) {
      Toast.makeText(context, "Enter a valid email and 6+ character password", Toast.LENGTH_SHORT).show()
      return
    }
    val auth = firebaseAuth()
    if (auth == null) {
      Toast.makeText(context, "Email sign-in is unavailable in this build", Toast.LENGTH_SHORT).show()
      return
    }
    isSubmitting = true
    val task =
      if (emailMode == "Sign up") {
        auth.createUserWithEmailAndPassword(normalizedEmail, password)
      } else {
        auth.signInWithEmailAndPassword(normalizedEmail, password)
      }
    task
      .addOnSuccessListener { finishAccountAuth(auth, null) }
      .addOnFailureListener {
        isSubmitting = false
        val message =
          (it as? FirebaseAuthException)?.localizedMessage?.replace("Firebase:", "")?.trim()
            ?: "Authentication failed"
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
      }
  }

  fun submitApple() {
    val auth = firebaseAuth() ?: run {
      Toast.makeText(context, "Apple sign-in is unavailable in this build", Toast.LENGTH_SHORT).show()
      return
    }
    val currentActivity = activity ?: run {
      Toast.makeText(context, "Apple sign-in could not start", Toast.LENGTH_SHORT).show()
      return
    }
    val provider = OAuthProvider.newBuilder("apple.com").build()
    auth.startActivityForSignInWithProvider(currentActivity, provider)
      .addOnSuccessListener { result ->
        finishAccountAuth(auth, result.user?.displayName)
      }
      .addOnFailureListener {
        Toast.makeText(context, "Apple sign-in failed", Toast.LENGTH_SHORT).show()
      }
  }

  fun signInWithPhoneCredential(auth: FirebaseAuth, credential: com.google.firebase.auth.PhoneAuthCredential) {
    isSubmitting = true
    auth.signInWithCredential(credential)
      .addOnSuccessListener { finishAccountAuth(auth, null) }
      .addOnFailureListener {
        isSubmitting = false
        Toast.makeText(context, "Mobile verification failed", Toast.LENGTH_SHORT).show()
      }
  }

  fun sendMobileCode() {
    val currentActivity = activity ?: run {
      Toast.makeText(context, "Mobile sign-in could not start", Toast.LENGTH_SHORT).show()
      return
    }
    val auth = firebaseAuth() ?: run {
      Toast.makeText(context, "Mobile sign-in is unavailable in this build", Toast.LENGTH_SHORT).show()
      return
    }
    val normalizedPhone = phone.trim()
    if (!normalizedPhone.startsWith("+") || normalizedPhone.length < 8) {
      Toast.makeText(context, "Enter your phone number with country code", Toast.LENGTH_SHORT).show()
      return
    }
    isSubmitting = true
    val callbacks =
      object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
          signInWithPhoneCredential(auth, credential)
        }

        override fun onVerificationFailed(error: com.google.firebase.FirebaseException) {
          isSubmitting = false
          Toast.makeText(context, error.localizedMessage ?: "Mobile verification failed", Toast.LENGTH_SHORT).show()
        }

        override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
          isSubmitting = false
          verificationId = id
          Toast.makeText(context, "Verification code sent", Toast.LENGTH_SHORT).show()
        }
      }
    val options =
      PhoneAuthOptions.newBuilder(auth)
        .setPhoneNumber(normalizedPhone)
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(currentActivity)
        .setCallbacks(callbacks)
        .build()
    PhoneAuthProvider.verifyPhoneNumber(options)
  }

  fun finishOnboarding() {
    scope.launch {
      context.dataStore.edit { it[OnboardingCompletedKey] = true }
    }
    Toast.makeText(context, "Welcome to Mapple Music", Toast.LENGTH_LONG).show()
    navController.navigate("home") {
      popUpTo("welcome") { inclusive = true }
      popUpTo("login") { inclusive = true }
      launchSingleTop = true
    }
  }

  Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
    Column(
      modifier = Modifier.fillMaxSize().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Text("Mapple Music", style = MaterialTheme.typography.headlineLarge)
      Spacer(Modifier.height(8.dp))
      Text("Sign in or create an account", style = MaterialTheme.typography.bodyLarge)
      Spacer(Modifier.height(28.dp))

      Button(
        onClick = { submitGoogle() },
        enabled = !isSubmitting,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Continue with Google")
      }
      Spacer(Modifier.height(10.dp))
      FilledTonalButton(
        onClick = { showEmailForm = !showEmailForm },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("Continue with Email")
      }

      if (showEmailForm) {
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          FilledTonalButton(
            onClick = { emailMode = "Sign up" },
            modifier = Modifier.weight(1f),
            enabled = emailMode != "Sign up",
          ) {
            Text("Sign up")
          }
          FilledTonalButton(
            onClick = { emailMode = "Sign in" },
            modifier = Modifier.weight(1f),
            enabled = emailMode != "Sign in",
          ) {
            Text("Sign in")
          }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = email,
          onValueChange = { email = it },
          label = { Text("Email") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = password,
          onValueChange = { password = it },
          label = { Text("Password") },
          singleLine = true,
          visualTransformation = PasswordVisualTransformation(),
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        Button(
          onClick = { submitEmail() },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(if (emailMode == "Sign up") "Create account" else "Sign in")
        }
      }

      Spacer(Modifier.height(14.dp))
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilledTonalButton(onClick = { submitApple() }, modifier = Modifier.weight(1f)) {
          Text("Apple")
        }
        FilledTonalButton(
          onClick = { showMobileForm = !showMobileForm },
          modifier = Modifier.weight(1f),
        ) {
          Text("Mobile")
        }
      }
      if (showMobileForm) {
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Phone (+country code)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        if (verificationId != null) {
          OutlinedTextField(
            value = verificationCode,
            onValueChange = { verificationCode = it },
            label = { Text("Verification code") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
          )
          Spacer(Modifier.height(10.dp))
        }
        Button(
          onClick = {
            val auth = firebaseAuth()
            val id = verificationId
            if (auth != null && id != null) {
              if (verificationCode.isBlank()) {
                Toast.makeText(context, "Enter the verification code", Toast.LENGTH_SHORT).show()
              } else {
                signInWithPhoneCredential(auth, PhoneAuthProvider.getCredential(id, verificationCode.trim()))
              }
            } else {
              sendMobileCode()
            }
          },
          enabled = !isSubmitting,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(if (verificationId == null) "Send code" else "Verify")
        }
      }
      Spacer(Modifier.height(12.dp))
      TextButton(onClick = { finishOnboarding() }) { Text("Skip for now") }
    }
  }
}
