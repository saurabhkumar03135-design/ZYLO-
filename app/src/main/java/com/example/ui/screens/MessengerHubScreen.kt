package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ai.AiChatMessage
import com.example.ai.ZyloAiPersona
import com.example.data.local.AccountEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.data.local.NoteEntity
import com.example.ui.components.ZyloAvatar
import com.example.ui.theme.*
import com.example.viewmodel.AiUiState
import kotlinx.coroutines.flow.Flow

enum class MessengerSection(val label: String) {
    DM("DMs"),
    GROUP("Groups"),
    BROADCAST("Channels"),
    OFFLINE("Offline Chat"),
    AI_DOST("AI Dost"),
    META_AI("Meta AI")
}

@Composable
fun MessengerHubScreen(
    initialSection: MessengerSection = MessengerSection.DM,
    currentAccount: AccountEntity?,
    notes: List<NoteEntity>,
    threads: List<ChatThreadEntity>,
    isOnline: Boolean,
    aiDostMessages: List<AiChatMessage>,
    metaAiMessages: List<AiChatMessage>,
    aiUiState: AiUiState,
    observeMessages: (Long) -> Flow<List<ChatMessageEntity>>,
    onPostNote: (String, String?) -> Unit,
    onSendMessage: (ChatThreadEntity, String, String?, String?, Boolean) -> Unit,
    onSyncOffline: () -> Unit,
    onCreateThread: (String, String, String, Int) -> Unit,
    onStartCall: (String, String, Boolean) -> Unit,
    onSendAiMessage: (ZyloAiPersona, String) -> Unit,
    onBack: () -> Unit
) {
    var section by remember(initialSection) { mutableStateOf(initialSection) }
    var activeThread by remember { mutableStateOf<ChatThreadEntity?>(null) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showNewGroupDialog by remember { mutableStateOf(false) }

    BackHandler {
        if (activeThread != null) {
            activeThread = null
        } else {
            onBack()
        }
    }

    if (activeThread != null) {
        val thread = activeThread!!
        val messages by observeMessages(thread.id).collectAsStateWithLifecycle(initialValue = emptyList())
        ChatThreadScreen(
            thread = thread,
            messages = messages,
            isOnline = isOnline,
            onSend = { text, imgUri, sticker, offlineQueue ->
                onSendMessage(thread, text, imgUri, sticker, offlineQueue)
            },
            onSyncOffline = onSyncOffline,
            onVoiceCall = { onStartCall(thread.title, thread.handle, false) },
            onVideoCall = { onStartCall(thread.title, thread.handle, true) },
            onBack = { activeThread = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("ZYLO Messenger", fontWeight = FontWeight.Bold, fontSize = 19.sp)
            }
            IconButton(onClick = { showNewGroupDialog = true }) {
                Icon(Icons.Default.GroupAdd, contentDescription = "New Group or Channel")
            }
        }

        // Notes Bar (#33 Notes)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(76.dp).clickable { showNoteDialog = true }
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("+ Note", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    ZyloAvatar(name = currentAccount?.name ?: "You", size = 48.dp, hasStoryRing = false)
                    Text("Your note", fontSize = 11.sp, maxLines = 1)
                }
            }
            items(notes, key = { it.id }) { note ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(86.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(note.text, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (!note.musicTitle.isNullOrBlank()) {
                                Text("♪ ${note.musicTitle}", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    ZyloAvatar(name = note.authorName, size = 44.dp, hasStoryRing = false)
                    Text(note.authorName, fontSize = 11.sp, maxLines = 1)
                }
            }
        }

        // Section Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MessengerSection.entries) { sec ->
                FilterChip(
                    selected = sec == section,
                    onClick = { section = sec },
                    label = { Text(sec.label, fontSize = 12.sp) },
                    modifier = Modifier.testTag("messenger_tab_${sec.name.lowercase()}")
                )
            }
        }

        when (section) {
            MessengerSection.AI_DOST -> {
                AiChatPanel(
                    persona = ZyloAiPersona.AI_DOST,
                    messages = aiDostMessages,
                    aiUiState = aiUiState,
                    onSend = { onSendAiMessage(ZyloAiPersona.AI_DOST, it) }
                )
            }
            MessengerSection.META_AI -> {
                AiChatPanel(
                    persona = ZyloAiPersona.META_AI,
                    messages = metaAiMessages,
                    aiUiState = aiUiState,
                    onSend = { onSendAiMessage(ZyloAiPersona.META_AI, it) }
                )
            }
            else -> {
                val targetType = when (section) {
                    MessengerSection.DM -> "DM"
                    MessengerSection.GROUP -> "GROUP"
                    MessengerSection.BROADCAST -> "BROADCAST"
                    MessengerSection.OFFLINE -> "OFFLINE"
                    else -> "DM"
                }
                val filtered = threads.filter { it.threadType == targetType && !it.isBlocked }

                if (section == MessengerSection.OFFLINE) {
                    Surface(
                        color = ZyloOfflineCyan.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Bina Internet wala Chat (Local Mesh)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text(
                                    if (isOnline) "Online now • Local queue ready to sync"
                                    else "Offline mode • Messages queue locally via Wi-Fi Mesh",
                                    fontSize = 11.5.sp
                                )
                            }
                            FilledTonalButton(onClick = onSyncOffline) {
                                Text("Sync", fontSize = 12.sp)
                            }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { thread ->
                        Surface(
                            onClick = { activeThread = thread },
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    ZyloAvatar(name = thread.title, size = 46.dp, hasStoryRing = thread.threadType != "OFFLINE")
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(thread.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                        Text(
                                            thread.lastMessage,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row {
                                    IconButton(onClick = { onStartCall(thread.title, thread.handle, false) }) {
                                        Icon(Icons.Default.Call, "Voice Call", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onStartCall(thread.title, thread.handle, true) }) {
                                        Icon(Icons.Default.Videocam, "Video Call", tint = ZyloNeonOrchid)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        var noteText by remember { mutableStateOf("") }
        var musicText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("Share a 24h Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("What's on your mind?") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = musicText,
                        onValueChange = { musicText = it },
                        label = { Text("Music vibe (optional)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onPostNote(noteText, musicText)
                    showNoteDialog = false
                }) { Text("Share") }
            },
            dismissButton = { TextButton(onClick = { showNoteDialog = false }) { Text("Cancel") } }
        )
    }

    if (showNewGroupDialog) {
        var title by remember { mutableStateOf("") }
        var type by remember { mutableStateOf("GROUP") }
        AlertDialog(
            onDismissRequest = { showNewGroupDialog = false },
            title = { Text("Create Group / Channel") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Group or Channel Name") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = type == "GROUP", onClick = { type = "GROUP" }, label = { Text("Group Chat") })
                        FilterChip(selected = type == "BROADCAST", onClick = { type = "BROADCAST" }, label = { Text("Broadcast") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onCreateThread(title, "#${title.lowercase().replace(" ", "")}", type, if (type == "GROUP") 5 else 100)
                        showNewGroupDialog = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewGroupDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ChatThreadScreen(
    thread: ChatThreadEntity,
    messages: List<ChatMessageEntity>,
    isOnline: Boolean,
    onSend: (String, String?, String?, Boolean) -> Unit,
    onSyncOffline: () -> Unit,
    onVoiceCall: () -> Unit,
    onVideoCall: () -> Unit,
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var offlineQueueMode by remember { mutableStateOf(thread.threadType == "OFFLINE") }
    var showStickers by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { onSend("Sent a photo", it.toString(), null, offlineQueueMode) }
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onVoiceCall()
    }

    val videoPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.all { it }) onVideoCall()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                    ZyloAvatar(name = thread.title, size = 36.dp, hasStoryRing = false)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(thread.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            if (thread.threadType == "OFFLINE") "Bina Internet Mesh • ${if (isOnline) "Ready" else "Offline"}"
                            else "${thread.threadType} • ${thread.memberCount} members",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row {
                    IconButton(onClick = { audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                        Icon(Icons.Default.Call, "Voice Call", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        videoPermLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                    }) {
                        Icon(Icons.Default.Videocam, "Video Call", tint = ZyloNeonOrchid)
                    }
                }
            }
        }

        if (thread.threadType == "OFFLINE") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = offlineQueueMode, onCheckedChange = { offlineQueueMode = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Queue Offline", fontSize = 12.sp)
                }
                TextButton(onClick = onSyncOffline) { Text("Flush & Sync") }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isFromMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!msg.isFromMe) {
                                Text(msg.senderHandle, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ZyloNeonOrchid)
                            }
                            if (!msg.imageUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = msg.imageUri,
                                    contentDescription = "Sent photo",
                                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            if (!msg.sticker.isNullOrBlank()) {
                                Text(msg.sticker, fontSize = 32.sp)
                            } else {
                                Text(
                                    msg.text,
                                    color = if (msg.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp
                                )
                            }
                            if (msg.isOfflineQueued) {
                                Text("Queued Offline (Pending Sync)", fontSize = 10.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                        }
                    }
                }
            }
        }

        if (showStickers) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(listOf("💜", "🔥", "✨", "🎉", "🎧", "😎", "🫶", "🚀")) { emoji ->
                    Surface(
                        onClick = {
                            onSend("", null, emoji, offlineQueueMode)
                            showStickers = false
                        },
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = CircleShape
                    ) {
                        Text(emoji, fontSize = 24.sp, modifier = Modifier.padding(10.dp))
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                Icon(Icons.Default.Photo, "Send Photo", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = { showStickers = !showStickers }) {
                Icon(Icons.Default.EmojiEmotions, "Stickers", tint = ZyloNeonOrchid)
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Message...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onSend(input, null, null, offlineQueueMode)
                        input = ""
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun AiChatPanel(
    persona: ZyloAiPersona,
    messages: List<AiChatMessage>,
    aiUiState: AiUiState,
    onSend: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val quickPrompts = if (persona == ZyloAiPersona.AI_DOST) {
        listOf("Bhai study focus tips de!", "Purple Reel caption idea", "Motivate me today")
    } else {
        listOf("Trending #hashtags for Reels", "Write a ZYLO bio", "Explain Jetpack Compose")
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickPrompts) { prompt ->
                SuggestionChip(onClick = { onSend(prompt) }, label = { Text(prompt, fontSize = 11.5.sp) })
            }
        }

        if (aiUiState is AiUiState.Error) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = aiUiState.message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 12.5.sp,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isFromUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (msg.isFromUser) {
                            ZyloElectricViolet
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 300.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!msg.isFromUser) {
                                Text(
                                    if (persona == ZyloAiPersona.AI_DOST) "AI Dost" else "Meta AI",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ZyloNeonOrchid
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                text = if (msg.isStreaming && msg.text.isBlank()) "Thinking..." else msg.text,
                                color = if (msg.isFromUser) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = {
                    Text(
                        if (persona == ZyloAiPersona.AI_DOST) "Chat with AI Dost..."
                        else "Ask Meta AI anything..."
                    )
                },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("ai_chat_input")
            )
            FilledIconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onSend(input)
                        input = ""
                    }
                },
                enabled = aiUiState !is AiUiState.Loading,
                modifier = Modifier.testTag("ai_chat_send_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to AI")
            }
        }
    }
}
