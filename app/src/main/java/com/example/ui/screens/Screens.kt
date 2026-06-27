package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import com.example.model.*
import com.example.viewmodel.MainViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassLight)
            .border(1.dp, BorderGlass, shape),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onCreateProfile: (String, Int, PlayerColor, (String?) -> Unit) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(PlayerColor.RED) }
    var isCreating by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize().background(BgDark)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GlassBox(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Create Profile", style = MaterialTheme.typography.headlineMedium, color = TextLight, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(32.dp))
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username", color = TextLight.copy(alpha=0.7f)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = Amber500,
                            unfocusedBorderColor = BorderGlass,
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Select Color", style = MaterialTheme.typography.titleMedium, color = TextLight)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PlayerColor.entries.forEach { color ->
                            val composeColor = when(color) {
                                PlayerColor.RED -> Color(0xFFEF4444)
                                PlayerColor.BLUE -> Blue500
                                PlayerColor.GREEN -> Green500
                                PlayerColor.YELLOW -> Amber500
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(composeColor)
                                    .border(
                                        width = if (selectedColor == color) 3.dp else 1.dp,
                                        color = if (selectedColor == color) TextLight else BorderGlass,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedColor = color }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(48.dp))
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = Color(0xFFEF4444),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                    Button(
                        onClick = {
                            if (username.isNotBlank()) {
                                isCreating = true
                                errorMessage = null
                                onCreateProfile(username, 1, selectedColor) { errorMsg ->
                                    if (errorMsg != null) {
                                        isCreating = false
                                        errorMessage = errorMsg
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                        enabled = !isCreating
                    ) {
                        if (isCreating) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = BgDark)
                        } else {
                            Text("Start Playing", color = BgDark, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    onPlayOnline: () -> Unit,
    onPlayBot: () -> Unit,
    onLogout: () -> Unit
) {
    if (userProfile == null) {
        Box(modifier = Modifier.fillMaxSize().background(BgDark), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Amber500)
        }
        return
    }
    Box(modifier = Modifier.fillMaxSize().background(BgDark)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            GlassBox(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(GlassDark)
                            .border(2.dp, Amber500, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🦊", fontSize = 40.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(userProfile.username, style = MaterialTheme.typography.headlineMedium, color = TextLight, fontWeight = FontWeight.Bold)
                    Text("Coins: ${userProfile.coins}", style = MaterialTheme.typography.titleMedium, color = Amber500)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Wins: ${userProfile.wins} | Played: ${userProfile.gamesPlayed}", style = MaterialTheme.typography.bodyMedium, color = TextLight.copy(alpha=0.7f))
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onPlayOnline,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Amber500)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = BgDark)
                Spacer(Modifier.width(8.dp))
                Text("Play Online", fontSize = 20.sp, color = BgDark, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onPlayBot,
                modifier = Modifier.fillMaxWidth().height(64.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlassLight)
            ) {
                Icon(Icons.Default.Face, contentDescription = null, tint = TextLight)
                Spacer(Modifier.width(8.dp))
                Text("Play With Bot", fontSize = 20.sp, color = TextLight, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onLogout) {
                Text("Logout", color = TextLight.copy(alpha = 0.5f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(viewModel: MainViewModel, onNavigateBack: () -> Unit) {
    val gameState by viewModel.gameState.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val userProfile = (authState as? com.example.auth.AuthState.Authenticated)?.profile
    
    if (gameState == null || userProfile == null) {
        Box(Modifier.fillMaxSize().background(BgDark), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Amber500)
        }
        return
    }

    val state = gameState!!
    val profile = userProfile

    if (state.status == GameStatus.WAITING) {
        var waitSeconds by remember { mutableIntStateOf(0) }
        LaunchedEffect(Unit) {
            while (true) {
                delay(1000)
                waitSeconds++
            }
        }
        val min = waitSeconds / 60
        val sec = waitSeconds % 60
        val timeString = String.format("%02d:%02d", min, sec)

        Box(Modifier.fillMaxSize().background(BgDark)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(48.dp))
                
                // Top Header Card
                GlassBox(
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Online multiplayer",
                            style = MaterialTheme.typography.titleLarge,
                            color = Amber500,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Entry: 10", color = TextLight)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("|", color = TextLight.copy(alpha=0.5f))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Win: 20", color = Amber500, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(64.dp))
                
                // VS Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Player 1 (Me)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlassDark)
                                .border(2.dp, Amber500, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🦊", fontSize = 48.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = profile.username,
                            color = TextLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    
                    // VS Icon
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(Amber500),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("VS", color = BgDark, fontWeight = FontWeight.Black, fontSize = 24.sp)
                    }
                    
                    // Player 2 (Searching)
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlassDark)
                                .border(2.dp, TextLight.copy(alpha=0.3f), RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Amber500)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Searching",
                            color = TextLight.copy(alpha=0.7f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(64.dp))
                
                // Timer
                Text(
                    text = "Waiting for opponent",
                    color = TextLight.copy(alpha=0.7f),
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                GlassBox(
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp).fillMaxWidth(0.5f),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Amber500, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = timeString,
                            color = TextLight,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                if (waitSeconds >= 15) {
                    Button(
                        onClick = { waitSeconds = 0 }, // Reset timer to continue waiting
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500)
                    ) {
                        Text("Continue Waiting", fontSize = 18.sp, color = BgDark, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            viewModel.cancelMatchmaking()
                            viewModel.playBot()
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)) // Green
                    ) {
                        Text("Play With Bot", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Cancel Button
                Button(
                    onClick = onNavigateBack,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)) // Red
                ) {
                    Text("Cancel", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "Win free rewards with daily spin.",
                    color = TextLight.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
        return
    }

    if (state.status == GameStatus.FINISHED) {
        val winner = state.players.find { it.userId == state.winnerId }
        val isMeWinner = state.winnerId == profile.userId
        
        Box(Modifier.fillMaxSize().background(BgDark), contentAlignment = Alignment.Center) {
            GlassBox(modifier = Modifier.padding(32.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(32.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isMeWinner) "VICTORY!" else "DEFEAT", 
                        style = MaterialTheme.typography.displaySmall, 
                        color = if (isMeWinner) Amber500 else Color(0xFFEF4444), 
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "${winner?.username} won the match", 
                        style = MaterialTheme.typography.titleLarge, 
                        color = TextLight
                    )
                    Spacer(Modifier.height(24.dp))
                    
                    if (isMeWinner) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🪙", fontSize = 28.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("+20 Coins", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Amber500)
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🪙", fontSize = 28.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("-10 Coins", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                        }
                    }
                    
                    Spacer(Modifier.height(32.dp))
                    Button(
                        onClick = onNavigateBack,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500)
                    ) {
                        Text("Back to Home", color = BgDark, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }
        return
    }

    val isMyTurn = state.currentTurnPlayerId == profile.userId
    val me = state.players.find { it.userId == profile.userId }
    val opponent = state.players.find { it.userId != profile.userId }

    Box(modifier = Modifier.fillMaxSize().background(BgDark)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 32.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            // Header
            GlassBox(
                modifier = Modifier.fillMaxWidth().height(80.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Me
                    if (me != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Amber900.copy(alpha=0.5f))
                                    .border(2.dp, Amber500, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🦊", fontSize = 20.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("YOU", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Amber500)
                                Text(me.username, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextLight)
                            }
                        }
                    }
                    
                    // VS
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlassDark)
                                .border(1.dp, BorderGlass, RoundedCornerShape(16.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("08:42", fontSize = 10.sp, color = TextLight.copy(alpha = 0.6f))
                        }
                        Text("VS", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Amber500)
                    }
                    
                    // Opponent
                    if (opponent != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("OPPONENT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextLight.copy(alpha = 0.4f))
                                Text(opponent.username, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextLight)
                            }
                            Spacer(Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(GlassLight)
                                    .border(2.dp, BorderGlass, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🦁", fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
            
            // Board Container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BoardBg)
                        .border(6.dp, BoardBorder, RoundedCornerShape(16.dp))
                        .padding(8.dp)
                ) {
                    GameBoard(
                        players = state.players,
                        myUserId = profile.userId,
                        isMyTurn = isMyTurn,
                        shellValue = state.shellValue,
                        onPawnClick = { pawnId ->
                            viewModel.movePawn(profile.userId, pawnId)
                        }
                    )
                }
            }
            
            // Bottom Controls
            GlassBox(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Turn Indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // My Pawns
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(4) {
                                val pawnColor = if (me?.color == PlayerColor.RED) Color(0xFFEF4444) else Blue500
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(pawnColor))
                            }
                        }
                        
                        Text(
                            text = if (isMyTurn) "YOUR TURN" else "OPPONENT'S TURN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextLight.copy(alpha = 0.5f),
                            letterSpacing = 2.sp
                        )
                        
                        // Opponent Pawns
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(4) {
                                val pawnColor = if (opponent?.color == PlayerColor.RED) Color(0xFFEF4444) else Blue500
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(pawnColor))
                            }
                        }
                    }
                    
                    // Action Area
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Chat Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlassLight)
                                .border(1.dp, BorderGlass, RoundedCornerShape(16.dp))
                                .clickable { },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💬", fontSize = 20.sp)
                        }
                        
                        // Shells Area
                        var isAnimating by remember { mutableStateOf(false) }
                        var displayValue by remember { mutableStateOf<Int?>(null) }
                        
                        LaunchedEffect(state.shellValue) {
                            if (state.shellValue != null) {
                                isAnimating = true
                                delay(300) // Spin time
                                displayValue = state.shellValue
                                delay(300)
                                isAnimating = false
                            } else {
                                displayValue = null
                                isAnimating = false
                            }
                        }

                        val rotation by animateFloatAsState(
                            targetValue = if (isAnimating) 720f else 0f,
                            animationSpec = tween(600, easing = LinearEasing),
                            label = "ShellRotation"
                        )
                        val currentDensity = LocalDensity.current.density
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .padding(horizontal = 16.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ShellBg)
                                .border(1.dp, BorderGlass, RoundedCornerShape(16.dp))
                                .clickable(enabled = isMyTurn && state.shellValue == null && !isAnimating) {
                                    viewModel.rollShells()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (displayValue != null || isAnimating) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val valToShow = displayValue ?: 4 // Just show 4 while spinning
                                    repeat(4) { idx ->
                                        val isUp = if (valToShow == 8) true else idx < valToShow
                                        val faceColor = if (isUp) Amber500 else GlassDark
                                        
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .graphicsLayer {
                                                    rotationY = rotation
                                                    cameraDistance = 12f * currentDensity
                                                }
                                                .clip(RoundedCornerShape(12.dp, 12.dp, 24.dp, 24.dp)) // Shell shape
                                                .background(faceColor)
                                                .border(1.dp, BorderGlass, RoundedCornerShape(12.dp, 12.dp, 24.dp, 24.dp))
                                        ) {
                                            if (isUp) {
                                                Box(
                                                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Box(modifier = Modifier.fillMaxHeight().width(2.dp).background(BgDark.copy(alpha=0.3f)).align(Alignment.Center))
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                if (isMyTurn) {
                                    Text(
                                        "TAP TO FLIP",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Amber500,
                                        letterSpacing = 2.sp
                                    )
                                } else {
                                    Text(
                                        "WAITING...",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = TextLight.copy(alpha = 0.5f),
                                        letterSpacing = 2.sp
                                    )
                                }
                            }
                        }
                        
                        // Settings Button
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlassLight)
                                .border(1.dp, BorderGlass, RoundedCornerShape(16.dp))
                                .clickable { onNavigateBack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⚙️", fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GameBoard(
    players: List<PlayerState>,
    myUserId: String,
    isMyTurn: Boolean,
    shellValue: Int?,
    onPawnClick: (Int) -> Unit
) {
    val boardSize = 5
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cellSize = maxWidth / boardSize
        
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            for (y in 0 until boardSize) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    for (x in 0 until boardSize) {
                        val isSafe = GameLogic.isSafeSquare(Coordinate(x, y))
                        val isCenter = x == 2 && y == 2
                        
                        Box(
                            modifier = Modifier
                                .size(cellSize)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSafe) CellSafe else if (isCenter) Amber500.copy(alpha=0.2f) else CellNormal)
                                .border(
                                    width = if (isCenter) 2.dp else if (isSafe) 1.dp else 0.dp,
                                    color = if (isCenter) Amber500 else if (isSafe) Amber500.copy(alpha=0.3f) else Color.Transparent,
                                    shape = RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCenter) {
                                Text("🏠", fontSize = 18.sp)
                            } else if (isSafe) {
                                Text("🛡️", fontSize = 14.sp, color = Amber500.copy(alpha=0.4f))
                            }
                        }
                    }
                }
            }
        }
        
        // Draw Pawns
        players.forEach { player ->
            val path = GameLogic.getPathForPlayer(player.color)
            val composeColor = when(player.color) {
                PlayerColor.RED -> Color(0xFFEF4444)
                PlayerColor.BLUE -> Blue500
                PlayerColor.GREEN -> Green500
                PlayerColor.YELLOW -> Amber500
            }
            
            player.pawns.forEach { pawn ->
                val coord = if (pawn.position == -1) {
                    // Home
                    if (player.color == PlayerColor.RED) Coordinate(2, 5) else Coordinate(2, -1)
                } else if (pawn.position >= path.size) {
                    Coordinate(2, 2)
                } else {
                    path[pawn.position]
                }
                
                // If it's -1 or 25, we just position them somewhat near the board edges or center.
                // For a 5x5 board, home positions might fall outside.
                // We'll clamp for visual rendering here.
                val drawX = coord.x.coerceIn(0, 4)
                val drawY = coord.y.coerceIn(0, 4)
                
                val targetX = (drawX * cellSize.value + (cellSize.value - 24) / 2).dp
                val targetY = (drawY * cellSize.value + (cellSize.value - 24) / 2).dp
                
                val animX by animateDpAsState(
                    targetValue = targetX, 
                    animationSpec = tween(400, easing = FastOutSlowInEasing),
                    label = "pawnX"
                )
                val animY by animateDpAsState(
                    targetValue = targetY, 
                    animationSpec = tween(400, easing = FastOutSlowInEasing),
                    label = "pawnY"
                )
                
                val isValidMove = isMyTurn && shellValue != null && player.userId == myUserId && (pawn.position + shellValue).let { newPos -> 
                    newPos < path.size && !(newPos >= 16 && !player.hasKilled) 
                }
                
                Box(
                    modifier = Modifier
                        .offset(x = animX, y = animY)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(composeColor)
                        .border(if (isValidMove) 2.dp else 1.dp, if (isValidMove) Color.White else TextLight.copy(alpha=0.5f), CircleShape)
                        .shadow(if (isValidMove) 12.dp else 4.dp, CircleShape)
                        .clickable(enabled = isValidMove) {
                            onPawnClick(pawn.id)
                        }
                )
            }
        }
    }
}

