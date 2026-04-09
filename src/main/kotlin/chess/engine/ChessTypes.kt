package chess.engine



enum class PieceType { PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING }
enum class Color { WHITE, BLACK }

data class Piece(
    val type: PieceType,
    val color: Color,
    var hasMoved: Boolean = false
)

data class Move(
    val fromX: Int, val fromY: Int,
    val toX: Int, val toY: Int,
    val promotion: PieceType? = null,
    val isCastling: Boolean = false,
    val isEnPassant: Boolean = false
)