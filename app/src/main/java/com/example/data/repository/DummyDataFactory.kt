package com.example.data.repository

import com.example.data.model.*

object DummyDataFactory {

    fun createRiders(): List<Rider> {
        val names = listOf(
            "राहुल शर्मा", "अमित वर्मा", "विकास यादव", "सोनू कुमार", "दीपक सिंह",
            "मनोज तिवारी", "रोहित गुप्ता", "अंकित मीणा", "संजय पटेल", "प्रदीप चौहान",
            "रवि शंकर", "नीरज राठौर", "अजय पाण्डेय", "विजय ठाकुर", "सुमित जोशी",
            "करन मल्होत्रा", "पवन निषाद", "गौरव सक्सेना", "मोहित सैनी", "हरीश बिष्ट"
        )
        val areas = listOf(
            "सेक्टर 18, नोएडा", "इंदिरापुरम", "लाजपत नगर", "साकेत", "द्वारका सेक्टर 10",
            "करोल बाग", "रोहिणी सेक्टर 7", "ग्रेटर कैलाश", "वसंत कुंज", "मयूर विहार",
            "पीतमपुरा", "लक्ष्मी नगर", "मालवीय नगर", "जनकपुरी", "राजौरी गार्डन",
            "नोएडा सेक्टर 62", "गुड़गांव DLF 3", "फरीदाबाद NIT", "कनॉट प्लेस", "शास्त्री नगर"
        )
        val coords = listOf(
            GeoPoint(0.22f, 0.25f), GeoPoint(0.45f, 0.18f), GeoPoint(0.68f, 0.24f), GeoPoint(0.82f, 0.34f),
            GeoPoint(0.16f, 0.44f), GeoPoint(0.36f, 0.40f), GeoPoint(0.55f, 0.38f), GeoPoint(0.75f, 0.48f),
            GeoPoint(0.25f, 0.62f), GeoPoint(0.48f, 0.58f), GeoPoint(0.65f, 0.65f), GeoPoint(0.84f, 0.68f),
            GeoPoint(0.18f, 0.78f), GeoPoint(0.39f, 0.80f), GeoPoint(0.58f, 0.82f), GeoPoint(0.78f, 0.84f),
            GeoPoint(0.30f, 0.15f), GeoPoint(0.61f, 0.14f), GeoPoint(0.87f, 0.20f), GeoPoint(0.14f, 0.62f)
        )
        return names.mapIndexed { idx, name ->
            val id = "RDR-${101 + idx}"
            val status = when {
                idx < 10 -> RiderStatus.ON_ORDER // RED
                idx < 17 -> RiderStatus.FREE     // GREEN
                else -> RiderStatus.STALE        // GREY
            }
            val phoneLast = "${4100 + idx * 37}".takeLast(4)
            Rider(
                id = id,
                name = name,
                phone = "+91 98110 $phoneLast",
                maskedPhone = "+91 98*** **$phoneLast",
                status = status,
                activeOrderId = if (status == RiderStatus.ON_ORDER) "ORD-${8801 + idx}" else null,
                location = coords[idx],
                areaName = areas[idx],
                vehicleNumber = "DL 0${(idx % 9) + 1} AB ${2100 + idx * 19}",
                rating = (4.2f + (idx % 8) * 0.1f).coerceAtMost(5.0f),
                pastIssuesCount = (idx % 4) + 1,
                pastIssuesSummary = listOf(
                    "कस्टमर फ़ोन नहीं उठा रहा था (2 दिन पहले)",
                    "गलत पिन लोकेशन (पिछले हफ्ते)"
                ),
                isVerified = idx % 3 == 0,
                verifiedByAdmin = if (idx % 3 == 0) "अर्जुन मेहता (Admin)" else null,
                verifiedAt = if (idx % 3 == 0) "08 Dec, 11:20 AM" else null,
                interactedWithSupport = idx < 6,
                lastPingSecondsAgo = if (status == RiderStatus.STALE) 420 + idx * 25 else 4 + idx % 9
            )
        }
    }

