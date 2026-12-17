package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*
import com.example.viewmodel.SupportUiState
import java.util.Locale

/**
 * Full Admin Panel:
 * 1) Agents, Roles, Shifts, Languages, Performance, Monthly Payout (₹0.40/task), Silent Listen / Whisper
 * 2) Rider Verification (search by ID, Mark as Met/Verified with admin/date/time, Offline Rating Check)
 * 3) Searchable Call Recordings with unified Audio + Chat + Map Location view
 * 4) Audit Log (who did what and when)
 */
@Composable
fun AdminPanelScreen(
    uiState: SupportUiState,
    onAddAgent: (String, AgentRole, String, List<String>) -> Unit,
    onRemoveAgent: (String) -> Unit,
    onSilentListen: (SupportAgent) -> Unit,
    onWhisperAgent: (SupportAgent) -> Unit,
    onVerifyRider: (String) -> Unit,
    onTestRiderOfflineRating: (Rider) -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddAgentDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite)
    ) {
        RideHubGradientHeader {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(strings.adminPanelTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Roles • Payout ₹0.40 • Live Listen • Rider KYC", style = MaterialTheme.typography.bodySmall, color = RideBlueSoft)
                }
                if (selectedTab == 0) {
                    FilledTonalButton(
                        onClick = { showAddAgentDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color.White, contentColor = RideBluePrimary),
                        modifier = Modifier.testTag("admin_add_agent_btn")
                    ) {
                        Icon(Icons.Rounded.PersonAdd, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.addAgent, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                edgePadding = 0.dp,
                divider = {}
            ) {
                listOf(
                    strings.agentsTab,
                    strings.verifyRiderTab,
                    strings.recordingsTab,
                    strings.auditTab
                ).forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("admin_tab_$idx")
                    )
                }
            }
        }

        // Over 2-min Pending Alert for Admin
        if (uiState.hasPendingOverTwoMinutes) {
            Surface(
                color = StatusRedBg,
                border = BorderStroke(1.dp, StatusRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                    PulsingLiveDot(color = StatusRed, size = 8.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.pendingOver2MinAlert, style = MaterialTheme.typography.labelMedium, color = StatusRed, fontWeight = FontWeight.Bold)
                }
            }
        }

        when (selectedTab) {
            0 -> AdminAgentsTab(
                agents = uiState.data.agents,
                onRemoveAgent = onRemoveAgent,
                onSilentListen = onSilentListen,
                onWhisper = onWhisperAgent
            )
            1 -> AdminRiderVerificationTab(
                riders = uiState.data.riders,
                onVerifyRider = onVerifyRider,
                onTestOfflineRating = onTestRiderOfflineRating
            )
            2 -> AdminRecordingsTab(recordings = uiState.data.recordings)
            3 -> AdminAuditLogTab(logs = uiState.data.auditLogs)
        }
    }

    if (showAddAgentDialog) {
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(AgentRole.AGENT) }
        var shift by remember { mutableStateOf("09:00 AM - 06:00 PM") }
        AlertDialog(
            onDismissRequest = { showAddAgentDialog = false },
            containerColor = PureWhite,
            title = { Text(strings.addAgent, color = InkNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Agent Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = shift,
                        onValueChange = { shift = it },
                        label = { Text("Shift") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(AgentRole.AGENT, AgentRole.SENIOR_AGENT, AgentRole.SUPERVISOR).forEach { r ->
                            FilterChip(
                                selected = role == r,
                                onClick = { role = r },
                                label = { Text(r.name.take(6)) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onAddAgent(name.trim(), role, shift, listOf("Hindi", "English"))
                        showAddAgentDialog = false
                    }
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAddAgentDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AdminAgentsTab(
    agents: List<SupportAgent>,
    onRemoveAgent: (String) -> Unit,
    onSilentListen: (SupportAgent) -> Unit,
    onWhisper: (SupportAgent) -> Unit
) {
    val strings = LocalStrings.current
    val totalMonthlyPayout = agents.sumOf { it.monthlyPayout }
    val totalResolvedMonth = agents.sumOf { it.resolvedThisMonth }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Monthly Payout Summary Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = RideBluePrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Column {
                        Text(strings.monthlyPayout, style = MaterialTheme.typography.labelMedium, color = RideBlueSoft)
                        AnimatedRupeeCounter(amount = totalMonthlyPayout, color = Color.White, fontSizeSp = 28)
                        Text("$totalResolvedMonth resolved tasks × ₹0.40", style = MaterialTheme.typography.bodySmall, color = RideBlueSoft)
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = Color.White.copy(alpha = 0.18f)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                            Text("${agents.size}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("Agents", style = MaterialTheme.typography.labelSmall, color = RideBlueSoft)
                        }
                    }
                }
            }
        }

        itemsIndexed(agents, key = { _, a -> a.id }) { idx, ag ->
            StaggeredAnimatedItem(index = idx) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, if (ag.isOnLiveCall) RideBlueVibrant else RideBlueBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${ag.name} (${ag.id})", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                Text("${ag.role.name} • ${ag.shift} • ${ag.attendance}", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                            }
                            StatusPillChip(
                                label = ag.status.name,
                                fgColor = when (ag.status) {
                                    AgentStatus.ONLINE -> StatusGreen
                                    AgentStatus.BREAK -> StatusAmber
                                    AgentStatus.OFFLINE -> StatusGrey
                                },
                                bgColor = when (ag.status) {
                                    AgentStatus.ONLINE -> StatusGreenBg
                                    AgentStatus.BREAK -> StatusAmberBg
                                    AgentStatus.OFFLINE -> StatusGreyBg
                                },
                                pulsing = ag.isOnLiveCall
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "🗣️ ${ag.languages.joinToString(", ")} • 🔐 ${ag.permissions.take(3).joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RideBlueDeep
                        )
                        Spacer(Modifier.height(8.dp))
                        // Performance + Payout Strip
                        Surface(shape = RoundedCornerShape(12.dp), color = RideBlueMist, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.padding(10.dp)
                            ) {
                                Text("Calls: ${ag.callsTakenToday}", style = MaterialTheme.typography.labelSmall, color = InkNavy)
                                Text("Avg: ${ag.avgCallSeconds}s", style = MaterialTheme.typography.labelSmall, color = InkNavy)
                                Text("Resolved: ${ag.resolvedToday}", style = MaterialTheme.typography.labelSmall, color = StatusGreen, fontWeight = FontWeight.Bold)
                                Text("★ ${ag.rating}", style = MaterialTheme.typography.labelSmall, color = RideBluePrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = String.format(Locale.US, "₹%.2f/mo", ag.monthlyPayout),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RideBlueDeep,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Live Call Silent Listen / Whisper Controls
                        if (ag.isOnLiveCall) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "🔴 LIVE CALL: ${ag.liveCallWith}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusRed,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BouncePrimaryButton(
                                    text = strings.silentListen,
                                    icon = Icons.Rounded.Hearing,
                                    onClick = { onSilentListen(ag) },
                                    modifier = Modifier.weight(1f),
                                    tag = "silent_listen_${ag.id}"
                                )
                                BounceOutlinedButton(
                                    text = strings.whisperAgent,
                                    icon = Icons.Rounded.RecordVoiceOver,
                                    onClick = { onWhisper(ag) },
                                    modifier = Modifier.weight(1f),
                                    tag = "whisper_${ag.id}"
                                )
                            }
                        } else if (ag.id != "AGT-01" && ag.id != "AGT-02") {
                            Spacer(Modifier.height(6.dp))
                            TextButton(
                                onClick = { onRemoveAgent(ag.id) },
                                colors = ButtonDefaults.textButtonColors(contentColor = StatusRed)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(strings.removeAgent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRiderVerificationTab(
    riders: List<Rider>,
    onVerifyRider: (String) -> Unit,
    onTestOfflineRating: (Rider) -> Unit
) {
    val strings = LocalStrings.current
    var riderSearch by remember { mutableStateOf("") }
    val filtered = remember(riders, riderSearch) {
        riders.filter {
            riderSearch.isBlank() ||
                it.id.contains(riderSearch, true) ||
                it.name.contains(riderSearch, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = riderSearch,
            onValueChange = { riderSearch = it },
            placeholder = { Text(strings.searchRiderById) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RideBluePrimary) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("admin_verify_search")
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(filtered, key = { _, r -> r.id }) { idx, rider ->
                StaggeredAnimatedItem(index = idx) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, if (rider.isVerified) StatusGreen.copy(alpha = 0.45f) else RideBlueBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${rider.name} (${rider.id})", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                    Text("${rider.maskedPhone} • ${rider.vehicleNumber} • ${rider.areaName}", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                                }
                                if (rider.isVerified) {
                                    StatusPillChip("✓ ${strings.verifiedBadge}", StatusGreen, StatusGreenBg)
                                } else {
                                    StatusPillChip("Pending KYC", StatusAmber, StatusAmberBg)
                                }
                            }

                            if (rider.isVerified) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Verified by ${rider.verifiedByAdmin} • ${rider.verifiedAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!rider.isVerified) {
                                    BouncePrimaryButton(
                                        text = strings.markAsMetVerified,
                                        icon = Icons.Rounded.VerifiedUser,
                                        onClick = { onVerifyRider(rider.id) },
                                        modifier = Modifier.weight(1f),
                                        tag = "verify_rider_${rider.id}"
                                    )
                                }
                                BounceOutlinedButton(
                                    text = if (rider.interactedWithSupport) "Offline -> Rate ★" else "Offline (No Support)",
                                    icon = Icons.Rounded.PowerSettingsNew,
                                    onClick = { onTestOfflineRating(rider) },
                                    modifier = Modifier.weight(1f),
                                    tag = "offline_rate_check_${rider.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminRecordingsTab(recordings: List<CallRecordingItem>) {
    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<String?>(recordings.firstOrNull()?.id) }
    var playingId by remember { mutableStateOf<String?>(null) }

    val filtered = remember(recordings, query) {
        recordings.filter {
            query.isBlank() ||
                it.ticketId.contains(query, true) ||
                it.orderId.contains(query, true) ||
                it.participantName.contains(query, true) ||
                it.agentName.contains(query, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search recording by ticket, agent, or caller...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RideBluePrimary) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(filtered, key = { _, r -> r.id }) { idx, rec ->
                val isExpanded = expandedId == rec.id
                val isPlaying = playingId == rec.id
                Surface(
                    onClick = { expandedId = if (isExpanded) null else rec.id },
                    shape = RoundedCornerShape(18.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, RideBlueBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rec.id} • ${rec.participantName}", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                Text("Agent: ${rec.agentName} • ${rec.orderId} • ${rec.dateLabel}", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                            }
                            FilledIconButton(
                                onClick = { playingId = if (isPlaying) null else rec.id },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = RideBlueSoft, contentColor = RideBluePrimary)
                            ) {
                                Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Play")
                            }
                        }

                        if (isPlaying) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { 0.45f },
                                color = RideBluePrimary,
                                trackColor = RideBlueSoft,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(CircleShape)
                            )
                        }

                        // Unified Recording + Chat + Map Location view!
                        AnimatedVisibility(visible = isExpanded) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 10.dp)
                            ) {
                                HorizontalDivider(color = RideBlueBorder)
                                Text("📝 ${rec.resolutionSummary}", style = MaterialTheme.typography.bodySmall, color = InkNavy)
                                // Embedded Location Snapshot
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(74.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFE8F2FC))
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawLine(Color.White, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 6.dp.toPx())
                                        drawCircle(
                                            RideBluePrimary,
                                            radius = 9.dp.toPx(),
                                            center = Offset(size.width * rec.locationPoint.x, size.height * rec.locationPoint.y)
                                        )
                                    }
                                    Text(
                                        text = "📍 ${rec.locationLabel} (${rec.durationLabel})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RideBlueDeep,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(8.dp)
                                    )
                                }
                                // Embedded Chat Snippet
                                rec.chatSnippet.forEach { msg ->
                                    Text(
                                        text = "💬 ${msg.senderName}: ${msg.text}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAuditLogTab(logs: List<AuditLogEntry>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(logs, key = { _, l -> l.id }) { idx, log ->
            StaggeredAnimatedItem(index = idx) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, RideBlueBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                        Icon(Icons.Rounded.History, null, tint = RideBluePrimary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${log.actorName} — ${log.action}", style = MaterialTheme.typography.labelLarge, color = InkNavy)
                            Text("${log.target} • ${log.timestamp}", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Ratings Screen: Shows support ratings received from Riders, Customers, and Suppliers.
 */
@Composable
fun RatingsScreen(
    ratings: List<RatingEntry>,
    averageRating: Float,
    onBack: () -> Unit
) {
    val strings = LocalStrings.current
    Column(modifier = Modifier.fillMaxSize().background(IceWhite)) {
        RideHubGradientHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.myRatings, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("औसत रेटिंग: ★ $averageRating (${ratings.size} reviews)", style = MaterialTheme.typography.bodySmall, color = RideBlueSoft)
                }
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(ratings, key = { _, r -> r.id }) { idx, item ->
                StaggeredAnimatedItem(index = idx) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, RideBlueBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${item.raterName} (${strings.userTypeLabel(item.raterType)})", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                Text("★".repeat(item.stars), color = Color(0xFFFFB300), fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(item.comment, style = MaterialTheme.typography.bodyMedium, color = SlateBlue)
                            Spacer(Modifier.height(4.dp))
                            Text("${item.ticketId} • Agent: ${item.agentName} • ${item.timestamp}", style = MaterialTheme.typography.labelSmall, color = MutedBlueGrey)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Notifications Screen
 */
@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    language: AppLanguage,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit
) {
    val strings = LocalStrings.current
    LaunchedEffect(Unit) { onMarkAllRead() }

    Column(modifier = Modifier.fillMaxSize().background(IceWhite)) {
        RideHubGradientHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Text(strings.notifications, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(notifications, key = { _, n -> n.id }) { idx, n ->
                StaggeredAnimatedItem(index = idx) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (n.isUrgent) StatusRedBg else PureWhite,
                        border = BorderStroke(1.dp, if (n.isUrgent) StatusRed else RideBlueBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
                            Icon(
                                imageVector = if (n.isUrgent) Icons.Rounded.NotificationsActive else Icons.Rounded.Notifications,
                                contentDescription = null,
                                tint = if (n.isUrgent) StatusRed else RideBluePrimary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.HINDI) n.titleHi else n.titleEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkNavy
                                )
                                Text(
                                    text = if (language == AppLanguage.HINDI) n.bodyHi else n.bodyEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateBlue
                                )
                                Text(n.timeLabel, style = MaterialTheme.typography.labelSmall, color = MutedBlueGrey)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Settings Screen: Language, Ringtone, Vibration, Blue Theme Intensity, Auto-Assign, Logout.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onRingtoneChange: (String) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onThemeIntensityChange: (BlueThemeIntensity) -> Unit,
    onAutoAssignChange: (Boolean) -> Unit,
    onLogout: () -> Unit
) {
    val strings = LocalStrings.current
    val ringtones = listOf("RideHub Classic Chime", "Urgent Dispatch Bell", "Soft Blue Pulse")

    Column(modifier = Modifier.fillMaxSize().background(IceWhite)) {
        RideHubGradientHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Text(strings.settings, style = MaterialTheme.typography.titleLarge, color = Color.White)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = BorderStroke(1.dp, RideBlueBorder), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FilterChip(
                                selected = settings.language == AppLanguage.HINDI,
                                onClick = { onLanguageChange(AppLanguage.HINDI) },
                                label = { Text("हिंदी (Default)") },
                                modifier = Modifier.testTag("settings_lang_hi")
                            )
                            FilterChip(
                                selected = settings.language == AppLanguage.ENGLISH,
                                onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                                label = { Text("English") },
                                modifier = Modifier.testTag("settings_lang_en")
                            )
                        }
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = BorderStroke(1.dp, RideBlueBorder), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.themeIntensityLabel, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BlueThemeIntensity.entries.forEach { intensity ->
                                FilterChip(
                                    selected = settings.themeIntensity == intensity,
                                    onClick = { onThemeIntensityChange(intensity) },
                                    label = {
                                        Text(
                                            when (intensity) {
                                                BlueThemeIntensity.CLASSIC -> "Classic #1565C0"
                                                BlueThemeIntensity.DEEP_ROYAL -> "Deep Royal"
                                                BlueThemeIntensity.SKY_BRIGHT -> "Sky Blue"
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = BorderStroke(1.dp, RideBlueBorder), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(strings.ringtoneLabel, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                        ringtones.forEach { tone ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                RadioButton(selected = settings.ringtoneName == tone, onClick = { onRingtoneChange(tone) })
                                Text(tone, style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                            }
                        }
                        HorizontalDivider(color = RideBlueBorder)
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.vibrationLabel, style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                            Switch(checked = settings.vibrationEnabled, onCheckedChange = onVibrationChange)
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.autoAssignLabel, style = MaterialTheme.typography.bodyMedium, color = InkNavy)
                            Switch(checked = settings.autoAssignEnabled, onCheckedChange = onAutoAssignChange)
                        }
                    }
                }
            }

            item {
                BouncePrimaryButton(
                    text = strings.logoutBtn,
                    icon = Icons.Rounded.Logout,
                    containerColor = StatusRed,
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    tag = "settings_logout_btn"
                )
            }
        }
    }
}
