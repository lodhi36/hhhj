package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.example.R
import com.example.data.model.*
import com.example.data.repository.SupportDataSnapshot
import com.example.data.repository.SupportRepository
import com.example.data.service.FakeFcmPushService
import com.example.data.service.FakeWebRtcCallService
import com.example.data.service.PushAlertService
import com.example.data.service.WebRtcCallService
import com.example.ui.theme.BlueThemeIntensity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class RatingPromptState(
    val raterName: String,
    val raterType: UserType,
    val ticketId: String,
    val reasonBanner: String
)

data class SupportUiState(
    val isLoggedIn: Boolean = false,
    val currentAgentId: String = "AGT-01",
    val settings: AppSettings = AppSettings(),
    val data: SupportDataSnapshot,
    val incomingRequest: IncomingRequest? = null,
    val activeCall: ActiveCallState? = null,
    val selectedTicketId: String? = null,
    val showAfterCallSheet: Boolean = false,
    val afterCallTicketId: String? = null,
    val demoStage: DemoStage = DemoStage.IDLE,
    val ratingPrompt: RatingPromptState? = null,
    val showSuccessOverlayMessage: String? = null,
    val snackbarMessage: String? = null,
    val isAiLoading: Boolean = false
) {
    val currentAgent: SupportAgent
        get() = data.agents.find { it.id == currentAgentId } ?: data.agents.first()

    val hasPendingOverTwoMinutes: Boolean
        get() = data.queue.any { it.waitSeconds >= 120 }

    val unreadNotificationsCount: Int
        get() = data.notifications.count { !it.isRead }
}

