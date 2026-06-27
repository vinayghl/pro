package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.GameState
import com.example.model.UserProfile
import com.example.auth.AuthManager
import com.example.auth.AuthState
import com.example.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val authManager = AuthManager()
    val authState = authManager.authState.stateIn(viewModelScope, SharingStarted.Eagerly, AuthState.Loading)
    
    val gameRepository = GameRepository()
    val gameState = gameRepository.gameState.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun createProfile(username: String, avatarId: Int, color: com.example.model.PlayerColor, onComplete: (String?) -> Unit) {
        viewModelScope.launch {
            val error = authManager.registerAndLogin(username, avatarId, color)
            onComplete(error)
        }
    }

    fun logout() {
        authManager.logout()
    }

    private fun getCurrentProfile(): UserProfile? {
        val state = authState.value
        return if (state is AuthState.Authenticated) state.profile else null
    }

    fun cancelMatchmaking() {
        getCurrentProfile()?.userId?.let { userId ->
            gameRepository.cancelMatchmaking(userId)
        }
    }

    fun playOnline() {
        viewModelScope.launch {
            getCurrentProfile()?.let { profile ->
                gameRepository.findMatch(profile, withBot = false)
            }
        }
    }

    fun playBot() {
        viewModelScope.launch {
            getCurrentProfile()?.let { profile ->
                gameRepository.findMatch(profile, withBot = true)
            }
        }
    }

    fun rollShells() {
        gameRepository.rollShells()
        checkBotTurn()
    }

    fun movePawn(playerId: String, pawnId: Int) {
        gameRepository.movePawn(playerId, pawnId)
        checkBotTurn()
    }

    private fun checkBotTurn() {
        viewModelScope.launch {
            val state = gameRepository.gameState.value ?: return@launch
            if (state.status != com.example.model.GameStatus.PLAYING) return@launch
            
            val currentPlayer = state.players.find { it.userId == state.currentTurnPlayerId } ?: return@launch
            if (currentPlayer.isBot) {
                kotlinx.coroutines.delay(1000)
                if (state.shellValue == null) {
                    gameRepository.rollShells()
                    checkBotTurn()
                } else {
                    kotlinx.coroutines.delay(1000)
                    // Bot AI: Intelligent Move
                    val path = com.example.model.GameLogic.getPathForPlayer(currentPlayer.color)
                    val opponent = state.players.first { it.userId != currentPlayer.userId }
                    val oppPath = com.example.model.GameLogic.getPathForPlayer(opponent.color)
                    
                    val movablePawns = currentPlayer.pawns.filter { 
                        val newPos = it.position + state.shellValue
                        newPos < path.size && !(newPos >= 16 && !currentPlayer.hasKilled)
                    }
                    
                    if (movablePawns.isNotEmpty()) {
                        // Score each possible move
                        val scoredMoves = movablePawns.associateWith { pawn ->
                            val newPos = pawn.position + state.shellValue
                            val newCoord = path[newPos]
                            var score = 0
                            
                            // 1. Can we kill an opponent?
                            if (!com.example.model.GameLogic.isSafeSquare(newCoord)) {
                                val oppPawnHere = opponent.pawns.any { op -> 
                                    op.position >= 0 && op.position < oppPath.size && oppPath[op.position] == newCoord
                                }
                                if (oppPawnHere) score += 1000
                            }
                            
                            // 2. Do we reach the center?
                            if (newPos == path.size - 1) score += 500
                            
                            // 3. Do we reach a safe square?
                            if (com.example.model.GameLogic.isSafeSquare(newCoord)) score += 300
                            
                            // 4. Move a pawn out of start
                            if (pawn.position == -1) score += 100
                            
                            // 5. Prefer moving pawns that are further along
                            score += newPos
                            
                            score
                        }
                        val bestPawn = scoredMoves.maxByOrNull { it.value }?.key!!
                        gameRepository.movePawn(currentPlayer.userId, bestPawn.id)
                        checkBotTurn()
                    } else {
                        // Pass turn (force update if no moves possible)
                        val isBonus = state.shellValue == 4 || state.shellValue == 8
                        val nextPlayerId = if (isBonus) currentPlayer.userId else state.players.first { it.userId != currentPlayer.userId }.userId
                        gameRepository.updateGameState(state.copy(
                            shellValue = null, 
                            currentTurnPlayerId = nextPlayerId,
                            logs = state.logs + "Bot has no valid moves."
                        ))
                        checkBotTurn()
                    }
                }
            }
        }
    }
}
