package com.example.data.service

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.model.ActiveCallState
import com.example.data.model.CallParticipant
import com.example.data.model.GeoPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pluggable WebRTC Voice Engine contract.
 * Replace [FakeWebRtcCallService] with Google WebRTC (`org.webrtc.PeerConnectionFactory`)
 * + TURN/STUN servers for production deployment.
 */
interface WebRtcCallService {
    val activeCall: StateFlow<ActiveCallState?>
    fun startDirectCall(ticketId: String, orderId: String, agentName: String, calleeName: String, calleeRole: String)
    fun startThreeWayConference(ticketId: String, orderId: String, agentName: String, riderName: String, customerName: String)
    fun addParticipant(name: String, role: String)
    fun toggleMute()
    fun toggleSpeaker()
    fun toggleHold()
    fun toggleWeakNetworkSimulation()
    fun transferCall(targetAgentName: String)
    fun startAdminMonitoring(agentName: String, liveWith: String, whisper: Boolean)
    fun tickSecond()
    fun endCall()
}

class FakeWebRtcCallService : WebRtcCallService {
    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    override val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    override fun startDirectCall(
        ticketId: String,
        orderId: String,
        agentName: String,
        calleeName: String,
        calleeRole: String
    ) {
        _activeCall.value = ActiveCallState(
            callId = "CALL-${UUID.randomUUID().toString().take(6).uppercase()}",
            ticketId = ticketId,
            orderId = orderId,
            participants = listOf(
                CallParticipant("p_agent", agentName, "Agent"),
                CallParticipant("p_callee", calleeName, calleeRole)
            ),
            isConference = false,
            isRecording = true
        )
    }

    override fun startThreeWayConference(
        ticketId: String,
        orderId: String,
        agentName: String,
        riderName: String,
        customerName: String
    ) {
        _activeCall.value = ActiveCallState(
            callId = "CONF-${UUID.randomUUID().toString().take(6).uppercase()}",
            ticketId = ticketId,
            orderId = orderId,
            participants = listOf(
                CallParticipant("p_agent", agentName, "Agent"),
                CallParticipant("p_rider", riderName, "Rider"),
                CallParticipant("p_cust", customerName, "Customer")
            ),
            isConference = true,
            isRecording = true
        )
    }

    override fun addParticipant(name: String, role: String) {
        _activeCall.update { current ->
            current?.let {
                if (it.participants.any { p -> p.name == name }) it
                else it.copy(
                    participants = it.participants + CallParticipant(
                        id = "p_${it.participants.size + 1}",
                        name = name,
                        roleLabel = role
                    ),
                    isConference = true
                )
            }
        }
    }

    override fun toggleMute() {
        _activeCall.update { it?.copy(isMuted = !it.isMuted) }
    }

    override fun toggleSpeaker() {
        _activeCall.update { it?.copy(isSpeakerOn = !it.isSpeakerOn) }
    }

    override fun toggleHold() {
        _activeCall.update { it?.copy(isOnHold = !it.isOnHold) }
    }

    override fun toggleWeakNetworkSimulation() {
        _activeCall.update { it?.copy(isWeakNetworkReconnecting = !it.isWeakNetworkReconnecting) }
    }

    override fun transferCall(targetAgentName: String) {
        _activeCall.update { it?.copy(transferTarget = targetAgentName) }
    }

    override fun startAdminMonitoring(agentName: String, liveWith: String, whisper: Boolean) {
        _activeCall.value = ActiveCallState(
            callId = "MON-${UUID.randomUUID().toString().take(5).uppercase()}",
            ticketId = "LIVE-MON",
            orderId = "LIVE-CALL",
            participants = listOf(
                CallParticipant("p_a", agentName, "Agent"),
                CallParticipant("p_u", liveWith, "Caller")
            ),
            isConference = true,
            isRecording = true,
            isAdminSilentListen = !whisper,
            isAdminWhisper = whisper
        )
    }

    override fun tickSecond() {
        _activeCall.update { current ->
            if (current == null || current.isOnHold) current
            else current.copy(durationSeconds = current.durationSeconds + 1)
        }
    }

    override fun endCall() {
        _activeCall.value = null
    }
}

/**
 * Pluggable Map Engine contract.
 * Replace [FakeOlaMapsProvider] with Ola Maps Android SDK (`OlaMapView`) for production maps.
 */
interface MapEngineProvider {
    val sdkName: String
    fun driftPosition(current: GeoPoint, seed: Int): GeoPoint
}

class FakeOlaMapsProvider : MapEngineProvider {
    override val sdkName: String = "Ola Maps SDK (Demo Mock Layer)"

    override fun driftPosition(current: GeoPoint, seed: Int): GeoPoint {
        val angle = (seed * 0.7) + Random.nextDouble(-0.4, 0.4)
        val step = 0.014f
        val nx = (current.x + (cos(angle) * step).toFloat()).coerceIn(0.08f, 0.92f)
        val ny = (current.y + (sin(angle) * step).toFloat()).coerceIn(0.10f, 0.90f)
        return GeoPoint(x = nx, y = ny)
    }
}

/**
 * Pluggable Signalling & Push Notification helper.
 * Replace with Socket.IO client + FirebaseMessagingService + CallStyle Foreground Service in production.
 */
interface PushAlertService {
    fun triggerIncomingCallAlert(context: Context, vibrate: Boolean, isSos: Boolean)
    fun playShortFeedbackBeep()
}

class FakeFcmPushService : PushAlertService {
    override fun triggerIncomingCallAlert(context: Context, vibrate: Boolean, isSos: Boolean) {
        if (vibrate) {
            runCatching {
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    manager.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                val pattern = if (isSos) longArrayOf(0, 350, 150, 350, 150, 450)
                else longArrayOf(0, 280, 200, 280)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, -1)
                }
            }
        }
        runCatching {
            val toneType = if (isSos) ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK
            else ToneGenerator.TONE_SUP_RINGTONE
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            toneGen.startTone(toneType, 650)
        }
    }

    override fun playShortFeedbackBeep() {
        runCatching {
            val toneGen = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 55)
            toneGen.startTone(ToneGenerator.TONE_PROP_ACK, 160)
        }
    }
}
