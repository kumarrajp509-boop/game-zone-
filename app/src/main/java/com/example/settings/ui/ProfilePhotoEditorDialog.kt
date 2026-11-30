package com.example.settings.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.ludo.model.AvatarCatalog
import kotlinx.coroutines.launch
import java.io.File

/**
 * Reusable circular avatar component that displays either the user's saved custom cropped photo
 * or their chosen AvatarCatalog emoji seamlessly across Settings and Game Zone Home.
 */
@Composable
fun ProfileAvatarView(
    customPhotoPath: String,
    photoVersion: Long,
    avatarIndex: Int,
    size: Dp,
    borderColor: Color,
    modifier: Modifier = Modifier,
) {
    val bitmap = remember(customPhotoPath, photoVersion) {
        if (customPhotoPath.isNotBlank()) {
            val f = File(customPhotoPath)
            if (f.exists()) runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull() else null
        } else {
            null
        }
    }
    val emoji = AvatarCatalog.avatars.getOrNull(avatarIndex)?.first ?: "👑"

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(Color(0xFF1F4B7C), Color(0xFF0E1A36))))
            .border(2.dp, borderColor, CircleShape),
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Profile Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(text = emoji, fontSize = (size.value * 0.48f).sp)
        }
    }
}

@Composable
internal fun ProfilePhotoStudioDialog(
    palette: SettingsThemePalette,
    currentPhotoPath: String,
    currentPhotoVersion: Long,
    currentAvatarIndex: Int,
    onDecodePhoto: suspend (Uri) -> Bitmap?,
    onCreateCameraFile: () -> File,
    onSaveCroppedPhoto: (Bitmap, Float, Float, Float) -> Unit,
    onSelectAvatar: (Int) -> Unit,
    onRemovePhoto: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetXFrac by remember { mutableFloatStateOf(0f) }
    var offsetYFrac by remember { mutableFloatStateOf(0f) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // 1. Zero-permission Android Photo Picker (Google Play policy compliant!)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = onDecodePhoto(uri)
                if (decoded != null) {
                    pendingBitmap = decoded
                    zoom = 1f
                    offsetXFrac = 0f
                    offsetYFrac = 0f
                } else {
                    onShowMessage("Could not load selected image.")
                }
            }
        }
    }

    // 2. Camera Capture via FileProvider
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val decoded = onDecodePhoto(uri)
                if (decoded != null) {
                    pendingBitmap = decoded
                    zoom = 1f
                    offsetXFrac = 0f
                    offsetYFrac = 0f
                } else {
                    onShowMessage("Could not decode captured photo.")
                }
            }
        }
    }

    fun launchCameraCapture() {
        runCatching {
            val file = onCreateCameraFile()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }.onFailure {
            onShowMessage("Camera is unavailable on this device.")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            onShowMessage("Camera permission denied. You can still pick a photo from Gallery or choose an Avatar.")
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = palette.cardElevated,
            border = BorderStroke(1.4.dp, Brush.linearGradient(listOf(palette.accent, palette.accentSecondary))),
            shadowElevation = 14.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (pendingBitmap != null) "Crop & Preview Photo" else "Customize Profile Photo",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textPrimary)
                    }
                }

                val bmp = pendingBitmap
                if (bmp != null) {
                    // Interactive Zoom & Reposition Circular Crop Viewport
                    Text(
                        text = "Drag to reposition • Pinch or slide to zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(216.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(2.5.dp, palette.accent, CircleShape)
                            .pointerInput(bmp) {
                                detectTransformGestures { _, pan, gestureZoom, _ ->
                                    val nextZoom = (zoom * gestureZoom).coerceIn(1f, 4f)
                                    zoom = nextZoom
                                    val divisor = (size.width / 2f).coerceAtLeast(1f)
                                    offsetXFrac = (offsetXFrac + pan.x / divisor).coerceIn(-1f, 1f)
                                    offsetYFrac = (offsetYFrac + pan.y / divisor).coerceIn(-1f, 1f)
                                }
                            },
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Crop Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = offsetXFrac * size.width * 0.35f * (zoom - 0.8f).coerceAtLeast(0.2f)
                                    translationY = offsetYFrac * size.height * 0.35f * (zoom - 0.8f).coerceAtLeast(0.2f)
                                },
                        )
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.35f),
                                radius = size.minDimension / 2f - 4f,
                                style = Stroke(width = 2f),
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Zoom", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                        Slider(
                            value = zoom,
                            onValueChange = { zoom = it },
                            valueRange = 1f..4f,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent,
                            ),
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                zoom = 1f
                                offsetXFrac = 0f
                                offsetYFrac = 0f
                            },
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reset Crop", tint = palette.accent)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { pendingBitmap = null },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, palette.borderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp),
                        ) {
                            Text("Cancel", color = palette.textPrimary)
                        }
                        Button(
                            onClick = {
                                onSaveCroppedPhoto(bmp, zoom, offsetXFrac, offsetYFrac)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("settings_save_cropped_photo_btn"),
                        ) {
                            Text("Save Photo", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                } else {
                    // Current Photo Preview
                    ProfileAvatarView(
                        customPhotoPath = currentPhotoPath,
                        photoVersion = currentPhotoVersion,
                        avatarIndex = currentAvatarIndex,
                        size = 96.dp,
                        borderColor = palette.accent,
                    )

                    // Upload from Gallery / Take with Camera
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04101C)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("settings_gallery_photo_btn"),
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Gallery", fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = {
                                val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (hasCam) {
                                    launchCameraCapture()
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accentSecondary, contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 46.dp)
                                .testTag("settings_camera_photo_btn"),
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Camera", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    // Gaming Avatar Picker
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Or Choose Gaming Avatar",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                            fontWeight = FontWeight.Bold,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AvatarCatalog.avatars.size) { idx ->
                                val emoji = AvatarCatalog.avatars[idx].first
                                val isPicked = currentPhotoPath.isBlank() && idx == currentAvatarIndex
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(if (isPicked) palette.accent.copy(alpha = 0.25f) else palette.trackBg)
                                        .border(if (isPicked) 2.dp else 1.dp, if (isPicked) palette.accent else palette.borderSubtle, CircleShape)
                                        .clickable {
                                            onSelectAvatar(idx)
                                            onDismiss()
                                        },
                                ) {
                                    Text(emoji, fontSize = 24.sp)
                                }
                            }
                        }
                    }

                    if (currentPhotoPath.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                onRemovePhoto()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFF4B6E)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("settings_remove_photo_btn"),
                        ) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = Color(0xFFFF4B6E), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Remove / Reset Profile Photo", color = Color(0xFFFF4B6E), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
