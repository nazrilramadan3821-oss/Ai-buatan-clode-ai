package com.novamind.app.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novamind.app.ChatViewModel
import com.novamind.app.data.ChatMessage

private val Suggestions = listOf(
    "Jelaskan blockchain dengan analogi sederhana",
    "Bantu aku bikin rencana belajar 7 hari",
    "Tulis caption Instagram untuk kopi pagi",
    "Ringkas cara kerja AI dalam 5 poin",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(vm: ChatViewModel) {
    var showSettings by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val itemCount = vm.messages.size + if (vm.loading) 1 else 0

    LaunchedEffect(itemCount) {
        if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF15122E), NovaBg, NovaBg))
            )
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(NovaGradient)
                            )
                            Spacer(Modifier.size(10.dp))
                            Text("NovaMind", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                        }
                    },
                    actions = {
                        if (vm.messages.isNotEmpty()) {
                            IconButton(onClick = { vm.clearChat() }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Hapus chat", tint = NovaMuted)
                            }
                        }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Pengaturan", tint = NovaMuted)
                        }
                    },
                )
            },
        ) { padding ->
            Column(
                Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .imePadding()
            ) {
                Box(Modifier.weight(1f)) {
                    if (vm.messages.isEmpty()) {
                        EmptyState(onPick = { vm.send(it) })
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            itemsIndexed(vm.messages) { _, m -> Bubble(m) }
                            if (vm.loading) {
                                item { TypingBubble() }
                            }
                        }
                    }
                }

                vm.error?.let { msg ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF3A1C26))
                            .padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            msg,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { vm.dismissError() }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = NovaMuted)
                        }
                    }
                }

                InputBar(
                    value = input,
                    onChange = { input = it },
                    enabled = !vm.loading,
                    onSend = {
                        vm.send(input)
                        input = ""
                    },
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            apiKey = vm.apiKey,
            model = vm.model,
            system = vm.system,
            onDismiss = { showSettings = false },
            onSave = { k, m, s ->
                vm.saveSettings(k, m, s)
                showSettings = false
            },
        )
    }
}

@Composable
private fun EmptyState(onPick: (String) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(NovaGradient),
            contentAlignment = Alignment.Center,
        ) {
            Text("✦", fontSize = 34.sp, color = Color(0xFF12102B))
        }
        Spacer(Modifier.height(20.dp))
        Text("Halo, aku NovaMind", fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(
            "Tanya apa saja. Coba salah satu ini:",
            color = NovaMuted,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Suggestions.forEach { s ->
            Box(
                Modifier
                    .padding(vertical = 4.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF2B3050), RoundedCornerShape(16.dp))
                    .background(NovaSurface)
                    .clickable { onPick(s) }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(s, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun Bubble(m: ChatMessage) {
    val mine = m.role == "user"
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
    ) {
        val shape = RoundedCornerShape(
            topStart = 18.dp, topEnd = 18.dp,
            bottomStart = if (mine) 18.dp else 4.dp,
            bottomEnd = if (mine) 4.dp else 18.dp,
        )
        Box(
            Modifier
                .widthIn(max = 320.dp)
                .clip(shape)
                .then(
                    if (mine) Modifier.background(Brush.linearGradient(listOf(Color(0xFF6C5CFF), Color(0xFF3FB7C8))))
                    else Modifier.background(NovaSurface).border(1.dp, Color(0xFF262B45), shape)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            SelectionContainer {
                Text(
                    m.text,
                    color = if (mine) Color.White else NovaText,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                )
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        Row(
            Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(NovaSurface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = NovaCyan,
            )
            Spacer(Modifier.size(10.dp))
            Text("berpikir…", color = NovaMuted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun InputBar(
    value: String,
    onChange: (String) -> Unit,
    enabled: Boolean,
    onSend: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Tulis pesan…", color = NovaMuted) },
            maxLines = 5,
            shape = RoundedCornerShape(24.dp),
        )
        Spacer(Modifier.size(8.dp))
        val canSend = enabled && value.isNotBlank()
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(if (canSend) NovaGradient else Brush.linearGradient(listOf(Color(0xFF2B3050), Color(0xFF2B3050))))
                .clickable(enabled = canSend, onClick = onSend),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Send,
                contentDescription = "Kirim",
                tint = if (canSend) Color(0xFF12102B) else NovaMuted,
            )
        }
    }
}

@Composable
private fun SettingsDialog(
    apiKey: String,
    model: String,
    system: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var k by remember { mutableStateOf(apiKey) }
    var m by remember { mutableStateOf(model) }
    var s by remember { mutableStateOf(system) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NovaSurface,
        title = { Text("Pengaturan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = k,
                    onValueChange = { k = it },
                    label = { Text("Anthropic API key") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                OutlinedTextField(
                    value = m,
                    onValueChange = { m = it },
                    label = { Text("Model") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = s,
                    onValueChange = { s = it },
                    label = { Text("Kepribadian (system prompt)") },
                    maxLines = 5,
                )
                Text(
                    "Key disimpan hanya di perangkat ini dan dikirim langsung ke api.anthropic.com.",
                    color = NovaMuted,
                    fontSize = 12.sp,
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(k, m, s) }) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}
