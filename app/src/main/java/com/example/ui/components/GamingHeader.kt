package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceProfile
import com.example.ui.theme.ImmersiveCardBorder
import com.example.ui.theme.ImmersiveCyanGlow
import com.example.ui.theme.ImmersiveGreenSuccess
import com.example.ui.theme.ImmersiveIndigoPrimary
import com.example.ui.theme.ImmersiveSurfaceVariant
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary

@Composable
fun GamingHeader(
    profile: DeviceProfile?,
    onEditProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Welcome Back Header
        Column {
            Text(
                text = "WELCOME BACK",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextMutedSecondary,
                letterSpacing = 1.5.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Gamer",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhitePrimary
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ImmersiveGreenSuccess)
                )
            }
        }

        // Active Hardware Badge + Avatar Pill
        val gpuShort = profile?.gpu?.replace("NVIDIA GeForce ", "")?.replace("AMD Radeon ", "") ?: "RTX 3070"
        val ramShort = "${profile?.ramGb ?: 16}GB"

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Rig Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(ImmersiveSurfaceVariant)
                    .border(1.dp, ImmersiveCardBorder, RoundedCornerShape(20.dp))
                    .clickable { onEditProfileClick() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("header_rig_badge"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Memory,
                    contentDescription = "Rig Specs",
                    tint = ImmersiveCyanGlow,
                    modifier = Modifier.size(14.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "$gpuShort • $ramShort",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWhitePrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Avatar Gradient Badge
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(ImmersiveIndigoPrimary, Color(0xFF8B5CF6))
                        )
                    )
                    .clickable { onEditProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Profile",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

