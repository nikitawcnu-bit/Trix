// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.colkidd.trix.services.AuthService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration.Companion.minutes

private enum class ChatFilter(val label: String) {
    ALL("Все"),
    MINE("Свои"),
    OTHERS("Чужие"),
}

private data class ChatMessage(
    val id: Long,
    val author: String,
    val text: String,
    val time: Instant,
    val isMine: Boolean,
    val edited: Boolean = false,
)

@Composable
fun UiKitScreen() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("UI-кит", style = TrixType.display, color = TrixColors.text)
                    Text(
                        "Живой каталог компонентов trix",
                        style = TrixType.body,
                        color = TrixColors.text2,
                    )
                }
            }
            item { PaletteSection() }
            item { TypographySection() }
            item { ButtonsSection() }
            item { FieldsSection() }
            item { SwitchesSection() }
            item { ChipsSection() }
            item { MiniChatSection(snackbarHostState, scope) }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
        )
    }
}

@Composable
private fun Section(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = TrixType.title, color = TrixColors.text)
        Text(subtitle, style = TrixType.caption, color = TrixColors.text2)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(TrixRadius),
            colors = CardDefaults.cardColors(containerColor = TrixColors.surface),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        }
    }
}

@Composable
private fun PaletteSection() {
    var selected by remember { mutableStateOf(trixPalette[5]) }
    Section("Палитра", "Выберите цвет — покажем его токен") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(trixPalette) { swatch ->
                val isSelected = swatch == selected
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(TrixRadiusSmall))
                        .clickable { selected = swatch }
                        .padding(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(TrixRadiusSmall))
                            .background(swatch.color)
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, TrixColors.text, RoundedCornerShape(TrixRadiusSmall))
                                } else {
                                    Modifier
                                },
                            ),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = swatch.name,
                        style = TrixType.caption,
                        color = if (isSelected) TrixColors.text else TrixColors.text2,
                    )
                }
            }
        }
        Text("${selected.name} · ${selected.hex}", style = TrixType.body, color = TrixColors.cyan)
    }
}

@Composable
private fun TypographySection() {
    Section("Типографика", "Четыре базовых стиля из TrixType") {
        TypographySample("Крупный · 28/800", "trix — мессенджер", TrixType.display)
        TypographySample("Заголовок · 20/700", "Заголовок экрана", TrixType.title)
        TypographySample("Основной · 15/400", "Основной текст интерфейса и сообщений.", TrixType.body)
        TypographySample("Подпись · 12/400", "Подпись, время и вспомогательный текст.", TrixType.caption)
    }
}

@Composable
private fun TypographySample(label: String, sample: String, style: TextStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = TrixType.caption, color = TrixColors.text2)
        Text(sample, style = style, color = TrixColors.text)
    }
}

@Composable
private fun ButtonsSection() {
    var count by remember { mutableIntStateOf(0) }
    Section("Кнопки", "Счётчик нажатий и сброс") {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { count++ },
                shape = RoundedCornerShape(TrixRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrixColors.blueHi,
                    contentColor = TrixColors.text,
                ),
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Нажать")
            }
            OutlinedButton(
                onClick = { count = 0 },
                shape = RoundedCornerShape(TrixRadius),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TrixColors.text2),
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Сбросить")
            }
        }
        Text("Нажатий: $count", style = TrixType.body, color = TrixColors.text2)
    }
}

@Composable
private fun FieldsSection() {
    var nickname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }

    val nicknameError = AuthService.usernameError(nickname)
    val emailError = AuthService.emailError(email)
    val passwordError = AuthService.passwordError(password)
    val showNicknameError = submitted || nickname.isNotEmpty()
    val showEmailError = submitted || email.isNotEmpty()
    val showPasswordError = submitted || password.isNotEmpty()
    val allValid = nicknameError == null && emailError == null && passwordError == null

    Section("Поля и валидация", "Ник от 3 символов, email по шаблону, пароль от 6") {
        OutlinedTextField(
            value = nickname,
            onValueChange = { nickname = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ник") },
            placeholder = { Text("Например, trix_user") },
            singleLine = true,
            isError = showNicknameError && nicknameError != null,
            supportingText = {
                if (showNicknameError) {
                    nicknameError?.let { Text(it) }
                }
            },
            colors = trixFieldColors(),
        )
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
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = { submitted = true },
                shape = RoundedCornerShape(TrixRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrixColors.blueHi,
                    contentColor = TrixColors.text,
                ),
            ) {
                Text("Проверить поля")
            }
            if (submitted && allValid) {
                Text("Все поля заполнены верно", style = TrixType.caption, color = TrixColors.green)
            }
        }
    }
}