    fun createCustomers(): List<Customer> {
        val names = listOf(
            "प्रिया नायर", "अंजलि शर्मा", "रोहन कपूर", "नेहा अग्रवाल", "सौरभ जैन",
            "पूजा देसाई", "सिद्धार्थ राव", "कविता मेहता", "आकाश बंसल", "मीनाक्षी अय्यर",
            "तनुज खन्ना", "शिल्पा रेड्डी", "अभिषेक दुबे", "ऋतु भार्गव", "विवेक सेन"
        )
        val addresses = listOf(
            "B-42, सुपरटेक कैप टाउन, सेक्टर 74",
            "फ्लैट 302, ब्लू रिज अपार्टमेंट, साकेत",
            "मकान नं. 19, ग्रीन पार्क एक्सटेंशन",
            "टावर C-804, एटीएस एडवांटेज, इंदिरापुरम",
            "D-112, लाजपत नगर पार्ट 2",
            "E-24, वसंत विहार, नई दिल्ली",
            "फ्लैट 1105, महागुन मॉडर्न, सेक्टर 78",
            "H-16, मालवीय नगर मेन मार्केट",
            "C-90, द्वारका सेक्टर 12",
            "A-7, मयूर विहार फेज 1",
            "B-15, करोल बाग, अजमल खान रोड",
            "फ्लैट 504, पार्श्वनाथ प्लाजा, रोहिणी",
            "G-12, जनकपुरी डिस्ट्रिक्ट सेंटर",
            "K-28, राजौरी गार्डन ब्लॉक K",
            "T-4, DLF फेज 3, गुरुग्राम"
        )
        return names.mapIndexed { idx, name ->
            val last4 = "${6200 + idx * 43}".takeLast(4)
            Customer(
                id = "CUST-${201 + idx}",
                name = name,
                phone = "+91 99102 $last4",
                maskedPhone = "+91 99*** **$last4",
                address = addresses[idx],
                location = GeoPoint(
                    x = (0.18f + (idx % 5) * 0.16f).coerceIn(0.12f, 0.88f),
                    y = (0.20f + (idx / 5) * 0.28f).coerceIn(0.15f, 0.86f)
                ),
                complaintCount = if (idx % 4 == 0) 3 else 1
            )
        }
    }

    fun createSuppliers(): List<Supplier> = listOf(
        Supplier(
            id = "SUP-301",
            shopName = "ताज़ा मार्ट वेयरहाउस (नोएडा)",
            ownerName = "रमेश गोयल",
            phone = "+91 98180 5110",
            maskedPhone = "+91 98*** **5110",
            warehouseAddress = "प्लॉट 14, सेक्टर 63 इंडस्ट्रियल एरिया",
            location = GeoPoint(0.76f, 0.30f),
            prepStatus = PrepStatus.DELAYED,
            currentIssue = "पैकिंग में 15 मिनट की देरी — ऑर्डर बैच ओवरलोड",
            pendingOrdersCount = 7
        ),
        Supplier(
            id = "SUP-302",
            shopName = "अन्नपूर्णा किचन हब",
            ownerName = "सुनील महाजन",
            phone = "+91 98180 6221",
            maskedPhone = "+91 98*** **6221",
            warehouseAddress = "शॉप 8, साकेत फूड कोर्ट",
            location = GeoPoint(0.42f, 0.72f),
            prepStatus = PrepStatus.PREPARING,
            currentIssue = "पनीर टिक्का स्टॉक कम, विकल्प कन्फर्म करना है",
            pendingOrdersCount = 4
        ),
        Supplier(
            id = "SUP-303",
            shopName = "मेडीकेयर एक्सप्रेस फार्मेसी",
            ownerName = "डॉ. पंकज त्रिपाठी",
            phone = "+91 98180 7332",
            maskedPhone = "+91 98*** **7332",
            warehouseAddress = "M-12, ग्रेटर कैलाश पार्ट 1",
            location = GeoPoint(0.56f, 0.54f),
            prepStatus = PrepStatus.READY,
            currentIssue = "UPI सेटलमेंट पेमेंट स्टेटस वेरिफाई करना है",
            pendingOrdersCount = 2
        ),
        Supplier(
            id = "SUP-304",
            shopName = "क्विकबास्केट डार्क स्टोर",
            ownerName = "नितिन अरोड़ा",
            phone = "+91 98180 8443",
            maskedPhone = "+91 98*** **8443",
            warehouseAddress = "बेसमेंट 2, इंदिरापुरम हैबिटेट",
            location = GeoPoint(0.68f, 0.22f),
            prepStatus = PrepStatus.DELAYED,
            currentIssue = "आटा 5kg स्टॉक खत्म, ग्राहक को रिफंड/बदलाव चाहिए",
            pendingOrdersCount = 9
        ),
        Supplier(
            id = "SUP-305",
            shopName = "रॉयल बेकरी एंड स्वीट्स",
            ownerName = "हर्षवर्धन सेठ",
            phone = "+91 98180 9554",
            maskedPhone = "+91 98*** **9554",
            warehouseAddress = "G-3, लाजपत नगर सेंट्रल मार्केट",
            location = GeoPoint(0.32f, 0.50f),
            prepStatus = PrepStatus.PREPARING,
            currentIssue = "केक ऑर्डर के लिए अतिरिक्त कोल्ड बॉक्स चाहिए",
            pendingOrdersCount = 3
        )
    )

