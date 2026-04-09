package chess.ai

import chess.engine.*

object Minimax {

    fun bestMove(board: ChessBoard): Move? {
        val moves = allMoves(board)
        return moves.maxByOrNull { score(board, it) }
    }

    private fun score(board: ChessBoard, move: Move): Int {
        val copy = board.clone()
        apply(copy, move)
        return evaluate(copy)
    }

    private fun evaluate(board: ChessBoard): Int {
        var score = 0
        for (x in 0..7)
            for (y in 0..7) {
                val p = board.board[x][y] ?: continue
                val value = when (p.type) {
                    PieceType.PAWN -> 1
                    PieceType.KNIGHT, PieceType.BISHOP -> 3
                    PieceType.ROOK -> 5
                    PieceType.QUEEN -> 9
                    PieceType.KING -> 100
                }
                score += if (p.color == Color.WHITE) value else -value
            }
        return score
    }

    private fun allMoves(board: ChessBoard): List<Move> {
        val list = mutableListOf<Move>()
        for (x in 0..7)
            for (y in 0..7)
                list += MoveGenerator.generate(board, x, y)
        return list
    }

    private fun apply(board: ChessBoard, m: Move) {
        board.board[m.toX][m.toY] = board.board[m.fromX][m.fromY]
        board.board[m.fromX][m.fromY] = null
    }
}