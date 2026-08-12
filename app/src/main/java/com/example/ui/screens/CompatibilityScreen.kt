package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import com.example.data.model.hasCompleteSpecs
import com.example.data.repository.SteamRequirementsParser
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.CompatibilityCheck
import com.example.data.model.DeviceProfile
import com.example.data.model.Game
import com.example.data.repository.SteamSyncState
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPurple
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SlateCardBackground
import com.example.ui.theme.SlateCardBorder
import com.example.ui.theme.SlateCardHeader
import com.example.ui.theme.SlateDarkBackground
import com.example.ui.theme.TierGreenBg
import com.example.ui.theme.TierGreenBorder
import com.example.ui.theme.TierGreenText
import com.example.ui.theme.TierRedBg
import com.example.ui.theme.TierRedBorder
import com.example.ui.theme.TierRedText
import com.example.ui.theme.TierYellowBg
import com.example.ui.theme.TierYellowBorder
import com.example.ui.theme.TierYellowText
import com.example.ui.theme.TextMutedSecondary
import com.example.ui.theme.TextWhitePrimary

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items

@Composable
fun CompatibilityScreen(
    profile: DeviceProfile?,
    allGames: List<Game>,
    selectedGame: Game?,
    checkResult: CompatibilityCheck?,
    searchQuery: String,
    steamSyncState: SteamSyncState = SteamSyncState.Idle,
    onSyncSteamStorefront: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onGameSelected: (Game) -> Unit,
    onClearSelectedGame: () -> Unit,
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    var showMissingSpecsDialog by remember { mutableStateOf(false) }

    val filteredGames = remember(searchQuery, allGames) {
        if (searchQuery.isBlank()) {
            allGames
        } else {
            allGames.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.genre.contains(searchQuery, ignoreCase = true) ||
                it.minGpuName.contains(searchQuery, ignoreCase = true) ||
                it.recGpuName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // Category grouping logic
    val categorizedGames = remember(filteredGames) {
        val categoryOrder = listOf(
            "Shooters & FPS",
            "Action & Open World",
            "RPGs & Story",
            "Horror & Survival",
            "Strategy & Simulation",
            "Sports & Racing",
            "Indie & Casual",
            "Free to Play",
            "Other Games"
        )

        val grouped = filteredGames.groupBy { game ->
            val g = game.genre.lowercase()
            when {
                game.isFree || game.priceFormatted.equals("Free to Play", ignoreCase = true) || game.priceFormatted.equals("Free", ignoreCase = true) -> "Free to Play"
                g.contains("fps") || g.contains("shooter") || g.contains("battle royale") -> "Shooters & FPS"
                g.contains("horror") || g.contains("survival") || g.contains("zombie") -> "Horror & Survival"
                g.contains("rpg") || g.contains("story") || g.contains("jrpg") || g.contains("souls") || g.contains("fantasy") -> "RPGs & Story"
                g.contains("action") || g.contains("open world") || g.contains("superhero") || g.contains("hunting") -> "Action & Open World"
                g.contains("strategy") || g.contains("rts") || g.contains("4x") || g.contains("simulator") || g.contains("builder") || g.contains("city") || g.contains("management") -> "Strategy & Simulation"
                g.contains("racing") || g.contains("sports") || g.contains("cars") -> "Sports & Racing"
                g.contains("indie") || g.contains("roguelike") || g.contains("platformer") || g.contains("casual") || g.contains("sandbox") -> "Indie & Casual"
                else -> "Other Games"
            }
        }

        categoryOrder.mapNotNull { cat ->
            val gamesInCat = grouped[cat]
            if (!gamesInCat.isNullOrEmpty()) cat to gamesInCat else null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(SlateDarkBackground)) {
        if (showMissingSpecsDialog) {
            AlertDialog(
                onDismissRequest = { showMissingSpecsDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Memory,
                            contentDescription = null,
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Device Specs Required",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhitePrimary
                        )
                    }
                },
                text = {
                    Text(
                        text = "To estimate FPS and check game compatibility, you must first select or enter your device specs (CPU, GPU, and RAM) in your Rig profile.",
                        fontSize = 14.sp,
                        color = TextMutedSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showMissingSpecsDialog = false
                            onNavigateToProfile()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("go_to_rig_specs_btn")
                    ) {
                        Text("Select / Add Rig Specs", color = SlateDarkBackground, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMissingSpecsDialog = false }) {
                        Text("Cancel", color = TextMutedSecondary)
                    }
                },
                containerColor = SlateCardBackground,
                shape = RoundedCornerShape(16.dp)
            )
        }

        if (selectedGame != null && checkResult != null) {
            // Detailed Game Compatibility Analysis View
            GameCompatibilityDetailView(
                game = selectedGame,
                profile = profile,
                check = checkResult,
                onBack = onClearSelectedGame,
                onNavigateToProfile = onNavigateToProfile
            )
        } else {
            // Search & Select Game View
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp)
            ) {
                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "CAN YOU RUN IT?",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhitePrimary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Live Steam pricing, specs & performance estimation",
                        fontSize = 12.sp,
                        color = TextMutedSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!profile.hasCompleteSpecs()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x22FF9800))
                            .border(1.dp, Color(0xFFFF9800), RoundedCornerShape(14.dp))
                            .clickable { onNavigateToProfile() }
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFFB74D),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Device Specs Incomplete",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFB74D)
                                )
                                Text(
                                    text = "Add CPU, GPU & RAM specs to enable AI FPS estimation.",
                                    fontSize = 11.sp,
                                    color = TextWhitePrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = onNavigateToProfile,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Add Specs", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Search Bar
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("compat_game_search_input"),
                        placeholder = { Text("Search games by title, genre, or GPU req...", color = TextMutedSecondary, fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonEmerald) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextMutedSecondary)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonEmerald,
                            unfocusedBorderColor = SlateCardBorder,
                            focusedTextColor = TextWhitePrimary,
                            unfocusedTextColor = TextWhitePrimary,
                            focusedContainerColor = SlateCardBackground,
                            unfocusedContainerColor = SlateCardBackground
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Categorized Horizontal Rows Games Catalog
                if (allGames.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SlateCardBackground)
                            .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = Color(0xFFFF9800),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Games Loaded",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhitePrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Could not sync Steam storefront catalog. Check your internet connection or tap retry.",
                                fontSize = 12.sp,
                                color = TextMutedSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onSyncSteamStorefront,
                                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("retry_steam_sync_btn")
                            ) {
                                Text("Sync Steam Storefront", color = SlateDarkBackground, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else if (categorizedGames.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No games found matching \"$searchQuery\"",
                            fontSize = 14.sp,
                            color = TextMutedSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(categorizedGames) { (categoryTitle, games) ->
                            Column {
                                // Category Row Title Header
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = categoryTitle.uppercase(),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = NeonEmerald,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "${games.size} games",
                                        fontSize = 11.sp,
                                        color = TextMutedSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Horizontal Scrollable Games Row
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(games) { game ->
                                        SquareGameCard(
                                            game = game,
                                            onClick = {
                                                if (!profile.hasCompleteSpecs()) {
                                                    showMissingSpecsDialog = true
                                                } else {
                                                    onGameSelected(game)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SquareGameCard(game: Game, onClick: () -> Unit) {
    val imgUrl = game.headerImage.ifBlank { game.capsuleImage }

    Card(
        modifier = Modifier
            .width(160.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, SlateCardBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag("game_item_${game.id}"),
        colors = CardDefaults.cardColors(containerColor = SlateCardBackground)
    ) {
        Column {
            // Cover Image Container (Landscape 3:2 aspect ratio)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(SlateCardHeader),
                contentAlignment = Alignment.TopEnd
            ) {
                if (imgUrl.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(imgUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = game.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                try {
                                    Color(android.graphics.Color.parseColor(game.bannerColorHex))
                                } catch (e: Exception) {
                                    CyberCyan
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Price / Free Badge Overlay on Image (Top-Right)
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(
                            1.dp,
                            if (game.isFree) TierGreenBorder else CyberCyan.copy(alpha = 0.5f),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    if (game.discountPercent > 0) {
                        Text(
                            text = "-${game.discountPercent}% ${game.priceFormatted}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBEEE11)
                        )
                    } else {
                        Text(
                            text = if (game.isFree) "FREE" else game.priceFormatted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (game.isFree) TierGreenText else CyberCyan
                        )
                    }
                }
            }

            // Title below Image
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text(
                    text = game.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = TextWhitePrimary,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.heightIn(min = 32.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = game.genre,
                    fontSize = 10.sp,
                    color = TextMutedSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


@Composable
fun GameCompatibilityDetailView(
    game: Game,
    profile: DeviceProfile?,
    check: CompatibilityCheck,
    onBack: () -> Unit,
    onNavigateToProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    var showRawJson by remember { mutableStateOf(false) }

    val (bgColor, textColor, borderColor, badgeLabel) = when (check.resultTier) {
        "GREEN" -> Quadruple(TierGreenBg, TierGreenText, TierGreenBorder, "GREEN • RUNS WELL")
        "YELLOW" -> Quadruple(TierYellowBg, TierYellowText, TierYellowBorder, "YELLOW • PLAYABLE (LOWER SETTINGS)")
        else -> Quadruple(TierRedBg, TierRedText, TierRedBorder, "RED • BELOW MINIMUM SPEC")
    }

    val headerImgUrl = game.headerImage.ifBlank { game.capsuleImage }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = SlateCardHeader),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("← Search Other Games", color = TextWhitePrimary)
            }
        }

        if (!profile.hasCompleteSpecs()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.5.dp, Color(0xFFFF9800), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0x33FF9800))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFFB74D),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DEVICE SPECS INCOMPLETE",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFB74D)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "FPS estimation requires your CPU, GPU, and RAM specs. Please select or add your hardware specs in your Rig profile before running AI estimation.",
                            fontSize = 12.sp,
                            color = TextWhitePrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onNavigateToProfile,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Select / Add Specs in Rig Settings",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Header Cover Image Banner
        if (headerImgUrl.isNotBlank()) {
            item {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(headerImgUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = game.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp))
                )
            }
        }

        // Game Header Info & Price
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.title,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = TextWhitePrimary
                        )
                        Text(
                            text = "${game.genre} • Released ${game.releaseYear}",
                            fontSize = 13.sp,
                            color = TextMutedSecondary
                        )
                    }

                    // Steam Price Tag
                    Column(horizontalAlignment = Alignment.End) {
                        if (game.discountPercent > 0 && !game.initialPriceFormatted.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF4C6B22))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "-${game.discountPercent}% SALE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA4D007)
                                )
                            }
                            Text(
                                text = game.initialPriceFormatted ?: "",
                                fontSize = 11.sp,
                                color = TextMutedSecondary,
                                style = androidx.compose.ui.text.TextStyle(textDecoration = TextDecoration.LineThrough)
                            )
                        }
                        Text(
                            text = if (game.isFree) "Free to Play" else game.priceFormatted,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (game.discountPercent > 0) Color(0xFFBEEE11) else CyberCyan
                        )
                    }
                }
            }
        }

        // Overall Compatibility Tier Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(2.dp, borderColor, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = bgColor)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = badgeLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = textColor,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SlateDarkBackground)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Confidence: ${check.confidence}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (check.confidence == "High") NeonEmerald else CyberCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "ESTIMATED PERFORMANCE:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedSecondary
                    )
                    Text(
                        text = check.estimatedFpsText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextWhitePrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SlateCardHeader)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Bottleneck: ${check.bottleneck}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }

                        if (check.qualityPreset.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SlateCardHeader)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Target: ${check.resolution} ${check.qualityPreset}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWhitePrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hardware Component Breakdown Matrix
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
                        text = "YOUR HARDWARE VS STEAM REQUIREMENTS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMutedSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // GPU Card
                    HardwareComparisonCard(
                        label = "Graphics (GPU)",
                        userVal = profile?.gpu ?: "Unknown",
                        minVal = game.minGpuName,
                        recVal = game.recGpuName,
                        status = check.gpuCheckStatus
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // CPU Card
                    HardwareComparisonCard(
                        label = "Processor (CPU)",
                        userVal = profile?.cpu ?: "Unknown",
                        minVal = game.minCpuName,
                        recVal = game.recCpuName,
                        status = check.cpuCheckStatus
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // RAM Card
                    HardwareComparisonCard(
                        label = "Memory (RAM)",
                        userVal = "${profile?.ramGb ?: 16} GB RAM",
                        minVal = "${game.minRamGb} GB",
                        recVal = "${game.recRamGb} GB",
                        status = check.ramCheckStatus
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Storage & OS Card
                    HardwareComparisonCard(
                        label = "Storage & OS",
                        userVal = "${profile?.storageType ?: "SSD"} (${profile?.os ?: "Windows 11"})",
                        minVal = "${game.minStorage} • ${game.minOs}",
                        recVal = "${game.recStorage} • ${game.storageTypeReq}",
                        status = "PASS"
                    )
                }
            }
        }

        // Technical Performance Reasoning
        if (check.reasoning.isNotBlank()) {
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
                            text = "TECHNICAL REASONING & BOTTLENECK ANALYSIS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberCyan,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = check.reasoning,
                            fontSize = 13.sp,
                            color = TextWhitePrimary,
                            lineHeight = 19.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // In-Game Setting Optimization Tips
        if (game.tweakTips.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, SlateCardBorder, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = SlateCardBackground)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RECOMMENDED IN-GAME TWEAKS:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = game.tweakTips,
                            fontSize = 13.sp,
                            color = TextWhitePrimary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Store Link Button
        item {
            Button(
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(game.storeUrl))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Cannot open store link", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Game on Steam Storefront", color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HardwareComparisonCard(
    label: String,
    userVal: String,
    minVal: String,
    recVal: String,
    status: String
) {
    val (statusText, statusColor, statusBg) = when (status) {
        "PASS" -> Triple("MEETS REC", TierGreenText, TierGreenBg)
        "WARN" -> Triple("MEETS MIN", TierYellowText, TierYellowBg)
        else -> Triple("BELOW MIN", TierRedText, TierRedBg)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SlateCardHeader)
            .border(1.dp, SlateCardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Component Title & Status Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhitePrimary
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(statusBg)
                    .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = statusText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = statusColor
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Your Spec Line
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SlateCardBackground)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your Hardware: ",
                fontSize = 11.sp,
                color = TextMutedSecondary
            )
            Text(
                text = userVal,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextWhitePrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Steam Minimum & Recommended Specs
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Steam Minimum:", fontSize = 11.sp, color = TextMutedSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = SteamRequirementsParser.stripHtml(minVal),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextWhitePrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Steam Recommended:", fontSize = 11.sp, color = TextMutedSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = SteamRequirementsParser.stripHtml(recVal),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
