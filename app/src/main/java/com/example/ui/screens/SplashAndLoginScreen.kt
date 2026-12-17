package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.components.BouncePrimaryButton
import com.example.ui.components.LanguageTogglePill
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AnimatedSplashScreen(onFinished: () -> Unit) {
    val strings = LocalStrings.current
    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val bikeProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(600))
    }
    LaunchedEffect(Unit) {
        logoScale.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
        bikeProgress.animateTo(1f, tween(1350, easing = FastOutSlowInEasing))
        delay(320)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(RideBlueDeep, RideBluePrimary, RideBlueVibrant)
                )
            )
            .safeDrawingPadding()
    ) {
        // Subtle blue-white geometric rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.85f, size.height * 0.14f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = size.width * 0.50f,
                center = Offset(size.width * 0.15f, size.height * 0.88f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = Color.White,
                shadowElevation = 18.dp,
                modifier = Modifier
                    .size(112.dp)
                    .scale(logoScale.value)
                    .alpha(logoAlpha.value)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_fg_1796833615438),
                    contentDescription = "RideHub Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "RideHub",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.alpha(logoAlpha.value)
            )
            Text(
                text = strings.appSubtitle,
                style = MaterialTheme.typography.titleMedium,
                color = RideBlueSoft,
                modifier = Modifier.alpha(logoAlpha.value)
            )

            Spacer(Modifier.height(42.dp))

            // Animated Bike riding across a glowing route line
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            ) {
                val trackWidth = maxWidth - 42.dp
                val bikeOffsetX = trackWidth * bikeProgress.value

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    val y = size.height * 0.68f
                    // Base dashed route
                    drawLine(
                        color = Color.White.copy(alpha = 0.30f),
                        start = Offset(20f, y),
                        end = Offset(size.width - 20f, y),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))
                    )
                    // Completed route trail
                    val currentX = 20f + (size.width - 40f) * bikeProgress.value
                    drawLine(
                        color = Color.White,
                        start = Offset(20f, y),
                        end = Offset(currentX, y),
                        strokeWidth = 4.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    // Start & End waypoints
                    drawCircle(color = Color.White, radius = 7.dp.toPx(), center = Offset(20f, y))
                    drawCircle(
                        color = if (bikeProgress.value > 0.94f) StatusGreen else Color.White.copy(alpha = 0.6f),
                        radius = 7.dp.toPx(),
                        center = Offset(size.width - 20f, y)
                    )
                }

                // Riding Bike Icon
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .offset(x = bikeOffsetX, y = 4.dp)
                        .size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.TwoWheeler,
                            contentDescription = "Delivery Bike",
                            tint = RideBluePrimary,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.splashTagline,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun LoginScreen(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onLogin: (String) -> Unit,
    onGoogleSignIn: () -> Unit
) {
    val strings = LocalStrings.current
    var email by remember { mutableStateOf("sakshi.verma@ridehub.in") }
    var password by remember { mutableStateOf("ridehub@123") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IceWhite)
            .verticalScroll(rememberScrollState())
    ) {
        // Blue Hero Top
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(listOf(RideBluePrimary, RideBlueVibrant)),
                    shape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp)
                )
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon_fg_1796833615438),
                                contentDescription = "RideHub",
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "RideHub",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = strings.appSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = RideBlueSoft
                            )
                        }
                    }
                    LanguageTogglePill(
                        currentLanguage = language,
                        onToggle = onToggleLanguage,
                        lightOnBlue = true
                    )
                }

                Spacer(Modifier.height(26.dp))
                Text(
                    text = strings.loginTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = strings.loginSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.88f)
                )
                Spacer(Modifier.height(10.dp))
            }
        }

        // Login Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .align(Alignment.CenterHorizontally)
                .padding(20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = PureWhite,
                border = BorderStroke(1.dp, RideBlueBorder),
                shadowElevation = 4.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Real Google Sign-In Button (Mandatory Firebase Auth Integration)
                    OutlinedButton(
                        onClick = onGoogleSignIn,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, RideBluePrimary),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = PureWhite, contentColor = InkNavy),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("google_sign_in_btn")
                    ) {
                        Icon(Icons.Rounded.AccountCircle, null, tint = RideBluePrimary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (language == AppLanguage.HINDI) "Google से साइन इन करें (Firebase Auth)" else "Sign in with Google (Firebase Auth)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = RideBlueBorder)
                    Spacer(Modifier.height(16.dp))

                    // Quick Demo Role Switcher
                    Text(
                        text = if (language == AppLanguage.HINDI) "डेमो प्रोफ़ाइल चुनें:" else "Quick Demo Profile:",
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateBlue
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = email.contains("sakshi"),
                            onClick = { email = "sakshi.verma@ridehub.in" },
                            label = { Text(if (language == AppLanguage.HINDI) "साक्षी (Agent)" else "Sakshi (Agent)") },
                            leadingIcon = { Icon(Icons.Rounded.SupportAgent, null, Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("demo_profile_agent")
                        )
                        FilterChip(
                            selected = email.contains("arjun"),
                            onClick = { email = "arjun.mehta@ridehub.in" },
                            label = { Text(if (language == AppLanguage.HINDI) "अर्जुन (Admin)" else "Arjun (Admin)") },
                            leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, null, Modifier.size(16.dp)) },
                            modifier = Modifier.testTag("demo_profile_admin")
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(strings.agentIdLabel) },
                        leadingIcon = { Icon(Icons.Rounded.Badge, null, tint = RideBluePrimary) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input")
                    )

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(strings.passwordLabel) },
                        leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = RideBluePrimary) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_password_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = RideBlueMist,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Icon(Icons.Rounded.Info, null, tint = RideBluePrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = strings.demoCredsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = RideBlueDeep
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    BouncePrimaryButton(
                        text = strings.loginButton,
                        icon = Icons.Rounded.Login,
                        onClick = { onLogin(email) },
                        modifier = Modifier.fillMaxWidth(),
                        tag = "login_submit_button"
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            // Platform feature highlight strip
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FeatureMiniPill(Icons.Rounded.HeadsetMic, "WebRTC Voice", Modifier.weight(1f))
                FeatureMiniPill(Icons.Rounded.Map, "Ola Maps Live", Modifier.weight(1f))
                FeatureMiniPill(Icons.Rounded.CurrencyRupee, "₹0.40/Task", Modifier.weight(1f))
            }
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun FeatureMiniPill(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, RideBlueBorder),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = RideBluePrimary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = InkNavy, fontWeight = FontWeight.SemiBold)
        }
    }
}