    fun createAgents(): List<SupportAgent> = listOf(
        SupportAgent(
            id = "AGT-01",
            name = "साक्षी वर्मा",
            email = "sakshi.verma@ridehub.in",
            role = AgentRole.SENIOR_AGENT,
            status = AgentStatus.ONLINE,
            permissions = listOf("Voice", "3-Way Conf", "Cancel Order", "Address Fix", "Admin View"),
            shift = "09:00 AM - 06:00 PM",
            attendance = "उपस्थित (08:56 AM)",
            languages = listOf("Hindi", "English"),
            callsTakenToday = 34,
            avgCallSeconds = 112,
            resolvedToday = 28,
            resolvedThisMonth = 640,
            rating = 4.8f,
            isOnLiveCall = false
        ),
        SupportAgent(
            id = "AGT-02",
            name = "अर्जुन मेहता",
            email = "arjun.mehta@ridehub.in",
            role = AgentRole.ADMIN,
            status = AgentStatus.ONLINE,
            permissions = listOf("Full Admin", "Silent Listen", "Whisper", "Verify Rider", "Payouts"),
            shift = "09:00 AM - 06:00 PM",
            attendance = "उपस्थित (08:50 AM)",
            languages = listOf("Hindi", "English", "Punjabi"),
            callsTakenToday = 19,
            avgCallSeconds = 98,
            resolvedToday = 17,
            resolvedThisMonth = 510,
            rating = 4.9f,
            isOnLiveCall = false
        ),
        SupportAgent(
            id = "AGT-03",
            name = "पूजा चौधरी",
            email = "pooja.ch@ridehub.in",
            role = AgentRole.AGENT,
            status = AgentStatus.ONLINE,
            permissions = listOf("Voice", "Chat", "Retry Delivery"),
            shift = "10:00 AM - 07:00 PM",
            attendance = "उपस्थित (09:58 AM)",
            languages = listOf("Hindi", "English", "Marathi"),
            callsTakenToday = 41,
            avgCallSeconds = 126,
            resolvedToday = 35,
            resolvedThisMonth = 790,
            rating = 4.7f,
            isOnLiveCall = true,
            liveCallWith = "विकास यादव (RDR-103)"
        ),
        SupportAgent(
            id = "AGT-04",
            name = "कपिल देव शर्मा",
            email = "kapil.sharma@ridehub.in",
            role = AgentRole.SUPERVISOR,
            status = AgentStatus.ONLINE,
            permissions = listOf("Escalations", "Silent Listen", "Whisper", "Cancel Order"),
            shift = "08:00 AM - 05:00 PM",
            attendance = "उपस्थित (07:55 AM)",
            languages = listOf("Hindi", "English"),
            callsTakenToday = 26,
            avgCallSeconds = 105,
            resolvedToday = 24,
            resolvedThisMonth = 615,
            rating = 4.85f,
            isOnLiveCall = true,
            liveCallWith = "ताज़ा मार्ट (SUP-301)"
        ),
        SupportAgent(
            id = "AGT-05",
            name = "दिव्या कृष्णन",
            email = "divya.k@ridehub.in",
            role = AgentRole.AGENT,
            status = AgentStatus.BREAK,
            permissions = listOf("Voice", "Chat", "Address Fix"),
            shift = "12:00 PM - 09:00 PM",
            attendance = "ब्रेक पर (15 मिनट)",
            languages = listOf("English", "Tamil", "Hindi"),
            callsTakenToday = 22,
            avgCallSeconds = 118,
            resolvedToday = 19,
            resolvedThisMonth = 480,
            rating = 4.6f
        ),
        SupportAgent(
            id = "AGT-06",
            name = "मोहम्मद आरिफ",
            email = "arif.m@ridehub.in",
            role = AgentRole.AGENT,
            status = AgentStatus.OFFLINE,
            permissions = listOf("Voice", "Chat"),
            shift = "02:00 PM - 11:00 PM",
            attendance = "शिफ्ट आगामी",
            languages = listOf("Hindi", "Urdu", "English"),
            callsTakenToday = 14,
            avgCallSeconds = 132,
            resolvedToday = 12,
            resolvedThisMonth = 395,
            rating = 4.5f
        )
    )

