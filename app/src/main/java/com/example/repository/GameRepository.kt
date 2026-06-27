package com.example.repository

import com.example.model.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import java.util.UUID

class GameRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val _gameState = MutableStateFlow<GameState?>(null)
    val gameState: StateFlow<GameState?> = _gameState.asStateFlow()
    private var gameListener: ListenerRegistration? = null
    private var queueListener: ListenerRegistration? = null

    private var currentModeIsOnline = false
    private var currentGameId: String? = null

    suspend fun findMatch(userProfile: UserProfile, withBot: Boolean) {
        currentModeIsOnline = !withBot
        gameListener?.remove()
        queueListener?.remove()
        
        if (withBot) {
            val player1 = PlayerState(
                userId = userProfile.userId,
                username = userProfile.username,
                avatarId = userProfile.avatarId,
                color = userProfile.color,
                pawns = (0..3).map { Pawn(id = it, playerId = userProfile.userId) }
            )
            val opponentColor = if (userProfile.color == PlayerColor.RED) PlayerColor.BLUE else PlayerColor.RED
            val player2 = PlayerState(
                userId = "bot_1",
                username = "Bot (Medium)",
                avatarId = 1,
                color = opponentColor,
                isBot = true,
                pawns = (0..3).map { Pawn(id = it, playerId = "bot_1") }
            )

            _gameState.value = GameState(
                gameId = "game_${System.currentTimeMillis()}",
                players = listOf(player1, player2),
                currentTurnPlayerId = player1.userId,
                status = GameStatus.PLAYING,
                logs = listOf("Game started!")
            )
        } else {
            _gameState.value = GameState(status = GameStatus.WAITING)
            
            // Online Matchmaking
            try {
                // Remove any existing waiting queues for this user to avoid self-matching
                val existingMyQueues = firestore.collection("MatchmakingQueue")
                    .whereEqualTo("creatorId", userProfile.userId)
                    .get()
                    .await()
                for (doc in existingMyQueues) {
                    doc.reference.delete().await()
                }

                // Try to find a waiting queue
                val queues = firestore.collection("MatchmakingQueue")
                    .whereEqualTo("status", "WAITING")
                    .get()
                    .await()
                
                val matchDoc = queues.documents.firstOrNull { it.getString("creatorId") != userProfile.userId }
                
                if (matchDoc != null) {
                    // Match found!
                    val doc = matchDoc
                    val creatorId = doc.getString("creatorId") ?: ""
                    val creatorUsername = doc.getString("creatorUsername") ?: "Player 1"
                    val creatorColorStr = doc.getString("creatorColor") ?: "RED"
                    
                    val creatorColor = PlayerColor.valueOf(creatorColorStr)
                    val opponentColor = if (creatorColor == PlayerColor.RED) PlayerColor.BLUE else PlayerColor.RED
                    
                    val gameId = UUID.randomUUID().toString()
                    val gameDoc = firestore.collection("Games").document(gameId)
                    
                    val p1 = PlayerState(
                        userId = creatorId, 
                        username = creatorUsername, 
                        avatarId = 1, 
                        color = creatorColor,
                        pawns = (0..3).map { Pawn(id = it, playerId = creatorId) }
                    )
                    val p2 = PlayerState(
                        userId = userProfile.userId, 
                        username = userProfile.username, 
                        avatarId = userProfile.avatarId, 
                        color = opponentColor,
                        pawns = (0..3).map { Pawn(id = it, playerId = userProfile.userId) }
                    )
                    
                    val state = GameState(
                        gameId = gameId,
                        players = listOf(p1, p2),
                        currentTurnPlayerId = creatorId,
                        status = GameStatus.PLAYING,
                        logs = listOf("Game started!")
                    )
                    
                    val batch = firestore.batch()
                    batch.update(doc.reference, "status", "MATCHED")
                    batch.update(doc.reference, "gameId", gameId)
                    batch.set(gameDoc, state)
                    batch.commit().await()
                    
                    listenToGame(gameId)
                } else {
                    // Create new queue
                    val docRef = firestore.collection("MatchmakingQueue").document()
                    val data = hashMapOf(
                        "status" to "WAITING",
                        "creatorId" to userProfile.userId,
                        "creatorUsername" to userProfile.username,
                        "creatorColor" to userProfile.color.name
                    )
                    docRef.set(data).await()
                    
                    queueListener = docRef.addSnapshotListener { snapshot, error ->
                        if (error != null || snapshot == null) return@addSnapshotListener
                        if (snapshot.getString("status") == "MATCHED") {
                            val gameId = snapshot.getString("gameId")
                            if (gameId != null) {
                                queueListener?.remove()
                                listenToGame(gameId)
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("GameRepository", "Error finding match", e)
            }
        }
    }

    private fun listenToGame(gameId: String) {
        currentGameId = gameId
        gameListener = firestore.collection("Games").document(gameId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null && snapshot.exists()) {
                    val state = snapshot.toObject(GameState::class.java)
                    _gameState.value = state
                }
            }
    }

    fun updateGameState(newState: GameState) {
        if (currentModeIsOnline) {
            currentGameId?.let { firestore.collection("Games").document(it).set(newState) }
        } else {
            _gameState.value = newState
        }
    }

    fun rollShells() {
        val current = _gameState.value ?: return
        if (current.shellValue != null || current.status != GameStatus.PLAYING) return
        val value = GameLogic.rollShells()
        
        val currentPlayer = current.players.find { it.userId == current.currentTurnPlayerId }
        var hasValidMove = false
        if (currentPlayer != null) {
            val path = GameLogic.getPathForPlayer(currentPlayer.color)
            hasValidMove = currentPlayer.pawns.any { pawn ->
                val newPos = pawn.position + value
                newPos < path.size && !(newPos >= 16 && !currentPlayer.hasKilled)
            }
        }
        
        if (!hasValidMove && currentPlayer != null) {
            val isBonus = value == 4 || value == 8
            val nextPlayerId = if (isBonus) currentPlayer.userId else current.players.first { it.userId != currentPlayer.userId }.userId
            val newState = current.copy(
                shellValue = null, 
                currentTurnPlayerId = nextPlayerId,
                logs = current.logs + "Rolled a $value. No valid moves. Turn passed."
            )
            updateGameState(newState)
        } else {
            val newState = current.copy(shellValue = value, logs = current.logs + "Rolled a $value")
            updateGameState(newState)
        }
    }

    fun movePawn(playerId: String, pawnId: Int) {
        val state = _gameState.value ?: return
        val shellValue = state.shellValue ?: return
        if (state.currentTurnPlayerId != playerId) return

        val player = state.players.find { it.userId == playerId } ?: return
        val pawn = player.pawns.find { it.id == pawnId } ?: return

        val path = GameLogic.getPathForPlayer(player.color)
        val newPos = pawn.position + shellValue

        if (newPos >= path.size) {
            return
        }
        
        if (newPos >= 16 && !player.hasKilled) {
            // Cannot enter inner circle without a kill
            return
        }

        val newCoord = path[newPos]
        var opponentKilled = false
        val newPlayers = state.players.map { p ->
            if (p.userId == playerId) {
                p.copy(pawns = p.pawns.map { if (it.id == pawnId) it.copy(position = newPos) else it })
            } else {
                if (!GameLogic.isSafeSquare(newCoord)) {
                    val oppPath = GameLogic.getPathForPlayer(p.color)
                    p.copy(pawns = p.pawns.map { oppPawn ->
                        if (oppPawn.position >= 0 && oppPawn.position < oppPath.size && oppPath[oppPawn.position] == newCoord) {
                            opponentKilled = true
                            oppPawn.copy(position = -1)
                        } else {
                            oppPawn
                        }
                    })
                } else {
                    p
                }
            }
        }.map { p -> 
            if (p.userId == playerId && opponentKilled) {
                p.copy(hasKilled = true)
            } else p 
        }

        val reachedCenter = newPos == path.size - 1
        val bonusTurn = shellValue == 4 || shellValue == 8 || opponentKilled || reachedCenter

        val updatedCurrentPlayer = newPlayers.find { it.userId == playerId }!!
        val hasWon = updatedCurrentPlayer.pawns.all { it.position == path.size - 1 }

        if (hasWon) {
            val newState = state.copy(
                players = newPlayers,
                shellValue = null,
                status = GameStatus.FINISHED,
                winnerId = playerId,
                logs = state.logs + "${updatedCurrentPlayer.username} won the game!"
            )
            updateGameState(newState)
            return
        }

        val nextPlayerId = if (bonusTurn) playerId else state.players.first { it.userId != playerId }.userId
        
        val newState = state.copy(
            players = newPlayers,
            shellValue = null,
            currentTurnPlayerId = nextPlayerId,
            logs = state.logs + if (bonusTurn) "Bonus turn for ${updatedCurrentPlayer.username}!" else ""
        )
        updateGameState(newState)
    }

    fun cancelMatchmaking(userId: String) {
        gameListener?.remove()
        queueListener?.remove()
        
        if (currentModeIsOnline) {
            // Delete any queue created by this user
            FirebaseFirestore.getInstance().collection("MatchmakingQueue")
                .whereEqualTo("creatorId", userId)
                .get()
                .addOnSuccessListener { snapshot ->
                    for (doc in snapshot.documents) {
                        doc.reference.delete()
                    }
                }
        }
        _gameState.value = null
    }

    fun cleanUp() {
        gameListener?.remove()
        queueListener?.remove()
    }
}
