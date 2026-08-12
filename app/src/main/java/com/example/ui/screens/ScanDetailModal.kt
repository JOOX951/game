package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ScanHistoryItem
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateCardBackground
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateCardHeader
import com.example.ui.theme.SlateDarkBackground
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary

import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import com.example.ui.theme.SlateCardHeader

@Composable
fun ScanDetailModal(
    scanItem: ScanHistoryItem,
    onDismiss: () -> Unit,
    onDelete: (Long) -> Unit,
    onRateHelpful: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateDarkBackground)
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 60.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (scanItem.isAiGenerated) CyberPurple else NeonEmerald)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SAVED SCAN DIAGNOSTIC",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald,
                                letterSpacing = 1.sp
                            )
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextWhitePrimary)
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, NeonEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = SlateCardBackground)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = scanItem.errorSignature,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = TextWhitePrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Why this happened:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                            Text(
                                text = scanItem.explanation,
                                fontSize = 13.sp,
                                color = TextWhitePrimary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = SlateCardBackground)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "STEP-BY-STEP RESOLUTION:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            val steps = scanItem.stepsRaw.split("\n").filter { it.isNotBlank() }
                            steps.forEachIndexed { index, step ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "${index + 1}. ",
                                        fontWeight = FontWeight.Bold,
                                        color = NeonEmerald,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = step.replace(Regex("^\\d+\\.\\s*"), ""),
                                        fontSize = 13.sp,
                                        color = TextWhitePrimary,
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = SlateCardBackground)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Was this solution helpful?",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextWhitePrimary
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                IconButton(
                                    onClick = {
                                        onRateHelpful(true)
                                        Toast.makeText(context, "Feedback recorded!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (scanItem.helpfulRating == true) NeonEmerald else SlateCardHeader)
                                ) {
                                    Icon(
                                        imageVector = if (scanItem.helpfulRating == true) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                        contentDescription = "Thumbs Up",
                                        tint = if (scanItem.helpfulRating == true) Color.Black else TextWhitePrimary
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        onRateHelpful(false)
                                        Toast.makeText(context, "Feedback recorded!", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (scanItem.helpfulRating == false) Color.Red else SlateCardHeader)
                                ) {
                                    Icon(
                                        imageVector = if (scanItem.helpfulRating == false) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                                        contentDescription = "Thumbs Down",
                                        tint = TextWhitePrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Delete Action
            Button(
                onClick = {
                    onDelete(scanItem.id)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null, tint = TextWhitePrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Delete Saved Scan", color = TextWhitePrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}
