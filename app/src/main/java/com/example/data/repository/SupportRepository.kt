package com.example.data.repository

import com.example.data.model.*
import com.example.data.service.FakeOlaMapsProvider
import com.example.data.service.MapEngineProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SupportDataSnapshot(
    val riders: List<Rider>,
    val customers: List<Customer>,
    val suppliers: List<Supplier>,
    val agents: List<SupportAgent>,
    val tickets: List<SupportTicket>,
    val queue: List<QueueItem>,
    val missedCalls: List<MissedCallItem>,
    val recordings: List<CallRecordingItem>,
    val auditLogs: List<AuditLogEntry>,
    val ratings: List<RatingEntry>,
    val notifications: List<AppNotification>
)

/**
 * In-memory reactive repository preloaded with full dummy dataset.
 * Replace with Retrofit / Room / Socket.IO backed repository in production.
 */
class SupportRepository(
    private val mapEngine: MapEngineProvider = FakeOlaMapsProvider()
) {
    private val initialRiders = DummyDataFactory.createRiders()
    private val initialCustomers = DummyDataFactory.createCustomers()
    private val initialSuppliers = DummyDataFactory.createSuppliers()
    private val initialAgents = DummyDataFactory.createAgents()
    private val initialTickets = DummyDataFactory.createTickets(
        initialRiders, initialCustomers, initialSuppliers, initialAgents
    )

    private val _snapshot = MutableStateFlow(
        SupportDataSnapshot(
            riders = initialRiders,
            customers = initialCustomers,
            suppliers = initialSuppliers,
            agents = initialAgents,
            tickets = initialTickets,
            queue = DummyDataFactory.createQueueItems(initialTickets),
            missedCalls = DummyDataFactory.createMissedCalls(),
            recordings = DummyDataFactory.createCallRecordings(initialTickets),
            auditLogs = DummyDataFactory.createAuditLogs(),
            ratings = DummyDataFactory.createRatings(),
            notifications = DummyDataFactory.createNotifications()
        )
    )
    val snapshot: StateFlow<SupportDataSnapshot> = _snapshot.asStateFlow()

    private fun nowTime(): String =
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())

    private fun nowDateTime(): String =
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date())

    fun moveOnlineRidersSmoothly(tick: Int) {
        _snapshot.update { s ->
            s.copy(
                riders = s.riders.mapIndexed { index, rider ->
                    if (rider.status == RiderStatus.STALE) {
                        rider.copy(lastPingSecondsAgo = rider.lastPingSecondsAgo + 2)
                    } else {
                        rider.copy(
                            location = mapEngine.driftPosition(rider.location, tick + index),
                            lastPingSecondsAgo = 2 + (index % 5)
                        )
                    }
                }
            )
        }
    }

    fun tickQueueTimers(autoAssignEnabled: Boolean): String? {
        var reassignedMessage: String? = null
        _snapshot.update { s ->
            val onlineAgents = s.agents.filter { it.status == AgentStatus.ONLINE }
            val updatedQueue = s.queue.map { item ->
                val nextReassign = item.autoReassignInSeconds - 1
                if (autoAssignEnabled && nextReassign <= 0 && onlineAgents.isNotEmpty()) {
                    val nextAgent = onlineAgents.firstOrNull { it.name != item.assignedAgentName }
                        ?: onlineAgents.first()
                    reassignedMessage = "${item.ticketId} -> ${nextAgent.name}"
                    item.copy(
                        waitSeconds = item.waitSeconds + 1,
                        assignedAgentName = nextAgent.name,
                        autoReassignInSeconds = 15
                    )
                } else {
                    item.copy(
                        waitSeconds = item.waitSeconds + 1,
                        autoReassignInSeconds = if (nextReassign <= 0) 15 else nextReassign
                    )
                }
            }
            val logs = if (reassignedMessage != null) {
                listOf(
                    AuditLogEntry(
                        id = "AUD-${System.currentTimeMillis() % 100000}",
                        actorName = "ऑटो-असाइन इंजन",
                        action = "नो-रिस्पॉन्स पर ऑटो-रीअसाइन",
                        target = reassignedMessage!!,
                        timestamp = "आज, ${nowTime()}"
                    )
                ) + s.auditLogs
            } else s.auditLogs
            s.copy(queue = updatedQueue, auditLogs = logs)
        }
        return reassignedMessage
    }

    fun updateAgentStatus(agentId: String, status: AgentStatus) {
        _snapshot.update { s ->
            s.copy(
                agents = s.agents.map { if (it.id == agentId) it.copy(status = status) else it }
            )
        }
        logAudit(agentId, "एजेंट स्टेटस बदला", status.name)
    }

    fun createIncomingTicket(
        requesterType: UserType,
        priority: Priority,
        category: IssueCategory,
        isDemo: Boolean = false
    ): Pair<SupportTicket, IncomingRequest> {
        val s = _snapshot.value
        val rider = if (isDemo) s.riders.first() else s.riders.random()
        val customer = if (isDemo) s.customers.first() else s.customers.random()
        val supplier = s.suppliers.random()
        val newNum = 4001 + s.tickets.size
        val ticketId = "TKT-$newNum"
        val orderId = if (isDemo) "ORD-8801" else "ORD-${8850 + s.tickets.size}"

        val requesterId = when (requesterType) {
            UserType.RIDER -> rider.id
            UserType.CUSTOMER -> customer.id
            UserType.SUPPLIER -> supplier.id
        }
        val requesterName = when (requesterType) {
            UserType.RIDER -> rider.name
            UserType.CUSTOMER -> customer.name
            UserType.SUPPLIER -> supplier.shopName
        }

        val callLogs = listOf(
            CallLogEntry("cl_new_1", rider.name, customer.name, nowTime(), "00:00 (उत्तर नहीं)", false),
            CallLogEntry("cl_new_2", rider.name, customer.name, nowTime(), "00:00 (उत्तर नहीं)", false)
        )
        val chatLogs = listOf(
            ChatMessage("cm_new_1", rider.name, "Rider", "मैडम, मैं गेट पर हूँ, कृपया कॉल उठाएं।", nowTime(), "HI"),
            ChatMessage("cm_new_2", rider.name, "Rider", "2 बार कॉल किया, कोई उत्तर नहीं मिला। सपोर्ट जोड़ रहा हूँ।", nowTime(), "HI"),
            ChatMessage("cm_new_3", customer.name, "Customer", "माफ़ कीजिए फ़ोन साइलेंट था, अभी बात करती हूँ।", nowTime(), "HI")
        )

        val newTicket = SupportTicket(
            id = ticketId,
            orderId = orderId,
            orderStatus = if (requesterType == UserType.SUPPLIER) "Prep Delayed" else "Out for Delivery",
            requesterType = requesterType,
            requesterId = requesterId,
            requesterName = requesterName,
            priority = priority,
            status = TicketStatus.OPEN,
            category = category,
            dateLabel = "आज",
            createdTime = nowTime(),
            createdMillisAgo = 0L,
            riderId = rider.id,
            customerId = customer.id,
            supplierId = if (requesterType == UserType.SUPPLIER) supplier.id else null,
            assignedAgentId = "AGT-01",
            callHistory = callLogs,
            chatHistory = chatLogs,
            repeatComplaintCount = if (isDemo) 2 else 1
        )

        _snapshot.update { snap ->
            snap.copy(
                tickets = listOf(newTicket) + snap.tickets,
                riders = snap.riders.map {
                    if (it.id == rider.id) it.copy(interactedWithSupport = true) else it
                }
            )
        }

        val summary = when {
            priority == Priority.SOS -> "आपातकालीन SOS मदद चाहिए — तुरंत जुड़ें!"
            isDemo -> "राइडर ने 2 बार कॉल किया, कस्टमर ने नहीं उठाया"
            requesterType == UserType.SUPPLIER -> supplier.currentIssue
            else -> "डिलीवरी सहायता अनुरोध ($orderId)"
        }

        val request = IncomingRequest(
            id = "REQ-${System.currentTimeMillis() % 10000}",
            ticketId = ticketId,
            requesterType = requesterType,
            requesterName = requesterName,
            requesterId = requesterId,
            orderId = orderId,
            priority = priority,
            category = category,
            summary = summary,
            secondsRemainingForAutoReassign = 15,
            isDemoFlow = isDemo
        )
        return newTicket to request
    }

    fun acceptTicket(ticketId: String, agentId: String) {
        _snapshot.update { s ->
            val ticket = s.tickets.find { it.id == ticketId }
            s.copy(
                tickets = s.tickets.map {
                    if (it.id == ticketId) it.copy(status = TicketStatus.IN_PROGRESS, assignedAgentId = agentId) else it
                },
                queue = s.queue.filterNot { it.ticketId == ticketId },
                riders = s.riders.map { r ->
                    if (r.id == ticket?.riderId) r.copy(interactedWithSupport = true) else r
                },
                agents = s.agents.map { a ->
                    if (a.id == agentId) a.copy(callsTakenToday = a.callsTakenToday + 1) else a
                }
            )
        }
        logAudit("साक्षी वर्मा", "सपोर्ट कॉल स्वीकार की", ticketId)
    }

    fun rejectIncomingToQueue(request: IncomingRequest) {
        _snapshot.update { s ->
            val alreadyInQueue = s.queue.any { it.ticketId == request.ticketId }
            val nextQueue = if (alreadyInQueue) s.queue else listOf(
                QueueItem(
                    id = "Q-${System.currentTimeMillis() % 1000}",
                    ticketId = request.ticketId,
                    requesterType = request.requesterType,
                    requesterName = request.requesterName,
                    priority = request.priority,
                    category = request.category,
                    waitSeconds = 5,
                    assignedAgentName = "पूजा चौधरी",
                    autoReassignInSeconds = 12
                )
            ) + s.queue
            val nextMissed = listOf(
                MissedCallItem(
                    id = "MC-${System.currentTimeMillis() % 1000}",
                    callerName = request.requesterName,
                    callerType = request.requesterType,
                    maskedPhone = "+91 98*** **4100",
                    orderId = request.orderId,
                    timeAgo = "अभी",
                    reason = "अस्वीकार / टाइमआउट",
                    ticketId = request.ticketId
                )
            ) + s.missedCalls
            s.copy(queue = nextQueue, missedCalls = nextMissed)
        }
        logAudit("ऑटो-डिस्पैच", "कॉल कतार / मिस्ड सूची में भेजी", request.ticketId)
    }

    fun applyOrderAction(ticketId: String, newOrderStatus: String, instruction: String? = null, auditLabel: String) {
        _snapshot.update { s ->
            s.copy(
                tickets = s.tickets.map { t ->
                    if (t.id == ticketId) {
                        t.copy(
                            orderStatus = newOrderStatus,
                            deliveryInstruction = instruction ?: t.deliveryInstruction,
                            chatHistory = t.chatHistory + ChatMessage(
                                id = "sys_${System.currentTimeMillis()}",
                                senderName = "साक्षी वर्मा (Agent)",
                                senderRole = "Agent",
                                text = "एक्शन अपडेट: $auditLabel${if (instruction != null) " — $instruction" else ""}",
                                timestamp = nowTime(),
                                languageTag = "HI",
                                isFromAgent = true
                            )
                        )
                    } else t
                }
            )
        }
        logAudit("साक्षी वर्मा", auditLabel, ticketId)
    }

    fun sendChatMessage(ticketId: String, text: String, languageTag: String, attachment: ChatAttachment? = null) {
        val msg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            senderName = "साक्षी वर्मा (Agent)",
            senderRole = "Agent",
            text = text,
            timestamp = nowTime(),
            languageTag = languageTag,
            attachment = attachment,
            isFromAgent = true
        )
        _snapshot.update { s ->
            val ticket = s.tickets.find { it.id == ticketId }
            s.copy(
                tickets = s.tickets.map { t ->
                    if (t.id == ticketId) t.copy(chatHistory = t.chatHistory + msg) else t
                },
                riders = s.riders.map { r ->
                    if (r.id == ticket?.riderId) r.copy(interactedWithSupport = true) else r
                }
            )
        }
    }

    fun resolveTicket(
        ticketId: String,
        agentId: String,
        reason: ResolutionReason,
        note: String
    ) {
        _snapshot.update { s ->
            val target = s.tickets.find { it.id == ticketId }
            val updatedTickets = s.tickets.map { t ->
                if (t.id == ticketId) {
                    t.copy(
                        status = TicketStatus.RESOLVED,
                        resolutionReason = reason,
                        resolutionNote = note,
                        orderStatus = if (reason == ResolutionReason.ORDER_CANCELLED) "Cancelled" else "Resolved / Delivered"
                    )
                } else t
            }
            val updatedAgents = s.agents.map { a ->
                if (a.id == agentId) {
                    a.copy(
                        resolvedToday = a.resolvedToday + 1,
                        resolvedThisMonth = a.resolvedThisMonth + 1
                    )
                } else a
            }
            val newRec = if (target != null) {
                listOf(
                    CallRecordingItem(
                        id = "REC-${901 + s.recordings.size}",
                        ticketId = target.id,
                        orderId = target.orderId,
                        agentName = updatedAgents.find { it.id == agentId }?.name ?: "साक्षी वर्मा",
                        participantName = target.requesterName,
                        participantType = target.requesterType,
                        durationLabel = "01:42",
                        dateLabel = "आज, ${nowTime()}",
                        locationLabel = "नोएडा सेक्टर 18",
                        locationPoint = GeoPoint(0.46f, 0.44f),
                        chatSnippet = target.chatHistory.takeLast(3),
                        resolutionSummary = note
                    )
                ) + s.recordings
            } else s.recordings

            val notif = AppNotification(
                id = "N-${System.currentTimeMillis() % 10000}",
                titleHi = "टिकट $ticketId बंद • +₹0.40 जुड़े!",
                titleEn = "Ticket $ticketId Closed • +₹0.40 Earned!",
                bodyHi = "कारण: ${reason.name} — $note",
                bodyEn = "Reason: ${reason.name} — $note",
                timeLabel = "अभी"
            )
            s.copy(
                tickets = updatedTickets,
                agents = updatedAgents,
                recordings = newRec,
                notifications = listOf(notif) + s.notifications
            )
        }
        logAudit("साक्षी वर्मा", "टिकट हल किया (+₹0.40)", "$ticketId • ${reason.name}")
    }

    fun escalateTicket(ticketId: String, supervisorName: String, note: String) {
        _snapshot.update { s ->
            s.copy(
                tickets = s.tickets.map { t ->
                    if (t.id == ticketId) t.copy(
                        status = TicketStatus.ESCALATED,
                        escalatedTo = supervisorName,
                        resolutionNote = note
                    ) else t
                }
            )
        }
        logAudit("साक्षी वर्मा", "सुपरवाइजर को एस्केलेट किया", "$ticketId -> $supervisorName")
    }

    fun transferTicket(ticketId: String, targetAgentId: String, targetAgentName: String) {
        _snapshot.update { s ->
            s.copy(
                tickets = s.tickets.map { t ->
                    if (t.id == ticketId) t.copy(assignedAgentId = targetAgentId) else t
                }
            )
        }
        logAudit("साक्षी वर्मा", "टिकट ट्रांसफर किया", "$ticketId -> $targetAgentName")
    }

    fun reopenTicket(ticketId: String) {
        _snapshot.update { s ->
            s.copy(
                tickets = s.tickets.map { t ->
                    if (t.id == ticketId) t.copy(status = TicketStatus.REOPENED) else t
                }
            )
        }
        logAudit("साक्षी वर्मा", "टिकट फिर से खोला", ticketId)
    }

    fun updateSupplierPrepStatus(supplierId: String, newStatus: PrepStatus) {
        _snapshot.update { s ->
            s.copy(
                suppliers = s.suppliers.map { sup ->
                    if (sup.id == supplierId) sup.copy(prepStatus = newStatus) else sup
                }
            )
        }
        logAudit("साक्षी वर्मा", "सप्लायर तैयारी स्टेटस अपडेट", "$supplierId -> ${newStatus.name}")
    }

    fun addAgent(name: String, role: AgentRole, shift: String, languages: List<String>) {
        val newId = "AGT-0${_snapshot.value.agents.size + 1}"
        val agent = SupportAgent(
            id = newId,
            name = name,
            email = "${name.lowercase().replace(" ", ".")}@ridehub.in",
            role = role,
            status = AgentStatus.ONLINE,
            permissions = listOf("Voice", "Chat", "3-Way Conf"),
            shift = shift,
            attendance = "उपस्थित (${nowTime()})",
            languages = languages.ifEmpty { listOf("Hindi", "English") },
            callsTakenToday = 0,
            avgCallSeconds = 95,
            resolvedToday = 0,
            resolvedThisMonth = 0,
            rating = 5.0f
        )
        _snapshot.update { s -> s.copy(agents = s.agents + agent) }
        logAudit("अर्जुन मेहता (Admin)", "नया एजेंट जोड़ा", "$name ($newId)")
    }

    fun removeAgent(agentId: String) {
        val name = _snapshot.value.agents.find { it.id == agentId }?.name ?: agentId
        _snapshot.update { s -> s.copy(agents = s.agents.filterNot { it.id == agentId }) }
        logAudit("अर्जुन मेहता (Admin)", "एजेंट हटाया", "$name ($agentId)")
    }

    fun verifyRider(riderId: String, adminName: String) {
        val stamp = nowDateTime()
        _snapshot.update { s ->
            s.copy(
                riders = s.riders.map { r ->
                    if (r.id == riderId) r.copy(
                        isVerified = true,
                        verifiedByAdmin = adminName,
                        verifiedAt = stamp
                    ) else r
                }
            )
        }
        logAudit(adminName, "राइडर मिलकर सत्यापित किया", "$riderId • $stamp")
    }

    fun submitRating(raterName: String, raterType: UserType, agentId: String, ticketId: String, stars: Int, comment: String) {
        _snapshot.update { s ->
            val agent = s.agents.find { it.id == agentId }
            val entry = RatingEntry(
                id = "RAT-${System.currentTimeMillis() % 10000}",
                raterName = raterName,
                raterType = raterType,
                agentName = agent?.name ?: "साक्षी वर्मा",
                ticketId = ticketId,
                stars = stars,
                comment = comment.ifBlank { "अच्छा और तेज़ सपोर्ट!" },
                timestamp = "अभी"
            )
            val newRatings = listOf(entry) + s.ratings
            val updatedAgents = s.agents.map { a ->
                if (a.id == agentId) {
                    val newAvg = ((a.rating * 10f) + stars) / 11f
                    a.copy(rating = (newAvg * 10f).toInt() / 10f)
                } else a
            }
            s.copy(ratings = newRatings, agents = updatedAgents)
        }
        logAudit(raterName, "सपोर्ट रेटिंग दी ($stars★)", ticketId)
    }

    fun markAllNotificationsRead() {
        _snapshot.update { s ->
            s.copy(notifications = s.notifications.map { it.copy(isRead = true) })
        }
    }

    fun clearMissedCall(missedId: String) {
        _snapshot.update { s ->
            s.copy(missedCalls = s.missedCalls.filterNot { it.id == missedId })
        }
    }

    fun logAudit(actor: String, action: String, target: String) {
        val entry = AuditLogEntry(
            id = "AUD-${System.currentTimeMillis() % 100000}",
            actorName = actor,
            action = action,
            target = target,
            timestamp = "आज, ${nowTime()}"
        )
        _snapshot.update { s -> s.copy(auditLogs = listOf(entry) + s.auditLogs) }
    }
}