    fun createTickets(
        riders: List<Rider>,
        customers: List<Customer>,
        suppliers: List<Supplier>,
        agents: List<SupportAgent>
    ): List<SupportTicket> {
        val categories = IssueCategory.entries
        val dates = listOf("आज", "आज", "आज", "कल", "07 Dec")
        return (1..30).map { i ->
            val ticketId = "TKT-${4000 + i}"
            val orderId = "ORD-${8800 + i}"
            val type = when {
                i % 5 == 0 -> UserType.SUPPLIER
                i % 3 == 0 -> UserType.CUSTOMER
                else -> UserType.RIDER
            }
            val rider = riders[(i - 1) % riders.size]
            val customer = customers[(i - 1) % customers.size]
            val supplier = suppliers[(i - 1) % suppliers.size]
            val agent = agents[(i - 1) % agents.size]

            val requesterId = when (type) {
                UserType.RIDER -> rider.id
                UserType.CUSTOMER -> customer.id
                UserType.SUPPLIER -> supplier.id
            }
            val requesterName = when (type) {
                UserType.RIDER -> rider.name
                UserType.CUSTOMER -> customer.name
                UserType.SUPPLIER -> supplier.shopName
            }
            val priority = when {
                i == 2 || i == 11 -> Priority.SOS
                i % 4 == 0 -> Priority.HIGH
                i % 3 == 0 -> Priority.LOW
                else -> Priority.MEDIUM
            }
            val category = when {
                priority == Priority.SOS -> IssueCategory.RIDER_SOS
                type == UserType.SUPPLIER && i % 2 == 0 -> IssueCategory.PREP_DELAY
                type == UserType.SUPPLIER -> IssueCategory.STOCK_OUT
                i == 1 -> IssueCategory.CUSTOMER_UNREACHABLE
                else -> categories[(i - 1) % categories.size]
            }
            val status = when {
                i <= 6 -> TicketStatus.OPEN
                i <= 11 -> TicketStatus.IN_PROGRESS
                i <= 14 -> TicketStatus.ESCALATED
                i <= 27 -> TicketStatus.RESOLVED
                else -> TicketStatus.REOPENED
            }
            val orderStatus = when (status) {
                TicketStatus.RESOLVED -> "Delivered"
                TicketStatus.ESCALATED -> "On Hold"
                else -> if (type == UserType.SUPPLIER) "Preparing at Hub" else "Out for Delivery"
            }

            val calls = listOf(
                CallLogEntry("cl_${i}_1", rider.name, customer.name, "10:${10 + (i % 40)} AM", "00:00 (उत्तर नहीं)", false),
                CallLogEntry("cl_${i}_2", rider.name, customer.name, "10:${13 + (i % 40)} AM", "00:00 (उत्तर नहीं)", false)
            )
            val chats = listOf(
                ChatMessage("cm_${i}_1", rider.name, "Rider", "नमस्ते, मैं आपके गेट पर पहुँच गया हूँ।", "10:11 AM", "HI"),
                ChatMessage("cm_${i}_2", rider.name, "Rider", "कृपया कॉल उठाएं या गेट पास कन्फर्म करें।", "10:14 AM", "HI"),
                ChatMessage("cm_${i}_3", customer.name, "Customer", "2 मिनट रुकिए, मैं नीचे आ रही हूँ / गार्ड को दे दीजिए।", "10:16 AM", "HI")
            )

            SupportTicket(
                id = ticketId,
                orderId = orderId,
                orderStatus = orderStatus,
                requesterType = type,
                requesterId = requesterId,
                requesterName = requesterName,
                priority = priority,
                status = status,
                category = category,
                dateLabel = dates[i % dates.size],
                createdTime = "${9 + (i % 9)}:${10 + (i * 3) % 48} AM",
                createdMillisAgo = if (i <= 3) 145_000L else 45_000L,
                riderId = rider.id,
                customerId = customer.id,
                supplierId = if (type == UserType.SUPPLIER) supplier.id else null,
                assignedAgentId = agent.id,
                callHistory = calls,
                chatHistory = chats,
                resolutionReason = if (status == TicketStatus.RESOLVED) ResolutionReason.REDELIVERED else null,
                resolutionNote = if (status == TicketStatus.RESOLVED) "कस्टमर से 3-वे कॉल पर बात हुई, पार्सल सुरक्षित डिलीवर हुआ।" else null,
                repeatComplaintCount = if (i % 4 == 1) 3 else 1,
                escalatedTo = if (status == TicketStatus.ESCALATED) "कपिल देव शर्मा (Supervisor)" else null
            )
        }
    }

