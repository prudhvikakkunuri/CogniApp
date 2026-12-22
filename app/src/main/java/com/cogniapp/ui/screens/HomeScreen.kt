package com.cogniapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cogniapp.R
import com.cogniapp.data.DeckProgress
import com.cogniapp.data.SessionReport
import com.cogniapp.data.reportTagsFor
import com.cogniapp.model.PracticeDeck
import com.cogniapp.ui.theme.BrutalistBadge
import com.cogniapp.ui.theme.CogniTheme
import com.cogniapp.ui.theme.brutalistBorderColor
import com.cogniapp.ui.theme.brutalistFrame
import com.cogniapp.ui.theme.brutalistShadowColor
import com.cogniapp.viewmodel.PracticeUiState
import java.text.DateFormat
import java.util.Date

/**
 * Responsive, Viewport-Fit Launch / Home Screen for CogniApp.
 * Refined with warm, approachable quiz-app styling inspired by modern friendly quiz design:
 * - Warm off-white canvas with rounded cards and clean slate ink
 * - Approachable sky blue and deep teal accents with coral highlights
 * - Adaptive layout fitting phones, tablets, and wide viewports (max-width bounded)
 * - Pinned bottomBar with prominent full-width "Play" button
 * - Clean category cards for all 10 decks (including All Decks Mix)
 * - Independent accessible toggles for 15s Timer, Auto-Read Clues, and Haptics & Sounds
 * - Compact Light / Dark mode toggle with TalkBack accessibility
 */
