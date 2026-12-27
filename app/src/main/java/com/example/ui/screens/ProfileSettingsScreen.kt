package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AppBackgroundType
import com.example.data.model.BackgroundConfig
import com.example.data.model.DiscordActivityMode
import com.example.data.model.NeonLogoStyle
import com.example.ui.components.ArtworkView
import com.example.ui.components.BackgroundGradientPresets
import com.example.ui.components.BackgroundSolidPresets
import com.example.ui.components.GlassCard
import com.example.ui.components.LzLogoBadge
import com.example.ui.components.RainbowGradientText
import com.example.ui.theme.DiscordBlurple
import com.example.ui.theme.DiscordCardDark
import com.example.ui.theme.DiscordGreen
import com.example.ui.theme.LocalLzPalette
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonSky
import com.example.viewmodel.LzMusicUiState
import com.example.viewmodel.formatTimeMs

@Composable
fun ProfileSettingsScreen(
    state: LzMusicUiState,
    initialSection: Int = 0,
    onSetDarkMode: (Boolean) -> Unit,
    onSetBackground: (BackgroundConfig) -> Unit,
    onSetLogo: (NeonLogoStyle, String?) -> Unit,
    onUpdateProfile: (String, String?) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onSendTestNotification: () -> Unit,
    onToggleDiscordConnection: () -> Unit,
    onSetDiscordShowActivity: (Boolean) -> Unit,
    onSetDiscordActivityMode: (DiscordActivityMode) -> Unit,
    onSetDiscordClientId: (String) -> Unit,
    onOpenDiscordApp: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    contentPadding: PaddingValues
) {
    val palette = LocalLzPalette.current
    val context = LocalContext.current
    var section by remember(initialSection) { mutableIntStateOf(initialSection) }
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showDiscordGuide by remember { mutableStateOf(false) }
    var clientIdInput by remember(state.preferences.discordConfig.clientId) {
        mutableStateOf(state.preferences.discordConfig.clientId)
    }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onUpdateProfile(state.preferences.profileName, uri.toString())
    }
    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSetLogo(NeonLogoStyle.CUSTOM, uri.toString())
    }
    val bgPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSetBackground(state.preferences.backgroundConfig.copy(type = AppBackgroundType.PHOTO, mediaUri = uri.toString()))
    }
    val bgVideoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSetBackground(state.preferences.backgroundConfig.copy(type = AppBackgroundType.VIDEO, mediaUri = uri.toString()))
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onSendTestNotification()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                RainbowGradientText(
                    text = if (section == 0) "Perfil" else "Ajustes",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(palette.glassSurface)
                        .padding(4.dp)
                ) {
                    listOf("Perfil", "Ajustes & Discord").forEachIndexed { idx, label ->
                        val selected = section == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(NeonPink, NeonLavender))
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable { section = idx }
                                .padding(vertical = 12.dp)
                                .testTag("profile_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color(0xFF140D2A) else palette.textPrimary
                            )
                        }
                    }
                }
            }
        }

        if (section == 0) {
            // Profile Hero Card
            item {
                val profile = state.userProfile
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 24.dp,
                    borderColor = NeonLavender.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(NeonPink, NeonLavender, NeonSky)))
                                .border(2.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                                .clickable {
                                    avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                .testTag("profile_avatar_picker"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!profile.avatarUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = Uri.parse(profile.avatarUri),
                                    contentDescription = "Foto de perfil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                profile.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.textPrimary
                            )
                            IconButton(onClick = { showEditNameDialog = true }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar nombre", tint = NeonLavender, modifier = Modifier.size(20.dp))
                            }
                        }
                        Text(
                            "Toca tu foto para cambiarla desde tu galería",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            // Stats Grid
            item {
                val profile = state.userProfile
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("Minutos oídos", "${profile.totalMinutesListened} min", NeonPink, Modifier.weight(1f))
                        StatCard("Reproducciones", "${profile.totalPlays}", NeonSky, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatCard("Artista top", profile.topArtist, NeonLavender, Modifier.weight(1f))
                        StatCard("Canción top", profile.topSong, NeonMint, Modifier.weight(1f))
                    }
                }
            }

            // Quick Audio Tools
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onOpenEqualizer, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(state.preferences.equalizerPreset.label)
                    }
                    OutlinedButton(onClick = onOpenSleepTimer, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.NightlightRound, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.sleepTimerRemainingSec > 0) "${state.sleepTimerRemainingSec / 60}m" else "Dormir")
                    }
                }
            }
        } else {
            // DISCORD RICH PRESENCE SECTION
            item {
                val discord = state.preferences.discordConfig
                val snap = state.discordSnapshot
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 24.dp,
                    borderColor = DiscordBlurple.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DiscordBlurple),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = Color.White)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Discord Rich Presence",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    if (discord.isConnected) "Estado activo en tiempo real" else "Desconectado",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (discord.isConnected) DiscordGreen else palette.textSecondary
                                )
                            }
                        }

                        // Live Discord Profile Activity Preview Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(DiscordCardDark)
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = snap.headerLabel.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                                    color = Color(0xFFB5BAC1)
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(60.dp)) {
                                        ArtworkView(
                                            coverRes = snap.coverRes,
                                            tintColor = state.currentSong?.song?.tintColor ?: NeonLavender,
                                            cornerRadius = 10.dp,
                                            modifier = Modifier.size(56.dp)
                                        )
                                        LzLogoBadge(
                                            style = state.preferences.logoStyle,
                                            customUri = state.preferences.customLogoUri,
                                            size = 22.dp,
                                            modifier = Modifier.align(Alignment.BottomEnd)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(snap.songTitle, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(snap.artistName, color = Color(0xFFDBDEE1), style = MaterialTheme.typography.bodySmall, maxLines = 1)
                                        val statusLabel = if (snap.isPlaying) "▶️ Reproduciendo" else "⏸️ Pausado"
                                        Text(
                                            "$statusLabel · ${formatTimeMs(snap.elapsedMs)} / ${formatTimeMs(snap.totalMs)}",
                                            color = if (snap.isPlaying) DiscordGreen else Color(0xFFB5BAC1),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                                if (discord.isConnected && discord.showActivity) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF4E5058))
                                            .clickable { onOpenDiscordApp() }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            snap.buttonLabel,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }
                            }
                        }

                        // Connect / Disconnect button
                        Button(
                            onClick = onToggleDiscordConnection,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (discord.isConnected) Color(0xFF4F545C) else DiscordBlurple,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("discord_connect_button")
                        ) {
                            Text(
                                if (discord.isConnected) "Desconectar de Discord" else "Conectar con Discord",
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Show/hide toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Mostrar lo que escuchas", color = palette.textPrimary, fontWeight = FontWeight.Medium)
                                Text(
                                    "Al pausar o cerrar la app se oculta automáticamente",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            Switch(
                                checked = discord.showActivity,
                                onCheckedChange = onSetDiscordShowActivity,
                                colors = SwitchDefaults.colors(checkedTrackColor = DiscordBlurple)
                            )
                        }

                        // Mode selector: Escuchando / Jugando
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DiscordActivityMode.entries.forEach { mode ->
                                val selected = discord.activityMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) DiscordBlurple.copy(alpha = 0.3f) else palette.subtleChip)
                                        .border(1.dp, if (selected) DiscordBlurple else Color.Transparent, RoundedCornerShape(12.dp))
                                        .clickable { onSetDiscordActivityMode(mode) }
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        mode.prefix,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Optional Discord Client ID for OAuth / RPC bridge
                        OutlinedTextField(
                            value = clientIdInput,
                            onValueChange = {
                                clientIdInput = it
                                onSetDiscordClientId(it)
                            },
                            label = { Text("Discord Client ID (opcional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("LzMusic Discord RPC", snap.rpcJsonPayload))
                                    Toast.makeText(context, "JSON SET_ACTIVITY copiado", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copiar RPC", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onOpenDiscordApp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Abrir Discord", maxLines = 1)
                            }
                        }

                        TextButton(onClick = { showDiscordGuide = true }) {
                            Text("Cómo agregar Lz Music en Discord > Actividad de juego", color = NeonSky)
                        }
                    }
                }
            }

            // Theme Dark / Light
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (state.preferences.darkMode) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                            contentDescription = null,
                            tint = NeonGold
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Modo oscuro", color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Glassmorphism y brillo neon suave", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        Switch(
                            checked = state.preferences.darkMode,
                            onCheckedChange = onSetDarkMode,
                            modifier = Modifier.testTag("settings_dark_mode_switch")
                        )
                    }
                }
            }

            // Customizable Background
            item {
                val bg = state.preferences.backgroundConfig
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Fondo personalizable", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AppBackgroundType.entries) { type ->
                                val selected = bg.type == type
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) NeonLavender else palette.subtleChip)
                                        .clickable {
                                            when (type) {
                                                AppBackgroundType.PHOTO -> bgPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                                AppBackgroundType.VIDEO -> bgVideoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                                                else -> onSetBackground(bg.copy(type = type))
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("bg_type_${type.name.lowercase()}")
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (type == AppBackgroundType.PHOTO) {
                                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(15.dp), tint = if (selected) Color(0xFF140D2A) else palette.textPrimary)
                                            Spacer(Modifier.width(4.dp))
                                        } else if (type == AppBackgroundType.VIDEO) {
                                            Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(15.dp), tint = if (selected) Color(0xFF140D2A) else palette.textPrimary)
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        Text(
                                            type.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color(0xFF140D2A) else palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }

                        if (bg.type == AppBackgroundType.SOLID) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BackgroundSolidPresets.forEach { hex ->
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(hex))
                                            .border(
                                                if (bg.solidColorHex == hex) 2.dp else 1.dp,
                                                if (bg.solidColorHex == hex) NeonMint else palette.glassBorder,
                                                CircleShape
                                            )
                                            .clickable { onSetBackground(bg.copy(solidColorHex = hex)) }
                                    )
                                }
                            }
                        }

                        if (bg.type == AppBackgroundType.GRADIENT) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BackgroundGradientPresets.forEachIndexed { idx, colors ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.linearGradient(colors))
                                            .border(
                                                if (bg.gradientIndex == idx) 2.dp else 1.dp,
                                                if (bg.gradientIndex == idx) NeonMint else palette.glassBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSetBackground(bg.copy(gradientIndex = idx)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Customizable App Logo (6 neon presets + upload custom)
            item {
                val neonPresets = listOf(
                    NeonLogoStyle.PRISM, NeonLogoStyle.WAVE, NeonLogoStyle.VINYL,
                    NeonLogoStyle.PULSE, NeonLogoStyle.ORBIT, NeonLogoStyle.CROWN
                )
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 22.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Logo de la app (6 neon o propio)", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(neonPresets) { style ->
                                val selected = state.preferences.logoStyle == style
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { onSetLogo(style, null) }
                                ) {
                                    Box {
                                        LzLogoBadge(style = style, size = 56.dp)
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(NeonMint),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color(0xFF042619), modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(style.label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Subir mi propio logo")
                        }
                    }
                }
            }

            // Notifications of New Releases
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 20.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = NeonPink)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Notificaciones de lanzamientos", color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Alertas cuando hay música nueva", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                            Switch(
                                checked = state.preferences.releaseNotificationsEnabled,
                                onCheckedChange = onSetNotifications
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onSendTestNotification()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Probar notificación de estreno")
                        }
                    }
                }
            }
        }
    }

    if (showEditNameDialog) {
        var nameInput by remember { mutableStateOf(state.preferences.profileName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Editar nombre") },
            text = {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Tu nombre") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, null)
                        showEditNameDialog = false
                    }
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancelar") }
            }
        )
    }

    if (showDiscordGuide) {
        AlertDialog(
            onDismissRequest = { showDiscordGuide = false },
            title = { Text("Integración con Discord") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("1. En Android, Lz Music transmite metadatos reales vía MediaSession (canción, artista, portada y estado ▶️/⏸️) y genera el payload JSON SET_ACTIVITY en vivo.")
                    Text("2. En Discord de escritorio (PC/Mac), ve a Ajustes > Actividad de juego > Agregar y selecciona tu puente o la app.")
                    Text("3. Nota técnica: Android no permite a apps de terceros abrir el pipe IPC local de Discord (discord-rpc) ni registrarse como juego detectable en Discord móvil. Usa 'Copiar RPC' para tu puente de escritorio o un Discord Client ID propio con OAuth2.")
                }
            },
            confirmButton = {
                Button(onClick = { showDiscordGuide = false }) { Text("Entendido") }
            }
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    val palette = LocalLzPalette.current
    GlassCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.4f)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
