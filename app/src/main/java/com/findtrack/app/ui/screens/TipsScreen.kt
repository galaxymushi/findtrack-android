package com.findtrack.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.findtrack.app.ui.components.BackTopBar
import com.findtrack.app.ui.components.SectionCard
import com.findtrack.app.ui.theme.GreenPrimary
import com.findtrack.app.ui.theme.GreenSoftBg
import com.findtrack.app.ui.theme.PageBg
import com.findtrack.app.ui.theme.TextPrimary
import com.findtrack.app.ui.theme.TextSecondary

/**
 * Short, plain-language guide: why distance is rough, what costs battery and
 * how the alerts work. Everything is offline text — no network, no logging.
 */
@Composable
fun TipsScreen(onBack: () -> Unit, contentPadding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .padding(contentPadding)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        BackTopBar(title = "Tips & accuracy", onBack = onBack)
        Text(
            text = "How to get a good result",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
        )

        TipCard(
            icon = Icons.Outlined.SignalCellularAlt,
            title = "Distance is an estimate",
            body = "Bluetooth signal strength goes down with distance, but walls, " +
                "water bottles, people and even your hand also block it. The meter " +
                "is a guide, not a tape measure.\n\n" +
                "Walk a few steps and watch the trend: a rising signal means you " +
                "are getting closer. Trust the direction, not the exact number."
        )
        Spacer(modifier = Modifier.height(12.dp))
        TipCard(
            icon = Icons.Outlined.BatterySaver,
            title = "Save battery when you can",
            body = "Settings → Scan speed → Battery saver scans in short bursts. " +
                "Use Fast only when you are actively looking for a device. Close " +
                "tracking when you are done — the notification shows a Stop button."
        )
        Spacer(modifier = Modifier.height(12.dp))
        TipCard(
            icon = Icons.Outlined.NotificationsActive,
            title = "Let the app warn you",
            body = "Settings → Alerts:\n" +
                "• Signal lost tells you when a tracked device goes out of range.\n" +
                "• Left behind learns the signal while the device is next to you, " +
                "then warns you when it drops far below that level.\n\n" +
                "Both need the notification permission."
        )
        Spacer(modifier = Modifier.height(12.dp))
        TipCard(
            icon = Icons.Outlined.Shield,
            title = "Your data stays here",
            body = "FindTrack has no account and no server. Devices, history and " +
                "settings are stored on this phone only. The app works in " +
                "airplane mode, except for map tiles and the update check."
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun TipCard(icon: ImageVector, title: String, body: String) {
    SectionCard {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(GreenSoftBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }
    }
}