@Composable
private fun SwitchesSection() {
    var notifications by remember { mutableStateOf(true) }
    var sound by remember { mutableStateOf(false) }
    Section("Переключатели", "Настройки уведомлений") {
        SwitchRow("Уведомления", "Показывать новые сообщения", notifications) { notifications = it }
        SwitchRow("Звук", "Проигрывать звук при получении", sound) { sound = it }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = TrixType.body, color = TrixColors.text)
            Text(subtitle, style = TrixType.caption, color = TrixColors.text2)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TrixColors.text,
                checkedTrackColor = TrixColors.blueHi,
                uncheckedThumbColor = TrixColors.text2,
                uncheckedTrackColor = TrixColors.surface2,
                uncheckedBorderColor = TrixColors.line,
            ),
        )
    }
}

@Composable
private fun ChipsSection() {
    val options = listOf("Kotlin", "Compose", "Supabase", "Ktor", "Realtime")
    var selected by remember { mutableStateOf(setOf("Kotlin")) }
    Section("Чипы", "Мультивыбор технологий") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { option ->
                val isSelected = option in selected
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selected = if (isSelected) selected - option else selected + option
                    },
                    label = { Text(option) },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = TrixColors.surface2,
                        labelColor = TrixColors.text2,
                        iconColor = TrixColors.text2,
                        selectedContainerColor = TrixColors.blue,
                        selectedLabelColor = TrixColors.text,
                        selectedLeadingIconColor = TrixColors.text,
                    ),
                )
            }
        }
        Text(
            "Выбрано: ${selected.size} · ${selected.joinToString(", ")}",
            style = TrixType.caption,
            color = TrixColors.text2,
        )
    }
}