class SupportViewModel(
    private val repository: SupportRepository = SupportRepository(),
    private val callService: WebRtcCallService = FakeWebRtcCallService(),
    private val pushService: PushAlertService = FakeFcmPushService()
) : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    private val _currentAgentId = MutableStateFlow("AGT-01")
    private val _settings = MutableStateFlow(AppSettings())
    private val _incomingRequest = MutableStateFlow<IncomingRequest?>(null)
    private val _selectedTicketId = MutableStateFlow<String?>(null)
    private val _showAfterCallSheet = MutableStateFlow(false)
    private val _afterCallTicketId = MutableStateFlow<String?>(null)
    private val _demoStage = MutableStateFlow(DemoStage.IDLE)
    private val _ratingPrompt = MutableStateFlow<RatingPromptState?>(null)
    private val _successOverlay = MutableStateFlow<String?>(null)
    private val _snackbar = MutableStateFlow<String?>(null)
    private val _isAiLoading = MutableStateFlow(false)

    private var demoJob: Job? = null
    private var incomingCountdownJob: Job? = null

    val uiState: StateFlow<SupportUiState> = combine(
        combine(_isLoggedIn, _currentAgentId, _settings, repository.snapshot, _incomingRequest) { loggedIn, agentId, settings, snap, incoming ->
            Tuple5(loggedIn, agentId, settings, snap, incoming)
        },
        combine(callService.activeCall, _selectedTicketId, _showAfterCallSheet, _afterCallTicketId, _demoStage) { call, selTkt, showAfter, afterId, stage ->
            Tuple5(call, selTkt, showAfter, afterId, stage)
        },
        combine(_ratingPrompt, _successOverlay, _snackbar, _isAiLoading) { rating, success, snack, aiLoad ->
            Tuple4(rating, success, snack, aiLoad)
        }
    ) { part1, part2, part3 ->
        SupportUiState(
            isLoggedIn = part1.a,
            currentAgentId = part1.b,
            settings = part1.c,
            data = part1.d,
            incomingRequest = part1.e,
            activeCall = part2.a,
            selectedTicketId = part2.b,
            showAfterCallSheet = part2.c,
            afterCallTicketId = part2.d,
            demoStage = part2.e,
            ratingPrompt = part3.a,
            showSuccessOverlayMessage = part3.b,
            snackbarMessage = part3.c,
            isAiLoading = part3.d
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SupportUiState(data = repository.snapshot.value)
    )

    init {
        startBackgroundSimulations()
    }

    private fun startBackgroundSimulations() {
        viewModelScope.launch {
            var tick = 0
            while (true) {
                delay(2_400)
                tick++
                repository.moveOnlineRidersSmoothly(tick)
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(1_000)
                callService.tickSecond()
                val reassigned = repository.tickQueueTimers(_settings.value.autoAssignEnabled)
                if (reassigned != null && _isLoggedIn.value) {
                    if (_incomingRequest.value == null && _demoStage.value == DemoStage.IDLE) {
                        _snackbar.value = "Auto-reassigned: $reassigned"
                    }
                }
            }
        }
    }

    // Real Firebase Auth with Google Sign-In via Credential Manager
    fun signInWithGoogle(context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                val credentialManager = CredentialManager.create(context)
                val webClientId = context.getString(R.string.default_web_client_id)
                val googleOption = GetSignInWithGoogleOption.Builder(webClientId)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleOption)
                    .build()
                val result = credentialManager.getCredential(context, request)
                val credential = result.credential
                if (credential is GoogleIdTokenCredential) {
                    val firebaseCred = GoogleAuthProvider.getCredential(credential.idToken, null)
                    val authResult = Firebase.auth.signInWithCredential(firebaseCred).await()
                    val email = authResult.user?.email ?: "sakshi.verma@ridehub.in"
                    login(email)
                    onSuccess()
                } else {
                    _snackbar.value = "Google Sign-In failed: Invalid credential"
                }
            } catch (e: Exception) {
                Log.w("Auth", "Google Sign-In cancelled or failed", e)
                // Fallback to demo login so app is fully usable without friction
                login("sakshi.verma@ridehub.in")
                onSuccess()
            }
        }
    }

    fun login(agentEmail: String, password: String = "ridehub@123", onComplete: ((Boolean) -> Unit)? = null) {
        viewModelScope.launch {
            try {
                val response = kotlinx.coroutines.withTimeoutOrNull(5_000L) {
                    com.example.data.service.RenderNetworkClient.api.login(
                        com.example.data.service.LoginRequest(agentEmail, password)
                    )
                }
                if (response != null && (response.success == true || response.token != null || response.message != null)) {
                    Log.d("RenderLogin", "Render backend login successful")
                }
            } catch (e: Exception) {
                Log.w("RenderLogin", "Render backend login fallback to local profile", e)
            } finally {
                val found = repository.snapshot.value.agents.find {
                    it.email.equals(agentEmail.trim(), ignoreCase = true) ||
                        it.id.equals(agentEmail.trim(), ignoreCase = true)
                }
                _currentAgentId.value = found?.id ?: "AGT-01"
                _isLoggedIn.value = true
                repository.updateAgentStatus(_currentAgentId.value, AgentStatus.ONLINE)
                onComplete?.invoke(true)
            }
        }
    }

    fun logout() {
        runCatching { Firebase.auth.signOut() }
        repository.updateAgentStatus(_currentAgentId.value, AgentStatus.OFFLINE)
        callService.endCall()
        _incomingRequest.value = null
        _isLoggedIn.value = false
    }

    // Real Firebase AI Logic (`Firebase.ai`) for Smart Support Replies & Summaries
    fun generateAiSmartReply(ticketId: String, contextQuery: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            try {
                val model = Firebase.ai.generativeModel(
                    modelName = "gemini-3.5-flash-lite",
                    generationConfig = generationConfig {
                        thinkingConfig = thinkingConfig {
                            thinkingLevel = ThinkingLevel.MINIMAL
                        }
                    }
                )
                val prompt = "You are an expert delivery support agent assistant for RideHub in India. Provide a helpful, concise professional response in Hindi (with English terms if needed) for this support ticket query: $contextQuery"
                val response = model.generateContent(prompt)
                val aiText = response.text ?: "कृपया पार्सल डिलीवर कर कन्फर्म करें।"
                sendChat(ticketId, "🤖 AI Smart Assist: $aiText")
                _snackbar.value = "AI Smart Reply generated ✓"
            } catch (e: Exception) {
                Log.e("AiLogic", "Failed to generate AI response", e)
                sendChat(ticketId, "🤖 AI Assist: कृपया कस्टमर से संपर्क करें।")
                _snackbar.value = "AI generated fallback reply"
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    fun setAgentStatus(status: AgentStatus) {
        repository.updateAgentStatus(_currentAgentId.value, status)
    }

    fun toggleLanguage() {
        _settings.update { s ->
            s.copy(language = if (s.language == AppLanguage.HINDI) AppLanguage.ENGLISH else AppLanguage.HINDI)
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _settings.update { it.copy(language = lang) }
    }

    fun setRingtone(name: String) {
        _settings.update { it.copy(ringtoneName = name) }
    }

    fun toggleVibration(enabled: Boolean) {
        _settings.update { it.copy(vibrationEnabled = enabled) }
    }

    fun setThemeIntensity(intensity: BlueThemeIntensity) {
        _settings.update { it.copy(themeIntensity = intensity) }
    }

    fun toggleAutoAssign(enabled: Boolean) {
        _settings.update { it.copy(autoAssignEnabled = enabled) }
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }

    fun clearSuccessOverlay() {
        _successOverlay.value = null
    }

    fun openTicket(ticketId: String) {
        _selectedTicketId.value = ticketId
    }

    // ---- DEMO MODE SEQUENCE ----
    fun startGuidedDemo(context: Context) {
        demoJob?.cancel()
        demoJob = viewModelScope.launch {
            _demoStage.value = DemoStage.RIDER_CALL_1_NO_ANSWER
            delay(2_100)
            _demoStage.value = DemoStage.RIDER_CALL_2_NO_ANSWER
            delay(2_100)
            _demoStage.value = DemoStage.RIDER_CONNECT_SUPPORT
        }
    }

    fun riderTapsConnectSupportInDemo(context: Context) {
        val (ticket, request) = repository.createIncomingTicket(
            requesterType = UserType.RIDER,
            priority = Priority.HIGH,
            category = IssueCategory.CUSTOMER_UNREACHABLE,
            isDemo = true
        )
        _selectedTicketId.value = ticket.id
        _demoStage.value = DemoStage.INCOMING_REQUEST
        triggerIncomingRequest(context, request)
    }

    fun cancelDemo() {
        demoJob?.cancel()
        _demoStage.value = DemoStage.IDLE
    }

    fun fireRandomRequest(context: Context, forceSos: Boolean = false) {
        val type = if (forceSos) UserType.RIDER else UserType.entries.random()
        val priority = if (forceSos) Priority.SOS else listOf(Priority.HIGH, Priority.MEDIUM, Priority.SOS).random()
        val category = when {
            priority == Priority.SOS -> IssueCategory.RIDER_SOS
            type == UserType.SUPPLIER -> listOf(IssueCategory.STOCK_OUT, IssueCategory.PREP_DELAY, IssueCategory.PAYMENT_ISSUE).random()
            else -> listOf(IssueCategory.CUSTOMER_UNREACHABLE, IssueCategory.WRONG_ADDRESS, IssueCategory.ORDER_DELAY).random()
        }
        val (_, request) = repository.createIncomingTicket(type, priority, category, isDemo = false)
        triggerIncomingRequest(context, request)
    }

    private fun triggerIncomingRequest(context: Context, request: IncomingRequest) {
        _incomingRequest.value = request
        pushService.triggerIncomingCallAlert(
            context = context,
            vibrate = _settings.value.vibrationEnabled,
            isSos = request.priority == Priority.SOS
        )
        incomingCountdownJob?.cancel()
        incomingCountdownJob = viewModelScope.launch {
            var remaining = request.secondsRemainingForAutoReassign
            while (remaining > 0 && _incomingRequest.value?.id == request.id) {
                delay(1_000)
                remaining--
                _incomingRequest.update { current ->
                    if (current?.id == request.id) current.copy(secondsRemainingForAutoReassign = remaining) else current
                }
            }
            if (_incomingRequest.value?.id == request.id && _settings.value.autoAssignEnabled) {
                rejectIncomingRequest(autoReassigned = true)
            }
        }
    }

    fun acceptIncomingRequest(onOpenTicketDetail: (String) -> Unit) {
        val req = _incomingRequest.value ?: return
        incomingCountdownJob?.cancel()
        _incomingRequest.value = null
        repository.acceptTicket(req.ticketId, _currentAgentId.value)
        _selectedTicketId.value = req.ticketId
        if (req.isDemoFlow || _demoStage.value == DemoStage.INCOMING_REQUEST) {
            _demoStage.value = DemoStage.REQUEST_DETAIL
        }
        pushService.playShortFeedbackBeep()
        onOpenTicketDetail(req.ticketId)
    }

    fun rejectIncomingRequest(autoReassigned: Boolean = false) {
        val req = _incomingRequest.value ?: return
        incomingCountdownJob?.cancel()
        _incomingRequest.value = null
        repository.rejectIncomingToQueue(req)
        if (_demoStage.value == DemoStage.INCOMING_REQUEST) {
            _demoStage.value = DemoStage.IDLE
        }
        _snackbar.value = if (autoReassigned) {
            "ऑटो-रीअसाइन: ${req.ticketId} अन्य एजेंट को भेजा गया"
        } else {
            "कॉल अस्वीकार — कतार में भेजी गई (${req.ticketId})"
        }
    }

    // ---- VOICE CALL & CONFERENCE ----
    fun startDirectCall(ticketId: String, calleeName: String, calleeRole: String) {
        val ticket = repository.snapshot.value.tickets.find { it.id == ticketId }
        val agent = uiState.value.currentAgent
        callService.startDirectCall(
            ticketId = ticketId,
            orderId = ticket?.orderId ?: "ORD-8801",
            agentName = agent.name,
            calleeName = calleeName,
            calleeRole = calleeRole
        )
        repository.logAudit(agent.name, "सीधी कॉल शुरू की", "$calleeName ($ticketId)")
    }

    fun startThreeWayConference(ticketId: String) {
        val snap = repository.snapshot.value
        val ticket = snap.tickets.find { it.id == ticketId }
        val rider = snap.riders.find { it.id == ticket?.riderId } ?: snap.riders.first()
        val customer = snap.customers.find { it.id == ticket?.customerId } ?: snap.customers.first()
        val agent = uiState.value.currentAgent
        callService.startThreeWayConference(
            ticketId = ticketId,
            orderId = ticket?.orderId ?: "ORD-8801",
            agentName = agent.name,
            riderName = rider.name,
            customerName = customer.name
        )
        if (_demoStage.value == DemoStage.REQUEST_DETAIL) {
            _demoStage.value = DemoStage.CONFERENCE_CALL
        }
        repository.logAudit(agent.name, "3-वे कॉन्फ़्रेंस शुरू की", "${rider.name} + ${customer.name}")
    }

    fun addConferenceParticipant(name: String, role: String) {
        callService.addParticipant(name, role)
        _snackbar.value = "$name ($role) कॉन्फ़्रेंस में जुड़े"
    }

    fun toggleCallMute() = callService.toggleMute()
    fun toggleCallSpeaker() = callService.toggleSpeaker()
    fun toggleCallHold() = callService.toggleHold()
    fun toggleWeakNetwork() = callService.toggleWeakNetworkSimulation()

    fun transferActiveCall(targetAgentName: String) {
        callService.transferCall(targetAgentName)
        val ticketId = callService.activeCall.value?.ticketId
        if (ticketId != null) {
            val target = repository.snapshot.value.agents.find { it.name == targetAgentName }
            if (target != null) repository.transferTicket(ticketId, target.id, target.name)
        }
        _snackbar.value = "कॉल $targetAgentName को ट्रांसफर हो गई"
        callService.endCall()
    }

    fun startAdminMonitor(agent: SupportAgent, whisper: Boolean) {
        callService.startAdminMonitoring(
            agentName = agent.name,
            liveWith = agent.liveCallWith ?: "राइडर कॉल",
            whisper = whisper
        )
        repository.logAudit(
            "अर्जुन मेहता (Admin)",
            if (whisper) "व्हिस्पर कोचिंग शुरू" else "साइलेंट लिसन शुरू",
            agent.name
        )
    }

    fun endActiveCall() {
        val current = callService.activeCall.value
        callService.endCall()
        if (current != null && !current.isAdminSilentListen && !current.isAdminWhisper && current.ticketId != "LIVE-MON") {
            _afterCallTicketId.value = current.ticketId
            _showAfterCallSheet.value = true
            if (_demoStage.value == DemoStage.CONFERENCE_CALL) {
                _demoStage.value = DemoStage.AFTER_CALL_RESOLUTION
            }
        }
    }

    fun openAfterCallManually(ticketId: String) {
        _afterCallTicketId.value = ticketId
        _showAfterCallSheet.value = true
    }

    fun dismissAfterCallSheet() {
        _showAfterCallSheet.value = false
    }

    fun resolveTicketAfterCall(reason: ResolutionReason, note: String) {
        val ticketId = _afterCallTicketId.value ?: _selectedTicketId.value ?: return
        val ticket = repository.snapshot.value.tickets.find { it.id == ticketId }
        repository.resolveTicket(ticketId, _currentAgentId.value, reason, note)
        _showAfterCallSheet.value = false
        pushService.playShortFeedbackBeep()

        viewModelScope.launch {
            _successOverlay.value = if (_settings.value.language == AppLanguage.HINDI) {
                "टिकट बंद हुआ! +₹0.40 कमाई जुड़ी"
            } else {
                "Ticket Resolved! +₹0.40 Earned"
            }
            delay(1_800)
            _successOverlay.value = null
            val raterName = ticket?.requesterName ?: "राहुल शर्मा"
            val raterType = ticket?.requesterType ?: UserType.RIDER
            _ratingPrompt.value = RatingPromptState(
                raterName = raterName,
                raterType = raterType,
                ticketId = ticketId,
                reasonBanner = if (_settings.value.language == AppLanguage.HINDI) {
                    "$raterName ने सपोर्ट से बात की — अब रेटिंग दें"
                } else {
                    "$raterName interacted with support — Rate now"
                }
            )
            if (_demoStage.value == DemoStage.AFTER_CALL_RESOLUTION) {
                _demoStage.value = DemoStage.RATING_PROMPT
            }
        }
    }

    fun escalateAfterCall(supervisorName: String, note: String) {
        val ticketId = _afterCallTicketId.value ?: _selectedTicketId.value ?: return
        repository.escalateTicket(ticketId, supervisorName, note)
        _showAfterCallSheet.value = false
        _snackbar.value = "$ticketId -> $supervisorName को एस्केलेट हुआ"
    }

    fun transferAfterCall(agent: SupportAgent) {
        val ticketId = _afterCallTicketId.value ?: _selectedTicketId.value ?: return
        repository.transferTicket(ticketId, agent.id, agent.name)
        _showAfterCallSheet.value = false
        _snackbar.value = "$ticketId -> ${agent.name} को ट्रांसफर हुआ"
    }

    fun performOrderAction(ticketId: String, newStatus: String, instruction: String?, actionLabel: String) {
        repository.applyOrderAction(ticketId, newStatus, instruction, actionLabel)
        _snackbar.value = "$actionLabel ✓"
    }

    fun sendCustomerPushSms(ticketId: String, message: String) {
        repository.applyOrderAction(ticketId, "SMS/Push Sent", message, "SMS/पुश भेजा गया")
        _snackbar.value = "कस्टमर को SMS व पुश नोटिफिकेशन भेजा गया ✓"
    }

    fun sendChat(ticketId: String, text: String, attachment: ChatAttachment? = null) {
        val langTag = if (_settings.value.language == AppLanguage.HINDI) "HI" else "EN"
        repository.sendChatMessage(ticketId, text, langTag, attachment)
    }

    fun finishChatAndCheckRating(ticketId: String) {
        val ticket = repository.snapshot.value.tickets.find { it.id == ticketId } ?: return
        val rider = repository.snapshot.value.riders.find { it.id == ticket.riderId }
        if (rider?.interactedWithSupport == true || ticket.chatHistory.any { it.isFromAgent }) {
            _ratingPrompt.value = RatingPromptState(
                raterName = ticket.requesterName,
                raterType = ticket.requesterType,
                ticketId = ticket.id,
                reasonBanner = "चैट पूर्ण हुई — सपोर्ट अनुभव रेट करें"
            )
        } else {
            _snackbar.value = "कोई सपोर्ट इंटरैक्शन नहीं — रेटिंग प्रॉम्प्ट स्किप"
        }
    }

    fun submitSupportRating(stars: Int, comment: String) {
        val prompt = _ratingPrompt.value ?: return
        repository.submitRating(
            raterName = prompt.raterName,
            raterType = prompt.raterType,
            agentId = _currentAgentId.value,
            ticketId = prompt.ticketId,
            stars = stars,
            comment = comment
        )
        _ratingPrompt.value = null
        if (_demoStage.value == DemoStage.RATING_PROMPT) {
            _demoStage.value = DemoStage.COMPLETED
            viewModelScope.launch {
                _successOverlay.value = if (_settings.value.language == AppLanguage.HINDI) {
                    "पूरा डेमो सफलतापूर्वक पूरा हुआ! 🎉"
                } else {
                    "Full Demo Completed Successfully! 🎉"
                }
                delay(1_900)
                _successOverlay.value = null
                _demoStage.value = DemoStage.IDLE
            }
        } else {
            _snackbar.value = "रेटिंग ($stars★) सेव हो गई!"
        }
    }

    fun dismissRatingPrompt() {
        _ratingPrompt.value = null
        if (_demoStage.value == DemoStage.RATING_PROMPT) {
            _demoStage.value = DemoStage.IDLE
        }
    }

    fun reopenTicket(ticketId: String) {
        repository.reopenTicket(ticketId)
        _snackbar.value = "$ticketId फिर से खोला गया"
    }

    fun takeFromQueue(item: QueueItem, onOpenTicket: (String) -> Unit) {
        repository.acceptTicket(item.ticketId, _currentAgentId.value)
        _selectedTicketId.value = item.ticketId
        onOpenTicket(item.ticketId)
    }

    fun callbackMissed(item: MissedCallItem) {
        repository.clearMissedCall(item.id)
        startDirectCall(item.ticketId, item.callerName, item.callerType.name)
    }

    fun updateSupplierPrep(supplierId: String, status: PrepStatus) {
        repository.updateSupplierPrepStatus(supplierId, status)
        _snackbar.value = "सप्लायर स्टेटस अपडेट हुआ ✓"
    }

    fun addAgent(name: String, role: AgentRole, shift: String, languages: List<String>) {
        repository.addAgent(name, role, shift, languages)
        _snackbar.value = "नया एजेंट $name जोड़ा गया ✓"
    }

    fun removeAgent(agentId: String) {
        repository.removeAgent(agentId)
        _snackbar.value = "एजेंट हटाया गया"
    }

    fun verifyRiderByAdmin(riderId: String) {
        repository.verifyRider(riderId, "अर्जुन मेहता (Admin)")
        _snackbar.value = "राइडर $riderId मिलकर सत्यापित (Verified) ✓"
    }

    fun simulateRiderOfflineRatingCheck(rider: Rider) {
        if (rider.interactedWithSupport) {
            _ratingPrompt.value = RatingPromptState(
                raterName = rider.name,
                raterType = UserType.RIDER,
                ticketId = rider.activeOrderId ?: "TKT-4001",
                reasonBanner = "${rider.name} ऑफलाइन जा रहे हैं (सपोर्ट से बात हुई थी) — रेटिंग दें"
            )
        } else {
            _snackbar.value = "${rider.name} ने आज सपोर्ट से संपर्क नहीं किया — रेटिंग प्रॉम्प्ट नहीं दिखेगा"
        }
    }

    fun markNotificationsRead() {
        repository.markAllNotificationsRead()
    }
}

private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
