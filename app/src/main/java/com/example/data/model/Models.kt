package com.example.data.model

import com.example.ui.theme.BlueThemeIntensity

enum class AppLanguage { HINDI, ENGLISH }

enum class UserType { RIDER, CUSTOMER, SUPPLIER }

enum class AgentStatus { ONLINE, BREAK, OFFLINE }

enum class AgentRole { AGENT, SENIOR_AGENT, SUPERVISOR, ADMIN }

enum class RiderStatus { ON_ORDER, FREE, STALE }

enum class Priority { SOS, HIGH, MEDIUM, LOW }

enum class TicketStatus { OPEN, IN_PROGRESS, ESCALATED, RESOLVED, REOPENED }

enum class IssueCategory {
    CUSTOMER_UNREACHABLE,
    WRONG_ADDRESS,
    ORDER_DELAY,
    PAYMENT_ISSUE,
    STOCK_OUT,
    PREP_DELAY,
    RIDER_SOS,
    PARCEL_INSTRUCTIONS,
    OTHER
}

enum class ResolutionReason {
    CUSTOMER_UNREACHABLE,
    WRONG_ADDRESS,
    ORDER_CANCELLED,
    REDELIVERED,
    OTHER
}

enum class PrepStatus { PENDING, PREPARING, DELAYED, READY }

data class GeoPoint(
    val x: Float, // Normalized 0f..1f on demo map (replaces lat/lng for Ola Maps SDK plug-in)
    val y: Float,
    val lat: Double = 28.5355 + (y - 0.5) * 0.12,
    val lng: Double = 77.3910 + (x - 0.5) * 0.14
)

data class Rider(
    val id: String,
    val name: String,
    val phone: String,
    val maskedPhone: String,
    val status: RiderStatus,
    val activeOrderId: String?,
    val location: GeoPoint,
    val areaName: String,
    val vehicleNumber: String,
    val rating: Float,
    val pastIssuesCount: Int,
    val pastIssuesSummary: List<String>,
    val isVerified: Boolean = false,
    val verifiedByAdmin: String? = null,
    val verifiedAt: String? = null,
    val interactedWithSupport: Boolean = false,
    val lastPingSecondsAgo: Int = 5
)

data class Customer(
    val id: String,
    val name: String,
    val phone: String,
    val maskedPhone: String,
    val address: String,
    val location: GeoPoint,
    val complaintCount: Int = 1
)

data class Supplier(
    val id: String,
    val shopName: String,
    val ownerName: String,
    val phone: String,
    val maskedPhone: String,
    val warehouseAddress: String,
    val location: GeoPoint,
    val prepStatus: PrepStatus,
    val currentIssue: String,
    val pendingOrdersCount: Int
)

data class SupportAgent(
    val id: String,
    val name: String,
    val email: String,
    val role: AgentRole,
    val status: AgentStatus,
    val permissions: List<String>,
    val shift: String,
    val attendance: String,
    val languages: List<String>,
    val callsTakenToday: Int,
    val avgCallSeconds: Int,
    val resolvedToday: Int,
    val resolvedThisMonth: Int,
    val rating: Float,
    val isOnLiveCall: Boolean = false,
    val liveCallWith: String? = null
) {
    val earningsToday: Double get() = resolvedToday * 0.40
    val monthlyPayout: Double get() = resolvedThisMonth * 0.40
}

data class CallLogEntry(
    val id: String,
    val callerName: String,
    val calleeName: String,
    val timestamp: String,
    val durationLabel: String,
    val answered: Boolean
)

data class ChatAttachment(
    val fileName: String,
    val type: String // "PHOTO" or "DOC"
)

data class ChatMessage(
    val id: String,
    val senderName: String,
    val senderRole: String, // "Rider", "Customer", "Supplier", "Agent"
    val text: String,
    val timestamp: String,
    val languageTag: String = "HI",
    val attachment: ChatAttachment? = null,
    val isFromAgent: Boolean = false
)