@Composable
private fun MiniChatSection(snackbarHostState: SnackbarHostState, scope: CoroutineScope) {
    var messages by remember { mutableStateOf(seedMessages(Clock.System.now())) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(ChatFilter.ALL) }
    var ascending by remember { mutableStateOf(true) }
    var draft by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var nextId by remember { mutableLongStateOf(7L) }
    val listState = rememberLazyListState()

    val visible = remember(messages, query, filter, ascending) {
        val filtered = messages.filter { message ->
            val matchesFilter = when (filter) {
                ChatFilter.ALL -> true
                ChatFilter.MINE -> message.isMine
                ChatFilter.OTHERS -> !message.isMine
            }
            val matchesQuery = query.isBlank() ||
                message.text.contains(query, ignoreCase = true) ||
                message.author.contains(query, ignoreCase = true)
            matchesFilter && matchesQuery
        }.sortedBy { it.time }
        if (ascending) filtered else filtered.reversed()
    }

    LaunchedEffect(messages.size, ascending) {
        if (visible.isNotEmpty()) {
            val target = if (ascending) visible.lastIndex else 0
            listState.animateScrollToItem(target)
        }
    }

    fun deleteMessage(message: ChatMessage) {
        messages = messages.filterNot { it.id == message.id }
        if (editingId == message.id) {
            editingId = null
            draft = ""
        }
        scope.launch {
            val result = snackbarHostState.showSnackbar(
                message = "Сообщение удалено",
                actionLabel = "вернуть",
            )
            if (result == SnackbarResult.ActionPerformed) {
                messages = (messages + message).sortedBy { it.time }
            }
        }
    }

    Section("Мини-чат", "Отправка, редактирование, удаление, поиск, фильтр и сортировка") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Сообщений: ${visible.size} из ${messages.size}",
                style = TrixType.caption,
                color = TrixColors.text2,
            )
            TextButton(onClick = { ascending = !ascending }) {
                Icon(
                    imageVector = if (ascending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = TrixColors.cyan,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (ascending) "Сначала старые" else "Сначала новые",
                    style = TrixType.caption,
                    color = TrixColors.cyan,
                )
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Поиск по сообщениям") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Очистить поиск")
                    }
                }
            } else {
                null
            },
            singleLine = true,
            colors = trixFieldColors(),
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ChatFilter.entries) { chatFilter ->
                FilterChip(
                    selected = filter == chatFilter,
                    onClick = { filter = chatFilter },
                    label = { Text(chatFilter.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = TrixColors.surface2,
                        labelColor = TrixColors.text2,
                        selectedContainerColor = TrixColors.blue,
                        selectedLabelColor = TrixColors.text,
                    ),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .clip(RoundedCornerShape(TrixRadiusSmall))
                .background(TrixColors.bg2),
        ) {
            if (visible.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Сообщения не найдены", style = TrixType.body, color = TrixColors.text2)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visible, key = { it.id }) { message ->
                        MessageBubble(
                            message = message,
                            onEdit = {
                                editingId = message.id
                                draft = message.text
                            },
                            onDelete = { deleteMessage(message) },
                        )
                    }
                }
            }
        }
        if (editingId != null) {
            Text("Редактирование сообщения", style = TrixType.caption, color = TrixColors.amber)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text(if (editingId == null) "Сообщение" else "Измените сообщение") },
                maxLines = 3,
                colors = trixFieldColors(),
            )
            if (editingId != null) {
                IconButton(onClick = { editingId = null; draft = "" }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Отмена редактирования",
                        tint = TrixColors.text2,
                    )
                }
            }
            Button(
                onClick = {
                    val text = draft.trim()
                    if (text.isNotEmpty()) {
                        val id = editingId
                        if (id == null) {
                            messages = messages + ChatMessage(
                                id = nextId,
                                author = "Вы",
                                text = text,
                                time = Clock.System.now(),
                                isMine = true,
                            )
                            nextId += 1
                        } else {
                            messages = messages.map { message ->
                                if (message.id == id) {
                                    message.copy(text = text, edited = true)
                                } else {
                                    message
                                }
                            }
                            editingId = null
                        }
                        draft = ""
                    }
                },
                enabled = draft.isNotBlank(),
                shape = RoundedCornerShape(TrixRadius),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrixColors.blueHi,
                    contentColor = TrixColors.text,
                    disabledContainerColor = TrixColors.surface2,
                    disabledContentColor = TrixColors.text2,
                ),
            ) {
                Icon(
                    imageVector = if (editingId == null) {
                        Icons.AutoMirrored.Filled.Send
                    } else {
                        Icons.Default.Check
                    },
                    contentDescription = if (editingId == null) "Отправить" else "Сохранить",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isMine) Arrangement.End else Arrangement.Start,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .clip(RoundedCornerShape(TrixRadiusBubble))
                .background(if (message.isMine) TrixColors.blue else TrixColors.surface2)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            if (!message.isMine) {
                Text(message.author, style = TrixType.caption, color = TrixColors.cyan)
            }
            Text(message.text, style = TrixType.body, color = TrixColors.text)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = buildString {
                        append(formatChatTime(message.time))
                        if (message.edited) append(" · изменено")
                    },
                    style = TrixType.caption,
                    color = TrixColors.text2,
                )
                if (message.isMine) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Редактировать",
                            modifier = Modifier.size(14.dp),
                            tint = TrixColors.text,
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Удалить",
                            modifier = Modifier.size(14.dp),
                            tint = TrixColors.text,
                        )
                    }
                }
            }
        }
    }
}

private fun seedMessages(now: Instant): List<ChatMessage> {
    return listOf(
        ChatMessage(1, "Алиса", "Привет! Ты уже посмотрел новый дизайн?", now.minus(50.minutes), false),
        ChatMessage(2, "Борис", "Да, тёмная тема выглядит отлично.", now.minus(40.minutes), false),
        ChatMessage(3, "Вы", "Спасибо! Я добавил синий акцент.", now.minus(30.minutes), true),
        ChatMessage(4, "Алиса", "Кнопки стали заметнее.", now.minus(20.minutes), false),
        ChatMessage(5, "Борис", "А чат работает в реальном времени?", now.minus(10.minutes), false),
        ChatMessage(6, "Вы", "Да, сообщения приходят через Supabase Realtime.", now.minus(5.minutes), true),
    )
}

private fun formatChatTime(instant: Instant): String {
    val local = instant.toLocalDateTime(TimeZone.currentSystemDefault())
    val hour = local.hour.toString().padStart(2, '0')
    val minute = local.minute.toString().padStart(2, '0')
    return "$hour:$minute"
}
