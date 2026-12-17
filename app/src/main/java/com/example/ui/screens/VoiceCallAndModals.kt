package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*
import com.example.viewmodel.RatingPromptState

/**
 * Full-screen WebRTC Voice Call & 3-Way Conference Overlay.
 * Supports Mute, Speaker, Hold, Transfer, Add Participant, Recording Notice, Weak Network Reconnecting Banner,
 * and Admin Silent Listen / Whisper mode.
 */
@Composable
fun WebRtcActiveCallOverlay(
    call: ActiveCallState,
    agents: List<SupportAgent>,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleHold: () -> Unit,
    onToggleWeakNetwork: () -> Unit,
    onAddParticipant: (String, String) -> Unit,
    onTransferCall: (String) -> Unit,
    onEndCall: () -> Unit
) {
    val strings = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    var showAddParticipantDialog by remember { mutableStateOf(false) }
    var showTransferDialog by remember { mutableStateOf(false) }

    val infinite = rememberInfiniteTransition(label = "wave")
    val bar1 by infinite.animateFloat(0.3f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
    val bar2 by infinite.animateFloat(0.9f, 0.25f, infiniteRepeatable(tween(520), RepeatMode.Reverse), label = "b2")
    val bar3 by infinite.animateFloat(0.4f, 0.95f, infiniteRepeatable(tween(380), RepeatMode.Reverse), label = "b3")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RideBlueDeep, RideBluePrimary, Color(0xFF0B3B8C))))
            .safeDrawingPadding()
            .padding(20.dp)
            .testTag("webrtc_call_overlay")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Status: Call Mode + Recording Indicator + Weak Network Banner
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.16f)) {
                        Text(
                            text = when {
                                call.isAdminWhisper -> "ADMIN WHISPER"
                                call.isAdminSilentListen -> "SILENT LISTEN"
                                call.isConference -> "3-WAY CONFERENCE"
                                else -> "WebRTC HD AUDIO"
                            },
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    // Recording Indicator Pill
                    Surface(shape = CircleShape, color = StatusRed.copy(alpha = 0.92f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            PulsingLiveDot(color = Color.White, size = 6.dp)
                            Spacer(Modifier.width(4.dp))
                            Text("REC", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Mandatory "This call is recorded" notice
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Icon(Icons.Rounded.FiberManualRecord, null, tint = Color(0xFFFF8A80), modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.callRecordedNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                // Weak Network Reconnecting Banner
                AnimatedVisibility(visible = call.isWeakNetworkReconnecting) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StatusAmber,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.WifiOff, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.weakNetworkBanner,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Center Participants Grid + Timer + Live Waveform
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (call.isConference) strings.conference3Way else strings.webrtcVoiceCall,
                    style = MaterialTheme.typography.titleMedium,
                    color = RideBlueSoft,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (call.isOnHold) "ON HOLD • ${formatDuration(call.durationSeconds)}" else formatDuration(call.durationSeconds),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "${call.orderId} • ${call.ticketId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )

                Spacer(Modifier.height(20.dp))

                // Participants Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    call.participants.take(4).forEach { p ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                p.roleLabel.contains("Rider", true) -> Icons.Rounded.TwoWheeler
                                                p.roleLabel.contains("Agent", true) -> Icons.Rounded.SupportAgent
                                                p.roleLabel.contains("Supplier", true) -> Icons.Rounded.Storefront
                                                else -> Icons.Rounded.Person
                                            },
                                            contentDescription = null,
                                            tint = RideBluePrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = p.roleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RideBlueSoft
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Animated Voice Waveform Bars
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(30.dp)
                ) {
                    val bars = listOf(bar1, bar2, bar3, bar2, bar1, bar3, bar2)
                    bars.forEach { level ->
                        val heightFraction = if (call.isMuted || call.isOnHold) 0.18f else level
                        Box(
                            modifier = Modifier
                                .width(5.dp)
                                .fillMaxHeight(heightFraction)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.85f))
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Quick Add Participant + Weak Network Demo Button
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = { showAddParticipantDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("call_add_participant_btn")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.addParticipant, fontSize = 12.sp)
                    }
                    FilledTonalButton(
                        onClick = onToggleWeakNetwork,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (call.isWeakNetworkReconnecting) StatusAmber else Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("call_weak_network_btn")
                    ) {
                        Icon(Icons.Rounded.NetworkCheck, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(strings.simulateWeakNet, fontSize = 12.sp)
                    }
                }
            }

            // Bottom Controls Panel (Mute, Speaker, Hold, Transfer + Red End Call)
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CallControlCircle(
                        icon = if (call.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        label = strings.mute,
                        active = call.isMuted,
                        onClick = onToggleMute,
                        tag = "call_mute_btn"
                    )
                    CallControlCircle(
                        icon = Icons.Rounded.VolumeUp,
                        label = strings.speaker,
                        active = call.isSpeakerOn,
                        onClick = onToggleSpeaker,
                        tag = "call_speaker_btn"
                    )
                    CallControlCircle(
                        icon = Icons.Rounded.Pause,
                        label = strings.hold,
                        active = call.isOnHold,
                        onClick = onToggleHold,
                        tag = "call_hold_btn"
                    )
                    CallControlCircle(
                        icon = Icons.Rounded.PhoneForwarded,
                        label = strings.transfer,
                        active = false,
                        onClick = { showTransferDialog = true },
                        tag = "call_transfer_btn"
                    )
                }

                Spacer(Modifier.height(22.dp))

                FilledIconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onEndCall()
                    },
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = StatusRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .size(74.dp)
                        .testTag("call_end_btn")
                ) {
                    Icon(Icons.Rounded.CallEnd, strings.endCall, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text(strings.endCall, color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
        }
    }

    if (showAddParticipantDialog) {
        AlertDialog(
            onDismissRequest = { showAddParticipantDialog = false },
            containerColor = PureWhite,
            title = { Text(strings.addParticipant, color = InkNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "प्रिया नायर" to "Customer",
                        "राहुल शर्मा" to "Rider",
                        "ताज़ा मार्ट (रमेश)" to "Supplier",
                        "कपिल देव (Supervisor)" to "Supervisor"
                    ).forEach { (name, role) ->
                        Surface(
                            onClick = {
                                onAddParticipant(name, role)
                                showAddParticipantDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = RideBlueMist,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, null, tint = RideBluePrimary)
                                Spacer(Modifier.width(10.dp))
                                Text("$name ($role)", color = InkNavy, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAddParticipantDialog = false }) { Text("Close") } }
        )
    }

    if (showTransferDialog) {
        AlertDialog(
            onDismissRequest = { showTransferDialog = false },
            containerColor = PureWhite,
            title = { Text(strings.transferAnotherAgent, color = InkNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    agents.filter { it.status == AgentStatus.ONLINE }.forEach { ag ->
                        Surface(
                            onClick = {
                                onTransferCall(ag.name)
                                showTransferDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = RideBlueMist,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(Icons.Rounded.SupportAgent, null, tint = RideBluePrimary)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(ag.name, color = InkNavy, fontWeight = FontWeight.Bold)
                                    Text(ag.role.name, style = MaterialTheme.typography.labelSmall, color = SlateBlue)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showTransferDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun CallControlCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledIconButton(
            onClick = onClick,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = if (active) Color.White else Color.White.copy(alpha = 0.18f),
                contentColor = if (active) RideBlueDeep else Color.White
            ),
            modifier = Modifier
                .size(58.dp)
                .testTag(tag)
        ) {
            Icon(icon, label, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall)
    }
}

/**
 * Mandatory After-Call Wrap-up Dialog (Reason + 2-3 Line Note + Close (+₹0.40) / Escalate / Transfer).
 */
@Composable
fun AfterCallResolutionModal(
    ticketId: String,
    agents: List<SupportAgent>,
    onResolve: (ResolutionReason, String) -> Unit,
    onEscalate: (String, String) -> Unit,
    onTransfer: (SupportAgent) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalStrings.current
    var selectedReason by remember { mutableStateOf<ResolutionReason?>(ResolutionReason.REDELIVERED) }
    var note by remember { mutableStateOf("कस्टमर से 3-वे कॉल पर बात हुई, लोकेशन कन्फर्म कर पार्सल सुरक्षित डिलीवर करवाया गया।") }
    var showTransferPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = {
            Column {
                Text(strings.afterCallTitle, style = MaterialTheme.typography.titleLarge, color = RideBlueDeep)
                Text("Ticket: $ticketId", style = MaterialTheme.typography.labelSmall, color = SlateBlue)
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(strings.selectReasonMandatory, style = MaterialTheme.typography.labelLarge, color = InkNavy)
                ResolutionReason.entries.forEach { reason ->
                    val isSelected = selectedReason == reason
                    Surface(
                        onClick = { selectedReason = reason },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) RideBlueSoft else IceWhite,
                        border = BorderStroke(1.dp, if (isSelected) RideBluePrimary else RideBlueBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reason_${reason.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            RadioButton(selected = isSelected, onClick = { selectedReason = reason })
                            Spacer(Modifier.width(6.dp))
                            Text(strings.resolutionLabel(reason), style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(strings.summaryNoteLabel) },
                    placeholder = { Text(strings.summaryNoteHint) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("after_call_note_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    BounceOutlinedButton(
                        text = strings.escalateSupervisor,
                        icon = Icons.Rounded.SupervisorAccount,
                        tint = StatusAmber,
                        onClick = { onEscalate("कपिल देव शर्मा (Supervisor)", note) },
                        modifier = Modifier.weight(1f),
                        tag = "after_call_escalate_btn"
                    )
                    BounceOutlinedButton(
                        text = strings.transferAnotherAgent,
                        icon = Icons.Rounded.SwapHoriz,
                        onClick = { showTransferPicker = !showTransferPicker },
                        modifier = Modifier.weight(1f),
                        tag = "after_call_transfer_btn"
                    )
                }

                AnimatedVisibility(visible = showTransferPicker) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        agents.filter { it.status == AgentStatus.ONLINE }.forEach { ag ->
                            Surface(
                                onClick = { onTransfer(ag) },
                                shape = RoundedCornerShape(10.dp),
                                color = RideBlueMist,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "→ ${ag.name} (${ag.role.name})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RideBlueDeep,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            BouncePrimaryButton(
                text = strings.closeTicketBtn,
                icon = Icons.Rounded.CheckCircle,
                containerColor = StatusGreen,
                enabled = selectedReason != null && note.isNotBlank(),
                onClick = { selectedReason?.let { onResolve(it, note) } },
                tag = "after_call_close_ticket_btn"
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Later") }
        }
    )
}

/**
 * Guided Customer-Not-Answering Demo Simulator Modal (Step 1-3 of "Start Demo").
 */
@Composable
fun RiderNotAnsweringDemoModal(
    stage: DemoStage,
    onRiderConnectSupport: () -> Unit,
    onCancel: () -> Unit
) {
    val visible = stage == DemoStage.RIDER_CALL_1_NO_ANSWER ||
        stage == DemoStage.RIDER_CALL_2_NO_ANSWER ||
        stage == DemoStage.RIDER_CONNECT_SUPPORT
    if (!visible) return

    val strings = LocalStrings.current
    val isHindi = strings.lang == AppLanguage.HINDI

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = PureWhite,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = RideBlueSoft, modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.TwoWheeler, null, tint = RideBluePrimary)
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isHindi) "राइडर ऐप सिमुलेशन (Demo)" else "Rider App Simulation (Demo)",
                        style = MaterialTheme.typography.titleMedium,
                        color = RideBlueDeep
                    )
                    Text("राहुल शर्मा (RDR-101) → प्रिया नायर", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DemoCallStepRow(
                    title = if (isHindi) "कॉल #1: कस्टमर को कॉल..." else "Call #1: Calling customer...",
                    status = if (stage == DemoStage.RIDER_CALL_1_NO_ANSWER) "Ringing..." else "No Answer ✗",
                    completed = stage != DemoStage.RIDER_CALL_1_NO_ANSWER,
                    failed = stage != DemoStage.RIDER_CALL_1_NO_ANSWER
                )
                DemoCallStepRow(
                    title = if (isHindi) "कॉल #2: दोबारा कॉल..." else "Call #2: Retrying customer...",
                    status = when (stage) {
                        DemoStage.RIDER_CALL_1_NO_ANSWER -> "Waiting..."
                        DemoStage.RIDER_CALL_2_NO_ANSWER -> "Ringing..."
                        else -> "No Answer ✗"
                    },
                    completed = stage == DemoStage.RIDER_CONNECT_SUPPORT,
                    failed = stage == DemoStage.RIDER_CONNECT_SUPPORT
                )

                if (stage == DemoStage.RIDER_CONNECT_SUPPORT) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = RideBlueMist,
                        border = BorderStroke(1.dp, RideBluePrimary.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (isHindi)
                                "कस्टमर ने 2 बार कॉल नहीं उठाया! अब राइडर 'Connect Support' दबाएगा:"
                            else
                                "Customer missed 2 calls! Tap 'Connect Support' as the Rider:",
                            style = MaterialTheme.typography.bodySmall,
                            color = RideBlueDeep,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (stage == DemoStage.RIDER_CONNECT_SUPPORT) {
                BouncePrimaryButton(
                    text = if (isHindi) "Connect Support (राइडर टैप)" else "Connect Support (Rider Tap)",
                    icon = Icons.Rounded.HeadsetMic,
                    onClick = onRiderConnectSupport,
                    tag = "demo_connect_support_btn"
                )
            } else {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel") }
        }
    )
}

@Composable
private fun DemoCallStepRow(title: String, status: String, completed: Boolean, failed: Boolean) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (failed) StatusRedBg else RideBlueMist,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (failed) Icons.Rounded.PhoneMissed else Icons.Rounded.PhoneInTalk,
                    contentDescription = null,
                    tint = if (failed) StatusRed else RideBluePrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(title, style = MaterialTheme.typography.bodySmall, color = InkNavy, fontWeight = FontWeight.Medium)
            }
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                color = if (failed) StatusRed else RideBluePrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Interactive Rating Prompt Modal (Stars + Comment) shown after support interaction.
 */
@Composable
fun SupportRatingPromptModal(
    prompt: RatingPromptState,
    onSubmit: (Int, String) -> Unit,
    onSkip: () -> Unit
) {
    val strings = LocalStrings.current
    var stars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onSkip,
        containerColor = PureWhite,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.VerifiedUser, null, tint = RideBluePrimary, modifier = Modifier.size(40.dp))
                Spacer(Modifier.height(6.dp))
                Text(strings.rateSupportTitle, style = MaterialTheme.typography.titleLarge, color = InkNavy, textAlign = TextAlign.Center)
                Text(prompt.reasonBanner, style = MaterialTheme.typography.bodySmall, color = RideBluePrimary, textAlign = TextAlign.Center)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { s ->
                        val active = s <= stars
                        val starScale by animateFloatAsState(
                            targetValue = if (active) 1.15f else 0.95f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "star_$s"
                        )
                        IconButton(
                            onClick = { stars = s },
                            modifier = Modifier
                                .scale(starScale)
                                .testTag("rating_star_$s")
                        ) {
                            Icon(
                                imageVector = if (active) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = "$s Stars",
                                tint = if (active) Color(0xFFFFB300) else MutedBlueGrey,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    placeholder = { Text(strings.ratingCommentHint) },
                    shape = RoundedCornerShape(14.dp),
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rating_comment_input")
                )
            }
        },
        confirmButton = {
            BouncePrimaryButton(
                text = strings.submitRating,
                icon = Icons.Rounded.Send,
                onClick = { onSubmit(stars, comment) },
                tag = "rating_submit_btn"
            )
        },
        dismissButton = {
            TextButton(onClick = onSkip) { Text(strings.skipBtn) }
        }
    )
}
