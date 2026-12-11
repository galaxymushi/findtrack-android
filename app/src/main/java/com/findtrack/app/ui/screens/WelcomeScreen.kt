package com.findtrack.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Bluetooth
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Speaker
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.findtrack.app.ui.FindTrackViewModel
import com.findtrack.app.ui.theme.GreenPrimary
import com.findtrack.app.ui.theme.GreenSoftBg
import com.findtrack.app.ui.theme.TextPrimary
import com.findtrack.app.ui.theme.TextSecondary
import com.findtrack.app.ui.theme.TextTertiary
import kotlin.math.cos
import kotlin.math.sin

private val WelcomeTop = Color(0xFF0B3D25)
private val WelcomeMid = Color(0xFF155E38)
private val WelcomeEnd = Color(0xFF23864C)

/** Steps of the first-run flow. */
private enum class OnboardingStep { WELCOME, ACCOUNT, VERIFY, ACCESS }

private enum class LegalDoc { TERMS, PRIVACY }

/**
 * First-run flow, the same order big apps use:
 * 1. A short welcome page that says what the app does.
 * 2. An account (Clerk): email, password, consent to the terms and privacy.
 * 3. The email code, when Clerk asks for it.
 * 4. A clear "why" before the system permission dialogs.
 *
 * With no Clerk key in the build the account step explains that sign-in is off
 * and offers offline use, so the app never becomes unusable.
 */
