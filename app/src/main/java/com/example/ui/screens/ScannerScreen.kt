package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ScanHistoryItem
import com.example.ui.components.CameraViewfinder
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateCardBackground
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateCardHeader
import com.example.ui.theme.SlateDarkBackground
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary
import com.example.ui.viewmodel.ScanState

@Composable
fun ScannerScreen(
    scanState: ScanState,
    onOcrCaptured: (String) -> Unit,
    onRateHelpful: (Long, Boolean) -> Unit,
    onResetScan: () -> Unit,
    autoOcrEnhancement: Boolean = true
) {
    val context = LocalContext.current
    var isManualInputMode by remember { mutableStateOf(false) }
    var manualText by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(SlateDarkBackground)) {
        when (scanState) {
            is ScanState.Idle -> {
                if (isManualInputMode) {
                    ManualTextInputView(
                        textValue = manualText,
                        onTextChange = { manualText = it },
                        onSubmit = {
                            isManualInputMode = false
                            onOcrCaptured(manualText)
                        },
                        onCancel = { isManualInputMode = false }
                    )
                } else {
                    CameraViewfinder(
                        onTextExtracted = { extracted ->
                            onOcrCaptured(extracted)
                        },
                        onManualInputRequested = {
                            isManualInputMode = true
                        },
                        autoOcrEnhancement = autoOcrEnhancement
                    )
                }
            }

            is ScanState.Processing -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = NeonEmerald,
                        modifier = Modifier.size(54.dp),
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = scanState.message,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhitePrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Searching local database & AI cloud solutions...",
                        fontSize = 12.sp,
                        color = TextMutedSecondary
                    )
                }
            }

            is ScanState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Scan Failed",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Red
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = scanState.message,
                        fontSize = 14.sp,
                        color = TextMutedSecondary
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { onResetScan() },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Try Again", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }

            is ScanState.Success -> {
                ScanResultView(
                    item = scanState.result,
                    onRateHelpful = { rating ->
                        onRateHelpful(scanState.result.id, rating)
                    },
                    onScanNew = { onResetScan() }
                )
            }
        }
    }
}

@Composable
fun ManualTextInputView(
    textValue: String,
    onTextChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Type or Paste Error Code",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextWhitePrimary
        )
        Text(
            text = "Type any .dll error, crash log phrase, or error code below:",
            fontSize = 12.sp,
            color = TextMutedSecondary
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = textValue,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .testTag("manual_error_input_field"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonEmerald,
                unfocusedBorderColor = SlateCardBorder,
                focusedTextColor = TextWhitePrimary,
                unfocusedTextColor = TextWhitePrimary,
                focusedContainerColor = SlateCardBackground,
                unfocusedContainerColor = SlateCardBackground
            ),
            placeholder = { Text("e.g. MSVCP140.dll missing or DXGI_ERROR_DEVICE_HUNG", color = TextMutedSecondary) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = SlateCardHeader),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Cancel", color = TextWhitePrimary)
            }

            Button(
                onClick = onSubmit,
                modifier = Modifier.weight(1f).testTag("manual_error_submit_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                shape = RoundedCornerShape(12.dp),
                enabled = textValue.isNotBlank()
            ) {
                Text("Find Fix", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ScanResultView(
    item: ScanHistoryItem,
    onRateHelpful: (Boolean) -> Unit,
    onScanNew: () -> Unit
) {
    val context = LocalContext.current
    var currentRating by remember { mutableStateOf(item.helpfulRating) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Header Badge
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
                            .background(if (item.isAiGenerated) CyberPurple else NeonEmerald)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (item.isAiGenerated) "GEMINI AI DIAGNOSTIC" else "VERIFIED DATABASE FIX",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isAiGenerated) CyberPurple else NeonEmerald,
                        letterSpacing = 1.sp
                    )
                }

                Button(
                    onClick = onScanNew,
                    colors = ButtonDefaults.buttonColors(containerColor = SlateCardHeader),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = NeonEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Scan Another", fontSize = 12.sp, color = TextWhitePrimary)
                }
            }
        }

        // Detected Error Title Card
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
                        text = item.errorSignature,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhitePrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Why this is happening:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonEmerald
                    )
                    Text(
                        text = item.explanation,
                        fontSize = 13.sp,
                        color = TextWhitePrimary,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // OCR Raw Text Card
        if (item.rawOcrText.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SlateCardHeader)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "EXTRACTED TEXT FROM IMAGE:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMutedSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.rawOcrText,
                            fontSize = 11.sp,
                            color = TextWhitePrimary
                        )
                    }
                }
            }
        }

        // Step-by-Step Fix List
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

                    val steps = item.stepsRaw.split("\n").filter { it.isNotBlank() }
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

        // Supporting Web Links (Reddit, Steam, Vendor)
        val sources = parseSources(item.sourceLinksRaw)
        if (sources.isNotEmpty()) {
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
                            text = "COMMUNITY FIX THREADS & GUIDES:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMutedSecondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        sources.forEach { (title, url) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SlateCardHeader)
                                    .clickable {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Could not open link", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CyberCyan
                                )
                                Icon(
                                    imageVector = Icons.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = CyberCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }

        // Helpfulness Rating Bar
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
                        text = "Was this fix helpful?",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextWhitePrimary
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconButton(
                            onClick = {
                                currentRating = true
                                onRateHelpful(true)
                                Toast.makeText(context, "Thanks for feedback!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (currentRating == true) NeonEmerald else SlateCardHeader)
                        ) {
                            Icon(
                                imageVector = if (currentRating == true) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                contentDescription = "Thumbs Up",
                                tint = if (currentRating == true) Color.Black else TextWhitePrimary
                            )
                        }

                        IconButton(
                            onClick = {
                                currentRating = false
                                onRateHelpful(false)
                                Toast.makeText(context, "Thanks for feedback!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (currentRating == false) Color.Red else SlateCardHeader)
                        ) {
                            Icon(
                                imageVector = if (currentRating == false) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                                contentDescription = "Thumbs Down",
                                tint = TextWhitePrimary
                            )
                        }
                    }
                }
            }
        }

        // Action Toolbar (Copy / Share)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val clipText = "GameSense Fix for ${item.errorSignature}:\n\n${item.stepsRaw}"
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("GameSense Fix", clipText))
                        Toast.makeText(context, "Fix copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = SlateCardHeader),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = CyberCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Fix", color = TextWhitePrimary)
                }

                Button(
                    onClick = {
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "GameSense Fix for ${item.errorSignature}:\n\n${item.stepsRaw}")
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Game Fix"))
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonEmerald),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

private fun parseSources(raw: String): List<Pair<String, String>> {
    if (raw.isBlank()) return emptyList()
    val list = mutableListOf<Pair<String, String>>()
    val items = raw.split("||")
    items.forEach { item ->
        val parts = item.split("|")
        if (parts.size >= 2) {
            list.add(Pair(parts[0], parts[1]))
        }
    }
    return list
}
