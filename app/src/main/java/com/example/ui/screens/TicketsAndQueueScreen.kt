package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*

/**
 * Tickets Screen: filters by Rider/Customer/Supplier, Status, Priority, Date, Category;
 * Search, Reopen Ticket, and Repeat-Complaint badge.
 */
@Composable
fun TicketListScreen(
    tickets: List<SupportTicket>,
    onOpenTicket: (String) -> Unit,
    onReopenTicket: (String) -> Unit
) {
    val strings = LocalStrings.current
    var search by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<UserType?>(null) }
    var selectedStatus by remember { mutableStateOf<TicketStatus?>(null) }
    var selectedPriority by remember { mutableStateOf<Priority?>(null) }
    var selectedDate by remember { mutableStateOf<String?>(null) }

    val filtered = remember(tickets, search, selectedType, selectedStatus, selectedPriority, selectedDate) {
        tickets.filter { t ->
            (search.isBlank() ||
                t.id.contains(search, true) ||
                t.orderId.contains(search, true) ||
                t.requesterName.contains(search, true) ||
                strings.categoryLabel(t.category).contains(search, true)) &&
                (selectedType == null || t.requesterType == selectedType) &&
                (selectedStatus == null || t.status == selectedStatus) &&
                (selectedPriority == null || t.priority == selectedPriority) &&
                (selectedDate == null || t.dateLabel == selectedDate)
        }
    }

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
                Text(strings.ticketsTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                StatusPillChip(
                    label = "${filtered.size} / ${tickets.size}",
                    fgColor = RideBlueDeep,
                    bgColor = Color.White
                )
            }
            Spacer(Modifier.height(10.dp))
            Surface(shape = RoundedCornerShape(16.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(strings.searchTicketsHint, style = MaterialTheme.typography.bodyMedium, color = MutedBlueGrey) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RideBluePrimary) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tickets_search_input")
                )
            }
        }

        // Filter Chips Strips
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(PureWhite)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // UserType + Date Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text(strings.allFilter) }
                )
                UserType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = if (selectedType == type) null else type },
                        label = { Text(strings.userTypeLabel(type)) }
                    )
                }
                listOf("आज", "कल").forEach { d ->
                    FilterChip(
                        selected = selectedDate == d,
                        onClick = { selectedDate = if (selectedDate == d) null else d },
                        label = { Text("📅 $d") }
                    )
                }
            }
            // Status + Priority Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                TicketStatus.entries.forEach { st ->
                    FilterChip(
                        selected = selectedStatus == st,
                        onClick = { selectedStatus = if (selectedStatus == st) null else st },
                        label = { Text(strings.ticketStatusLabel(st), style = MaterialTheme.typography.labelSmall) }
                    )
                }
                Priority.entries.forEach { p ->
                    FilterChip(
                        selected = selectedPriority == p,
                        onClick = { selectedPriority = if (selectedPriority == p) null else p },
                        label = { Text(strings.priorityLabel(p), style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(filtered, key = { _, t -> t.id }) { idx, ticket ->
                StaggeredAnimatedItem(index = idx) {
                    val isSos = ticket.priority == Priority.SOS
                    val statusColor = when (ticket.status) {
                        TicketStatus.RESOLVED -> StatusGreen
                        TicketStatus.ESCALATED -> StatusAmber
                        TicketStatus.REOPENED -> StatusRed
                        else -> RideBluePrimary
                    }
                    val statusBg = when (ticket.status) {
                        TicketStatus.RESOLVED -> StatusGreenBg
                        TicketStatus.ESCALATED -> StatusAmberBg
                        TicketStatus.REOPENED -> StatusRedBg
                        else -> RideBlueSoft
                    }

                    Surface(
                        onClick = { onOpenTicket(ticket.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        border = BorderStroke(
                            width = if (isSos) 1.5.dp else 1.dp,
                            color = if (isSos) StatusRed.copy(alpha = 0.55f) else RideBlueBorder
                        ),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ticket_card_${ticket.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${ticket.id} • ${ticket.orderId}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RideBluePrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (isSos) {
                                        StatusPillChip("SOS", Color.White, StatusRed, pulsing = true)
                                    }
                                    StatusPillChip(
                                        label = strings.ticketStatusLabel(ticket.status),
                                        fgColor = statusColor,
                                        bgColor = statusBg
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${ticket.requesterName} (${strings.userTypeLabel(ticket.requesterType)})",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkNavy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${strings.categoryLabel(ticket.category)} • ${ticket.dateLabel}, ${ticket.createdTime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBlue
                            )

                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (ticket.repeatComplaintCount > 1) {
                                    StatusPillChip(
                                        label = "⚠️ ${strings.repeatComplaint} (${ticket.repeatComplaintCount}x)",
                                        fgColor = StatusAmber,
                                        bgColor = StatusAmberBg
                                    )
                                } else {
                                    Spacer(Modifier.width(1.dp))
                                }

                                if (ticket.status == TicketStatus.RESOLVED) {
                                    OutlinedButton(
                                        onClick = { onReopenTicket(ticket.id) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("reopen_${ticket.id}")
                                    ) {
                                        Icon(Icons.Rounded.Refresh, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(strings.reopenTicket, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Queue & Missed/Dropped Calls Screen with live wait-time timers, auto-reassign countdown,
 * and one-tap Callback.
 */
@Composable
fun QueueAndMissedScreen(
    queue: List<QueueItem>,
    missedCalls: List<MissedCallItem>,
    autoAssignEnabled: Boolean,
    onAcceptFromQueue: (QueueItem) -> Unit,
    onCallbackMissed: (MissedCallItem) -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }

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
                    Text(strings.queueAndMissedTitle, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = if (autoAssignEnabled) "Auto-Assign & Reassign: ON" else "Auto-Assign: OFF",
                        style = MaterialTheme.typography.bodySmall,
                        color = RideBlueSoft
                    )
                }
                StatusPillChip(
                    label = "${queue.size} Q • ${missedCalls.size} Missed",
                    fgColor = RideBlueDeep,
                    bgColor = Color.White
                )
            }
            Spacer(Modifier.height(10.dp))
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White.copy(alpha = 0.16f),
                contentColor = Color.White,
                divider = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("${strings.liveQueueTab} (${queue.size})", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_live_queue")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("${strings.missedCallsTab} (${missedCalls.size})", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_missed_calls")
                )
            }
        }

        if (selectedTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(queue, key = { _, q -> q.id }) { idx, item ->
                    StaggeredAnimatedItem(index = idx) {
                        val isOver2Min = item.waitSeconds >= 120
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isOver2Min) StatusRedBg else PureWhite,
                            border = BorderStroke(1.2.dp, if (isOver2Min) StatusRed else RideBlueBorder),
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
                                        Text(
                                            text = "${item.requesterName} (${strings.userTypeLabel(item.requesterType)})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkNavy
                                        )
                                        Text(
                                            text = "${item.ticketId} • ${strings.categoryLabel(item.category)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateBlue
                                        )
                                    }
                                    StatusPillChip(
                                        label = "${strings.waitTime}: ${formatDuration(item.waitSeconds)}",
                                        fgColor = if (isOver2Min) Color.White else RideBluePrimary,
                                        bgColor = if (isOver2Min) StatusRed else RideBlueSoft,
                                        pulsing = isOver2Min
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text(
                                            text = "Assigned: ${item.assignedAgentName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkNavy,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${strings.autoReassignIn} ${item.autoReassignInSeconds}s",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RideBluePrimary
                                        )
                                    }
                                    BouncePrimaryButton(
                                        text = strings.takeFromQueue,
                                        icon = Icons.Rounded.Call,
                                        onClick = { onAcceptFromQueue(item) },
                                        tag = "queue_accept_${item.id}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(missedCalls, key = { _, m -> m.id }) { idx, missed ->
                    StaggeredAnimatedItem(index = idx) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, StatusRed.copy(alpha = 0.35f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Surface(shape = CircleShape, color = StatusRedBg, modifier = Modifier.size(44.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.PhoneMissed, null, tint = StatusRed)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(missed.callerName, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                                    Text(
                                        text = "${strings.userTypeLabel(missed.callerType)} • ${missed.maskedPhone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateBlue
                                    )
                                    Text(
                                        text = "${missed.orderId} • ${missed.reason} • ${missed.timeAgo}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = StatusRed
                                    )
                                }
                                BouncePrimaryButton(
                                    text = strings.callbackNow,
                                    icon = Icons.Rounded.Call,
                                    containerColor = StatusGreen,
                                    onClick = { onCallbackMissed(missed) },
                                    tag = "missed_callback_${missed.id}"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