    fun createQueueItems(tickets: List<SupportTicket>): List<QueueItem> =
        tickets.filter { it.status == TicketStatus.OPEN || it.status == TicketStatus.IN_PROGRESS }
            .take(5)
            .mapIndexed { idx, t ->
                QueueItem(
                    id = "Q-${idx + 1}",
                    ticketId = t.id,
                    requesterType = t.requesterType,
                    requesterName = t.requesterName,
                    priority = t.priority,
                    category = t.category,
                    waitSeconds = if (idx == 0) 138 else 25 + idx * 28,
                    assignedAgentName = if (idx % 2 == 0) "साक्षी वर्मा" else "पूजा चौधरी",
                    autoReassignInSeconds = 12 + idx * 4
                )
            }

    fun createMissedCalls(): List<MissedCallItem> = listOf(
        MissedCallItem("MC-1", "विकास यादव", UserType.RIDER, "+91 98*** **4174", "ORD-8803", "2 मिनट पहले", "नेटवर्क ड्रॉप", "TKT-4003"),
        MissedCallItem("MC-2", "रोहन कपूर", UserType.CUSTOMER, "+91 99*** **6286", "ORD-8806", "6 मिनट पहले", "एजेंट व्यस्त था", "TKT-4006"),
        MissedCallItem("MC-3", "ताज़ा मार्ट वेयरहाउस", UserType.SUPPLIER, "+91 98*** **5110", "ORD-8805", "11 मिनट पहले", "रिंग टाइमआउट", "TKT-4005"),
        MissedCallItem("MC-4", "दीपक सिंह", UserType.RIDER, "+91 98*** **4248", "ORD-8808", "18 मिनट पहले", "कॉल कट गई", "TKT-4008")
    )

    fun createCallRecordings(tickets: List<SupportTicket>): List<CallRecordingItem> =
        tickets.take(6).mapIndexed { idx, t ->
            CallRecordingItem(
                id = "REC-${901 + idx}",
                ticketId = t.id,
                orderId = t.orderId,
                agentName = if (idx % 2 == 0) "साक्षी वर्मा" else "पूजा चौधरी",
                participantName = t.requesterName,
                participantType = t.requesterType,
                durationLabel = "0${1 + idx % 3}:${18 + idx * 7}",
                dateLabel = "आज, ${10 + idx}:15 AM",
                locationLabel = "नोएडा सेक्टर ${18 + idx * 4}",
                locationPoint = GeoPoint(0.25f + idx * 0.11f, 0.30f + (idx % 3) * 0.22f),
                chatSnippet = t.chatHistory,
                resolutionSummary = t.resolutionNote ?: "3-वे कॉल के बाद पता कन्फर्म किया गया और डिलीवरी पूरी हुई।"
            )
        }

