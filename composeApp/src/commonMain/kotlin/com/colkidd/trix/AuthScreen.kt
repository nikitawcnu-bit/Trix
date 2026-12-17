// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.colkidd.trix.services.AuthService
import kotlinx.coroutines.launch

private enum class AuthMode(val label: String) {
    SIGN_IN("Вход"),
    REGISTER("Регистрация"),
}

@Composable
fun AuthScreen() {
    var mode by remember { mutableStateOf(AuthMode.SIGN_IN) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val usernameError = if (mode == AuthMode.REGISTER) AuthService.usernameError(username) else null
    val emailError = AuthService.emailError(email)
    val passwordError = AuthService.passwordError(password)
    val showUsernameError = submitted || username.isNotEmpty()
    val showEmailError = submitted || email.isNotEmpty()
    val showPasswordError = submitted || password.isNotEmpty()

    val submit = {
        submitted = true
        val valid = usernameError == null && emailError == null && passwordError == null
        if (valid && !loading) {
            scope.launch {
                loading = true
                try {
                    if (mode == AuthMode.REGISTER) {
                        val signedIn = AuthService.signUp(username, email, password)
                        if (!signedIn) {
                            snackbarHostState.showSnackbar(
                                "Регистрация создана. Подтвердите email и войдите",
                            )
                        }
                    } else {
                        AuthService.signIn(email, password)
                    }
                } catch (t: Throwable) {
                    snackbarHostState.showSnackbar(t.message ?: "Не удалось выполнить запрос")
                } finally {
                    loading = false
                }
            }
        }
    }

    Scaffold(
        containerColor = TrixColors.bg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 440.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Logo(size = 76.dp)
                Text("trix", style = TrixType.display, color = TrixColors.text)
                Text("Мессенджер для своих", style = TrixType.body, color = TrixColors.text2)

                if (!AuthService.isConfigured) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(TrixRadius),
                        colors = CardDefaults.cardColors(containerColor = TrixColors.surface2),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = TrixColors.amber,
                            )
                            Text(
                                "Supabase не настроен. Укажите URL и anon-ключ в Config.kt.",
                                style = TrixType.caption,
                                color = TrixColors.text2,
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(TrixRadius),
                    colors = CardDefaults.cardColors(containerColor = TrixColors.surface),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        TabRow(
                            selectedTabIndex = mode.ordinal,
                            modifier = Modifier.clip(RoundedCornerShape(TrixRadiusSmall)),
                            containerColor = TrixColors.surface2,
                            contentColor = TrixColors.text,
                        ) {
                            AuthMode.entries.forEach { tabMode ->
                                Tab(
                                    selected = mode == tabMode,
                                    onClick = {
                                        mode = tabMode
                                        submitted = false
                                    },
                                    text = { Text(tabMode.label) },
                                    selectedContentColor = TrixColors.text,
                                    unselectedContentColor = TrixColors.text2,
                                )
                            }
                        }

                        if (mode == AuthMode.REGISTER) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Ник") },
                                placeholder = { Text("Придумайте ник") },
                                singleLine = true,
                                isError = showUsernameError && usernameError != null,
                                supportingText = {
                                    if (showUsernameError) {
                                        usernameError?.let { Text(it) }
                                    }
                                },
                                colors = trixFieldColors(),
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Почта") },
                            placeholder = { Text("Введите почту") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            isError = showEmailError && emailError != null,
                            supportingText = {
                                if (showEmailError) {
                                    emailError?.let { Text(it) }
                                }
                            },
                            colors = trixFieldColors(),
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Пароль") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Default.VisibilityOff
                                        } else {
                                            Icons.Default.Visibility
                                        },
                                        contentDescription = if (passwordVisible) {
                                            "Скрыть пароль"
                                        } else {
                                            "Показать пароль"
                                        },
                                    )
                                }
                            },
                            isError = showPasswordError && passwordError != null,
                            supportingText = {
                                if (showPasswordError) {
                                    passwordError?.let { Text(it) }
                                }
                            },
                            colors = trixFieldColors(),
                        )

                        Button(
                            onClick = submit,
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(TrixRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TrixColors.blueHi,
                                contentColor = TrixColors.text,
                                disabledContainerColor = TrixColors.surface2,
                                disabledContentColor = TrixColors.text2,
                            ),
                        ) {
                            if (loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = TrixColors.text,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    text = if (mode == AuthMode.SIGN_IN) "Войти" else "Создать аккаунт",
                                    style = TrixType.body,
                                )
                            }
                        }
                    }
                }

                Text(
                    "Аккаунт защищён Supabase Auth",
                    style = TrixType.caption,
                    color = TrixColors.text2,
                )
            }
        }
    }
}