@Composable
fun HomeScreen(
    uiState: PracticeUiState,
    onSelectDeck: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onToggleAutoReadClues: () -> Unit,
    onToggleHapticsAndSound: () -> Unit,
    onToggleDarkMode: () -> Unit = {},
    onClearProgress: () -> Unit = {},
    onSelectReport: (SessionReport?) -> Unit = {},
    onPlayDeckFromReport: (String) -> Unit = {},
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var isVisible by remember { mutableStateOf(false) }
    var isPrivacyDialogVisible by remember { mutableStateOf(false) }
    var isReportsDialogVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CogniTheme.colors.background,
        bottomBar = {
            // Pinned Bottom Bar: Full-width "Play" button always visible without scrolling
            Surface(
                color = CogniTheme.colors.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onStartPractice,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .defaultMinSize(minHeight = 60.dp)
                            .brutalistFrame(
                                backgroundColor = CogniTheme.colors.primaryAction,
                                borderColor = brutalistBorderColor(),
                                shadowColor = brutalistShadowColor(),
                                borderWidth = 2.5.dp,
                                offsetX = 4.dp,
                                offsetY = 4.dp
                            )
                            .semantics {
                                role = Role.Button
                                contentDescription = "Play button. Start practice with ${uiState.deckTitle}."
                            },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CogniTheme.colors.primaryAction,
                            contentColor = CogniTheme.colors.primaryActionText
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                                tint = CogniTheme.colors.primaryActionText
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Play",
                                style = CogniTheme.typography.titleMedium.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CogniTheme.colors.primaryActionText
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.TopCenter
        ) {
            AnimatedVisibility(
                visible = isVisible,
                enter = fadeIn(animationSpec = tween(350))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 680.dp)
                        .statusBarsPadding()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Compact Header: Logo + App Name + Subtitle + Light / Dark Mode Toggle
                    CompactAppHeader(
                        isDarkMode = uiState.isDarkMode,
                        onToggleDarkMode = onToggleDarkMode
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Section Label: Categories + Progress & Reports entry point
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Choose a Category",
                            style = CogniTheme.typography.titleMedium.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CogniTheme.colors.primaryInk
                        )

                        Box(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .brutalistFrame(
                                    backgroundColor = CogniTheme.colors.surface,
                                    borderColor = brutalistBorderColor(),
                                    shadowColor = brutalistShadowColor(),
                                    borderWidth = 2.dp,
                                    offsetX = 2.dp,
                                    offsetY = 2.dp
                                )
                                .clickable { isReportsDialogVisible = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "Progress and Reports. ${uiState.completedDecksCount} of ${uiState.availableDecks.size} decks completed, ${uiState.totalGamesPlayed} games played."
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = CogniTheme.colors.primaryInk
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "REPORTS (${uiState.completedDecksCount}/${uiState.availableDecks.size})",
                                    style = CogniTheme.typography.labelLarge.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = CogniTheme.colors.primaryInk,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Responsive Multi-Deck Grid (2 cols on phones, 3 cols on wide screens)
                    ResponsiveDeckGrid(
                        availableDecks = uiState.availableDecks,
                        selectedDeckId = uiState.currentDeckId,
                        deckProgressMap = uiState.deckProgressMap,
                        onSelectDeck = onSelectDeck
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Compact Preferences & Assist Toggles Section
                    CompactPreferencesCard(
                        timerEnabled = uiState.timerEnabled,
                        autoReadCluesEnabled = uiState.autoReadCluesEnabled,
                        isHapticsAndSoundEnabled = uiState.isHapticsAndSoundEnabled,
                        onToggleTimer = onToggleTimer,
                        onToggleAutoReadClues = onToggleAutoReadClues,
                        onToggleHapticsAndSound = onToggleHapticsAndSound
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Accessible Privacy Policy & About Access Point
                    TextButton(
                        onClick = { isPrivacyDialogVisible = true },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics {
                                role = Role.Button
                                contentDescription = "View Privacy Policy and App Information"
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.PrivacyTip,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = CogniTheme.colors.secondaryInk
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Privacy Policy & App Info",
                            style = CogniTheme.typography.labelLarge.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = CogniTheme.colors.secondaryInk
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }

    if (isPrivacyDialogVisible) {
        PrivacyPolicyDialog(onDismiss = { isPrivacyDialogVisible = false })
    }

    if (isReportsDialogVisible) {
        val activeReport = uiState.selectedReport
        if (activeReport != null) {
            DeckReportDetailDialog(
                report = activeReport,
                onPlayAgain = {
                    isReportsDialogVisible = false
                    onPlayDeckFromReport(activeReport.deckId)
                },
                onBackToReports = { onSelectReport(null) },
                onDismiss = {
                    onSelectReport(null)
                    isReportsDialogVisible = false
                }
            )
        } else {
            ProgressReportsDialog(
                completedDecksCount = uiState.completedDecksCount,
                totalDecksCount = uiState.availableDecks.size,
                totalGamesPlayed = uiState.totalGamesPlayed,
                sessionHistory = uiState.sessionHistory,
                onSelectReport = { onSelectReport(it) },
                onClearProgress = onClearProgress,
                onDismiss = {
                    onSelectReport(null)
                    isReportsDialogVisible = false
                }
            )
        }
    }
}

/**
 * Compact header block: Logo, app name, calm subtitle, and accessible Light / Dark mode toggle button.
 */
@Composable
private fun CompactAppHeader(
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_cogni_logo),
            contentDescription = "CogniApp Emblem",
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "CogniApp",
                style = CogniTheme.typography.titleLarge.copy(
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = CogniTheme.colors.primaryInk,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = "Fun clue & guessing game for all ages",
                style = CogniTheme.typography.bodyLarge.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = CogniTheme.colors.secondaryInk,
                maxLines = 2,
                softWrap = true
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Compact Light / Dark Mode Toggle Button (>= 48dp touch target)
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .brutalistFrame(
                    backgroundColor = CogniTheme.colors.surface,
                    borderColor = brutalistBorderColor(),
                    shadowColor = brutalistShadowColor(),
                    borderWidth = 2.dp,
                    offsetX = 2.dp,
                    offsetY = 2.dp
                )
                .clickable(onClick = onToggleDarkMode)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .semantics {
                    role = Role.Button
                    contentDescription = if (isDarkMode) {
                        "Dark mode active. Tap to switch to light mode."
                    } else {
                        "Light mode active. Tap to switch to dark mode."
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = CogniTheme.colors.primaryInk
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isDarkMode) "Light" else "Dark",
                    style = CogniTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CogniTheme.colors.primaryInk,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Responsive Deck Grid adapting from 2 columns on phones to 3 columns on tablets.
 * Rounded, friendly quiz card geometry with clear visual hierarchy.
 */
@Composable
private fun ResponsiveDeckGrid(
    availableDecks: List<PracticeDeck>,
    selectedDeckId: String,
    deckProgressMap: Map<String, DeckProgress>,
    onSelectDeck: (String) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 540.dp) 3 else 2
        val chunkedDecks = availableDecks.chunked(columns)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chunkedDecks.forEach { rowDecks ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowDecks.forEach { deck ->
                        val isSelected = deck.id.equals(selectedDeckId, ignoreCase = true)
                        val progress = deckProgressMap[deck.id]
                        val isCompleted = progress?.isCompleted == true
                        val lastLine = if (progress != null && progress.playCount > 0) {
                            "Last: ${progress.lastScore}/${progress.lastTotal}  •  Best: ${progress.bestScore}"
                        } else {
                            "Not played yet"
                        }
                        val a11yProgress = if (progress != null && progress.playCount > 0) {
                            ", completed, last score ${progress.lastScore} of ${progress.lastTotal}, best ${progress.bestScore}"
                        } else {
                            ", not played yet"
                        }
                        val cardBg = when {
                            isSelected -> CogniTheme.colors.selectedOptionBg
                            isCompleted -> CogniTheme.colors.revealCardSurface
                            else -> CogniTheme.colors.surface
                        }
                        val cardBorderColor = when {
                            isSelected -> CogniTheme.colors.primaryAction
                            isCompleted -> CogniTheme.colors.revealCardBorder
                            else -> CogniTheme.colors.cardBorder
                        }
                        val cardBorderWidth = if (isSelected) 2.5.dp else 2.dp
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 90.dp)
                                .brutalistFrame(
                                    backgroundColor = cardBg,
                                    borderColor = if (isSelected) cardBorderColor else brutalistBorderColor(),
                                    shadowColor = brutalistShadowColor(),
                                    borderWidth = cardBorderWidth,
                                    offsetX = if (isSelected) 4.dp else 3.dp,
                                    offsetY = if (isSelected) 4.dp else 3.dp
                                )
                                .clickable { onSelectDeck(deck.id) }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "Category: ${deck.categoryLabel}, ${deck.cardCount} cards$a11yProgress${if (isSelected) ", selected" else ", tap to select"}"
                                },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Row 1: Emoji badge + Title + Selection / Completed indicator
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) CogniTheme.colors.surface else CogniTheme.colors.badgeBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = deck.emoji,
                                            fontSize = 18.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = deck.categoryLabel,
                                        style = CogniTheme.typography.titleMedium.copy(
                                            fontSize = 14.sp,
                                            lineHeight = 17.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = CogniTheme.colors.primaryInk,
                                        maxLines = 2,
                                        softWrap = true,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(CogniTheme.colors.primaryAction, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "✓",
                                                style = CogniTheme.typography.labelLarge.copy(
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = CogniTheme.colors.primaryActionText
                                            )
                                        }
                                    } else if (isCompleted) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Completed",
                                            modifier = Modifier.size(16.dp),
                                            tint = CogniTheme.colors.accentTeal
                                        )
                                    }
                                }

                                // Row 2: Full-width metadata (no horizontal squeeze or "Bes" clipping)
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${deck.cardCount} cards",
                                            style = CogniTheme.typography.labelLarge.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = CogniTheme.colors.secondaryInk,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        if (isCompleted) {
                                            BrutalistBadge(
                                                text = "✓ Done",
                                                containerColor = CogniTheme.colors.revealCardSurface,
                                                contentColor = CogniTheme.colors.primaryInk,
                                                borderColor = brutalistBorderColor()
                                            )
                                        }
                                    }
                                    Text(
                                        text = lastLine,
                                        style = CogniTheme.typography.labelLarge.copy(
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = CogniTheme.colors.mutedInk,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Balance empty slots on last row
                    if (rowDecks.size < columns) {
                        for (i in 0 until (columns - rowDecks.size)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact preferences card containing independent controls for:
 * 1. Optional 15-Second Timer
 * 2. Auto-Read Clues (calm single en-US Read Aloud)
 * 3. Haptic & Feedback Sounds
 */
@Composable
private fun CompactPreferencesCard(
    timerEnabled: Boolean,
    autoReadCluesEnabled: Boolean,
    isHapticsAndSoundEnabled: Boolean,
    onToggleTimer: () -> Unit,
    onToggleAutoReadClues: () -> Unit,
    onToggleHapticsAndSound: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .brutalistFrame(
                backgroundColor = CogniTheme.colors.surface,
                borderColor = brutalistBorderColor(),
                shadowColor = brutalistShadowColor(),
                borderWidth = 2.dp,
                offsetX = 3.dp,
                offsetY = 3.dp
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = CogniTheme.colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header
            Text(
                text = "Preferences & Assist",
                style = CogniTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = CogniTheme.colors.primaryInk
            )

            // 1. Optional 15-Second Timer Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = CogniTheme.colors.primaryInk
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "15-Second Timer",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )
                    Text(
                        text = "Optional prompt pacing. Defaults to OFF.",
                        style = CogniTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 15.sp),
                        color = CogniTheme.colors.secondaryInk
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = timerEnabled,
                    onCheckedChange = { onToggleTimer() },
                    modifier = Modifier.semantics {
                        contentDescription = "Toggle 15-second countdown timer. Currently ${if (timerEnabled) "enabled" else "disabled"}."
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CogniTheme.colors.primaryActionText,
                        checkedTrackColor = CogniTheme.colors.primaryAction,
                        uncheckedThumbColor = CogniTheme.colors.secondaryInk,
                        uncheckedTrackColor = CogniTheme.colors.badgeBg
                    )
                )
            }

            // 2. Auto-Read Clues Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = CogniTheme.colors.primaryInk
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Auto-Read Clues",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )
                    Text(
                        text = "Calmly read each clue aloud automatically.",
                        style = CogniTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 15.sp),
                        color = CogniTheme.colors.secondaryInk
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = autoReadCluesEnabled,
                    onCheckedChange = { onToggleAutoReadClues() },
                    modifier = Modifier.semantics {
                        contentDescription = "Toggle auto-read clues. Currently ${if (autoReadCluesEnabled) "enabled" else "disabled"}."
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CogniTheme.colors.primaryActionText,
                        checkedTrackColor = CogniTheme.colors.primaryAction,
                        uncheckedThumbColor = CogniTheme.colors.secondaryInk,
                        uncheckedTrackColor = CogniTheme.colors.badgeBg
                    )
                )
            }

            // 3. Tactile Haptic & Feedback Sounds Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 44.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isHapticsAndSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeMute,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = CogniTheme.colors.primaryInk
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Haptics & Feedback Sounds",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )
                    Text(
                        text = "Gentle vibration and match confirmation chime.",
                        style = CogniTheme.typography.bodyLarge.copy(fontSize = 11.sp, lineHeight = 15.sp),
                        color = CogniTheme.colors.secondaryInk
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = isHapticsAndSoundEnabled,
                    onCheckedChange = { onToggleHapticsAndSound() },
                    modifier = Modifier.semantics {
                        contentDescription = "Toggle gentle haptics and feedback sounds. Currently ${if (isHapticsAndSoundEnabled) "enabled" else "disabled"}."
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = CogniTheme.colors.primaryActionText,
                        checkedTrackColor = CogniTheme.colors.primaryAction,
                        uncheckedThumbColor = CogniTheme.colors.secondaryInk,
                        uncheckedTrackColor = CogniTheme.colors.badgeBg
                    )
                )
            }
        }
    }
}

/**
 * In-app Privacy Policy & App Info dialog with scannable mini-cards and pinned Close button.
 */
@Composable
private fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CogniTheme.colors.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .heightIn(max = 620.dp)
                .padding(8.dp)
                .brutalistFrame(
                    backgroundColor = CogniTheme.colors.surface,
                    borderColor = brutalistBorderColor(),
                    shadowColor = brutalistShadowColor(),
                    borderWidth = 2.5.dp,
                    offsetX = 4.dp,
                    offsetY = 4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PrivacyTip,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = CogniTheme.colors.primaryInk
                    )
                    Text(
                        text = "Privacy Policy & App Info",
                        style = CogniTheme.typography.headlineMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrivacySectionCard(
                        icon = Icons.Default.PrivacyTip,
                        title = "No Developer Data Collection",
                        body = "No accounts, no ads, no analytics SDKs, and no INTERNET permission declared by CogniApp."
                    )
                    PrivacySectionCard(
                        icon = Icons.Default.History,
                        title = "Local Progress & Reports",
                        body = "Completed decks, scores, and recent game reports stay strictly on this device. Active card inputs live only in memory."
                    )
                    PrivacySectionCard(
                        icon = Icons.Default.Mic,
                        title = "Microphone (Optional)",
                        body = "Requested only when you tap Speak. CogniApp does not record audio; your device's system speech service may process audio per its own policy."
                    )
                    PrivacySectionCard(
                        icon = Icons.Default.RecordVoiceOver,
                        title = "Read Aloud (TTS)",
                        body = "Uses your device's Text-to-Speech engine and prefers an offline English (US) voice when installed."
                    )
                    PrivacySectionCard(
                        icon = Icons.Default.Info,
                        title = "All-Ages Notice",
                        body = "A fun clue and guessing game for all ages (no age limit). Made for entertainment and casual word practice only."
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CogniTheme.colors.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CogniTheme.colors.surface,
                        contentColor = CogniTheme.colors.primaryInk
                    )
                ) {
                    Text(
                        text = "Close",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacySectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .brutalistFrame(
                backgroundColor = CogniTheme.colors.background,
                borderColor = brutalistBorderColor(),
                shadowColor = brutalistShadowColor(),
                borderWidth = 1.5.dp,
                offsetX = 2.dp,
                offsetY = 2.dp
            )
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CogniTheme.colors.selectedOptionBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = CogniTheme.colors.primaryInk
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = CogniTheme.typography.titleMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CogniTheme.colors.primaryInk
                )
                Text(
                    text = body,
                    style = CogniTheme.typography.bodyLarge.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = CogniTheme.colors.secondaryInk
                )
            }
        }
    }
}

