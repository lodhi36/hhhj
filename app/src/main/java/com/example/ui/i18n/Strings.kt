package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.IssueCategory
import com.example.data.model.PrepStatus
import com.example.data.model.Priority
import com.example.data.model.ResolutionReason
import com.example.data.model.TicketStatus
import com.example.data.model.UserType

data class AppStrings(
    val lang: AppLanguage,
    val appTitle: String,
    val appSubtitle: String,
    val splashTagline: String,
    // Login
    val loginTitle: String,
    val loginSubtitle: String,
    val agentIdLabel: String,
    val passwordLabel: String,
    val loginButton: String,
    val demoCredsHint: String,
    val statusOnline: String,
    val statusBreak: String,
    val statusOffline: String,
    // Nav
    val navHome: String,
    val navMap: String,
    val navTickets: String,
    val navQueue: String,
    val navAdmin: String,
    // Dashboard
    val welcomeAgent: String,
    val todaysTasks: String,
    val earningsTitle: String,
    val perTaskRate: String,
    val pendingRequests: String,
    val avgCallTime: String,
    val myRating: String,
    val startDemoBtn: String,
    val startDemoSub: String,
    val fireRandomReqBtn: String,
    val fireSosBtn: String,
    val quickActions: String,
    val customerUnreachableSim: String,
    val supplierDesk: String,
    val notifications: String,
    val settings: String,
    val myRatings: String,
    // Map
    val liveRiderMap: String,
    val olaMapPlaceholder: String,
    val searchRiderHint: String,
    val totalRiders: String,
    val onlineLabel: String,
    val onOrderLabel: String,
    val freeLabel: String,
    val staleLabel: String,
    val callRider: String,
    val openChat: String,
    val activeOrder: String,
    val noActiveOrder: String,
    // Incoming Request
    val incomingSupportCall: String,
    val sosEmergencyBanner: String,
    val acceptCall: String,
    val rejectCall: String,
    val autoReassignIn: String,
    val fcmHighPriorityHint: String,
    // Request Detail
    val requestDetails: String,
    val orderInfo: String,
    val riderDetails: String,
    val customerDetails: String,
    val supplierDetails: String,
    val liveLocations: String,
    val riderCallHistory: String,
    val riderCustomerChat: String,
    val riderPastIssues: String,
    val agentActionsTitle: String,
    val callCustomerDirect: String,
    val start3WayConf: String,
    val sendSmsPush: String,
    val orderActionsTitle: String,
    val cancelOrder: String,
    val retryDelivery: String,
    val changeRider: String,
    val correctAddress: String,
    val leaveParcelInstruction: String,
    val openSupportChat: String,
    val completeAndResolve: String,
    // Call UI
    val webrtcVoiceCall: String,
    val conference3Way: String,
    val callRecordedNotice: String,
    val weakNetworkBanner: String,
    val simulateWeakNet: String,
    val addParticipant: String,
    val mute: String,
    val speaker: String,
    val hold: String,
    val transfer: String,
    val endCall: String,
    // After call
    val afterCallTitle: String,
    val selectReasonMandatory: String,
    val summaryNoteLabel: String,
    val summaryNoteHint: String,
    val closeTicketBtn: String,
    val escalateSupervisor: String,
    val transferAnotherAgent: String,
    // Chat
    val supportChatTitle: String,
    val cannedReplies: String,
    val typeMessageHint: String,
    val attachPhoto: String,
    val attachDoc: String,
    // Tickets
    val ticketsTitle: String,
    val searchTicketsHint: String,
    val allFilter: String,
    val reopenTicket: String,
    val repeatComplaint: String,
    // Queue & Missed
    val queueAndMissedTitle: String,
    val liveQueueTab: String,
    val missedCallsTab: String,
    val callbackNow: String,
    val takeFromQueue: String,
    val waitTime: String,
    // Admin
    val adminPanelTitle: String,
    val agentsTab: String,
    val verifyRiderTab: String,
    val recordingsTab: String,
    val auditTab: String,
    val addAgent: String,
    val removeAgent: String,
    val silentListen: String,
    val whisperAgent: String,
    val pendingOver2MinAlert: String,
    val markAsMetVerified: String,
    val verifiedBadge: String,
    val searchRiderById: String,
    val monthlyPayout: String,
    // Rating
    val rateSupportTitle: String,
    val rateSupportSub: String,
    val ratingCommentHint: String,
    val submitRating: String,
    val skipBtn: String,
    // Settings
    val languageLabel: String,
    val ringtoneLabel: String,
    val vibrationLabel: String,
    val themeIntensityLabel: String,
    val autoAssignLabel: String,
    val logoutBtn: String
) {
    fun userTypeLabel(type: UserType): String = when (lang) {
        AppLanguage.HINDI -> when (type) {
            UserType.RIDER -> "राइडर"
            UserType.CUSTOMER -> "कस्टमर"
            UserType.SUPPLIER -> "सप्लायर"
        }
        AppLanguage.ENGLISH -> when (type) {
            UserType.RIDER -> "Rider"
            UserType.CUSTOMER -> "Customer"
            UserType.SUPPLIER -> "Supplier"
        }
    }

    fun priorityLabel(priority: Priority): String = when (lang) {
        AppLanguage.HINDI -> when (priority) {
            Priority.SOS -> "SOS आपातकाल"
            Priority.HIGH -> "उच्च"
            Priority.MEDIUM -> "मध्यम"
            Priority.LOW -> "सामान्य"
        }
        AppLanguage.ENGLISH -> when (priority) {
            Priority.SOS -> "SOS Emergency"
            Priority.HIGH -> "High"
            Priority.MEDIUM -> "Medium"
            Priority.LOW -> "Low"
        }
    }

    fun ticketStatusLabel(status: TicketStatus): String = when (lang) {
        AppLanguage.HINDI -> when (status) {
            TicketStatus.OPEN -> "खुला"
            TicketStatus.IN_PROGRESS -> "चालू"
            TicketStatus.ESCALATED -> "एस्केलेटेड"
            TicketStatus.RESOLVED -> "हल हुआ"
            TicketStatus.REOPENED -> "फिर खुला"
        }
        AppLanguage.ENGLISH -> when (status) {
            TicketStatus.OPEN -> "Open"
            TicketStatus.IN_PROGRESS -> "In Progress"
            TicketStatus.ESCALATED -> "Escalated"
            TicketStatus.RESOLVED -> "Resolved"
            TicketStatus.REOPENED -> "Reopened"
        }
    }

    fun categoryLabel(category: IssueCategory): String = when (lang) {
        AppLanguage.HINDI -> when (category) {
            IssueCategory.CUSTOMER_UNREACHABLE -> "कस्टमर कॉल नहीं उठा रहा"
            IssueCategory.WRONG_ADDRESS -> "गलत पता"
            IssueCategory.ORDER_DELAY -> "ऑर्डर में देरी"
            IssueCategory.PAYMENT_ISSUE -> "पेमेंट समस्या"
            IssueCategory.STOCK_OUT -> "स्टॉक खत्म"
            IssueCategory.PREP_DELAY -> "तैयारी में देरी"
            IssueCategory.RIDER_SOS -> "राइडर SOS मदद"
            IssueCategory.PARCEL_INSTRUCTIONS -> "पार्सल रखने का निर्देश"
            IssueCategory.OTHER -> "अन्य समस्या"
        }
        AppLanguage.ENGLISH -> when (category) {
            IssueCategory.CUSTOMER_UNREACHABLE -> "Customer Unreachable"
            IssueCategory.WRONG_ADDRESS -> "Wrong Address"
            IssueCategory.ORDER_DELAY -> "Order Delay"
            IssueCategory.PAYMENT_ISSUE -> "Payment Issue"
            IssueCategory.STOCK_OUT -> "Stock Out"
            IssueCategory.PREP_DELAY -> "Prep Delay"
            IssueCategory.RIDER_SOS -> "Rider SOS Help"
            IssueCategory.PARCEL_INSTRUCTIONS -> "Parcel Drop Info"
            IssueCategory.OTHER -> "Other Issue"
        }
    }

    fun resolutionLabel(reason: ResolutionReason): String = when (lang) {
        AppLanguage.HINDI -> when (reason) {
            ResolutionReason.CUSTOMER_UNREACHABLE -> "कस्टमर संपर्क में नहीं"
            ResolutionReason.WRONG_ADDRESS -> "गलत पता सुधार"
            ResolutionReason.ORDER_CANCELLED -> "ऑर्डर रद्द किया"
            ResolutionReason.REDELIVERED -> "पुनः डिलीवरी सफल"
            ResolutionReason.OTHER -> "अन्य समाधान"
        }
        AppLanguage.ENGLISH -> when (reason) {
            ResolutionReason.CUSTOMER_UNREACHABLE -> "Customer Unreachable"
            ResolutionReason.WRONG_ADDRESS -> "Wrong Address"
            ResolutionReason.ORDER_CANCELLED -> "Order Cancelled"
            ResolutionReason.REDELIVERED -> "Redelivered"
            ResolutionReason.OTHER -> "Other"
        }
    }

    fun prepStatusLabel(prep: PrepStatus): String = when (lang) {
        AppLanguage.HINDI -> when (prep) {
            PrepStatus.PENDING -> "शुरू नहीं हुआ"
            PrepStatus.PREPARING -> "तैयार हो रहा है"
            PrepStatus.DELAYED -> "देरी हो रही है"
            PrepStatus.READY -> "पिकअप के लिए तैयार"
        }
        AppLanguage.ENGLISH -> when (prep) {
            PrepStatus.PENDING -> "Pending"
            PrepStatus.PREPARING -> "Preparing"
            PrepStatus.DELAYED -> "Delayed"
            PrepStatus.READY -> "Ready for Pickup"
        }
    }
}

