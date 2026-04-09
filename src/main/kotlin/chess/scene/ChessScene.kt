package chess.scene

import de.fabmax.kool.scene.*
import de.fabmax.kool.math.Vec3f
import de.fabmax.kool.math.Ray
import de.fabmax.kool.input.onPointerDown
import de.fabmax.kool.loadGltf
import chess.engine.*
import chess.ai.Minimax

class ChessScene : Scene("Chess") {

    private val board = ChessBoard()
    private var selected: Pair<Int, Int>? = null

    private val tiles = Array(8) { arrayOfNulls<Node>(8) }
    private val pieces = Array(8) { arrayOfNulls<Node>(8) }
    private lateinit var pieceModel: Node

    override suspend fun Scene.setupMainScene() {
        board.setup()

        // Камера
        camera {
            position.set(4f, 10f, 10f)
            lookAt(Vec3f(4f, 0f, 4f))
        }

        // Свет
        lighting {
            addDirectionalLight {
                direction.set(-1f, -2f, -1f)
            }
        }

        // Создаём доску (плоские тайлы)
        createBoard()

        // Загружаем модель фигур
        pieceModel = loadGltf("models/chess_set_4k.glb")

        // Расставляем фигуры на доске
        placePieces()

        // Обработка клика с raycast
        onPointerDown { ev ->
            val ray = camera.computePickRay(ev.pointer)
            val hit = rayPlaneIntersection(ray)

            hit?.let { (x, z) ->
                onCellClick(x, z)
            }
        }
    }

    private fun Scene.createBoard() {
        for (x in 0..7) {
            for (z in 0..7) {
                val tile = addNode {
                    transform.translation.set(x.toFloat(), 0f, z.toFloat())
                }
                tiles[x][z] = tile
            }
        }
    }

    private fun Scene.placePieces() {
        for (x in 0..7) {
            for (y in 0..7) {
                val piece = board.board[x][y] ?: continue

                val node = addNode {
                    addNode(pieceModel.clone())
                    transform.translation.set(x.toFloat(), 0.5f, y.toFloat())
                }

                pieces[x][y] = node
            }
        }
    }

    private fun rayPlaneIntersection(ray: Ray): Pair<Int, Int>? {
        val t = -ray.origin.y / ray.direction.y
        if (t < 0) return null

        val hit = ray.origin + ray.direction * t

        val x = hit.x.toInt()
        val z = hit.z.toInt()

        if (x !in 0..7 || z !in 0..7) return null

        return x to z
    }

    private fun onCellClick(x: Int, y: Int) {
        if (selected == null) {
            selected = x to y
            highlightMoves(x, y)
            return
        }

        val (sx, sy) = selected!!

        val move = Move(sx, sy, x, y)

        movePiece(move)

        selected = null
        clearHighlights()

        // Ход AI
        val aiMove = Minimax.bestMove(board)
        if (aiMove != null) {
            movePiece(aiMove)
        }
    }

    private fun movePiece(m: Move) {
        val piece = board.board[m.fromX][m.fromY] ?: return

        board.board[m.toX][m.toY] = piece
        board.board[m.fromX][m.fromY] = null

        val node = pieces[m.fromX][m.fromY]
        node?.transform?.translation?.set(m.toX.toFloat(), 0.5f, m.toY.toFloat())

        pieces[m.toX][m.toY] = node
        pieces[m.fromX][m.fromY] = null
    }

    private fun highlightMoves(x: Int, y: Int) {
        val moves = MoveGenerator.generate(board, x, y)

        for (m in moves) {
            tiles[m.toX][m.toY]?.let {
                it.transform.scale.set(1f, 0.2f, 1f)
            }
        }
    }

    private fun clearHighlights() {
        for (x in 0..7)
            for (y in 0..7)
                tiles[x][y]?.transform?.scale?.set(1f, 1f, 1f)
    }
}