/**
 * Full Report Review dialog styled like post-game Results.
 * System back and tapping outside return cleanly to Reports (never straight to Home).
 */
@Composable
private fun DeckReportDetailDialog(
    report: SessionReport,
    onPlayAgain: () -> Unit,
    onBackToReports: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()
    val dateFormatter = remember {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    }

    // Back button inside report detail returns to Reports list, never straight to Home
    BackHandler(enabled = true) {
        onBackToReports()
    }

    Dialog(onDismissRequest = onBackToReports) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CogniTheme.colors.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .heightIn(max = 660.dp)
                .padding(8.dp)
                .brutalistFrame(
                    backgroundColor = CogniTheme.colors.surface,
                    borderColor = brutalistBorderColor(),
                    shadowColor = brutalistShadowColor(),
                    borderWidth = 2.5.dp,
                    offsetX = 4.dp,
                    offsetY = 4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header with deck title, timestamp, and score pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = report.deckTitle,
                            style = CogniTheme.typography.headlineMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CogniTheme.colors.primaryInk
                        )
                        Text(
                            text = dateFormatter.format(Date(report.completedAt)),
                            style = CogniTheme.typography.labelLarge.copy(fontSize = 12.sp),
                            color = CogniTheme.colors.secondaryInk
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CogniTheme.colors.selectedOptionBg)
                            .border(1.dp, CogniTheme.colors.selectedOptionBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "${report.score} / ${report.totalCards}",
                            style = CogniTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CogniTheme.colors.selectedOptionText
                        )
                    }
                }

                // Summary chips matching post-game Results screen
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReportSummaryChip(
                        label = "Correct",
                        count = report.score,
                        bg = CogniTheme.colors.revealCardSurface,
                        border = CogniTheme.colors.revealCardBorder,
                        textColor = CogniTheme.colors.primaryInk,
                        modifier = Modifier.weight(1f)
                    )
                    ReportSummaryChip(
                        label = "Viewed",
                        count = report.revealedCount,
                        bg = CogniTheme.colors.selectedOptionBg,
                        border = CogniTheme.colors.selectedOptionBorder,
                        textColor = CogniTheme.colors.selectedOptionText,
                        modifier = Modifier.weight(1f)
                    )
                    ReportSummaryChip(
                        label = "Skipped",
                        count = report.skippedCount,
                        bg = CogniTheme.colors.badgeBg,
                        border = CogniTheme.colors.cardBorder,
                        textColor = CogniTheme.colors.secondaryInk,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Scrollable per-card breakdown
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (report.cardReports.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CogniTheme.colors.badgeBg)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "This earlier report only stores your final score summary. Play this deck again to save a full card-by-card review.",
                                style = CogniTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 18.sp),
                                color = CogniTheme.colors.secondaryInk
                            )
                        }
                    } else {
                        Text(
                            text = "Card-by-Card Review",
                            style = CogniTheme.typography.titleMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = CogniTheme.colors.primaryInk
                        )

                        report.cardReports.forEachIndexed { idx, card ->
                            val isMatched = card.status.equals("MATCHED", ignoreCase = true)
                            val isRevealed = card.status.equals("REVEALED", ignoreCase = true)
                            val statusLabel = when {
                                isMatched -> "Correct"
                                isRevealed -> "Viewed"
                                else -> "Skipped"
                            }
                            val cardBgColor = when {
                                isMatched -> CogniTheme.colors.revealCardSurface
                                card.userAnswer.isNotBlank() && !isMatched -> CogniTheme.colors.unmatchedBg
                                else -> CogniTheme.colors.background
                            }
                            val cardBorderColor = when {
                                isMatched -> CogniTheme.colors.revealCardBorder
                                card.userAnswer.isNotBlank() && !isMatched -> CogniTheme.colors.unmatchedBorder
                                else -> CogniTheme.colors.cardBorder
                            }
                            val statusColor = when {
                                isMatched -> CogniTheme.colors.accentTeal
                                isRevealed -> CogniTheme.colors.primaryInk
                                else -> CogniTheme.colors.secondaryInk
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cardBgColor)
                                    .border(1.dp, cardBorderColor, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${card.expectedAnswer}",
                                            style = CogniTheme.typography.titleMedium.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = CogniTheme.colors.primaryInk,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = statusLabel,
                                            style = CogniTheme.typography.labelLarge.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = statusColor
                                        )
                                    }
                                    if (card.prompt.isNotBlank()) {
                                        Text(
                                            text = card.prompt,
                                            style = CogniTheme.typography.bodyLarge.copy(
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp
                                            ),
                                            color = CogniTheme.colors.secondaryInk
                                        )
                                    }
                                    if (card.userAnswer.isNotBlank()) {
                                        Text(
                                            text = "Your answer: \"${card.userAnswer}\"",
                                            style = CogniTheme.typography.labelLarge.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = if (isMatched) CogniTheme.colors.accentTeal else CogniTheme.colors.unmatchedText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Pinned action buttons
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CogniTheme.colors.primaryAction,
                        contentColor = CogniTheme.colors.primaryActionText
                    )
                ) {
                    Text(
                        text = "Play Again",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CogniTheme.colors.primaryActionText
                    )
                }
                OutlinedButton(
                    onClick = onBackToReports,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CogniTheme.colors.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CogniTheme.colors.surface,
                        contentColor = CogniTheme.colors.primaryInk
                    )
                ) {
                    Text(
                        text = "Back to Reports",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportSummaryChip(
    label: String,
    count: Int,
    bg: androidx.compose.ui.graphics.Color,
    border: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$count",
                style = CogniTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = textColor
            )
            Text(
                text = label,
                style = CogniTheme.typography.labelLarge.copy(fontSize = 11.sp),
                color = CogniTheme.colors.secondaryInk,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * Local Game Reports & Progress dialog with clear-history confirmation.
 */
@Composable
private fun ProgressReportsDialog(
    completedDecksCount: Int,
    totalDecksCount: Int,
    totalGamesPlayed: Int,
    sessionHistory: List<SessionReport>,
    onSelectReport: (SessionReport) -> Unit,
    onClearProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showConfirmClear by remember { mutableStateOf(false) }
    val dateFormatter = remember {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = CogniTheme.colors.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(8.dp)
                .brutalistFrame(
                    backgroundColor = CogniTheme.colors.surface,
                    borderColor = brutalistBorderColor(),
                    shadowColor = brutalistShadowColor(),
                    borderWidth = 2.5.dp,
                    offsetX = 4.dp,
                    offsetY = 4.dp
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Progress & Game Reports",
                    style = CogniTheme.typography.headlineMedium.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CogniTheme.colors.primaryInk
                )

                // Summary stat cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CogniTheme.colors.selectedOptionBg)
                            .border(1.dp, CogniTheme.colors.selectedOptionBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$completedDecksCount / $totalDecksCount",
                                style = CogniTheme.typography.titleLarge.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CogniTheme.colors.selectedOptionText
                            )
                            Text(
                                text = "Decks Completed",
                                style = CogniTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                color = CogniTheme.colors.secondaryInk
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CogniTheme.colors.revealCardSurface)
                            .border(1.dp, CogniTheme.colors.revealCardBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$totalGamesPlayed",
                                style = CogniTheme.typography.titleLarge.copy(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = CogniTheme.colors.primaryInk
                            )
                            Text(
                                text = "Games Played",
                                style = CogniTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                color = CogniTheme.colors.secondaryInk
                            )
                        }
                    }
                }

                if (sessionHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CogniTheme.colors.badgeBg)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No completed games yet. Finish any deck to see your score history here!",
                            style = CogniTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 19.sp),
                            color = CogniTheme.colors.secondaryInk
                        )
                    }
                } else {
                    Text(
                        text = "Recent Games (Saved Locally)",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )

                    sessionHistory.forEach { report ->
                        val tags = reportTagsFor(report, sessionHistory)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .brutalistFrame(
                                    backgroundColor = CogniTheme.colors.background,
                                    borderColor = brutalistBorderColor(),
                                    shadowColor = brutalistShadowColor(),
                                    borderWidth = 2.dp,
                                    offsetX = 2.dp,
                                    offsetY = 2.dp
                                )
                                .clickable { onSelectReport(report) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "View report for ${report.deckTitle}, ${tags.joinToString(" and ")}, score ${report.score} of ${report.totalCards}"
                                }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = report.deckTitle,
                                        style = CogniTheme.typography.titleMedium.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = CogniTheme.colors.primaryInk
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        tags.forEach { tag ->
                                            BrutalistBadge(
                                                text = tag,
                                                containerColor = if (tag == "BEST") {
                                                    CogniTheme.colors.accentAmber
                                                } else {
                                                    CogniTheme.colors.selectedOptionBg
                                                },
                                                contentColor = if (tag == "BEST") {
                                                    CogniTheme.colors.accentCoral
                                                } else {
                                                    CogniTheme.colors.selectedOptionText
                                                }
                                            )
                                        }
                                    }
                                    Text(
                                        text = dateFormatter.format(Date(report.completedAt)),
                                        style = CogniTheme.typography.labelLarge.copy(fontSize = 11.sp),
                                        color = CogniTheme.colors.secondaryInk
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${report.score} / ${report.totalCards}",
                                        style = CogniTheme.typography.titleMedium.copy(
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = CogniTheme.colors.primaryInk
                                    )
                                    Text(
                                        text = "VIEW >",
                                        style = CogniTheme.typography.labelLarge.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp
                                        ),
                                        color = CogniTheme.colors.primaryInk
                                    )
                                }
                            }
                        }
                    }

                    if (!showConfirmClear) {
                        OutlinedButton(
                            onClick = { showConfirmClear = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, CogniTheme.colors.unmatchedBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CogniTheme.colors.unmatchedBg,
                                contentColor = CogniTheme.colors.unmatchedText
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = CogniTheme.colors.unmatchedText
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Clear Progress",
                                style = CogniTheme.typography.titleMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = CogniTheme.colors.unmatchedText
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CogniTheme.colors.unmatchedBg)
                                .border(1.5.dp, CogniTheme.colors.unmatchedBorder, RoundedCornerShape(10.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Clear all completed decks, scores, and game reports from this device?",
                                style = CogniTheme.typography.bodyLarge.copy(fontSize = 13.sp, lineHeight = 18.sp),
                                color = CogniTheme.colors.unmatchedText
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showConfirmClear = false },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, CogniTheme.colors.cardBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = CogniTheme.colors.surface,
                                        contentColor = CogniTheme.colors.primaryInk
                                    )
                                ) {
                                    Text("Cancel", fontSize = 13.sp, color = CogniTheme.colors.primaryInk)
                                }
                                Button(
                                    onClick = {
                                        onClearProgress()
                                        showConfirmClear = false
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 44.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CogniTheme.colors.unmatchedBorder,
                                        contentColor = CogniTheme.colors.primaryActionText
                                    )
                                ) {
                                    Text("Clear", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, CogniTheme.colors.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CogniTheme.colors.surface,
                        contentColor = CogniTheme.colors.primaryInk
                    )
                ) {
                    Text(
                        text = "Close",
                        style = CogniTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = CogniTheme.colors.primaryInk
                    )
                }
            }
        }
    }
}