    fun createAuditLogs(): List<AuditLogEntry> = listOf(
        AuditLogEntry("AUD-1", "अर्जुन मेहता (Admin)", "राइडर वेरिफाई किया", "RDR-101 (राहुल शर्मा)", "आज, 11:20 AM"),
        AuditLogEntry("AUD-2", "साक्षी वर्मा", "3-वे कॉन्फ़्रेंस समाप्त व टिकट बंद", "TKT-4015 (+₹0.40)", "आज, 10:55 AM"),
        AuditLogEntry("AUD-3", "कपिल देव शर्मा", "साइलेंट लिसन शुरू किया", "पूजा चौधरी लाइव कॉल", "आज, 10:42 AM"),
        AuditLogEntry("AUD-4", "ऑटो-डिस्पैच सिस्टम", "15s नो-रिस्पॉन्स पर रीअसाइन", "TKT-4004 -> पूजा चौधरी", "आज, 10:30 AM"),
        AuditLogEntry("AUD-5", "पूजा चौधरी", "पता सुधार अपडेट किया", "ORD-8809 (सेक्टर 74)", "आज, 10:12 AM")
    )

    fun createRatings(): List<RatingEntry> = listOf(
        RatingEntry("RAT-1", "राहुल शर्मा", UserType.RIDER, "साक्षी वर्मा", "TKT-4015", 5, "बहुत जल्दी कस्टमर से बात करवा दी, धन्यवाद!", "आज, 11:02 AM"),
        RatingEntry("RAT-2", "प्रिया नायर", UserType.CUSTOMER, "साक्षी वर्मा", "TKT-4018", 5, "पता तुरंत अपडेट हो गया और ऑर्डर मिल गया।", "आज, 10:35 AM"),
        RatingEntry("RAT-3", "अमित वर्मा", UserType.RIDER, "पूजा चौधरी", "TKT-4019", 4, "अच्छा सपोर्ट मिला, कॉल क्लियर थी।", "आज, 09:50 AM"),
        RatingEntry("RAT-4", "ताज़ा मार्ट", UserType.SUPPLIER, "कपिल देव शर्मा", "TKT-4020", 5, "स्टॉक इश्यू तुरंत हल हो गया।", "कल, 06:15 PM"),
        RatingEntry("RAT-5", "नेहा अग्रवाल", UserType.CUSTOMER, "साक्षी वर्मा", "TKT-4022", 5, "Polite and helpful support agent.", "कल, 04:40 PM")
    )

    fun createNotifications(): List<AppNotification> = listOf(
        AppNotification(
            id = "N-1",
            titleHi = "लंबित कॉल चेतावनी (>2 मिनट)",
            titleEn = "Pending Call Alert (>2 min)",
            bodyHi = "TKT-4001 कतार में 2 मिनट 18 सेकंड से प्रतीक्षा कर रहा है।",
            bodyEn = "TKT-4001 has been waiting in queue for 2m 18s.",
            timeLabel = "अभी",
            isUrgent = true
        ),
        AppNotification(
            id = "N-2",
            titleHi = "ऑटो-रीअसाइन पूरा हुआ",
            titleEn = "Auto-Reassign Triggered",
            bodyHi = "15 सेकंड में उत्तर न मिलने पर TKT-4004 पूजा को ट्रांसफर हुआ।",
            bodyEn = "TKT-4004 was reassigned to Pooja after 15s timeout.",
            timeLabel = "8 मिनट पहले"
        ),
        AppNotification(
            id = "N-3",
            titleHi = "नई 5★ रेटिंग मिली!",
            titleEn = "New 5★ Rating Received!",
            bodyHi = "राहुल शर्मा (राइडर) ने आपकी सहायता को 5 स्टार दिए।",
            bodyEn = "Rahul Sharma (Rider) rated your support 5 stars.",
            timeLabel = "25 मिनट पहले"
        ),
        AppNotification(
            id = "N-4",
            titleHi = "कमाई अपडेट",
            titleEn = "Earnings Updated",
            bodyHi = "आज के 28 हल टास्क पर ₹11.20 जुड़े।",
            bodyEn = "₹11.20 credited for 28 resolved tasks today.",
            timeLabel = "1 घंटा पहले"
        )
    )
}
