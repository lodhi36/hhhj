package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Rider
import com.example.data.model.RiderStatus
import com.example.ui.components.BounceOutlinedButton
import com.example.ui.components.BouncePrimaryButton
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.RideHubGradientHeader
import com.example.ui.components.StatusPillChip
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*

@Composable
fun LiveRiderMapScreen(
    riders: List<Rider>,
    onCallRider: (Rider) -> Unit,
    onChatWithRider: (Rider) -> Unit
) {
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf<RiderStatus?>(null) }
    var selectedRiderId by remember { mutableStateOf<String?>(riders.firstOrNull()?.id) }

    val filteredRiders = remember(riders, query, statusFilter) {
        riders.filter { r ->
            val matchesQuery = query.isBlank() ||
                r.name.contains(query, ignoreCase = true) ||
                r.id.contains(query, ignoreCase = true) ||
                r.phone.contains(query, ignoreCase = true) ||
                r.areaName.contains(query, ignoreCase = true)
            val matchesStatus = statusFilter == null || r.status == statusFilter
            matchesQuery && matchesStatus
        }
    }
    val selectedRider = remember(riders, selectedRiderId) {
        riders.find { it.id == selectedRiderId }
    }

    val onOrderCount = riders.count { it.status == RiderStatus.ON_ORDER }
    val freeCount = riders.count { it.status == RiderStatus.FREE }
    val staleCount = riders.count { it.status == RiderStatus.STALE }
    val onlineCount = onOrderCount + freeCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite)
    ) {
        // Blue Top Header + Search Bar + Summary Chips
        RideHubGradientHeader {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(strings.liveRiderMap, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(strings.olaMapPlaceholder, style = MaterialTheme.typography.bodySmall, color = RideBlueSoft)
                }
                StatusPillChip(
                    label = "LIVE GPS",
                    fgColor = StatusGreen,
                    bgColor = Color.White,
                    pulsing = true
                )
            }

            Spacer(Modifier.height(10.dp))

            // Top Search Bar (name / ID / phone)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.searchRiderHint, style = MaterialTheme.typography.bodyMedium, color = MutedBlueGrey) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = RideBluePrimary) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, "Clear", tint = SlateBlue)
                            }
                        }
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_search_input")
                )
            }

            Spacer(Modifier.height(10.dp))

            // Summary Chips Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                MapSummaryChip(
                    label = "${strings.totalRiders}: ${riders.size}",
                    dotColor = RideBluePrimary,
                    selected = statusFilter == null,
                    onClick = { statusFilter = null }
                )
                MapSummaryChip(
                    label = "${strings.onlineLabel}: $onlineCount",
                    dotColor = RideBlueVibrant,
                    selected = false,
                    onClick = { statusFilter = null }
                )
                MapSummaryChip(
                    label = "${strings.onOrderLabel}: $onOrderCount",
                    dotColor = StatusRed,
                    selected = statusFilter == RiderStatus.ON_ORDER,
                    onClick = { statusFilter = if (statusFilter == RiderStatus.ON_ORDER) null else RiderStatus.ON_ORDER }
                )
                MapSummaryChip(
                    label = "${strings.freeLabel}: $freeCount",
                    dotColor = StatusGreen,
                    selected = statusFilter == RiderStatus.FREE,
                    onClick = { statusFilter = if (statusFilter == RiderStatus.FREE) null else RiderStatus.FREE }
                )
                MapSummaryChip(
                    label = "${strings.staleLabel}: $staleCount",
                    dotColor = StatusGrey,
                    selected = statusFilter == RiderStatus.STALE,
                    onClick = { statusFilter = if (statusFilter == RiderStatus.STALE) null else RiderStatus.STALE }
                )
            }
        }

        // Interactive Mock Ola Map Area
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFEAF3FC))
        ) {
            val mapW = maxWidth
            val mapH = maxHeight

            // Vector City Grid Canvas (Blue & White clean map style)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Soft city blocks
                drawRoundRect(
                    color = Color(0xFFDCEBFA),
                    topLeft = Offset(w * 0.06f, h * 0.08f),
                    size = Size(w * 0.28f, h * 0.22f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = Color(0xFFDCEBFA),
                    topLeft = Offset(w * 0.42f, h * 0.14f),
                    size = Size(w * 0.35f, h * 0.24f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = Color(0xFFD7E9FA),
                    topLeft = Offset(w * 0.12f, h * 0.48f),
                    size = Size(w * 0.30f, h * 0.28f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    color = Color(0xFFDCEBFA),
                    topLeft = Offset(w * 0.56f, h * 0.54f),
                    size = Size(w * 0.32f, h * 0.26f),
                    cornerRadius = CornerRadius(24f, 24f)
                )

                // Horizontal & Vertical main arterial roads (pure crisp white)
                val roadColor = Color.White
                listOf(0.20f, 0.44f, 0.70f, 0.88f).forEach { yFrac ->
                    drawLine(
                        color = roadColor,
                        start = Offset(0f, h * yFrac),
                        end = Offset(w, h * yFrac),
                        strokeWidth = 10.dp.toPx()
                    )
                    drawLine(
                        color = RideBlueBorder,
                        start = Offset(0f, h * yFrac),
                        end = Offset(w, h * yFrac),
                        strokeWidth = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f))
                    )
                }
                listOf(0.18f, 0.48f, 0.76f).forEach { xFrac ->
                    drawLine(
                        color = roadColor,
                        start = Offset(w * xFrac, 0f),
                        end = Offset(w * xFrac, h),
                        strokeWidth = 10.dp.toPx()
                    )
                }
                // Express Ring Road Diagonal
                drawLine(
                    color = Color.White.copy(alpha = 0.92f),
                    start = Offset(0f, h * 0.85f),
                    end = Offset(w, h * 0.12f),
                    strokeWidth = 14.dp.toPx()
                )
                drawLine(
                    color = RideBlueOutline.copy(alpha = 0.65f),
                    start = Offset(0f, h * 0.85f),
                    end = Offset(w, h * 0.12f),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f))
                )
            }

            // Smoothly Animated Rider Bike Markers
            filteredRiders.forEach { rider ->
                val animX by animateFloatAsState(
                    targetValue = rider.location.x,
                    animationSpec = tween(durationMillis = 1900),
                    label = "rider_x_${rider.id}"
                )
                val animY by animateFloatAsState(
                    targetValue = rider.location.y,
                    animationSpec = tween(durationMillis = 1900),
                    label = "rider_y_${rider.id}"
                )
                val isSelected = rider.id == selectedRiderId
                val markerColor = when (rider.status) {
                    RiderStatus.ON_ORDER -> StatusRed
                    RiderStatus.FREE -> StatusGreen
                    RiderStatus.STALE -> StatusGrey
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(
                            x = (mapW * animX) - 22.dp,
                            y = (mapH * animY) - 22.dp
                        )
                        .size(48.dp)
                        .clickable { selectedRiderId = rider.id }
                        .testTag("map_marker_${rider.id}")
                ) {
                    if (isSelected || rider.status == RiderStatus.ON_ORDER) {
                        PulsingLiveDot(
                            color = markerColor,
                            size = if (isSelected) 22.dp else 14.dp
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = markerColor,
                        border = BorderStroke(
                            width = if (isSelected) 3.dp else 2.dp,
                            color = Color.White
                        ),
                        shadowElevation = if (isSelected) 10.dp else 4.dp,
                        modifier = Modifier.size(if (isSelected) 38.dp else 32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.TwoWheeler,
                                contentDescription = rider.name,
                                tint = Color.White,
                                modifier = Modifier.size(if (isSelected) 20.dp else 17.dp)
                            )
                        }
                    }
                }
            }

            // Legend Pill Top-End
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = PureWhite.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, RideBlueBorder),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    LegendDot(StatusRed, strings.onOrderLabel)
                    LegendDot(StatusGreen, strings.freeLabel)
                    LegendDot(StatusGrey, strings.staleLabel)
                }
            }

            // Selected Rider Bottom Floating Card
            androidx.compose.animation.AnimatedVisibility(
                visible = selectedRider != null,
                enter = slideInVertically(initialOffsetY = { it }, animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(14.dp)
            ) {
                selectedRider?.let { rider ->
                    val statusColor = when (rider.status) {
                        RiderStatus.ON_ORDER -> StatusRed
                        RiderStatus.FREE -> StatusGreen
                        RiderStatus.STALE -> StatusGrey
                    }
                    val statusBg = when (rider.status) {
                        RiderStatus.ON_ORDER -> StatusRedBg
                        RiderStatus.FREE -> StatusGreenBg
                        RiderStatus.STALE -> StatusGreyBg
                    }
                    val statusText = when (rider.status) {
                        RiderStatus.ON_ORDER -> strings.onOrderLabel
                        RiderStatus.FREE -> strings.freeLabel
                        RiderStatus.STALE -> strings.staleLabel
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, RideBlueBorder),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(22.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = statusBg,
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Rounded.TwoWheeler, null, tint = statusColor, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(rider.name, style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                            if (rider.isVerified) {
                                                Spacer(Modifier.width(5.dp))
                                                Icon(Icons.Rounded.Verified, "Verified", tint = RideBluePrimary, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(
                                            text = "${rider.id} • ${rider.maskedPhone} • ${rider.vehicleNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateBlue
                                        )
                                    }
                                }
                                IconButton(onClick = { selectedRiderId = null }) {
                                    Icon(Icons.Rounded.Close, "Close", tint = SlateBlue)
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatusPillChip(
                                    label = statusText,
                                    fgColor = statusColor,
                                    bgColor = statusBg,
                                    pulsing = rider.status != RiderStatus.STALE
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = RideBlueMist
                                ) {
                                    Text(
                                        text = rider.activeOrderId?.let { "${strings.activeOrder}: $it" } ?: strings.noActiveOrder,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RideBlueDeep,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "📍 ${rider.areaName} • GPS ${rider.lastPingSecondsAgo}s ago • ★ ${rider.rating}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateBlue
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BouncePrimaryButton(
                                    text = strings.callRider,
                                    icon = Icons.Rounded.Call,
                                    onClick = { onCallRider(rider) },
                                    modifier = Modifier.weight(1f),
                                    tag = "map_call_rider_btn"
                                )
                                BounceOutlinedButton(
                                    text = strings.openChat,
                                    icon = Icons.Rounded.Chat,
                                    onClick = { onChatWithRider(rider) },
                                    modifier = Modifier.weight(1f),
                                    tag = "map_chat_rider_btn"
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
private fun MapSummaryChip(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) Color.White else Color.White.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.35f))
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) RideBlueDeep else Color.White
            )
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 10.sp, color = InkNavy, fontWeight = FontWeight.Medium)
    }
}
