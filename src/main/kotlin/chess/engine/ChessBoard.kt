package chess.engine



class ChessBoard {

    val board = Array(8) { arrayOfNulls<Piece>(8) }
    var currentTurn = Color.WHITE
    var enPassantTarget: Pair<Int, Int>? = null

    fun setup() {
        for (i in 0..7) {
            board[i][1] = Piece(PieceType.PAWN, Color.WHITE)
            board[i][6] = Piece(PieceType.PAWN, Color.BLACK)
        }

        board[0][0] = Piece(PieceType.ROOK, Color.WHITE)
        board[7][0] = Piece(PieceType.ROOK, Color.WHITE)
        board[0][7] = Piece(PieceType.ROOK, Color.BLACK)
        board[7][7] = Piece(PieceType.ROOK, Color.BLACK)

        board[4][0] = Piece(PieceType.KING, Color.WHITE)
        board[4][7] = Piece(PieceType.KING, Color.BLACK)
    }

    fun clone(): ChessBoard {
        val c = ChessBoard()
        for (x in 0..7)
            for (y in 0..7)
                c.board[x][y] = board[x][y]?.copy()

        c.currentTurn = currentTurn
        c.enPassantTarget = enPassantTarget
        return c
    }
}