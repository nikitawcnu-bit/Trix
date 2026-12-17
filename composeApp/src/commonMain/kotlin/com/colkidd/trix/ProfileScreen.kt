// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colkidd.trix.services.AuthService
import kotlinx.coroutines.launch
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

@Composable
fun ProfileScreen() {
    val session by AuthService.sessionFlow.collectAsState()
    val user = session?.user
    val rawUsername = user?.userMetadata?.get("username")?.jsonPrimitive?.contentOrNull
        ?: user?.email?.substringBefore('@')
    val username = rawUsername?.takeIf { it.isNotBlank() } ?: "Гость"
    val email = user?.email ?: "Почта не указана"

    var signingOut by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Профиль", style = TrixType.display, color = TrixColors.text)
            Text(
                "Данные активной сессии Supabase",
                style = TrixType.body,
                color = TrixColors.text2,
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(TrixRadius),
                colors = CardDefaults.cardColors(containerColor = TrixColors.surface),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(TrixColors.blue),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = username.take(1).uppercase(),
                                style = TrixType.title,
                                color = TrixColors.text,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("@$username", style = TrixType.title, color = TrixColors.text)
                            Text(email, style = TrixType.body, color = TrixColors.text2)
                        }
                    }
                    HorizontalDivider(color = TrixColors.line)
                    ProfileRow("Идентификатор", user?.id ?: "Недоступен")
                    ProfileRow("Статус", "В сети")
                    ProfileRow("Провайдер", "Почта и пароль")
                }
            }

            Button(
                onClick = {
                    if (!signingOut) {
                        scope.launch {
                            signingOut = true
                            try {
                                AuthService.signOut()
                            } catch (t: Throwable) {
                                snackbarHostState.showSnackbar(t.message ?: "Не удалось выйти")
                            } finally {
                                signingOut = false
                            }
                        }
                    }
                },
                enabled = !signingOut,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(TrixRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrixColors.red,
                    contentColor = TrixColors.text,
                    disabledContainerColor = TrixColors.surface2,
                    disabledContentColor = TrixColors.text2,
                ),
            ) {
                if (signingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = TrixColors.text,
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Выйти", style = TrixType.body)
                }
            }

            Text(
                "Выход завершает сессию на этом устройстве.",
                style = TrixType.caption,
                color = TrixColors.text2,
            )
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }
}

@Composable
private fun ProfileRow(title: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = TrixType.body,
            color = TrixColors.text2,
        )
        Text(
            text = value,
            modifier = Modifier.weight(1.6f),
            style = TrixType.body,
            color = TrixColors.text,
            textAlign = TextAlign.End,
        )
    }
}
