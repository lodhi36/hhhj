package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*
import com.example.viewmodel.SupportUiState

@Composable
fun HomeDashboardScreen(
    uiState: SupportUiState,
    onStatusChange: (AgentStatus) -> Unit,
    onToggleLanguage: () -> Unit,
    onStartDemo: () -> Unit,
    onFireRandomRequest: () -> Unit,
    onFireSosRequest: () -> Unit,
    onOpenTicket: (String) -> Unit,
    onOpenSupplierDesk: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenRatings: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalStrings.current
    val agent = uiState.currentAgent
    val haptic = LocalHapticFeedback.current
    val openTickets = remember(uiState.data.tickets) {
        uiState.data.tickets.filter { it.status == TicketStatus.OPEN || it.status == TicketStatus.IN_PROGRESS }
            .sortedBy { it.priority.ordinal }
            .take(6)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Blue Gradient Top Header + Animated Online/Break/Offline Toggle
        item {
            RideHubGradientHeader {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.welcomeAgent} ${agent.name}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${agent.id} • ${agent.role.name.replace("_", " ")} • ${agent.shift}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RideBlueSoft
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LanguageTogglePill(
                            currentLanguage = uiState.settings.language,
                            onToggle = onToggleLanguage,
                            lightOnBlue = true
                        )
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationsCount > 0) {
                                    Badge(containerColor = StatusRed) {
                                        Text("${uiState.unreadNotificationsCount}", color = Color.White)
                                    }
                                }
                            }
                        ) {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .testTag("notifications_bell_btn")
                            ) {
                                Icon(Icons.Rounded.Notifications, contentDescription = strings.notifications, tint = Color.White)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Animated Online / Break / Offline Segmented Status Toggle
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            Triple(AgentStatus.ONLINE, strings.statusOnline, StatusGreen),
                            Triple(AgentStatus.BREAK, strings.statusBreak, StatusAmber),
                            Triple(AgentStatus.OFFLINE, strings.statusOffline, StatusGrey)
                        ).forEach { (status, label, dotColor) ->
                            val selected = agent.status == status
                            val bg by animateColorAsState(
                                targetValue = if (selected) Color.White else Color.Transparent,
                                label = "status_bg"
                            )
                            val txt by animateColorAsState(
                                targetValue = if (selected) RideBlueDeep else Color.White,
                                label = "status_txt"
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onStatusChange(status)
                                    }
                                    .padding(vertical = 10.dp)
                                    .testTag("agent_status_${status.name.lowercase()}")
                            ) {
                                if (selected && status == AgentStatus.ONLINE) {
                                    PulsingLiveDot(color = dotColor, size = 7.dp)
                                    Spacer(Modifier.width(4.dp))
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) dotColor else dotColor.copy(alpha = 0.8f))
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = txt
                                )
                            }
                        }
                    }
                }
            }
        }

        // Over 2-min Pending Alert Banner (if active)
        if (uiState.hasPendingOverTwoMinutes) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = StatusRedBg,
                    border = BorderStroke(1.dp, StatusRed.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        PulsingLiveDot(color = StatusRed, size = 9.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = strings.pendingOver2MinAlert,
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusRed,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Earnings Live Counter + KPI Metrics Card
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(RideBluePrimary, RideBlueVibrant)))
                            .padding(18.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = strings.earningsTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RideBlueSoft
                                )
                                Spacer(Modifier.height(4.dp))
                                AnimatedRupeeCounter(
                                    amount = agent.earningsToday,
                                    color = Color.White,
                                    fontSizeSp = 34,
                                    modifier = Modifier.testTag("earnings_live_counter")
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "${strings.perTaskRate} • ${agent.resolvedToday} हल",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, null, tint = Color(0xFFFFD54F), modifier = Modifier.size(24.dp))
                                    Text(
                                        text = "${agent.rating}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(strings.myRating, style = MaterialTheme.typography.labelSmall, color = RideBlueSoft)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // 3 KPI Tiles
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DashboardKpiCard(
                        title = strings.todaysTasks,
                        value = agent.resolvedToday,
                        suffix = "",
                        icon = Icons.Rounded.TaskAlt,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardKpiCard(
                        title = strings.pendingRequests,
                        value = uiState.data.queue.size,
                        suffix = "",
                        icon = Icons.Rounded.PendingActions,
                        highlightRed = uiState.data.queue.isNotEmpty(),
                        modifier = Modifier.weight(1f)
                    )
                    DashboardKpiCard(
                        title = strings.avgCallTime,
                        value = agent.avgCallSeconds,
                        suffix = "s",
                        icon = Icons.Rounded.Timer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // DEMO MODE LAUNCHER DECK
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(1.5.dp, RideBlueVibrant.copy(alpha = 0.45f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RideBlueSoft,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.PlayCircle, null, tint = RideBluePrimary, modifier = Modifier.size(24.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DEMO MODE",
                                style = MaterialTheme.typography.labelSmall,
                                color = RideBluePrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = strings.startDemoSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBlue
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    BouncePrimaryButton(
                        text = strings.startDemoBtn,
                        icon = Icons.Rounded.RocketLaunch,
                        onClick = onStartDemo,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "start_demo_button"
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        BounceOutlinedButton(
                            text = strings.fireRandomReqBtn,
                            icon = Icons.Rounded.RingVolume,
                            onClick = onFireRandomRequest,
                            modifier = Modifier.weight(1f),
                            tag = "fire_random_request_btn"
                        )
                        BouncePrimaryButton(
                            text = strings.fireSosBtn,
                            icon = Icons.Rounded.WarningAmber,
                            containerColor = StatusRed,
                            onClick = onFireSosRequest,
                            modifier = Modifier.weight(1f),
                            tag = "fire_sos_request_btn"
                        )
                    }
                }
            }
        }

        // Quick Tools Row
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = strings.quickActions,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkNavy
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuickToolTile(
                        title = strings.supplierDesk,
                        badge = "${uiState.data.suppliers.size}",
                        icon = Icons.Rounded.Storefront,
                        onClick = onOpenSupplierDesk,
                        modifier = Modifier.weight(1f),
                        tag = "quick_supplier_desk"
                    )
                    QuickToolTile(
                        title = strings.myRatings,
                        badge = "${uiState.data.ratings.size}",
                        icon = Icons.Rounded.Reviews,
                        onClick = onOpenRatings,
                        modifier = Modifier.weight(1f),
                        tag = "quick_ratings"
                    )
                    QuickToolTile(
                        title = strings.settings,
                        badge = null,
                        icon = Icons.Rounded.Settings,
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f),
                        tag = "quick_settings"
                    )
                }
            }
        }

        // Active / SOS Priority Requests List
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (uiState.settings.language == AppLanguage.HINDI) "सक्रिय और SOS अनुरोध" else "Active & SOS Requests",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkNavy
                )
                StatusPillChip(
                    label = "${openTickets.size} Live",
                    fgColor = RideBluePrimary,
                    bgColor = RideBlueSoft,
                    pulsing = true
                )
            }
        }

        itemsIndexed(openTickets, key = { _, t -> t.id }) { index, ticket ->
            StaggeredAnimatedItem(index = index) {
                val isSos = ticket.priority == Priority.SOS
                Surface(
                    onClick = { onOpenTicket(ticket.id) },
                    shape = RoundedCornerShape(18.dp),
                    color = if (isSos) StatusRedBg else PureWhite,
                    border = BorderStroke(
                        width = if (isSos) 1.5.dp else 1.dp,
                        color = if (isSos) StatusRed.copy(alpha = 0.55f) else RideBlueBorder
                    ),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                        .testTag("home_ticket_${ticket.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isSos) StatusRed else RideBlueSoft,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (ticket.requesterType) {
                                        UserType.RIDER -> Icons.Rounded.TwoWheeler
                                        UserType.CUSTOMER -> Icons.Rounded.Person
                                        UserType.SUPPLIER -> Icons.Rounded.Storefront
                                    },
                                    contentDescription = null,
                                    tint = if (isSos) Color.White else RideBluePrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = ticket.requesterName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkNavy,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(6.dp))
                                StatusPillChip(
                                    label = strings.priorityLabel(ticket.priority),
                                    fgColor = if (isSos) Color.White else RideBluePrimary,
                                    bgColor = if (isSos) StatusRed else RideBlueMist,
                                    pulsing = isSos
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "${ticket.orderId} • ${strings.categoryLabel(ticket.category)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = RideBluePrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    title: String,
    value: Int,
    suffix: String,
    icon: ImageVector,
    highlightRed: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, if (highlightRed) StatusRed.copy(alpha = 0.35f) else RideBlueBorder),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (highlightRed) StatusRed else RideBluePrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(6.dp))
            AnimatedIntCounter(
                value = value,
                suffix = suffix,
                color = if (highlightRed) StatusRed else InkNavy,
                fontSizeSp = 22
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = SlateBlue,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickToolTile(
    title: String,
    badge: String?,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, RideBlueBorder),
        shadowElevation = 2.dp,
        modifier = modifier.testTag(tag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Box {
                Surface(
                    shape = CircleShape,
                    color = RideBlueSoft,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = title, tint = RideBluePrimary, modifier = Modifier.size(22.dp))
                    }
                }
                if (badge != null) {
                    Surface(
                        shape = CircleShape,
                        color = RideBluePrimary,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = badge,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = InkNavy,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
