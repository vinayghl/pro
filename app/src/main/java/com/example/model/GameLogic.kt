package com.example.model

data class Coordinate(val x: Int, val y: Int)

object GameLogic {
    val SAFE_SQUARES = setOf(
        Coordinate(2, 4),
        Coordinate(4, 2),
        Coordinate(2, 0),
        Coordinate(0, 2),
        Coordinate(2, 2)
    )

    val PLAYER_1_PATH = listOf(
        Coordinate(2, 4), Coordinate(3, 4), Coordinate(4, 4), Coordinate(4, 3), Coordinate(4, 2),
        Coordinate(4, 1), Coordinate(4, 0), Coordinate(3, 0), Coordinate(2, 0), Coordinate(1, 0),
        Coordinate(0, 0), Coordinate(0, 1), Coordinate(0, 2), Coordinate(0, 3), Coordinate(0, 4),
        Coordinate(1, 4), Coordinate(1, 3), Coordinate(2, 3), Coordinate(3, 3), Coordinate(3, 2),
        Coordinate(3, 1), Coordinate(2, 1), Coordinate(1, 1), Coordinate(1, 2), Coordinate(2, 2)
    )

    val PLAYER_2_PATH = listOf(
        Coordinate(2, 0), Coordinate(1, 0), Coordinate(0, 0), Coordinate(0, 1), Coordinate(0, 2),
        Coordinate(0, 3), Coordinate(0, 4), Coordinate(1, 4), Coordinate(2, 4), Coordinate(3, 4),
        Coordinate(4, 4), Coordinate(4, 3), Coordinate(4, 2), Coordinate(4, 1), Coordinate(4, 0),
        Coordinate(3, 0), Coordinate(3, 1), Coordinate(2, 1), Coordinate(1, 1), Coordinate(1, 2),
        Coordinate(1, 3), Coordinate(2, 3), Coordinate(3, 3), Coordinate(3, 2), Coordinate(2, 2)
    )

    fun getPathForPlayer(color: PlayerColor): List<Coordinate> {
        return when (color) {
            PlayerColor.RED -> PLAYER_1_PATH
            PlayerColor.BLUE -> PLAYER_2_PATH
            else -> PLAYER_1_PATH // Simplified for 2 players
        }
    }

    val SHELL_VALUES = listOf(1, 2, 3, 4, 8)

    fun rollShells(): Int {
        return SHELL_VALUES.random()
    }

    fun isSafeSquare(coordinate: Coordinate): Boolean {
        return SAFE_SQUARES.contains(coordinate)
    }
}
