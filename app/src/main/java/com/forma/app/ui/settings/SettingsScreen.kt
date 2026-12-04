package com.forma.app.ui.settings

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.forma.app.R
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.FormaEmblem
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.AuthState
import com.forma.app.domain.model.SubscriptionTier
import com.forma.app.domain.repository.DarkModeOption
import com.forma.app.domain.repository.PaletteFamily
import com.forma.app.ui.auth.AuthViewModel
import com.forma.app.ui.auth.components.AuthModalBottomSheet
import com.forma.app.ui.settings.components.EncryptedVaultDialog
import com.forma.app.ui.settings.components.HelpSupportSheet
import com.forma.app.ui.settings.components.LegalPolicyDialog
import com.forma.app.ui.settings.components.LegalPolicyType
import com.forma.app.ui.settings.components.ProPaywallBottomSheet
import com.forma.app.ui.settings.components.SanctuaryWalkthroughSheet
import com.forma.app.ui.settings.components.VaultDialogMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToHabits: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val colors = FormaTheme.colors
    val context = LocalContext.current

    val paletteFamily by viewModel.paletteFamily.collectAsState()
    val darkModeOption by viewModel.darkModeOption.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val isBiometricLockEnabled by viewModel.isBiometricLockEnabled.collectAsState()
    val lockTimeout by viewModel.lockTimeout.collectAsState()
    var biometricAlertMessage by remember { mutableStateOf<String?>(null) }
    var showBiometricEnrollDialog by remember { mutableStateOf(false) }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var selectedPolicyType by remember { mutableStateOf<LegalPolicyType?>(null) }
    var showHelpSupportSheet by remember { mutableStateOf(false) }
    var showSanctuaryTour by remember { mutableStateOf(false) }

    var hapticsEnabled by remember { mutableStateOf(true) }
    var morningReminderEnabled by remember { mutableStateOf(true) }
    var eveningReminderEnabled by remember { mutableStateOf(true) }

    val userInitial = userName.trim().take(1).uppercase().ifBlank { "F" }
    val haptic = LocalHapticFeedback.current

    Scaffold(containerColor = colors.background) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            // ── Editorial Header ────────────────────────────────────────
            item(key = "top_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (onNavigateBack != null) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.surface)
                                    .border(0.75.dp, colors.border.copy(alpha = 0.55f), CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onNavigateBack()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "Settings",
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 32.sp,
                            letterSpacing = (-1.1).sp
                        )
                    }
                }
            }

            // ═══════════════════════════════════════════════════════════
            // ── 1. LIGHTING & THEME (3 CURATED MOSAIK PALETTES) ────────
            // ═══════════════════════════════════════════════════════════
            item(key = "card_appearance") {
                val isDarkPreview = darkModeOption == DarkModeOption.DARK ||
                    (darkModeOption == DarkModeOption.SYSTEM && androidx.compose.foundation.isSystemInDarkTheme())

                val themeOptions = listOf(
                    MosaikThemeChoice(
                        family = PaletteFamily.MATCHA_OAT,
                        title = "Matcha Oat",
                        subtitle = "Warm sage",
                        paper = if (isDarkPreview) Color(0xFF0E110F) else Color(0xFFF6F7F1),
                        pebbles = if (isDarkPreview) listOf(Color(0xFF4F6B3A), Color(0xFFA8C686), Color(0xFFD5E4C3))
                        else listOf(Color(0xFF799A57), Color(0xFFA8C686), Color(0xFFD5E4C3))
                    ),
                    MosaikThemeChoice(
                        family = PaletteFamily.LAVENDER_MILK,
                        title = "Lavender",
                        subtitle = "Soft iris",
                        paper = if (isDarkPreview) Color(0xFF0E0D14) else Color(0xFFF7F5FB),
                        pebbles = if (isDarkPreview) listOf(Color(0xFF5A4A88), Color(0xFFB8A7E8), Color(0xFFE0D7F5))
                        else listOf(Color(0xFF6E5D98), Color(0xFF9B8AC4), Color(0xFFD3C9EC))
                    ),
                    MosaikThemeChoice(
                        family = PaletteFamily.MONOCHROME,
                        title = "Monochrome",
                        subtitle = "Pure ink",
                        paper = if (isDarkPreview) Color(0xFF0C0C0E) else Color(0xFFF6F7F8),
                        pebbles = if (isDarkPreview) listOf(Color(0xFF3E3E44), Color(0xFF9E9EA6), Color(0xFFEBEBE8))
                        else listOf(Color(0xFF171717), Color(0xFF6B7280), Color(0xFFD1D5DB))
                    )
                )

                MosaikSettingsCard {
                    // Lighting Segmented Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.background.copy(alpha = 0.72f))
                            .border(0.75.dp, colors.border.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        listOf(
                            Triple(DarkModeOption.LIGHT, "Light", Icons.Rounded.LightMode),
                            Triple(DarkModeOption.DARK, "Dark", Icons.Rounded.DarkMode),
                            Triple(DarkModeOption.SYSTEM, "Auto", Icons.Rounded.PhoneAndroid)
                        ).forEach { (option, label, icon) ->
                            val isSelected = darkModeOption == option
                            val bg by animateColorAsState(
                                targetValue = if (isSelected) colors.surface else Color.Transparent,
                                label = "mode_bg"
                            )
                            val fg by animateColorAsState(
                                targetValue = if (isSelected) colors.textPrimary else colors.textTertiary,
                                label = "mode_fg"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(bg)
                                    .then(
                                        if (isSelected) Modifier.border(0.75.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                                        else Modifier
                                    )
                                    .formaPressEffect(targetScale = 0.95f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.setDarkModeOption(option)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.accent else fg,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = label,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = fg,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 3 Curated Sea-Glass Theme Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        themeOptions.forEach { choice ->
                            val isChosen = paletteFamily == choice.family
                            val borderColor by animateColorAsState(
                                targetValue = if (isChosen) colors.accent else colors.border.copy(alpha = 0.45f),
                                label = "pal_border"
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(choice.paper)
                                    .border(if (isChosen) 1.75.dp else 0.75.dp, borderColor, RoundedCornerShape(18.dp))
                                    .formaPressEffect(targetScale = 0.95f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.setPaletteFamily(choice.family)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Sea-glass pebble trio
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    choice.pebbles.forEach { pebbleColor ->
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(RoundedCornerShape(5.dp))
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            pebbleColor.copy(alpha = 0.78f),
                                                            pebbleColor
                                                        )
                                                    )
                                                )
                                                .border(
                                                    0.6.dp,
                                                    Color.White.copy(alpha = if (isDarkPreview) 0.16f else 0.5f),
                                                    RoundedCornerShape(5.dp)
                                                )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = choice.title,
                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isDarkPreview) Color(0xFFF3F4F6) else Color(0xFF181A18),
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                    if (isChosen) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(colors.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = colors.onAccent,
                                                modifier = Modifier.size(9.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = choice.subtitle,
                                    color = if (isDarkPreview) Color(0xFF9CA3AF) else Color(0xFF6B7280),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // ═══════════════════════════════════════════════════════════
            // ── 2. CLEAN PREFERENCES LIST (SINGLE HAIRLINE CARD) ───────
            // ═══════════════════════════════════════════════════════════
            item(key = "card_preferences") {
                val deliveryStatus = remember(context) { viewModel.getNotificationDeliveryStatus() }
                val activity = context as? androidx.fragment.app.FragmentActivity

                MosaikSettingsCard {
                    MosaikValueRow(
                        icon = Icons.Rounded.Edit,
                        title = "Your Name",
                        value = userName.ifBlank { "Set name" },
                        onClick = { showEditProfileDialog = true }
                    )

                    deliveryStatus.blockerMessage?.let { blocker ->
                        MosaikHairlineDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accentSoft.copy(alpha = 0.65f))
                                .border(0.75.dp, colors.accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = colors.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = blocker,
                                    color = colors.textPrimary,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.accent)
                                    .clickable {
                                        if (!deliveryStatus.areNotificationsEnabled) {
                                            viewModel.openNotificationSettings(context)
                                        } else if (!deliveryStatus.canScheduleExactAlarms) {
                                            viewModel.openExactAlarmSettings(context)
                                        } else {
                                            viewModel.openBatterySettings(context)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Fix",
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onAccent,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    MosaikHairlineDivider()
                    MosaikMinimalToggleRow(
                        icon = Icons.Rounded.WbSunny,
                        title = "Morning Reminder",
                        subtitle = "8:00 AM intention",
                        checked = morningReminderEnabled,
                        onCheckedChange = {
                            morningReminderEnabled = it
                            viewModel.toggleMorningReminder(context, it)
                        }
                    )

                    MosaikHairlineDivider()
                    MosaikMinimalToggleRow(
                        icon = Icons.Rounded.Bedtime,
                        title = "Evening Reminder",
                        subtitle = "9:30 PM reflection",
                        checked = eveningReminderEnabled,
                        onCheckedChange = {
                            eveningReminderEnabled = it
                            viewModel.toggleEveningReminder(context, it)
                        }
                    )

                    MosaikHairlineDivider()
                    MosaikMinimalToggleRow(
                        icon = Icons.Rounded.Vibration,
                        title = "Haptics",
                        subtitle = "Tactile checks & completions",
                        checked = hapticsEnabled,
                        onCheckedChange = { hapticsEnabled = it }
                    )

                    MosaikHairlineDivider()
                    MosaikMinimalToggleRow(
                        icon = Icons.Rounded.Shield,
                        title = "Biometric Lock",
                        subtitle = "Protect journal on launch",
                        checked = isBiometricLockEnabled,
                        onCheckedChange = { targetState ->
                            if (activity == null) return@MosaikMinimalToggleRow
                            if (targetState) {
                                when (viewModel.checkBiometricAvailability()) {
                                    com.forma.app.core.security.BiometricAvailability.NO_HARDWARE -> {
                                        biometricAlertMessage = "This device does not have biometric hardware."
                                    }
                                    com.forma.app.core.security.BiometricAvailability.NOT_ENROLLED -> {
                                        showBiometricEnrollDialog = true
                                    }
                                    com.forma.app.core.security.BiometricAvailability.UNAVAILABLE -> {
                                        Toast.makeText(context, "Biometrics are temporarily unavailable. Please try again.", Toast.LENGTH_SHORT).show()
                                    }
                                    com.forma.app.core.security.BiometricAvailability.AVAILABLE -> {
                                        viewModel.requestToggleBiometricLock(activity, enable = true) { success, msg ->
                                            if (success) {
                                                Toast.makeText(context, "Biometric lock enabled", Toast.LENGTH_SHORT).show()
                                            } else if (msg != "Cancelled") {
                                                Toast.makeText(context, msg ?: "Authentication failed", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                }
                            } else {
                                viewModel.requestToggleBiometricLock(activity, enable = false) { success, msg ->
                                    if (success) {
                                        Toast.makeText(context, "Biometric lock disabled", Toast.LENGTH_SHORT).show()
                                    } else if (msg != "Cancelled") {
                                        Toast.makeText(context, msg ?: "Authentication failed", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    )

                    if (isBiometricLockEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Re-lock after",
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 30.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.background.copy(alpha = 0.72f))
                                    .padding(2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf(
                                    com.forma.app.domain.repository.LockTimeout.IMMEDIATELY to "Instant",
                                    com.forma.app.domain.repository.LockTimeout.ONE_MINUTE to "1m",
                                    com.forma.app.domain.repository.LockTimeout.FIVE_MINUTES to "5m"
                                ).forEach { (timeout, label) ->
                                    val isSelected = lockTimeout == timeout
                                    val bg by animateColorAsState(if (isSelected) colors.accent else Color.Transparent, label = "timeout_bg")
                                    val fg by animateColorAsState(if (isSelected) colors.onAccent else colors.textSecondary, label = "timeout_fg")
                                    Box(
                                        modifier = Modifier
                                            .height(28.dp)
                                            .clip(CircleShape)
                                            .background(bg)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                viewModel.setLockTimeout(timeout)
                                            }
                                            .padding(horizontal = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = fg,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MosaikHairlineDivider()
                    MosaikValueRow(
                        icon = Icons.AutoMirrored.Rounded.Article,
                        title = "Export Journal",
                        value = "Markdown",
                        onClick = { viewModel.exportMarkdown(context) }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Clean Footer Links & Version ────────────────────────────
            item(key = "footer_version") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(0.75.dp, colors.border.copy(alpha = 0.45f), CircleShape)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FooterLinkPill("Guide") { showHelpSupportSheet = true }
                        Text("·", color = colors.textTertiary, fontSize = 12.sp)
                        FooterLinkPill("Privacy") { selectedPolicyType = LegalPolicyType.PRIVACY_POLICY }
                        Text("·", color = colors.textTertiary, fontSize = 12.sp)
                        FooterLinkPill("Terms") { selectedPolicyType = LegalPolicyType.TERMS_AND_CONDITIONS }
                    }

                    Text(
                        text = "Forma · 2.0",
                        color = colors.textTertiary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }

    // ── Dialogs & Bottom Sheets ──────────────────────────────────
    if (showEditProfileDialog) {
        var tempName by remember { mutableStateOf(userName) }
        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            title = {
                Text(
                    text = "Your Name",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        label = { Text("Name", color = colors.textSecondary) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.accent,
                            unfocusedBorderColor = colors.border,
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            cursorColor = colors.accent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Stored locally on your device only.",
                            color = colors.textTertiary,
                            fontSize = 10.5.sp
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (tempName.isNotBlank()) viewModel.setUserName(tempName)
                    showEditProfileDialog = false
                }) {
                    Text("Save", color = colors.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    selectedPolicyType?.let { policyType ->
        LegalPolicyDialog(
            policyType = policyType,
            onDismiss = { selectedPolicyType = null }
        )
    }

    if (showHelpSupportSheet) {
        HelpSupportSheet(
            onDismiss = { showHelpSupportSheet = false },
            onReplayTour = {
                showHelpSupportSheet = false
                showSanctuaryTour = true
            }
        )
    }


    if (showBiometricEnrollDialog) {
        AlertDialog(
            onDismissRequest = { showBiometricEnrollDialog = false },
            title = {
                Text(
                    text = "Screen Lock Required",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = "To enable Biometric Lock, please set up a fingerprint, face unlock, or screen lock passcode in Android Settings.",
                    color = colors.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showBiometricEnrollDialog = false
                    try {
                        context.startActivity(viewModel.getBiometricEnrollmentIntent())
                    } catch (_: Exception) {
                        context.startActivity(android.content.Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS))
                    }
                }) {
                    Text("Open Settings", color = colors.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBiometricEnrollDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    biometricAlertMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { biometricAlertMessage = null },
            title = {
                Text(
                    text = "Biometric Security",
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 18.sp
                )
            },
            text = {
                Text(
                    text = msg,
                    color = colors.textSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { biometricAlertMessage = null }) {
                    Text("OK", color = colors.accent, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showSanctuaryTour) {
        SanctuaryWalkthroughSheet(
            onDismiss = { showSanctuaryTour = false }
        )
    }
}

// ── Mosaik Minimal Settings Helpers ────────────────────────────────

private data class MosaikThemeChoice(
    val family: PaletteFamily,
    val title: String,
    val subtitle: String,
    val paper: Color,
    val pebbles: List<Color>
)

@Composable
private fun MosaikSettingsCard(
    content: @Composable () -> Unit
) {
    val colors = FormaTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.surface)
            .border(0.75.dp, colors.border.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun MosaikHairlineDivider() {
    val colors = FormaTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 30.dp)
            .height(0.6.dp)
            .background(colors.border.copy(alpha = 0.28f))
    )
}

@Composable
private fun MosaikMinimalToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textTertiary,
                modifier = Modifier.size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    fontSize = 14.5.sp,
                    letterSpacing = (-0.2).sp
                )
                Text(
                    text = subtitle,
                    color = colors.textTertiary,
                    fontSize = 11.5.sp,
                    lineHeight = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.onAccent,
                checkedTrackColor = colors.accent,
                uncheckedThumbColor = colors.textTertiary,
                uncheckedTrackColor = colors.background
            )
        )
    }
}

@Composable
private fun MosaikValueRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .formaPressEffect(targetScale = 0.985f) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.textTertiary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                color = colors.textPrimary,
                fontSize = 14.5.sp,
                letterSpacing = (-0.2).sp
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                color = colors.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = colors.textTertiary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FooterLinkPill(
    label: String,
    onClick: () -> Unit
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .formaPressEffect(targetScale = 0.94f) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