data class SupportTicket(
    val id: String,
    val orderId: String,
    val orderStatus: String,
    val requesterType: UserType,
    val requesterId: String,
    val requesterName: String,
    val priority: Priority,
    val status: TicketStatus,
    val category: IssueCategory,
    val dateLabel: String,
    val createdTime: String,
    val createdMillisAgo: Long = 60_000L,
    val riderId: String?,
    val customerId: String?,
    val supplierId: String?,
    val assignedAgentId: String,
    val callHistory: List<CallLogEntry>,
    val chatHistory: List<ChatMessage>,
    val resolutionReason: ResolutionReason? = null,
    val resolutionNote: String? = null,
    val repeatComplaintCount: Int = 1,
    val deliveryInstruction: String? = null,
    val escalatedTo: String? = null
)

data class IncomingRequest(
    val id: String,
    val ticketId: String,
    val requesterType: UserType,
    val requesterName: String,
    val requesterId: String,
    val orderId: String,
    val priority: Priority,
    val category: IssueCategory,
    val summary: String,
    val secondsRemainingForAutoReassign: Int = 15,
    val isDemoFlow: Boolean = false
)

data class QueueItem(
    val id: String,
    val ticketId: String,
    val requesterType: UserType,
    val requesterName: String,
    val priority: Priority,
    val category: IssueCategory,
    val waitSeconds: Int,
    val assignedAgentName: String,
    val autoReassignInSeconds: Int
)

data class MissedCallItem(
    val id: String,
    val callerName: String,
    val callerType: UserType,
    val maskedPhone: String,
    val orderId: String,
    val timeAgo: String,
    val reason: String,
    val ticketId: String
)

data class CallRecordingItem(
    val id: String,
    val ticketId: String,
    val orderId: String,
    val agentName: String,
    val participantName: String,
    val participantType: UserType,
    val durationLabel: String,
    val dateLabel: String,
    val locationLabel: String,
    val locationPoint: GeoPoint,
    val chatSnippet: List<ChatMessage>,
    val resolutionSummary: String
)

data class AuditLogEntry(
    val id: String,
    val actorName: String,
    val action: String,
    val target: String,
    val timestamp: String
)

data class RatingEntry(
    val id: String,
    val raterName: String,
    val raterType: UserType,
    val agentName: String,
    val ticketId: String,
    val stars: Int,
    val comment: String,
    val timestamp: String
)

data class AppNotification(
    val id: String,
    val titleHi: String,
    val titleEn: String,
    val bodyHi: String,
    val bodyEn: String,
    val timeLabel: String,
    val isUrgent: Boolean = false,
    val isRead: Boolean = false
)

data class CallParticipant(
    val id: String,
    val name: String,
    val roleLabel: String,
    val isMuted: Boolean = false,
    val isConnected: Boolean = true
)

data class ActiveCallState(
    val callId: String,
    val ticketId: String,
    val orderId: String,
    val participants: List<CallParticipant>,
    val isConference: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isOnHold: Boolean = false,
    val isRecording: Boolean = true,
    val isWeakNetworkReconnecting: Boolean = false,
    val durationSeconds: Int = 0,
    val transferTarget: String? = null,
    val isAdminSilentListen: Boolean = false,
    val isAdminWhisper: Boolean = false
)

enum class DemoStage {
    IDLE,
    RIDER_CALL_1_NO_ANSWER,
    RIDER_CALL_2_NO_ANSWER,
    RIDER_CONNECT_SUPPORT,
    INCOMING_REQUEST,
    REQUEST_DETAIL,
    CONFERENCE_CALL,
    AFTER_CALL_RESOLUTION,
    RATING_PROMPT,
    COMPLETED
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.HINDI,
    val ringtoneName: String = "RideHub Classic Chime",
    val vibrationEnabled: Boolean = true,
    val themeIntensity: BlueThemeIntensity = BlueThemeIntensity.CLASSIC,
    val autoAssignEnabled: Boolean = true
)
