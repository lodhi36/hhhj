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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*
import com.example.viewmodel.SupportUiState

/**
 * In-app Support Chat screen with canned replies, dummy photo/doc attachments, and language tag.
 */
@Composable
fun SupportChatScreen(
    ticketId: String,
    uiState: SupportUiState,
    onBack: () -> Unit,
    onSendMessage: (String, ChatAttachment?) -> Unit,
    onFinishChatCheckRating: () -> Unit,
    onGenerateAiReply: (String) -> Unit
) {
    val strings = LocalStrings.current
    val ticket = uiState.data.tickets.find { it.id == ticketId } ?: uiState.data.tickets.first()
    var inputText by remember { mutableStateOf("") }

    val cannedReplies = remember(uiState.settings.language) {
        if (uiState.settings.language == AppLanguage.HINDI) {
            listOf(
                "कृपया 2 मिनट प्रतीक्षा करें, मैं कस्टमर से बात कर रही हूँ।",
                "पार्सल सिक्योरिटी गार्ड के पास रख दें और फ़ोटो अपलोड करें।",
                "पता अपडेट कर दिया गया है, कृपया नया पिन देखें।",
                "सप्लायर से बात हो गई है, ऑर्डर 5 मिनट में तैयार होगा।"
            )
        } else {
            listOf(
                "Please wait 2 mins, I am connecting with the customer.",
                "Please leave the parcel with security guard & upload photo.",
                "Address has been updated, please check the new pin.",
                "Confirmed with supplier, order will be ready in 5 mins."
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite)
            .imePadding()
    ) {
        RideHubGradientHeader {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${ticket.requesterName} (${strings.userTypeLabel(ticket.requesterType)})",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${ticket.id} • ${ticket.orderId} • ${if (uiState.settings.language == AppLanguage.HINDI) "भाषा: हिंदी (HI)" else "Lang: English (EN)"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RideBlueSoft
                    )
                }
                Surface(
                    onClick = onFinishChatCheckRating,
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag("chat_finish_rate_btn")
                ) {
                    Text(
                        text = if (uiState.settings.language == AppLanguage.HINDI) "चैट समाप्त" else "End Chat",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(ticket.chatHistory, key = { _, m -> m.id }) { idx, msg ->
                StaggeredAnimatedItem(index = idx) {
                    Row(
                        horizontalArrangement = if (msg.isFromAgent) Arrangement.End else Arrangement.Start,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (msg.isFromAgent) 18.dp else 4.dp,
                                bottomEnd = if (msg.isFromAgent) 4.dp else 18.dp
                            ),
                            color = if (msg.isFromAgent) RideBluePrimary else PureWhite,
                            border = if (msg.isFromAgent) null else BorderStroke(1.dp, RideBlueBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "${msg.senderName} • ${msg.senderRole}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (msg.isFromAgent) RideBlueSoft else RideBluePrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = if (msg.isFromAgent) Color.White.copy(alpha = 0.2f) else RideBlueMist
                                    ) {
                                        Text(
                                            text = msg.languageTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (msg.isFromAgent) Color.White else RideBlueDeep,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                if (msg.attachment != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (msg.isFromAgent) Color.White.copy(alpha = 0.16f) else RideBlueMist,
                                        modifier = Modifier.padding(bottom = 6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (msg.attachment.type == "PHOTO") Icons.Rounded.Image else Icons.Rounded.Description,
                                                contentDescription = null,
                                                tint = if (msg.isFromAgent) Color.White else RideBluePrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = msg.attachment.fileName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (msg.isFromAgent) Color.White else InkNavy
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isFromAgent) Color.White else InkNavy
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = msg.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.isFromAgent) RideBlueSoft else MutedBlueGrey,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Canned Replies Strip
        Surface(
            color = PureWhite,
            border = BorderStroke(1.dp, RideBlueBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SuggestionChip(
                        onClick = { onGenerateAiReply("Order ID ${ticket.orderId}, category: ${ticket.category}. Suggest resolution.") },
                        icon = { Icon(Icons.Rounded.AutoAwesome, null, tint = RideBluePrimary, modifier = Modifier.size(16.dp)) },
                        label = { Text(if (uiState.settings.language == AppLanguage.HINDI) "🤖 AI स्मार्ट सुझाव" else "🤖 AI Smart Assist", fontWeight = FontWeight.Bold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = RideBlueSoft,
                            labelColor = RideBlueDeep
                        ),
                        modifier = Modifier.testTag("ai_smart_assist_chip")
                    )
                    if (uiState.isAiLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(strings.cannedReplies, style = MaterialTheme.typography.labelSmall, color = RideBluePrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    cannedReplies.forEachIndexed { i, reply ->
                        SuggestionChip(
                            onClick = { onSendMessage(reply, null) },
                            label = { Text(reply, maxLines = 1) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = RideBlueMist,
                                labelColor = RideBlueDeep
                            ),
                            modifier = Modifier.testTag("canned_reply_$i")
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Attachment + Input Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = {
                            onSendMessage(
                                "डिलीवरी प्रूफ़ फ़ोटो भेजी गई",
                                ChatAttachment("parcel_gate_proof.jpg", "PHOTO")
                            )
                        },
                        modifier = Modifier.testTag("chat_attach_photo")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, strings.attachPhoto, tint = RideBluePrimary)
                    }
                    IconButton(
                        onClick = {
                            onSendMessage(
                                "ऑर्डर इनवॉइस दस्तावेज़ संलग्न",
                                ChatAttachment("invoice_${ticket.orderId}.pdf", "DOC")
                            )
                        },
                        modifier = Modifier.testTag("chat_attach_doc")
                    ) {
                        Icon(Icons.Rounded.AttachFile, strings.attachDoc, tint = RideBluePrimary)
                    }
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text(strings.typeMessageHint, style = MaterialTheme.typography.bodySmall) },
                        singleLine = true,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_message_input")
                    )
                    FilledIconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText.trim(), null)
                                inputText = ""
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = RideBluePrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chat_send_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, "Send")
                    }
                }
            }
        }
    }
}

/**
 * Supplier Support Desk Screen: shows supplier stock/payment/order-prep-delay issues,
 * shop/warehouse location, interactive prep status chips, and Call/Chat actions.
 */
@Composable
fun SupplierDeskScreen(
    suppliers: List<Supplier>,
    onBack: () -> Unit,
    onUpdatePrepStatus: (String, PrepStatus) -> Unit,
    onCallSupplier: (Supplier) -> Unit,
    onChatSupplier: (Supplier) -> Unit
) {
    val strings = LocalStrings.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite)
    ) {
        RideHubGradientHeader {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("supplier_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Column {
                    Text(strings.supplierDesk, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = "${suppliers.size} ${strings.userTypeLabel(UserType.SUPPLIER)} • स्टॉक, पेमेंट और तैयारी स्टेटस",
                        style = MaterialTheme.typography.bodySmall,
                        color = RideBlueSoft
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(suppliers, key = { _, s -> s.id }) { idx, sup ->
                StaggeredAnimatedItem(index = idx) {
                    val prepColor = when (sup.prepStatus) {
                        PrepStatus.DELAYED -> StatusRed
                        PrepStatus.READY -> StatusGreen
                        PrepStatus.PREPARING -> RideBluePrimary
                        PrepStatus.PENDING -> StatusAmber
                    }
                    val prepBg = when (sup.prepStatus) {
                        PrepStatus.DELAYED -> StatusRedBg
                        PrepStatus.READY -> StatusGreenBg
                        PrepStatus.PREPARING -> RideBlueSoft
                        PrepStatus.PENDING -> StatusAmberBg
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = BorderStroke(1.dp, RideBlueBorder),
                        shadowElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(sup.shopName, style = MaterialTheme.typography.titleMedium, color = InkNavy)
                                    Text("${sup.id} • ${sup.ownerName} • ${sup.maskedPhone}", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                                }
                                StatusPillChip(
                                    label = strings.prepStatusLabel(sup.prepStatus),
                                    fgColor = prepColor,
                                    bgColor = prepBg,
                                    pulsing = sup.prepStatus == PrepStatus.DELAYED
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("🏭 ${sup.warehouseAddress} • Pending: ${sup.pendingOrdersCount}", style = MaterialTheme.typography.bodySmall, color = SlateBlue)
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RideBlueMist,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "⚠️ ${sup.currentIssue}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkNavy,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            // Prep Status Quick Update Chips
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.horizontalScroll(rememberScrollState())
                            ) {
                                PrepStatus.entries.forEach { st ->
                                    FilterChip(
                                        selected = sup.prepStatus == st,
                                        onClick = { onUpdatePrepStatus(sup.id, st) },
                                        label = { Text(strings.prepStatusLabel(st), style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                BouncePrimaryButton(
                                    text = "Call",
                                    icon = Icons.Rounded.Call,
                                    onClick = { onCallSupplier(sup) },
                                    modifier = Modifier.weight(1f)
                                )
                                BounceOutlinedButton(
                                    text = strings.openChat,
                                    icon = Icons.Rounded.Chat,
                                    onClick = { onChatSupplier(sup) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
