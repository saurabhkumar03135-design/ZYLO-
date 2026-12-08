package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.data.local.StoryEntity
import com.example.ui.components.filterColorMatrix
import com.example.ui.components.resolveDrawableRes
import com.example.ui.components.zyloCameraFilters
import com.example.ui.theme.*
import com.example.viewmodel.LiveBroadcastState

enum class CreatorMode(val label: String) {
    POST("Post"),
    STORY("Story / Status"),
    REEL("Reel / Trial"),
    ZYLO_TV("ZYLO TV"),
    LIVE("Go Live")
}

@Composable
fun CameraAndCreatorScreen(
    initialMode: CreatorMode = CreatorMode.POST,
    remixHandle: String? = null,
    liveState: LiveBroadcastState,
    onPublishPost: (
        collabHandle: String?,
        imageUri: String?,
        drawableKey: String,
        isVideo: Boolean,
        isReel: Boolean,
        isTrialReel: Boolean,
        isZyloTv: Boolean,
        tvEpisodeTitle: String?,
        caption: String,
        hashtags: String,
        musicTitle: String,
        stickerText: String?,
        productTitle: String?,
        productPrice: String?,
        filterName: String,
        isCloseFriends: Boolean,
        isRemix: Boolean,
        remixFromHandle: String?
    ) -> Unit,
    onPublishStory: (
        imageUri: String?,
        drawableKey: String,
        caption: String,
        musicTitle: String,
        stickerText: String?,
        addYoursPrompt: String?,
        isCloseFriends: Boolean,
        isStatus: Boolean,
        statusEmoji: String
    ) -> Unit,
    onStartLive: (String) -> Unit,
    onSendLiveComment: (String) -> Unit,
    onSendLiveHeart: () -> Unit,
    onEndLive: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var selectedFilter by remember { mutableStateOf("Royal Purple") }
    var selectedImageUri by remember { mutableStateOf<String?>(null) }
    var selectedPresetKey by remember { mutableStateOf("neon_city") }
    var useLiveCamera by remember { mutableStateOf(false) }

    var caption by remember { mutableStateOf("") }
    var hashtags by remember { mutableStateOf("#ZyloVibes #PurpleMood") }
    var musicTitle by remember { mutableStateOf("Midnight Lavender • Zylo Beats") }
    var stickerText by remember { mutableStateOf("") }
    var collabHandle by remember { mutableStateOf("") }
    var productTitle by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }
    var addYoursPrompt by remember { mutableStateOf("") }
    var isCloseFriends by remember { mutableStateOf(false) }
    var isTrialReel by remember { mutableStateOf(false) }
    var isStatus by remember { mutableStateOf(false) }
    var statusEmoji by remember { mutableStateOf("✨") }
    var tvEpisodeTitle by remember { mutableStateOf("") }
    var liveCommentInput by remember { mutableStateOf("") }

    BackHandler { onBack() }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        useLiveCamera = granted
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            selectedImageUri = it.toString()
            useLiveCamera = false
        }
    }

    val musicTracks = remember {
        listOf(
            "Midnight Lavender • Zylo Beats",
            "Aura Sounds • LoFi",
            "Electric Pulse • DJ Nova",
            "Ocean Dusk • Acoustic"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Close Creator")
                }
                Text(
                    if (!remixHandle.isNullOrBlank()) "Remix with $remixHandle" else "ZYLO Studio & Filter Cam",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
            }
            IconButton(onClick = {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                if (granted) useLiveCamera = !useLiveCamera
                else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }) {
                Icon(Icons.Default.CameraAlt, "Toggle Live Camera", tint = ZyloNeonOrchid)
            }
        }

        // Mode Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CreatorMode.entries) { m ->
                FilterChip(
                    selected = m == mode,
                    onClick = { mode = m },
                    label = { Text(m.label, fontSize = 12.sp) },
                    modifier = Modifier.testTag("creator_mode_${m.name.lowercase()}")
                )
            }
        }

        if (mode == CreatorMode.LIVE) {
            LiveStudioSection(
                liveState = liveState,
                useLiveCamera = useLiveCamera,
                title = caption,
                onTitleChange = { caption = it },
                commentInput = liveCommentInput,
                onCommentInputChange = { liveCommentInput = it },
                onEnableCam = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                    if (granted) useLiveCamera = true else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onStartLive = { onStartLive(caption) },
                onSendComment = {
                    onSendLiveComment(liveCommentInput)
                    liveCommentInput = ""
                },
                onSendHeart = onSendLiveHeart,
                onEndLive = onEndLive
            )
            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Filter Camera / Media Preview (#20 Filter wala Camera)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                ) {
                    if (useLiveCamera) {
                        CameraXLivePreview(modifier = Modifier.fillMaxSize())
                    } else if (selectedImageUri != null) {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Selected media",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            colorFilter = filterColorMatrix(selectedFilter)
                        )
                    } else {
                        Image(
                            painter = painterResource(resolveDrawableRes(selectedPresetKey)),
                            contentDescription = "Preview",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            colorFilter = filterColorMatrix(selectedFilter)
                        )
                    }

                    Row(
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FilledTonalButton(onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery", fontSize = 12.sp)
                        }
                        FilledTonalButton(onClick = {
                            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                            if (granted) useLiveCamera = !useLiveCamera
                            else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }) {
                            Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (useLiveCamera) "Capture Style" else "Live Cam", fontSize = 12.sp)
                        }
                    }
                }
            }

            // 7 Live Camera Filters (#20)
            item {
                Text("Camera Filters", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(zyloCameraFilters) { filter ->
                        FilterChip(
                            selected = filter == selectedFilter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, fontSize = 11.5.sp) }
                        )
                    }
                }
            }

            // Preset Backgrounds if no gallery photo selected
            if (selectedImageUri == null && !useLiveCamera) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("neon_city" to "Neon City", "studio_vibe" to "Studio", "travel_sunset" to "Sunset", "dance_stage" to "Stage")) { (key, label) ->
                            SuggestionChip(
                                onClick = { selectedPresetKey = key },
                                label = { Text(label, fontSize = 11.5.sp) }
                            )
                        }
                    }
                }
            }

            // Caption, Hashtags (#34), Music (#35), Stickers (#36)
            item {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text(if (mode == CreatorMode.STORY) "Story / Status Caption" else "Write a caption...") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (mode == CreatorMode.ZYLO_TV) {
                item {
                    OutlinedTextField(
                        value = tvEpisodeTitle,
                        onValueChange = { tvEpisodeTitle = it },
                        label = { Text("ZYLO TV Episode Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Text("Music Track", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(musicTracks) { track ->
                        FilterChip(
                            selected = track == musicTitle,
                            onClick = { musicTitle = track },
                            label = { Text(track.substringBefore(" •"), fontSize = 11.5.sp) }
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stickerText,
                        onValueChange = { stickerText = it },
                        label = { Text("Sticker Text") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (mode == CreatorMode.STORY) {
                        OutlinedTextField(
                            value = addYoursPrompt,
                            onValueChange = { addYoursPrompt = it },
                            label = { Text("Add Yours Prompt") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        OutlinedTextField(
                            value = collabHandle,
                            onValueChange = { collabHandle = it },
                            label = { Text("Collab @handle") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (mode == CreatorMode.POST) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = productTitle,
                            onValueChange = { productTitle = it },
                            label = { Text("Product Tag Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = productPrice,
                            onValueChange = { productPrice = it },
                            label = { Text("Price (e.g. ₹999)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Toggles: Close Friends (#21), Trial Reel (#55), Status (#27)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = isCloseFriends, onCheckedChange = { isCloseFriends = it })
                        Spacer(Modifier.width(6.dp))
                        Text("Close Friends", fontSize = 12.sp)
                    }
                    if (mode == CreatorMode.REEL) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = isTrialReel, onCheckedChange = { isTrialReel = it })
                            Spacer(Modifier.width(6.dp))
                            Text("Trial Reel", fontSize = 12.sp)
                        }
                    }
                    if (mode == CreatorMode.STORY) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(checked = isStatus, onCheckedChange = { isStatus = it })
                            Spacer(Modifier.width(6.dp))
                            Text("Status $statusEmoji", fontSize = 12.sp)
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        if (mode == CreatorMode.STORY) {
                            onPublishStory(
                                selectedImageUri,
                                selectedPresetKey,
                                caption,
                                musicTitle,
                                stickerText.ifBlank { null },
                                addYoursPrompt.ifBlank { null },
                                isCloseFriends,
                                isStatus,
                                statusEmoji
                            )
                        } else {
                            onPublishPost(
                                collabHandle.ifBlank { null },
                                selectedImageUri,
                                selectedPresetKey,
                                mode != CreatorMode.POST,
                                mode == CreatorMode.REEL,
                                mode == CreatorMode.REEL && isTrialReel,
                                mode == CreatorMode.ZYLO_TV,
                                tvEpisodeTitle.ifBlank { null },
                                caption,
                                hashtags,
                                musicTitle,
                                stickerText.ifBlank { null },
                                productTitle.ifBlank { null },
                                productPrice.ifBlank { null },
                                selectedFilter,
                                isCloseFriends,
                                !remixHandle.isNullOrBlank(),
                                remixHandle
                            )
                        }
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("publish_creator_btn")
                ) {
                    Text(
                        when (mode) {
                            CreatorMode.STORY -> if (isStatus) "Share Status" else "Share Story"
                            CreatorMode.REEL -> if (isTrialReel) "Publish Trial Reel" else "Publish Reel"
                            CreatorMode.ZYLO_TV -> "Publish to ZYLO TV"
                            else -> "Share to ZYLO Feed"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CameraXLivePreview(modifier: Modifier = Modifier) {
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                runCatching {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = modifier
    )
}

@Composable
private fun LiveStudioSection(
    liveState: LiveBroadcastState,
    useLiveCamera: Boolean,
    title: String,
    onTitleChange: (String) -> Unit,
    commentInput: String,
    onCommentInputChange: (String) -> Unit,
    onEnableCam: () -> Unit,
    onStartLive: () -> Unit,
    onSendComment: () -> Unit,
    onSendHeart: () -> Unit,
    onEndLive: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(ZyloElevatedCardHigh, ZyloDeepObsidian)))
        ) {
            if (useLiveCamera) {
                CameraXLivePreview(modifier = Modifier.fillMaxSize())
            } else {
                Image(
                    painter = painterResource(resolveDrawableRes("studio_vibe")),
                    contentDescription = "Live preview",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Row(
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = if (liveState.isLive) ZyloLiveRed else ZyloElectricViolet, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        if (liveState.isLive) "LIVE" else "READY",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (liveState.isLive) {
                    Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            "${liveState.viewerCount} watching • ❤️ ${liveState.heartCount}",
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (!useLiveCamera) {
                FilledTonalButton(
                    onClick = onEnableCam,
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                ) { Text("Camera", fontSize = 12.sp) }
            }

            if (liveState.isLive) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    liveState.comments.takeLast(4).forEach { line ->
                        Text(line, color = Color.White, fontSize = 12.5.sp)
                    }
                }
            }
        }

        if (!liveState.isLive) {
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Live Stream Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onStartLive,
                colors = ButtonDefaults.buttonColors(containerColor = ZyloLiveRed),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Go Live on ZYLO", fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = commentInput,
                    onValueChange = onCommentInputChange,
                    placeholder = { Text("Pin live message...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onSendComment) { Icon(Icons.Default.Send, "Send") }
                IconButton(onClick = onSendHeart) { Icon(Icons.Default.Favorite, "Heart", tint = ZyloHotMagenta) }
                Button(
                    onClick = onEndLive,
                    colors = ButtonDefaults.buttonColors(containerColor = ZyloLiveRed)
                ) { Text("End") }
            }
        }
    }
}

@Composable
fun StoryViewerDialog(
    story: StoryEntity,
    onDismiss: () -> Unit,
    onSaveHighlight: (String) -> Unit,
    onJoinAddYours: () -> Unit
) {
    var highlightTitle by remember { mutableStateOf("Vibes") }
    var showHighlightInput by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("${story.authorName} ${if (story.isStatus) story.statusEmoji else ""}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("♪ ${story.musicTitle}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary)
                }
                if (story.isCloseFriends) {
                    Surface(color = ZyloCloseFriendGreen, shape = RoundedCornerShape(50)) {
                        Text("Close Friends", color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(16.dp))) {
                    if (!story.imageUri.isNullOrBlank()) {
                        AsyncImage(
                            model = story.imageUri,
                            contentDescription = story.caption,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            painter = painterResource(resolveDrawableRes(story.drawableKey)),
                            contentDescription = story.caption,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (!story.stickerText.isNullOrBlank()) {
                        Surface(
                            color = ZyloHotMagenta,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                        ) {
                            Text(story.stickerText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
                Text(story.caption, fontSize = 14.sp)
                if (!story.addYoursPrompt.isNullOrBlank()) {
                    FilledTonalButton(
                        onClick = {
                            onJoinAddYours()
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Yours: ${story.addYoursPrompt} (${story.addYoursCount})")
                    }
                }
                if (showHighlightInput) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = highlightTitle,
                            onValueChange = { highlightTitle = it },
                            label = { Text("Highlight Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = {
                            onSaveHighlight(highlightTitle)
                            showHighlightInput = false
                        }) { Text("Save") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { showHighlightInput = !showHighlightInput }) {
                Text("Highlight")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