@Composable
fun WelcomeScreen(vm: FindTrackViewModel, onFinish: () -> Unit) {
    val context = LocalContext.current
    val welcomeSeen by vm.welcomeSeen.collectAsStateWithLifecycle()
    val signedIn by vm.signedIn.collectAsStateWithLifecycle()
    val busy by vm.authBusy.collectAsStateWithLifecycle()
    val error by vm.authError.collectAsStateWithLifecycle()
    val needsCode by vm.authNeedsCode.collectAsStateWithLifecycle()

    var step by remember(welcomeSeen) {
        mutableStateOf(
            if (welcomeSeen == true) OnboardingStep.ACCOUNT else OnboardingStep.WELCOME
        )
    }
    var signInMode by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    var acceptedTerms by rememberSaveable { mutableStateOf(false) }
    var acceptedPrivacy by rememberSaveable { mutableStateOf(false) }
    var acceptedAge by rememberSaveable { mutableStateOf(false) }
    var legalDoc by remember { mutableStateOf<LegalDoc?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) vm.onLocationPermissionPossiblyGranted()
        vm.finishOnboarding()
        onFinish()
    }

    // Clerk answered: move the flow forward.
    LaunchedEffect(needsCode, signedIn) {
        if (signedIn && (step == OnboardingStep.ACCOUNT || step == OnboardingStep.VERIFY)) {
            step = OnboardingStep.ACCESS
        } else if (needsCode && step == OnboardingStep.ACCOUNT) {
            step = OnboardingStep.VERIFY
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(WelcomeTop, WelcomeMid, WelcomeEnd)))
    ) {
        DecorativeRings()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            when (step) {
                OnboardingStep.WELCOME -> WelcomeStep(
                    onStart = {
                        vm.markWelcomeSeen()
                        step = OnboardingStep.ACCOUNT
                    },
                    onSignIn = {
                        vm.markWelcomeSeen()
                        signInMode = true
                        step = OnboardingStep.ACCOUNT
                    }
                )

                OnboardingStep.ACCOUNT -> AccountStep(
                    vm = vm,
                    signInMode = signInMode,
                    email = email,
                    password = password,
                    name = name,
                    busy = busy,
                    error = error,
                    acceptedTerms = acceptedTerms,
                    acceptedPrivacy = acceptedPrivacy,
                    acceptedAge = acceptedAge,
                    onEmail = { email = it; vm.clearAuthError() },
                    onPassword = { password = it; vm.clearAuthError() },
                    onName = { name = it },
                    onTerms = { acceptedTerms = it },
                    onPrivacy = { acceptedPrivacy = it },
                    onAge = { acceptedAge = it },
                    onShowTerms = { legalDoc = LegalDoc.TERMS },
                    onShowPrivacy = { legalDoc = LegalDoc.PRIVACY },
                    onToggleMode = {
                        signInMode = !signInMode
                        vm.resetAuthFlow()
                    },
                    onBack = {
                        vm.resetAuthFlow()
                        step = OnboardingStep.WELCOME
                    },
                    onContinueOffline = {
                        vm.markWelcomeSeen()
                        step = OnboardingStep.ACCESS
                    }
                )

                OnboardingStep.VERIFY -> VerifyStep(
                    email = email,
                    code = code,
                    busy = busy,
                    error = error,
                    onCode = { code = it.take(6); vm.clearAuthError() },
                    onVerify = { vm.verifyEmailCode(code) },
                    onResend = { vm.resendEmailCode() },
                    onBack = {
                        vm.resetAuthFlow()
                        step = OnboardingStep.ACCOUNT
                    }
                )

                OnboardingStep.ACCESS -> AccessStep(
                    onAllow = { permissionLauncher.launch(vm.requiredPermissions()) },
                    onSkip = {
                        vm.finishOnboarding()
                        onFinish()
                    }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    legalDoc?.let { doc ->
        LegalDialog(doc = doc, onClose = { legalDoc = null })
    }
}

// ------------------------------------------------------------------ step 1

@Composable
private fun WelcomeStep(onStart: () -> Unit, onSignIn: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Place,
                contentDescription = null,
                tint = GreenPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = "FindTrack",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.padding(start = 10.dp)
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {
        HeroRadar()
    }

    Spacer(modifier = Modifier.height(18.dp))

    Text(
        text = "Find your devices.\nStay connected.",
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 38.sp
    )
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = "FindTrack finds the Bluetooth devices near you and shows how far away they are. No guesswork.",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.82f)
    )

    Spacer(modifier = Modifier.height(20.dp))

    FeatureLine(Icons.Outlined.Bluetooth, "Find nearby devices in seconds")
    FeatureLine(Icons.Outlined.Speaker, "See the distance and get an alert")
    FeatureLine(Icons.Outlined.Lock, "Your places stay private")

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = onStart,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = GreenPrimary
        )
    ) {
        Text("Get started", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
    Spacer(modifier = Modifier.height(4.dp))
    TextButton(onClick = onSignIn, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "I already have an account",
            color = Color.White.copy(alpha = 0.9f),
            style = MaterialTheme.typography.labelLarge
        )
    }
    Text(
        text = "Free to use. We ask for an account so your devices and places are safe if you lose this phone.",
        style = MaterialTheme.typography.bodySmall,
        color = Color.White.copy(alpha = 0.6f),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun FeatureLine(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

// ------------------------------------------------------------------ step 2

@Composable
private fun AccountStep(
    vm: FindTrackViewModel,
    signInMode: Boolean,
    email: String,
    password: String,
    name: String,
    busy: Boolean,
    error: String?,
    acceptedTerms: Boolean,
    acceptedPrivacy: Boolean,
    acceptedAge: Boolean,
    onEmail: (String) -> Unit,
    onPassword: (String) -> Unit,
    onName: (String) -> Unit,
    onTerms: (Boolean) -> Unit,
    onPrivacy: (Boolean) -> Unit,
    onAge: (Boolean) -> Unit,
    onShowTerms: () -> Unit,
    onShowPrivacy: () -> Unit,
    onToggleMode: () -> Unit,
    onBack: () -> Unit,
    onContinueOffline: () -> Unit
) {
    val emailOk = email.contains("@") && email.length >= 5
    val passwordOk = password.length >= 8
    val consentOk = signInMode || (acceptedTerms && acceptedPrivacy && acceptedAge)
    val canSubmit = emailOk && passwordOk && consentOk && !busy

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }
        Text(
            text = if (signInMode) "Welcome back" else "Create your account",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = if (signInMode) {
            "Sign in to keep your saved devices and places."
        } else {
            "One account keeps your devices, places and alerts together. It takes a minute."
        },
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.82f)
    )

    Spacer(modifier = Modifier.height(18.dp))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(18.dp)
    ) {
        if (!vm.authConfigured) {
            Text(
                text = "Sign-in is not set up in this build",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Add your Clerk publishable key to turn on accounts. You can use FindTrack offline for now.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onContinueOffline,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) {
                Text("Continue without an account")
            }
            return
        }

        if (!signInMode) {
            OutlinedTextField(
                value = name,
                onValueChange = onName,
                label = { Text("Your name (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        OutlinedTextField(
            value = email,
            onValueChange = onEmail,
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = onPassword,
            label = { Text("Password (8 or more characters)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        if (!signInMode) {
            Spacer(modifier = Modifier.height(14.dp))
            ConsentRow(
                checked = acceptedAge,
                text = "I am 13 or older.",
                onCheckedChange = onAge
            )
            ConsentRow(
                checked = acceptedTerms,
                text = "I agree to the Terms of use.",
                onCheckedChange = onTerms,
                linkText = "Read",
                onLink = onShowTerms
            )
            ConsentRow(
                checked = acceptedPrivacy,
                text = "I agree to the Privacy Policy.",
                onCheckedChange = onPrivacy,
                linkText = "Read",
                onLink = onShowPrivacy
            )
            Text(
                text = "We never sell your data and we show no ads.",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary,
                modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
            )
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFC0392B)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = {
                if (signInMode) vm.signInAccount(email, password)
                else vm.createAccount(email, password)
            },
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
        ) {
            if (busy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (signInMode) "Sign in" else "Create account",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        TextButton(
            onClick = onToggleMode,
            modifier = Modifier.fillMaxWidth(),
            enabled = !busy
        ) {
            Text(
                text = if (signInMode) {
                    "New here? Create an account"
                } else {
                    "I already have an account"
                },
                style = MaterialTheme.typography.labelLarge,
                color = GreenPrimary
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Outlined.Security,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = "Your password is handled by Clerk. FindTrack never sees it.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun ConsentRow(
    checked: Boolean,
    text: String,
    onCheckedChange: (Boolean) -> Unit,
    linkText: String? = null,
    onLink: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = GreenPrimary,
                uncheckedColor = TextTertiary
            )
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (linkText != null && onLink != null) {
            Text(
                text = linkText,
                style = MaterialTheme.typography.labelMedium,
                color = GreenPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .padding(start = 6.dp)
                    .clickable { onLink() }
            )
        }
    }
}

// ------------------------------------------------------------------ step 3

@Composable
private fun VerifyStep(
    email: String,
    code: String,
    busy: Boolean,
    error: String?,
    onCode: (String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onBack: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }
        Text(
            text = "Check your email",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = "We sent a 6-digit code to $email. Enter it below to finish.",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.82f)
    )

    Spacer(modifier = Modifier.height(18.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(18.dp)
    ) {
        OutlinedTextField(
            value = code,
            onValueChange = onCode,
            label = { Text("Code") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFC0392B)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Button(
            onClick = onVerify,
            enabled = code.length >= 4 && !busy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
        ) {
            if (busy) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Verify", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
        }
        TextButton(onClick = onResend, modifier = Modifier.fillMaxWidth()) {
            Text("Send a new code", color = GreenPrimary)
        }
    }
}

// ------------------------------------------------------------------ step 4

@Composable
private fun AccessStep(onAllow: () -> Unit, onSkip: () -> Unit) {
    Spacer(modifier = Modifier.height(20.dp))
    Box(
        modifier = Modifier
            .size(74.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(3.dp, Color.White.copy(alpha = 0.4f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Security,
            contentDescription = null,
            tint = GreenPrimary,
            modifier = Modifier.size(36.dp)
        )
    }
    Spacer(modifier = Modifier.height(18.dp))
    Text(
        text = "One last step",
        style = MaterialTheme.typography.headlineSmall,
        color = Color.White,
        fontWeight = FontWeight.SemiBold
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "FindTrack needs three permissions. Android will ask you next. We tell you why first.",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.82f)
    )

    Spacer(modifier = Modifier.height(20.dp))
    AccessLine(
        Icons.Outlined.Bluetooth,
        "Nearby devices",
        "Scan for Bluetooth devices. This does not give your location."
    )
    AccessLine(
        Icons.Outlined.Place,
        "Location",
        "Save where you last saw a device, so History and the map work."
    )
    AccessLine(
        Icons.Outlined.NotificationsActive,
        "Notifications",
        "Show the tracking card and the out-of-range alert."
    )

    Spacer(modifier = Modifier.height(24.dp))
    Button(
        onClick = onAllow,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = GreenPrimary
        )
    ) {
        Text("Allow access", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
    TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Not now",
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun AccessLine(icon: ImageVector, title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.75f)
            )
        }
    }
}

// ------------------------------------------------------------------- parts

@Composable
private fun HeroRadar() {
    val transition = rememberInfiniteTransition(label = "welcomeRadar")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = Color.White.copy(alpha = 0.08f), radius = radius)
            listOf(0.72f, 0.46f, 0.22f).forEach { fraction ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = radius * fraction,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            rotate(sweep) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.32f)
                        ),
                        center = center
                    ),
                    startAngle = 0f,
                    sweepAngle = 70f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)
                )
            }
            listOf(210f to 0.62f, 305f to 0.40f, 120f to 0.76f).forEach { (angle, fraction) ->
                val rad = Math.toRadians(angle.toDouble())
                drawCircle(
                    color = Color.White.copy(alpha = 0.6f),
                    radius = 4.dp.toPx(),
                    center = Offset(
                        center.x + (cos(rad) * radius * fraction).toFloat(),
                        center.y + (sin(rad) * radius * fraction).toFloat()
                    )
                )
            }
        }
        Box(
            modifier = Modifier
                .size((84.dp * pulse))
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Bluetooth,
                contentDescription = null,
                tint = GreenPrimary,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
private fun DecorativeRings() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = w * 0.75f,
            center = Offset(w * 0.9f, h * 0.06f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = w * 0.55f,
            center = Offset(w * 0.05f, h * 0.92f)
        )
    }
}

@Composable
private fun LegalDialog(doc: LegalDoc, onClose: () -> Unit) {
    val title = when (doc) {
        LegalDoc.TERMS -> "Terms of use"
        LegalDoc.PRIVACY -> "Privacy Policy"
    }
    val body = when (doc) {
        LegalDoc.TERMS ->
            "FindTrack helps you find Bluetooth devices. Use it only on devices that you own " +
                "or that you have permission to track.\n\n" +
                "Distance is estimated from signal strength. It can be wrong. The predicted " +
                "pin can be wrong. Do not use FindTrack for safety, emergency or security " +
                "decisions.\n\n" +
                "The app is provided as is, without a warranty. You can stop using it at any " +
                "time and delete your account."

        LegalDoc.PRIVACY ->
            "What we store in the cloud:\n" +
                "• Your email address and name, through Clerk (sign-in).\n" +
                "• The names and addresses of devices you save, through Convex.\n\n" +
                "What stays on your phone:\n" +
                "• Bluetooth scans and signal readings.\n" +
                "• Your location history and saved places.\n\n" +
                "We never sell your data. We show no ads. You can sign out, and you can ask " +
                "us to delete your account and its rows at any time."
    }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Close", color = GreenPrimary)
            }
        }
    )
}
