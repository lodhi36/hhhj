package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.example.viewmodel.SupportUiState

/**
 * Full-screen animated call-style incoming alert (FCM High-Priority + Foreground Service simulation).
 * SOS requests show on top in bold red with faster pulsing rings.
 */
@Composable
fun IncomingRequestFullScreenOverlay(
    request: IncomingRequest,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val strings = LocalStrings.current
    val haptic = LocalHapticFeedback.current
    val isSos = request.priority == Priority.SOS

    val infinite = rememberInfiniteTransition(label = "incoming_rings")
    val ring1 by infinite.animateFloat(
        initialValue = 0.85f, targetValue = 1.75f,
        animationSpec = infiniteRepeatable(tween(if (isSos) 900 else 1300), RepeatMode.Restart),
        label = "ring1"
    )
    val ring1Alpha by infinite.animateFloat(
        initialValue = 0.5f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(if (isSos) 900 else 1300), RepeatMode.Restart),
        label = "ring1Alpha"
    )
    val acceptPulse by infinite.animateFloat(
        initialValue = 1f, targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "acceptPulse"
    )

    val bgGradient = if (isSos) {
        Brush.verticalGradient(listOf(Color(0xFFB71C1C), Color(0xFFD32F2F), Color(0xFF880E4F)))
    } else {
        Brush.verticalGradient(listOf(RideBlueDeep, RideBluePrimary, RideBlueVibrant))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .safeDrawingPadding()
            .padding(24.dp)
            .testTag("incoming_request_overlay")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Priority + FCM Notice
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        PulsingLiveDot(color = if (isSos) Color.Yellow else Color.White, size = 7.dp)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isSos) strings.sosEmergencyBanner else strings.incomingSupportCall,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.fcmHighPriorityHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            // Center Caller Avatar + Concentric Pulse Rings
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(164.dp)) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .scale(ring1)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = ring1Alpha))
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 14.dp,
                        modifier = Modifier.size(106.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (request.requesterType) {
                                    UserType.RIDER -> Icons.Rounded.TwoWheeler
                                    UserType.CUSTOMER -> Icons.Rounded.Person
                                    UserType.SUPPLIER -> Icons.Rounded.Storefront
                                },
                                contentDescription = null,
                                tint = if (isSos) StatusRed else RideBluePrimary,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                Surface(
                    shape = CircleShape,
                    color = Color.White
                ) {
                    Text(
                        text = "${strings.userTypeLabel(request.requesterType)} • ${strings.priorityLabel(request.priority)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSos) StatusRed else RideBluePrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = request.requesterName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${request.orderId} • ${strings.categoryLabel(request.category)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = request.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Auto-reassign countdown bar
                Text(
                    text = "${strings.autoReassignIn} ${request.secondsRemainingForAutoReassign}s",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (request.secondsRemainingForAutoReassign / 15f).coerceIn(0f, 1f) },
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(6.dp)
                        .clip(CircleShape)
                )
            }

            // Bottom Reject / Accept Animated Buttons
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReject()
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(72.dp)
                            .testTag("incoming_reject_btn")
                    ) {
                        Icon(Icons.Rounded.CallEnd, strings.rejectCall, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.rejectCall, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FilledIconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onAccept()
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = StatusGreen,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(80.dp)
                            .scale(acceptPulse)
                            .testTag("incoming_accept_btn")
                    ) {
                        Icon(Icons.Rounded.Call, strings.acceptCall, modifier = Modifier.size(38.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.acceptCall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

/**
 * Request Detail Screen shown after accepting a support request or tapping any ticket.
 */
@Composable
fun RequestDetailScreen(
    ticketId: String,
    uiState: SupportUiState,
    onBack: () -> Unit,
    onCallCustomerDirect: (String, String) -> Unit,
    onStartThreeWayConference: () -> Unit,
    onSendSmsPush: (String) -> Unit,
    onOrderAction: (newStatus: String, instruction: String?, label: String) -> Unit,
    onOpenSupportChat: () -> Unit,
    onOpenAfterCallResolve: () -> Unit
) {
    val strings = LocalStrings.current
    val ticket = uiState.data.tickets.find { it.id == ticketId } ?: uiState.data.tickets.first()
    val rider = uiState.data.riders.find { it.id == ticket.riderId } ?: uiState.data.riders.first()
    val customer = uiState.data.customers.find { it.id == ticket.customerId } ?: uiState.data.customers.first()
    val supplier = ticket.supplierId?.let { id -> uiState.data.suppliers.find { it.id == id } }

    var showSmsDialog by remember { mutableStateOf(false) }
    var showAddressDialog by remember { mutableStateOf(false) }
    var showParcelDialog by remember { mutableStateOf(false) }
    var dialogText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite)
    ) {
        RideHubGradientHeader {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${ticket.id} • ${ticket.orderId}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "${strings.userTypeLabel(ticket.requesterType)} • ${strings.categoryLabel(ticket.category)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RideBlueSoft
                    )
                }
                StatusPillChip(
                    label = ticket.orderStatus,
                    fgColor = RideBlueDeep,
                    bgColor = Color.White
                )
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Guided Demo Prompt Banner if in Demo Mode
            if (uiState.demoStage == DemoStage.REQUEST_DETAIL) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RideBlueSoft,
                    border = BorderStroke(1.5.dp, RideBluePrimary)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = RideBluePrimary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uiState.settings.language == AppLanguage.HINDI)
                                "डेमो स्टेप: नीचे '3-वे कॉन्फ़्रेंस कॉल' बटन दबाएं!"
                            else
                                "Demo Step: Tap '3-Way Conference' below to connect Rider + Customer!",
                            style = MaterialTheme.typography.labelMedium,
                            color = RideBlueDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Masked Rider + Customer Cards
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ParticipantInfoCard(
                    title = strings.riderDetails,
                    name = rider.name,
                    subtitle = "${rider.id} • ${rider.maskedPhone}",
                    extra = "📍 ${rider.areaName}",
                    icon = Icons.Rounded.TwoWheeler,
                    modifier = Modifier.weight(1f)
                )
                ParticipantInfoCard(
                    title = strings.customerDetails,
                    name = customer.name,
                    subtitle = "${customer.id} • ${customer.maskedPhone}",
                    extra = "🏠 ${customer.address}",
                    icon = Icons.Rounded.Person,
                    modifier = Modifier.weight(1f)
                )
            }

            // Supplier Card if Supplier Ticket
            if (supplier != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PureWhite,
                    border = BorderStroke(1.dp, RideBlueBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(strings.supplierDetails, style = MaterialTheme.typography.titleSmall, color = RideBluePrimary)
                            StatusPillChip(
                                label = strings.prepStatusLabel(supplier.prepStatus),
                                fgColor = if (supplier.prepStatus == PrepStatus.DELAYED) StatusRed else StatusGreen,
                                bgColor = if (supplier.prepStatus == PrepStatus.DELAYED) StatusRedBg else StatusGreenBg
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${supplier.shopName} (${supplier.ownerName})", style = MaterialTheme.typography.titleMedium, color = InkNavy)
                        Text("📦 ${supplier.warehouseAddress} • ${supplier.maskedPhone}", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                        Text("⚠️ ${supplier.currentIssue}", style = MaterialTheme.typography.bodySmall, color = StatusRed, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Dual-Pin Mini Live Map (Rider + Customer Route)
            Surface(
                shape = RoundedCornerShape(20.dp),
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
                        Text(strings.liveLocations, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                        Text("Ola Maps Mini View • 1.2 km", style = MaterialTheme.typography.labelSmall, color = RideBluePrimary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFE8F2FC))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Subtle road grid
                            drawLine(Color.White, Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 8.dp.toPx())
                            drawLine(Color.White, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), 8.dp.toPx())

                            val rPos = Offset(size.width * 0.24f, size.height * 0.62f)
                            val cPos = Offset(size.width * 0.76f, size.height * 0.34f)
                            // Dashed Route between Rider and Customer
                            drawLine(
                                color = RideBluePrimary,
                                start = rPos,
                                end = cPos,
                                strokeWidth = 3.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                            )
                            drawCircle(StatusRed, radius = 12.dp.toPx(), center = rPos)
                            drawCircle(Color.White, radius = 5.dp.toPx(), center = rPos)
                            drawCircle(RideBluePrimary, radius = 12.dp.toPx(), center = cPos)
                            drawCircle(Color.White, radius = 5.dp.toPx(), center = cPos)
                        }
                        Surface(
                            shape = CircleShape,
                            color = PureWhite,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp)
                        ) {
                            Text("🛵 ${rider.name}", fontSize = 11.sp, color = StatusRed, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                        Surface(
                            shape = CircleShape,
                            color = PureWhite,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                        ) {
                            Text("📍 ${customer.name}", fontSize = 11.sp, color = RideBluePrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                    }
                }
            }

            // Agent Voice & Messaging Actions
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, RideBlueBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.agentActionsTitle, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                    BouncePrimaryButton(
                        text = strings.start3WayConf,
                        icon = Icons.Rounded.Groups,
                        onClick = onStartThreeWayConference,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "detail_3way_conference_btn"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        BounceOutlinedButton(
                            text = strings.callCustomerDirect,
                            icon = Icons.Rounded.PhoneForwarded,
                            onClick = { onCallCustomerDirect(customer.name, "Customer") },
                            modifier = Modifier.weight(1f),
                            tag = "detail_call_customer_btn"
                        )
                        BounceOutlinedButton(
                            text = strings.sendSmsPush,
                            icon = Icons.Rounded.Sms,
                            onClick = {
                                dialogText = "आपका RideHub ऑर्डर गेट पर है, कृपया कॉल उठाएं।"
                                showSmsDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            tag = "detail_send_sms_btn"
                        )
                    }
                    BounceOutlinedButton(
                        text = strings.openSupportChat,
                        icon = Icons.Rounded.ChatBubbleOutline,
                        onClick = onOpenSupportChat,
                        modifier = Modifier.fillMaxWidth(),
                        tag = "detail_open_chat_btn"
                    )
                }
            }

            // Rider Call History ("2 calls, not answered")
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, RideBlueBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text(strings.riderCallHistory, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                        StatusPillChip(
                            label = "${ticket.callHistory.count { !it.answered }} उत्तर नहीं",
                            fgColor = StatusRed,
                            bgColor = StatusRedBg
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    ticket.callHistory.forEach { call ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (call.answered) Icons.Rounded.CallMade else Icons.Rounded.PhoneMissed,
                                contentDescription = null,
                                tint = if (call.answered) StatusGreen else StatusRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${call.callerName} → ${call.calleeName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkNavy,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${call.timestamp} • ${call.durationLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (call.answered) StatusGreen else StatusRed
                            )
                        }
                    }
                }
            }

            // Rider-Customer Chat History Preview
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, RideBlueBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(strings.riderCustomerChat, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                    Spacer(Modifier.height(8.dp))
                    ticket.chatHistory.takeLast(4).forEach { msg ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (msg.isFromAgent) RideBlueSoft else RideBlueMist,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("${msg.senderName} (${msg.senderRole})", style = MaterialTheme.typography.labelSmall, color = RideBluePrimary, fontWeight = FontWeight.Bold)
                                    Text("${msg.timestamp} • ${msg.languageTag}", style = MaterialTheme.typography.labelSmall, color = MutedBlueGrey)
                                }
                                Text(msg.text, style = MaterialTheme.typography.bodySmall, color = InkNavy)
                            }
                        }
                    }
                }
            }

            // Rider Past Issues
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, RideBlueBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("${strings.riderPastIssues} (${rider.pastIssuesCount})", style = MaterialTheme.typography.titleSmall, color = InkNavy)
                    Spacer(Modifier.height(6.dp))
                    rider.pastIssuesSummary.forEach { issue ->
                        Text("• $issue", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                    }
                }
            }

            // Order Actions Grid
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, RideBlueBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.orderActionsTitle, style = MaterialTheme.typography.titleSmall, color = InkNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BounceOutlinedButton(
                            text = strings.retryDelivery,
                            icon = Icons.Rounded.Replay,
                            onClick = { onOrderAction("Retry Scheduled", null, strings.retryDelivery) },
                            modifier = Modifier.weight(1f)
                        )
                        BounceOutlinedButton(
                            text = strings.changeRider,
                            icon = Icons.Rounded.SwapHoriz,
                            onClick = { onOrderAction("Rider Changed (RDR-112)", null, strings.changeRider) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BounceOutlinedButton(
                            text = strings.correctAddress,
                            icon = Icons.Rounded.EditLocationAlt,
                            onClick = {
                                dialogText = customer.address
                                showAddressDialog = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                        BounceOutlinedButton(
                            text = strings.leaveParcelInstruction,
                            icon = Icons.Rounded.Inventory2,
                            onClick = {
                                dialogText = "सिक्योरिटी गार्ड के पास रख दें और फ़ोटो लें"
                                showParcelDialog = true
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BounceOutlinedButton(
                        text = strings.cancelOrder,
                        icon = Icons.Rounded.Cancel,
                        tint = StatusRed,
                        onClick = { onOrderAction("Cancelled by Support", null, strings.cancelOrder) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Mandatory After-Call Wrap Up Button
            BouncePrimaryButton(
                text = strings.completeAndResolve,
                icon = Icons.Rounded.CheckCircle,
                containerColor = StatusGreen,
                onClick = onOpenAfterCallResolve,
                modifier = Modifier.fillMaxWidth(),
                tag = "detail_resolve_ticket_btn"
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showSmsDialog) {
        ActionInputDialog(
            title = strings.sendSmsPush,
            value = dialogText,
            onValueChange = { dialogText = it },
            onDismiss = { showSmsDialog = false },
            onConfirm = {
                onSendSmsPush(dialogText)
                showSmsDialog = false
            }
        )
    }
    if (showAddressDialog) {
        ActionInputDialog(
            title = strings.correctAddress,
            value = dialogText,
            onValueChange = { dialogText = it },
            onDismiss = { showAddressDialog = false },
            onConfirm = {
                onOrderAction("Address Updated", dialogText, strings.correctAddress)
                showAddressDialog = false
            }
        )
    }
    if (showParcelDialog) {
        ActionInputDialog(
            title = strings.leaveParcelInstruction,
            value = dialogText,
            onValueChange = { dialogText = it },
            onDismiss = { showParcelDialog = false },
            onConfirm = {
                onOrderAction("Parcel Drop Instructed", dialogText, strings.leaveParcelInstruction)
                showParcelDialog = false
            }
        )
    }
}

@Composable
private fun ParticipantInfoCard(
    title: String,
    name: String,
    subtitle: String,
    extra: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, RideBlueBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = RideBluePrimary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(title, style = MaterialTheme.typography.labelSmall, color = RideBluePrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(4.dp))
            Text(name, style = MaterialTheme.typography.titleSmall, color = InkNavy)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SlateBlue)
            Spacer(Modifier.height(4.dp))
            Text(extra, style = MaterialTheme.typography.labelSmall, color = MutedBlueGrey, maxLines = 2)
        }
    }
}

@Composable
private fun ActionInputDialog(
    title: String,
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        title = { Text(title, color = InkNavy) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
        },
        confirmButton = {
            Button(onClick = onConfirm) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