val HindiStrings = AppStrings(
    lang = AppLanguage.HINDI,
    appTitle = "RideHub सपोर्ट",
    appSubtitle = "वॉइस और चैट सपोर्ट डेस्क",
    splashTagline = "तेज़ राइडर, कस्टमर और सप्लायर सहायता",
    loginTitle = "सपोर्ट एजेंट लॉगिन",
    loginSubtitle = "अपनी एजेंट आईडी से ड्यूटी शुरू करें",
    agentIdLabel = "एजेंट आईडी / ईमेल",
    passwordLabel = "पासवर्ड",
    loginButton = "लॉगिन करें",
    demoCredsHint = "डेमो लॉगिन पहले से भरा है — सीधे टैप करें",
    statusOnline = "ऑनलाइन",
    statusBreak = "ब्रेक",
    statusOffline = "ऑफलाइन",
    navHome = "होम",
    navMap = "मैप",
    navTickets = "टिकट",
    navQueue = "कतार",
    navAdmin = "एडमिन",
    welcomeAgent = "नमस्ते,",
    todaysTasks = "आज के टास्क",
    earningsTitle = "आज की कमाई",
    perTaskRate = "₹0.40 प्रति हल टास्क",
    pendingRequests = "लंबित कॉल",
    avgCallTime = "औसत कॉल समय",
    myRating = "मेरी रेटिंग",
    startDemoBtn = "पूरा डेमो शुरू करें",
    startDemoSub = "राइडर कॉल -> सपोर्ट -> 3-वे कॉन्फ़्रेंस -> ₹0.40 कमाई -> रेटिंग",
    fireRandomReqBtn = "नई कॉल भेजें",
    fireSosBtn = "SOS अलर्ट भेजें",
    quickActions = "त्वरित सेवाएं",
    customerUnreachableSim = "कस्टमर नो-आंसर फ्लो",
    supplierDesk = "सप्लायर डेस्क",
    notifications = "सूचनाएं",
    settings = "सेटिंग्स",
    myRatings = "रेटिंग्स",
    liveRiderMap = "लाइव राइडर मैप",
    olaMapPlaceholder = "Ola Maps SDK डेमो लेयर • लाइव सिमुलेशन",
    searchRiderHint = "नाम, ID या फ़ोन से राइडर खोजें...",
    totalRiders = "कुल राइडर",
    onlineLabel = "ऑनलाइन",
    onOrderLabel = "ऑर्डर पर",
    freeLabel = "फ्री",
    staleLabel = "पुराना लोकेशन",
    callRider = "राइडर को कॉल करें",
    openChat = "चैट खोलें",
    activeOrder = "सक्रिय ऑर्डर",
    noActiveOrder = "अभी कोई ऑर्डर नहीं",
    incomingSupportCall = "नई सपोर्ट कॉल आ रही है",
    sosEmergencyBanner = "SOS आपातकालीन अनुरोध — तुरंत उठाएं",
    acceptCall = "कॉल उठाएं",
    rejectCall = "अस्वीकार करें",
    autoReassignIn = "ऑटो-रीअसाइन होगा:",
    fcmHighPriorityHint = "FCM हाई-प्रायोरिटी + फ़ोरग्राउंड सर्विस अलर्ट",
    requestDetails = "अनुरोध विवरण",
    orderInfo = "ऑर्डर जानकारी",
    riderDetails = "राइडर विवरण",
    customerDetails = "कस्टमर विवरण",
    supplierDetails = "सप्लायर व गोदाम विवरण",
    liveLocations = "लाइव लोकेशन मैप",
    riderCallHistory = "राइडर की कॉल हिस्ट्री",
    riderCustomerChat = "राइडर-कस्टमर चैट हिस्ट्री",
    riderPastIssues = "राइडर की पिछली समस्याएं",
    agentActionsTitle = "एजेंट कॉल व मैसेज एक्शन",
    callCustomerDirect = "कस्टमर को सीधी कॉल",
    start3WayConf = "3-वे कॉन्फ़्रेंस कॉल",
    sendSmsPush = "SMS / पुश मैसेज भेजें",
    orderActionsTitle = "ऑर्डर एक्शन",
    cancelOrder = "ऑर्डर रद्द करें",
    retryDelivery = "पुनः डिलीवरी",
    changeRider = "राइडर बदलें",
    correctAddress = "पता सुधारें",
    leaveParcelInstruction = "पार्सल रखने का निर्देश",
    openSupportChat = "सपोर्ट चैट खोलें",
    completeAndResolve = "कॉल के बाद टिकट बंद करें",
    webrtcVoiceCall = "WebRTC वॉइस कॉल",
    conference3Way = "3-वे कॉन्फ़्रेंस (एजेंट + राइडर + कस्टमर)",
    callRecordedNotice = "यह कॉल गुणवत्ता के लिए रिकॉर्ड की जा रही है",
    weakNetworkBanner = "कमजोर नेटवर्क — फिर से जुड़ रहा है...",
    simulateWeakNet = "कमजोर नेटवर्क टेस्ट",
    addParticipant = "सदस्य जोड़ें",
    mute = "म्यूट",
    speaker = "स्पीकर",
    hold = "होल्ड",
    transfer = "ट्रांसफर",
    endCall = "कॉल काटें",
    afterCallTitle = "कॉल के बाद समाधान (अनिवार्य)",
    selectReasonMandatory = "समाधान का कारण चुनें *",
    summaryNoteLabel = "संक्षिप्त नोट (2-3 लाइन)",
    summaryNoteHint = "कस्टमर/राइडर से क्या बात हुई लिखें...",
    closeTicketBtn = "टिकट बंद करें (+₹0.40)",
    escalateSupervisor = "सुपरवाइजर को भेजें",
    transferAnotherAgent = "अन्य एजेंट को ट्रांसफर",
    supportChatTitle = "सपोर्ट चैट",
    cannedReplies = "त्वरित जवाब",
    typeMessageHint = "संदेश लिखें...",
    attachPhoto = "फ़ोटो",
    attachDoc = "दस्तावेज़",
    ticketsTitle = "टिकट सूची",
    searchTicketsHint = "टिकट, ऑर्डर या नाम खोजें...",
    allFilter = "सभी",
    reopenTicket = "फिर खोलें",
    repeatComplaint = "बार-बार शिकायत",
    queueAndMissedTitle = "कतार और मिस्ड कॉल",
    liveQueueTab = "लाइव कतार",
    missedCallsTab = "मिस्ड कॉल",
    callbackNow = "वापस कॉल करें",
    takeFromQueue = "तुरंत लें",
    waitTime = "प्रतीक्षा",
    adminPanelTitle = "एडमिन कंट्रोल पैनल",
    agentsTab = "एजेंट और कमाई",
    verifyRiderTab = "राइडर वेरिफिकेशन",
    recordingsTab = "कॉल रिकॉर्डिंग",
    auditTab = "ऑडिट लॉग",
    addAgent = "नया एजेंट जोड़ें",
    removeAgent = "हटाएं",
    silentListen = "साइलेंट लिसन",
    whisperAgent = "व्हिस्पर कोचिंग",
    pendingOver2MinAlert = "चेतावनी: 2 मिनट से अधिक समय से लंबित कॉल!",
    markAsMetVerified = "मिलकर सत्यापित करें (Verified)",
    verifiedBadge = "सत्यापित",
    searchRiderById = "राइडर ID से खोजें (जैसे RDR-101)",
    monthlyPayout = "मासिक भुगतान",
    rateSupportTitle = "सपोर्ट अनुभव को रेट करें",
    rateSupportSub = "सपोर्ट से बातचीत के बाद अपनी राय दें",
    ratingCommentHint = "अपना अनुभव लिखें (वैकल्पिक)...",
    submitRating = "रेटिंग भेजें",
    skipBtn = "अभी छोड़ें",
    languageLabel = "ऐप की भाषा",
    ringtoneLabel = "कॉल रिंगटोन",
    vibrationLabel = "वाइब्रेशन अलर्ट",
    themeIntensityLabel = "ब्लू थीम स्टाइल",
    autoAssignLabel = "ऑटो-असाइन व रीअसाइन",
    logoutBtn = "लॉगआउट करें"
)

