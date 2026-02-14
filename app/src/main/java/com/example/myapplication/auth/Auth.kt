package com.example.myapplication.auth

import android.annotation.SuppressLint
import androidx.biometric.BiometricManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.R
import com.example.myapplication.navigation.mainScreens.viewModels.AuthViewModel

class Auth {
    /**
     * A composable function that displays the main authentication screen.
     *
     * This screen serves as a wrapper for the authentication form. It checks for biometric
     * hardware availability and sets up the basic layout using a `Scaffold`. The actual
     * login form is delegated to the `Auth` composable.
     *
     * @param onBiometricAuthClick A lambda function to be invoked when the user requests
     *                             biometric authentication (e.g., clicking the fingerprint icon).
     *                             This should trigger the biometric prompt.
     * @param changeScreen A lambda function that returns a `Boolean` and is invoked when the
     *                     user clicks the "Register" text. It is intended to navigate to the
     *                     registration screen.
     */
    @Composable
    fun AuthScreen(
        onBiometricAuthClick: () -> Unit,
        changeScreen: () -> Boolean,
    ) {

        var isBiometricAvailable by remember { mutableStateOf(false) } // does phone available for Biometry
        val context = LocalContext.current

        LaunchedEffect(Unit) {
            val biometricManager = BiometricManager.from(context)
            if (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS) {
                isBiometricAvailable = true
            }
        }

        Scaffold { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(color = MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center,

                ) {
                Auth(isBiometricAvailable, onBiometricAuthClick, changeScreen)
            }
        }
    }

    @SuppressLint("NotConstructor")
    @Composable
    fun Auth(
        isBiometricAvailable: Boolean,
        onBiometricAuthClick: () -> Unit,
        changeScreen: () -> Boolean
    ) {

        Column(
            modifier = Modifier
                .shadow(24.dp, RoundedCornerShape(16.dp))
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        )
        {
            val focusManager = LocalFocusManager.current
            Text("Log in", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(16.dp))
            Login(focusManager)
            Pass(focusManager)
            BiometricButton(isBiometricAvailable, onBiometricAuthClick)
            Reg(changeScreen)
            LoginButton()
        }
    }

    @Composable
    fun Reg(changeScreen: () -> Boolean) {
        Row(
            modifier = Modifier
                .padding(top = 16.dp)
                .clickable(onClick = { changeScreen() }),
            verticalAlignment = Alignment.CenterVertically

        ){
            Text("Not registered?", style = MaterialTheme.typography.titleMedium)
            Spacer(
                modifier = Modifier.width(8.dp)
            )
            Text("Register", style = TextStyle.Default.copy(textDecoration = TextDecoration.Underline, color = Color.Blue, fontSize = 16.sp),
                )
        }
    }

    @Composable
    private fun LoginButton( viewModel: AuthViewModel = viewModel()) {
        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .clickable(onClick = { viewModel.checking() })

            ,
            contentAlignment = Alignment.Center
        ){
            Box(
                Modifier
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(Color(0xFFF9F9FF))
                    .clip(RoundedCornerShape(16.dp))
                    .width(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Log in!",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(16.dp),
                    color = Color.Black
                )
            }
        }
    }

    @Composable
    private fun BiometricButton(
        isBiometricAvailable: Boolean,
        onBiometricAuthClick: () -> Unit
    ) {
        if (isBiometricAvailable) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(top = 20.dp)
                    .clickable { onBiometricAuthClick() }

            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_finger),
                    contentDescription = "FingerPrint"
                )
                Text(
                    "Use fingerprint",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    @Composable
    private fun Pass(
        focusManager: FocusManager,
        viewModel: AuthViewModel = viewModel()
    ){

        OutlinedTextField(
            value = viewModel.password,
            label = {
                Text(
                    "Password",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            onValueChange = {
                viewModel.password = if (it.length >= 20) viewModel.password else it
            },
            supportingText = {
                Column {
                    Text(
                        "between 8 and 16 symbols",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (viewModel.errorDetails == AuthViewModel.ErrorCode.IncorrectPassword)
                        Text(
                            AuthViewModel.ErrorCode.IncorrectPassword,
                            style = MaterialTheme.typography.bodyMedium
                        )
                }
            },
            singleLine = true,
            isError = viewModel.isError(),
            trailingIcon = {
                Icon(
                    painter =
                        if (viewModel.isPasswordVisible)
                            painterResource(id = R.drawable.ic_visibility)
                        else
                            painterResource(id = R.drawable.ic_visibilityoff),
                    contentDescription = "",
                    modifier = Modifier
                        .height(24.dp)
                        .width(24.dp)
                        .clickable { viewModel.isPasswordVisible = !viewModel.isPasswordVisible }

                )
            },
            visualTransformation = if (viewModel.isPasswordVisible)
                VisualTransformation.None // if password is visible
            else
                PasswordVisualTransformation(), // if password is not visible
            keyboardActions = KeyboardActions(
                onDone = {
                    viewModel.checking()
                    focusManager.clearFocus()
                }
            ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),

            )
    }

    @Composable
    private fun Login(
        focusManager: FocusManager,
        viewModel: AuthViewModel = viewModel()
    ) {
        OutlinedTextField(
            value = viewModel.login,
            label = {
                Text(
                    "Login",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            onValueChange = { viewModel.login = it },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) } //if done so make focus on Password field
            ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            placeholder = { Text("example@e-mail.me") },
            supportingText = {
                if(viewModel.errorDetails == AuthViewModel.ErrorCode.UserDoesntExist)
                    Text(AuthViewModel.ErrorCode.UserDoesntExist)
            },
            isError = viewModel.errorDetails == AuthViewModel.ErrorCode.UserDoesntExist
        )
    }
    @Preview(
        showBackground = true,
        showSystemUi = true,

    )
    @Composable
    fun AuthScreenPreview() {
    }
}