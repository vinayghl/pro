package com.example.model

data class UserProfile(
    val userId: String = "",
    val uid: String = "",
    val username: String = "",
    val avatarId: Int = 0,
    val color: PlayerColor = PlayerColor.RED,
    val coins: Int = 100,
    val wins: Int = 0,
    val gamesPlayed: Int = 0
)

enum class PlayerColor {
    RED, BLUE, GREEN, YELLOW
}

data class PlayerState(
    val userId: String = "",
    val username: String = "",
    val avatarId: Int = 0,
    val color: PlayerColor = PlayerColor.RED,
    val isBot: Boolean = false,
    val pawns: List<Pawn> = emptyList(),
    val hasKilled: Boolean = false
)

data class Pawn(
    val id: Int = 0,
    val playerId: String = "",
    val position: Int = -1 // -1 means home/start, 25 means center
)

data class GameState(
    val gameId: String = "",
    val players: List<PlayerState> = emptyList(),
    val currentTurnPlayerId: String = "",
    val shellValue: Int? = null,
    val status: GameStatus = GameStatus.WAITING,
    val winnerId: String? = null,
    val logs: List<String> = emptyList()
)

enum class GameStatus {
    WAITING, PLAYING, FINISHED
}

data class ChatMessage(
    val senderId: String = "",
    val message: String = "",
    val timestamp: Long = 0L
)