val EnglishStrings = AppStrings(
    lang = AppLanguage.ENGLISH,
    appTitle = "RideHub Support",
    appSubtitle = "Voice & Chat Support Desk",
    splashTagline = "Fast Rider, Customer & Supplier Assistance",
    loginTitle = "Support Agent Login",
    loginSubtitle = "Sign in with your agent credentials to start duty",
    agentIdLabel = "Agent ID / Email",
    passwordLabel = "Password",
    loginButton = "Sign In",
    demoCredsHint = "Demo credentials pre-filled — tap Sign In",
    statusOnline = "Online",
    statusBreak = "Break",
    statusOffline = "Offline",
    navHome = "Home",
    navMap = "Map",
    navTickets = "Tickets",
    navQueue = "Queue",
    navAdmin = "Admin",
    welcomeAgent = "Hello,",
    todaysTasks = "Today's Tasks",
    earningsTitle = "Today's Earnings",
    perTaskRate = "₹0.40 per resolved task",
    pendingRequests = "Pending",
    avgCallTime = "Avg Call Time",
    myRating = "My Rating",
    startDemoBtn = "Start Full Demo",
    startDemoSub = "Rider calls -> Connect Support -> 3-Way Call -> +₹0.40 -> Rating",
    fireRandomReqBtn = "Fire Random Req",
    fireSosBtn = "Fire SOS Alert",
    quickActions = "Quick Desk Tools",
    customerUnreachableSim = "Customer No-Answer Flow",
    supplierDesk = "Supplier Desk",
    notifications = "Notifications",
    settings = "Settings",
    myRatings = "Ratings",
    liveRiderMap = "Live Rider Map",
    olaMapPlaceholder = "Ola Maps SDK Placeholder • Live Simulation",
    searchRiderHint = "Search rider by name, ID, or phone...",
    totalRiders = "Total",
    onlineLabel = "Online",
    onOrderLabel = "On Order",
    freeLabel = "Free",
    staleLabel = "Stale GPS",
    callRider = "Call Rider",
    openChat = "Open Chat",
    activeOrder = "Active Order",
    noActiveOrder = "No active order",
    incomingSupportCall = "Incoming Support Request",
    sosEmergencyBanner = "SOS EMERGENCY — PRIORITY TOP",
    acceptCall = "Accept",
    rejectCall = "Reject",
    autoReassignIn = "Auto-reassign in:",
    fcmHighPriorityHint = "FCM High-Priority + Foreground Service Alert",
    requestDetails = "Request Details",
    orderInfo = "Order Information",
    riderDetails = "Rider Details",
    customerDetails = "Customer Details",
    supplierDetails = "Supplier & Warehouse",
    liveLocations = "Live Locations Map",
    riderCallHistory = "Rider's Call History",
    riderCustomerChat = "Rider-Customer Chat History",
    riderPastIssues = "Rider's Past Issues",
    agentActionsTitle = "Agent Voice & Messaging",
    callCustomerDirect = "Call Customer Direct",
    start3WayConf = "3-Way Conference",
    sendSmsPush = "Send SMS / Push",
    orderActionsTitle = "Order Actions",
    cancelOrder = "Cancel Order",
    retryDelivery = "Retry Delivery",
    changeRider = "Change Rider",
    correctAddress = "Correct Address",
    leaveParcelInstruction = "Leave Parcel Note",
    openSupportChat = "Open Support Chat",
    completeAndResolve = "After-Call & Resolve Ticket",
    webrtcVoiceCall = "WebRTC Voice Call",
    conference3Way = "3-Way Conference (Agent + Rider + Customer)",
    callRecordedNotice = "This call is being recorded for quality assurance",
    weakNetworkBanner = "Weak Network — Reconnecting audio stream...",
    simulateWeakNet = "Test Weak Network",
    addParticipant = "Add Participant",
    mute = "Mute",
    speaker = "Speaker",
    hold = "Hold",
    transfer = "Transfer",
    endCall = "End Call",
    afterCallTitle = "After-Call Wrap Up (Mandatory)",
    selectReasonMandatory = "Select Resolution Reason *",
    summaryNoteLabel = "Summary Note (2-3 lines)",
    summaryNoteHint = "Write key details from the call...",
    closeTicketBtn = "Close Ticket (+₹0.40)",
    escalateSupervisor = "Escalate to Supervisor",
    transferAnotherAgent = "Transfer to Agent",
    supportChatTitle = "Support Chat",
    cannedReplies = "Quick Replies",
    typeMessageHint = "Type a message...",
    attachPhoto = "Photo",
    attachDoc = "Doc",
    ticketsTitle = "Support Tickets",
    searchTicketsHint = "Search ticket, order, or name...",
    allFilter = "All",
    reopenTicket = "Reopen",
    repeatComplaint = "Repeat Complaint",
    queueAndMissedTitle = "Queue & Missed Calls",
    liveQueueTab = "Live Queue",
    missedCallsTab = "Missed Calls",
    callbackNow = "Callback",
    takeFromQueue = "Accept Now",
    waitTime = "Wait",
    adminPanelTitle = "Admin Console",
    agentsTab = "Agents & Payout",
    verifyRiderTab = "Verify Rider",
    recordingsTab = "Recordings",
    auditTab = "Audit Log",
    addAgent = "Add Agent",
    removeAgent = "Remove",
    silentListen = "Silent Listen",
    whisperAgent = "Whisper",
    pendingOver2MinAlert = "ALERT: Support request pending over 2 minutes!",
    markAsMetVerified = "Mark as Met / Verified",
    verifiedBadge = "Verified",
    searchRiderById = "Search Rider by ID (e.g., RDR-101)",
    monthlyPayout = "Monthly Payout",
    rateSupportTitle = "Rate Support Experience",
    rateSupportSub = "Share feedback on your recent support interaction",
    ratingCommentHint = "Write a comment (optional)...",
    submitRating = "Submit Rating",
    skipBtn = "Skip",
    languageLabel = "App Language",
    ringtoneLabel = "Call Ringtone",
    vibrationLabel = "Vibration Alert",
    themeIntensityLabel = "Blue Theme Intensity",
    autoAssignLabel = "Auto-Assign & Reassign",
    logoutBtn = "Logout"
)

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.HINDI) HindiStrings else EnglishStrings

val LocalStrings = staticCompositionLocalOf { HindiStrings }
