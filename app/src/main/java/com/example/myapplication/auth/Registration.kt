package com.example.myapplication.auth

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.navigation.mainScreens.viewModels.RegistrationViewModel

class Registration {

    @SuppressLint("NotConstructor")
    @Composable
    fun Registration(goBack: () -> Boolean) {
        Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 15.dp)

        ){
            Box(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    modifier = Modifier
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val focus = LocalFocusManager.current
                    val viewModel: RegistrationViewModel = viewModel()
                    Text("Sign Up", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        label = { Text("Name") },
                        value = viewModel.name,
                        isError = viewModel.isNameError(),
                        supportingText = {if(viewModel.isNameError()) Text("Name can't be empty") },
                        onValueChange = { viewModel.name = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction =  ImeAction.Next,

                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focus.moveFocus(FocusDirection.Down) } //if done so make focus on Password field
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                    )
                    OutlinedTextField(
                        label = { Text("Surname") },
                        value = viewModel.surname,
                        onValueChange = { viewModel.surname = it },
                        isError = viewModel.isSurnameError(),
                        supportingText = {if(viewModel.isSurnameError()) Text("Surname can't be empty") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction =  ImeAction.Next,

                            ),
                        keyboardActions = KeyboardActions(
                            onNext = { focus.moveFocus(FocusDirection.Down) } //if done so make focus on Password field
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),

                        )

                    OutlinedTextField(
                        value = viewModel.email,
                        label = {
                            Text(
                                "Email",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                        },
                        onValueChange = {
                            viewModel.email = if (it.length >= 20) viewModel.email else it
                        },
                        singleLine = true,
                        isError = viewModel.isEmailError(),
                        supportingText = {Text("Invalid email")},
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focus.moveFocus(FocusDirection.Down) } //if done so make focus on Password field
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),


                    )
                    OutlinedTextField(
                        label = { Text("Phone number")},
                        value = viewModel.phonenumber,
                        singleLine = true,
                        onValueChange = {
                            if(it.length == 1)
                                viewModel.phonenumber = "+" + it
                            else
                            viewModel.phonenumber = it
                                        },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        keyboardActions = KeyboardActions(
                            onNext = { focus.moveFocus(FocusDirection.Down) } //if done so make focus on Password field
                        ),
                        isError = viewModel.isPhoneError(),
                        supportingText = {Text("Invalid phone number")},
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        )
                    )
                    OutlinedTextField(
                        label = { Text("Password") },
                        value = viewModel.password,
                        onValueChange = { viewModel.password = it },
                        singleLine = true,
                        isError = viewModel.isPasswordError(),
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction =  ImeAction.Next,
                            ),
                        supportingText = { Text("between 8 and 16 symbols") },
                        keyboardActions = KeyboardActions(
                            onNext = {
                                viewModel.registrate()
                            } //if done so make focus on Password field
                        ),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),

                        )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .clickable(onClick = { goBack() })
                    ) {
                        Text(
                            "Do you have an account? ",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Log In",
                            style = TextStyle.Default
                                .copy(
                                    textDecoration = TextDecoration.Underline,
                                    color = Color.Blue,
                                    fontSize = 16.sp
                                ),
                        )
                    }
                    ButtonRegistration(viewModel)
                }
            }
        }
    }

    @Composable
    fun ButtonRegistration(viewModel: RegistrationViewModel) {

        Box(
            modifier = Modifier
                .padding(top = 16.dp)
            ,
            contentAlignment = Alignment.Center

        ){
            Box(
                Modifier
                    .shadow(
                        8.dp,
                        RoundedCornerShape(16.dp),
                    )
                    .clickable(onClick = {
                        viewModel.registrate()
                    })
                    .background(Color(0xFFF9F9FF))
                    .clip(RoundedCornerShape(16.dp))
                    .width(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Sign up!",
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(16.dp),
                    color = Color.Black
                )
            }
        }

    }

    @Preview(
        showSystemUi = true,
        showBackground = true
    )
    @Composable
    fun RegistrationPreview(){
        Registration {
        true
        }
    }
}