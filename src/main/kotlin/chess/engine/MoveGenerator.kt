package chess.engine



object MoveGenerator {

    fun generate(board: ChessBoard, x: Int, y: Int): List<Move> {
        val piece = board.board[x][y] ?: return emptyList()

        return when (piece.type) {
            PieceType.PAWN -> pawn(board, x, y)
            PieceType.ROOK -> rook(board, x, y)
            PieceType.KNIGHT -> knight(board, x, y)
            PieceType.BISHOP -> bishop(board, x, y)
            PieceType.QUEEN -> rook(board, x, y) + bishop(board, x, y)
            PieceType.KING -> king(board, x, y)
        }
    }

    private fun pawn(board: ChessBoard, x: Int, y: Int): List<Move> {
        val moves = mutableListOf<Move>()
        val p = board.board[x][y]!!
        val dir = if (p.color == Color.WHITE) 1 else -1

        val ny = y + dir
        if (ny in 0..7 && board.board[x][ny] == null)
            moves.add(Move(x, y, x, ny))

        return moves
    }

    private fun rook(board: ChessBoard, x: Int, y: Int): List<Move> {
        val moves = mutableListOf<Move>()
        val dirs = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)

        for ((dx, dy) in dirs) {
            var nx = x
            var ny = y
            while (true) {
                nx += dx; ny += dy
                if (nx !in 0..7 || ny !in 0..7) break
                moves.add(Move(x, y, nx, ny))
                if (board.board[nx][ny] != null) break
            }
        }
        return moves
    }

    private fun knight(board: ChessBoard, x: Int, y: Int): List<Move> {
        val offsets = listOf(
            2 to 1, 2 to -1, -2 to 1, -2 to -1,
            1 to 2, 1 to -2, -1 to 2, -1 to -2
        )

        return offsets.mapNotNull { (dx, dy) ->
            val nx = x + dx
            val ny = y + dy
            if (nx in 0..7 && ny in 0..7) Move(x, y, nx, ny) else null
        }
    }

    private fun bishop(board: ChessBoard, x: Int, y: Int) =
        rook(board, x, y)

    private fun king(board: ChessBoard, x: Int, y: Int): List<Move> {
        val moves = mutableListOf<Move>()
        for (dx in -1..1)
            for (dy in -1..1)
                if (!(dx == 0 && dy == 0)) {
                    val nx = x + dx
                    val ny = y + dy
                    if (nx in 0..7 && ny in 0..7)
                        moves.add(Move(x, y, nx, ny))
                }
        return moves
    }
}