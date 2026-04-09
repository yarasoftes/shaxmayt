package chess.main



import de.fabmax.kool.KoolApplication
import chess.scene.ChessScene

fun main() {
    KoolApplication {
        scenes += ChessScene()
    }
}