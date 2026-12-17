// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colkidd.trix.services.AuthService
import kotlinx.coroutines.delay

@Composable
fun App() {
    TrixTheme {
        var showSplash by remember { mutableStateOf(true) }
        LaunchedEffect(Unit) {
            delay(1200)
            showSplash = false
        }
        val session by AuthService.sessionFlow.collectAsState()
        Surface(modifier = Modifier.fillMaxSize(), color = TrixColors.bg) {
            when {
                showSplash -> SplashScreen()
                session == null -> AuthScreen()
                else -> MainScreen()
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    var progress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        animate(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200),
        ) { value, _ ->
            progress = value
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Logo(size = 96.dp)
            Spacer(Modifier.height(18.dp))
            Text("trix", style = TrixType.display, color = TrixColors.text)
            Text("мессенджер", style = TrixType.caption, color = TrixColors.text2)
            Spacer(Modifier.height(32.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.width(180.dp),
                color = TrixColors.cyan,
                trackColor = TrixColors.line,
            )
            Spacer(Modifier.height(12.dp))
            Text("Загрузка...", style = TrixType.caption, color = TrixColors.text2)
        }
    }
}

private enum class Destination(val label: String, val icon: ImageVector) {
    PROFILE("Профиль", Icons.Default.Person),
    UI_KIT("UI-кит", Icons.Default.Palette),
    ABOUT("О проекте", Icons.Default.Info),
}

@Composable
private fun MainScreen() {
    var destination by remember { mutableStateOf(Destination.PROFILE) }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wide = maxWidth >= 900.dp
        if (wide) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = TrixColors.bg2,
                ) {
                    Spacer(Modifier.height(16.dp))
                    Logo(size = 40.dp)
                    Spacer(Modifier.height(24.dp))
                    Destination.entries.forEach { item ->
                        NavigationRailItem(
                            selected = destination == item,
                            onClick = { destination = item },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(item.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = TrixColors.text,
                                selectedTextColor = TrixColors.text,
                                indicatorColor = TrixColors.blue,
                                unselectedIconColor = TrixColors.text2,
                                unselectedTextColor = TrixColors.text2,
                            ),
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    DestinationContent(destination)
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = TrixColors.bg,
                bottomBar = {
                    NavigationBar(containerColor = TrixColors.bg2) {
                        Destination.entries.forEach { item ->
                            NavigationBarItem(
                                selected = destination == item,
                                onClick = { destination = item },
                                icon = { Icon(item.icon, contentDescription = null) },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TrixColors.text,
                                    selectedTextColor = TrixColors.text,
                                    indicatorColor = TrixColors.blue,
                                    unselectedIconColor = TrixColors.text2,
                                    unselectedTextColor = TrixColors.text2,
                                ),
                            )
                        }
                    }
                },
            ) { padding ->
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    DestinationContent(destination)
                }
            }
        }
    }
}

@Composable
private fun DestinationContent(destination: Destination) {
    when (destination) {
        Destination.PROFILE -> ProfileScreen()
        Destination.UI_KIT -> UiKitScreen()
        Destination.ABOUT -> AboutScreen()
    }
}

@Composable
private fun AboutScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("О проекте", style = TrixType.display, color = TrixColors.text)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(TrixRadius),
            colors = CardDefaults.cardColors(containerColor = TrixColors.surface),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Logo(size = 64.dp)
                    Column {
                        Text("trix", style = TrixType.title, color = TrixColors.text)
                        Text(
                            "Мессенджер на Kotlin Multiplatform",
                            style = TrixType.body,
                            color = TrixColors.text2,
                        )
                    }
                }
                HorizontalDivider(color = TrixColors.line)
                AboutRow("Платформы", "Android и настольный компьютер (JVM)")
                AboutRow("Интерфейс", "Compose Multiplatform 1.7.3, Material 3")
                AboutRow("Данные", "Supabase: Auth, Postgrest, Realtime, Storage")
                AboutRow("Тема", "Только тёмная")
                AboutRow("Версия", "1.0")
            }
        }
        Text(
            "Все строки интерфейса на русском. Цвета, типографика и радиусы берутся из Theme.kt.",
            style = TrixType.caption,
            color = TrixColors.text2,
        )
    }
}

@Composable
private fun AboutRow(title: String, value: String) {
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
