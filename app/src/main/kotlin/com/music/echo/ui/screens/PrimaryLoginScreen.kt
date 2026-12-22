package echo.music.iad1tya.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.datastore.preferences.core.edit
import echo.music.iad1tya.constants.OnboardingCompletedKey
import echo.music.iad1tya.ui.theme.NothingRed
import echo.music.iad1tya.utils.dataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private val Canvas = Color(0xFF000000)
private val SurfaceOne = Color(0xFF111111)
private val SurfaceTwo = Color(0xFF1C1C1E)
private val Hairline = Color(0xFF2A2A2D)
private val SecondaryInk = Color(0xFF8E8E93)

@Composable
fun PrimaryLoginScreen(navController: NavController) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isSignUp by remember { mutableStateOf(false) }
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var message by remember { mutableStateOf<String?>(null) }
  var isContinuing by remember { mutableStateOf(false) }

  Surface(modifier = Modifier.fillMaxSize(), color = Canvas, contentColor = Color.White) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(
        modifier =
          Modifier.widthIn(max = 480.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Spacer(Modifier.height(20.dp))
        Text(
          text = "MAPPLE MUSIC",
          style = MaterialTheme.typography.labelLarge,
          color = SecondaryInk,
          fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(24.dp))
        Text(
          text = "Your music.\nYour way.",
          style = MaterialTheme.typography.headlineLarge,
          color = Color.White,
          fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        Text(
          text = "Find your next favorite and make every listen yours.",
          style = MaterialTheme.typography.bodyLarge,
          color = SecondaryInk,
        )
        Spacer(Modifier.height(36.dp))

        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(CircleShape)
              .background(SurfaceOne)
              .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          AuthMode(
            label = "Sign in",
            selected = !isSignUp,
            modifier = Modifier.weight(1f),
            onClick = {
              isSignUp = false
              message = null
            },
          )
          AuthMode(
            label = "Create account",
            selected = isSignUp,
            modifier = Modifier.weight(1f),
            onClick = {
              isSignUp = true
              message = null
            },
          )
        }

        Spacer(Modifier.height(24.dp))
        AuthField(
          value = email,
          onValueChange = { email = it },
          label = "Email address",
          keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(14.dp))
        AuthField(
          value = password,
          onValueChange = { password = it },
          label = "Password",
          keyboardType = KeyboardType.Password,
          password = true,
        )
        if (isSignUp) {
          Spacer(Modifier.height(14.dp))
          AuthField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = "Confirm password",
            keyboardType = KeyboardType.Password,
            password = true,
          )
        }

        if (!isSignUp) {
          TextButton(
            onClick = {
              message = "Account access is a preview. No account service is connected."
            },
            modifier = Modifier.align(Alignment.End),
          ) {
            Text("Forgot password?", color = SecondaryInk)
          }
        } else {
          Spacer(Modifier.height(16.dp))
        }

        Button(
          onClick = {
            message = "Account access is a preview. Your details were not sent or saved."
          },
          enabled = !isContinuing,
          modifier = Modifier.fillMaxWidth().height(54.dp),
          shape = CircleShape,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = NothingRed,
              contentColor = Color.White,
            ),
        ) {
          Text(if (isSignUp) "Create account" else "Sign in", fontWeight = FontWeight.Bold)
        }

        message?.let {
          Spacer(Modifier.height(12.dp))
          Text(
            text = it,
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryInk,
          )
        }

        Spacer(Modifier.height(24.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Spacer(Modifier.weight(1f).height(1.dp).background(Hairline))
          Text("  OR  ", color = SecondaryInk, style = MaterialTheme.typography.labelSmall)
          Spacer(Modifier.weight(1f).height(1.dp).background(Hairline))
        }
        Spacer(Modifier.height(16.dp))
        TextButton(
          onClick = {
            if (isContinuing) return@TextButton
            isContinuing = true
            message = null
            scope.launch {
              try {
                context.dataStore.edit { it[OnboardingCompletedKey] = true }
                navController.navigate(Screens.Home.route) {
                  popUpTo("welcome") { inclusive = true }
                  launchSingleTop = true
                }
              } catch (exception: CancellationException) {
                throw exception
              } catch (exception: Exception) {
                isContinuing = false
                message = "Couldn't save your choice. Please try again."
              }
            }
          },
          enabled = !isContinuing,
          modifier = Modifier.fillMaxWidth().height(52.dp),
          shape = CircleShape,
        ) {
          Text(
            "Continue without an account",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Spacer(Modifier.height(24.dp))
        Text(
          text = "This sign-in screen is a preview. You can use Mapple Music without an account.",
          style = MaterialTheme.typography.bodySmall,
          color = SecondaryInk,
        )
        Spacer(Modifier.height(20.dp))
      }
    }
  }
}

@Composable
private fun AuthMode(
  label: String,
  selected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Text(
    text = label,
    modifier =
      modifier
        .clip(CircleShape)
        .background(if (selected) SurfaceTwo else Color.Transparent)
        .clickable(onClick = onClick)
        .padding(vertical = 12.dp),
    color = if (selected) Color.White else SecondaryInk,
    style = MaterialTheme.typography.labelLarge,
    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
    textAlign = TextAlign.Center,
  )
}

@Composable
private fun AuthField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  keyboardType: KeyboardType,
  password: Boolean = false,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(SurfaceOne)
        .border(1.dp, Hairline, RoundedCornerShape(18.dp))
        .padding(horizontal = 18.dp, vertical = 12.dp),
  ) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = SecondaryInk)
    Spacer(Modifier.height(6.dp))
    BasicTextField(
      value = value,
      onValueChange = onValueChange,
      modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
      singleLine = true,
      textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
      keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
      visualTransformation =
        if (password) PasswordVisualTransformation() else VisualTransformation.None,
    )
  }
}
