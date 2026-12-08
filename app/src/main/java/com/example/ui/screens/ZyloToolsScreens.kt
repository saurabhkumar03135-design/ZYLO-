package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.*
import com.example.data.preferences.ZyloSettingsState
import com.example.ui.components.QrCodeCanvas
import com.example.ui.components.ZyloAvatar
import com.example.ui.theme.*
import com.example.viewmodel.ActiveCallState
import kotlin.math.roundToInt

@Composable
fun DashboardInsightsDialog(
    account: AccountEntity?,
    posts: List<PostEntity>,
    onDismiss: () -> Unit
) {
    val totalLikes = posts.sumOf { it.likesCount }
    val totalComments = posts.sumOf { it.commentsCount }
    val trialReels = posts.count { it.isTrialReel }
    val weeklyData = listOf(0.45f, 0.72f, 0.58f, 0.90f, 0.68f, 0.95f, 0.84f)
    val days = listOf("M", "T", "W", "T", "F", "S", "S")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Professional Dashboard & Insights") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Accounts Reached", fontSize = 11.sp)
                            Text("${(totalLikes * 3) + 4200}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("+24.8% vs last week", fontSize = 11.sp, color = ZyloCloseFriendGreen)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Creator Tier", fontSize = 11.sp)
                            Text(account?.category ?: "Creator", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("$trialReels Trial Reels", fontSize = 11.sp)
                        }
                    }
                }

                Text("Weekly Engagement Insights", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                    val barW = size.width / (weeklyData.size * 2f)
                    weeklyData.forEachIndexed { idx, value ->
                        val h = size.height * value
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(ZyloNeonOrchid, ZyloElectricViolet)),
                            topLeft = Offset(idx * barW * 2 + barW * 0.4f, size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    days.forEach { Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }

                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Likes: $totalLikes", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Comments: $totalComments", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Saves: ${posts.count { it.isSaved }}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
fun SecretVaultDialog(
    correctPin: String,
    items: List<VaultItemEntity>,
    onAddVaultItem: (String, String, String?) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var pickedImage by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> pickedImage = uri?.toString() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Lock, null, tint = ZyloElectricViolet)
                Text("Secret Vault")
            }
        },
        text = {
            if (!unlocked) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter 4-digit Vault PIN (default: $correctPin)", fontSize = 12.5.sp)
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) { pinInput = it; pinError = false } },
                        label = { Text("Vault PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        isError = pinError
                    )
                    if (pinError) Text("Wrong PIN! Try $correctPin", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Secret Title") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Private Note") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) { Text(if (pickedImage == null) "Attach Photo" else "Photo Ready") }
                        Button(onClick = {
                            if (title.isNotBlank() || note.isNotBlank() || pickedImage != null) {
                                onAddVaultItem(title, note, pickedImage)
                                title = ""; note = ""; pickedImage = null
                            }
                        }) { Text("Lock Item") }
                    }
                    LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(items, key = { it.id }) { item ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        if (item.secretNote.isNotBlank()) Text(item.secretNote, fontSize = 12.sp)
                                        if (!item.imageUri.isNullOrBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            AsyncImage(
                                                model = item.imageUri,
                                                contentDescription = item.title,
                                                modifier = Modifier.height(70.dp).fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteItem(item.id) }) {
                                        Icon(Icons.Default.Delete, "Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!unlocked) {
                Button(onClick = {
                    if (pinInput == correctPin) unlocked = true else pinError = true
                }) { Text("Unlock") }
            } else {
                Button(onClick = onDismiss) { Text("Lock & Close") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PaiseGameDialog(
    coins: Int,
    onAwardCoins: (Int, String) -> Unit,
    onSpendCoins: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var rotation by remember { mutableFloatStateOf(0f) }
    val animatedRot by animateFloatAsState(
        targetValue = rotation,
        animationSpec = tween(durationMillis = 900),
        label = "wheelSpin"
    )
    var lastReward by remember { mutableStateOf("Spin to win virtual ZYLO Coins!") }
    var triviaIndex by remember { mutableIntStateOf(0) }
    val trivia = remember {
        listOf(
            Triple("Which AI powers AI Dost in ZYLO?", listOf("Gemini", "Calculator"), 0),
            Triple("What color ring shows Close Friends?", listOf("Red", "Green"), 1),
            Triple("Which mode hides Reels for focus?", listOf("Padhai Mode", "Party Mode"), 0)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.MonetizationOn, null, tint = ZyloGoldCoin)
                Text("Paise wala Game (Virtual Coins)")
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Balance: $coins ZYLO Coins",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ZyloGoldCoin
                )
                Text(
                    "Virtual in-app coins for creator badges & stickers (no real cash).",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .rotate(animatedRot)
                        .clip(CircleShape)
                        .background(Brush.sweepGradient(listOf(ZyloElectricViolet, ZyloHotMagenta, ZyloGoldCoin, ZyloElectricViolet))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Text(lastReward, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Button(onClick = {
                    val reward = listOf(25, 50, 100, 150).random()
                    rotation += 720f + (45..270).random()
                    lastReward = "Won +$reward ZYLO Coins!"
                    onAwardCoins(reward, "Lucky Spin")
                }) {
                    Text("Spin Wheel (+Coins)")
                }

                HorizontalDivider()
                val currentQ = trivia[triviaIndex % trivia.size]
                Text("Quick Trivia (+40 Coins):", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Text(currentQ.first, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    currentQ.second.forEachIndexed { idx, ans ->
                        FilledTonalButton(onClick = {
                            if (idx == currentQ.third) {
                                onAwardCoins(40, "Trivia Correct")
                            }
                            triviaIndex++
                        }) { Text(ans, fontSize = 11.5.sp) }
                    }
                }

                OutlinedButton(onClick = { onSpendCoins(100, "Royal Crown Badge") }) {
                    Text("Unlock Crown Badge (100 Coins)", fontSize = 11.5.sp)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

@Composable
fun PrivacyModerationDialog(
    settings: ZyloSettingsState,
    relations: List<UserRelationEntity>,
    onSavePrivacy: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onToggleRestrict: (String, String) -> Unit,
    onToggleBlock: (String, String) -> Unit,
    onToggleMute: (String, String) -> Unit,
    onToggleCloseFriend: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var privateAcc by remember(settings) { mutableStateOf(settings.isPrivateAccount) }
    var allowDms by remember(settings) { mutableStateOf(settings.allowDmsFromEveryone) }
    var activityStatus by remember(settings) { mutableStateOf(settings.showActivityStatus) }
    var hideStory by remember(settings) { mutableStateOf(settings.hideStoryFromUnknowns) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Privacy, Restrict, Block & Mute") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Private Account", fontSize = 13.5.sp)
                        Switch(checked = privateAcc, onCheckedChange = { privateAcc = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Allow DMs from Everyone", fontSize = 13.5.sp)
                        Switch(checked = allowDms, onCheckedChange = { allowDms = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Show Activity Status", fontSize = 13.5.sp)
                        Switch(checked = activityStatus, onCheckedChange = { activityStatus = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Hide Story from Unknowns", fontSize = 13.5.sp)
                        Switch(checked = hideStory, onCheckedChange = { hideStory = it })
                    }
                    HorizontalDivider(Modifier.padding(vertical = 6.dp))
                    Text("People Controls (Close Friends / Restrict / Mute / Block)", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }

                items(relations, key = { it.handle }) { rel ->
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                            Text("${rel.displayName} (${rel.handle})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                FilterChip(
                                    selected = rel.isCloseFriend,
                                    onClick = { onToggleCloseFriend(rel.handle, rel.displayName) },
                                    label = { Text("CF", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = rel.isMuteLabel(),
                                    onClick = { onToggleMute(rel.handle, rel.displayName) },
                                    label = { Text("Mute", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = rel.isRestricted,
                                    onClick = { onToggleRestrict(rel.handle, rel.displayName) },
                                    label = { Text("Restrict", fontSize = 10.sp) }
                                )
                                FilterChip(
                                    selected = rel.isBlocked,
                                    onClick = { onToggleBlock(rel.handle, rel.displayName) },
                                    label = { Text("Block", fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSavePrivacy(privateAcc, allowDms, activityStatus, hideStory)
                onDismiss()
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun UserRelationEntity.isMuteLabel() = isMuted

@Composable
fun ActiveCallOverlay(
    call: ActiveCallState,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleCamera: () -> Unit,
    onEndCall: () -> Unit
) {
    val mins = call.elapsedSeconds / 60
    val secs = call.elapsedSeconds % 60
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(ZyloDeepPlum, ZyloDeepObsidian)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(color = ZyloElectricViolet.copy(alpha = 0.25f), shape = RoundedCornerShape(50)) {
                Text(
                    if (call.isVideoCall) "ZYLO Video Call" else "ZYLO Voice Call",
                    color = ZyloSoftLavender,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            ZyloAvatar(name = call.peerName, size = 104.dp)
            Text(call.peerName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            Text("%02d:%02d • Connected".format(mins, secs), color = ZyloMutedLilac, fontSize = 14.sp)
        }

        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FilledTonalIconButton(onClick = onToggleMute, modifier = Modifier.size(56.dp)) {
                Icon(if (call.isMuted) Icons.Default.MicOff else Icons.Default.Mic, "Mute")
            }
            FilledTonalIconButton(onClick = onToggleSpeaker, modifier = Modifier.size(56.dp)) {
                Icon(if (call.isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.Hearing, "Speaker")
            }
            if (call.isVideoCall) {
                FilledTonalIconButton(onClick = onToggleCamera, modifier = Modifier.size(56.dp)) {
                    Icon(if (call.isCameraOff) Icons.Default.VideocamOff else Icons.Default.Videocam, "Camera")
                }
            }
            FilledIconButton(
                onClick = onEndCall,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = ZyloLiveRed),
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.CallEnd, "End Call", tint = Color.White)
            }
        }
    }
}

@Composable
fun VoiceCommandDialog(
    onVoiceCommand: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var statusText by remember { mutableStateOf("Tap Mic & speak a command (e.g. \"Open Reels\", \"AI Dost\", \"Dark Mode\")") }
    var isListening by remember { mutableStateOf(false) }

    val startListening = {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    isListening = true
                    statusText = "Listening..."
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { isListening = false }
                override fun onError(error: Int) {
                    isListening = false
                    statusText = "Couldn't catch that — tap a quick voice command below or retry!"
                    recognizer.destroy()
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    if (spoken.isNotBlank()) {
                        statusText = "Heard: \"$spoken\""
                        onVoiceCommand(spoken)
                    }
                    recognizer.destroy()
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            }
            recognizer.startListening(intent)
        } else {
            statusText = "Speech recognition unavailable on this device. Use quick commands below!"
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening() else statusText = "Mic permission denied. Tap a command below."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Voice se App Chalana") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledIconButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) startListening() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.size(64.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isListening) ZyloHotMagenta else ZyloElectricViolet
                    )
                ) {
                    Icon(Icons.Default.Mic, "Start Voice Command", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Text(statusText, fontSize = 12.5.sp)
                Text("Try Voice Commands:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                val presets = listOf("Open Reels", "Open AI Dost", "Open Search", "Padhai Mode", "Toggle Dark Mode", "Open Vault")
                presets.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { cmd ->
                            SuggestionChip(onClick = { onVoiceCommand(cmd); onDismiss() }, label = { Text(cmd, fontSize = 11.sp) })
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun QrCodeDialog(account: AccountEntity?, onDismiss: () -> Unit) {
    val handle = account?.handle ?: "@aarav.zylo"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ZYLO QR Code") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                QrCodeCanvas(handle = handle)
                Text(handle, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.primary)
                Text("Scan to follow & message on ZYLO", fontSize = 12.sp)
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Done") } }
    )
}
