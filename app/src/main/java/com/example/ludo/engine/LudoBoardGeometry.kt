package com.example.ludo.engine

import com.example.ludo.model.LudoColor
import com.example.ludo.model.LudoToken

data class GridCell(val col: Float, val row: Float)

/**
 * Exact 15x15 Classic Ludo coordinate geometry.
 * Top-Left: RED, Top-Right: GREEN, Bottom-Right: YELLOW, Bottom-Left: BLUE.
 */
object LudoBoardGeometry {

    const val GRID_SIZE = 15f
    const val HOME_FINISH_PROGRESS = 56

    /** 8 classic safe squares on the 52-cell outer loop (4 start tiles + 4 star tiles). */
    val safeTrackIndices: Set<Int> = setOf(0, 8, 13, 21, 26, 34, 39, 47)
    val starTrackIndices: Set<Int> = setOf(8, 21, 34, 47)
    val startTrackByColor: Map<Int, LudoColor> = mapOf(
        0 to LudoColor.RED,
        13 to LudoColor.GREEN,
        26 to LudoColor.YELLOW,
        39 to LudoColor.BLUE,
    )

    /** 52 clockwise outer track coordinates in (col, row) space [0..14]. */
    val outerTrack: List<GridCell> = listOf(
        // 0..4 (Red arm moving right)
        GridCell(1f, 6f), GridCell(2f, 6f), GridCell(3f, 6f), GridCell(4f, 6f), GridCell(5f, 6f),
        // 5..10 (Upward toward top)
        GridCell(6f, 5f), GridCell(6f, 4f), GridCell(6f, 3f), GridCell(6f, 2f), GridCell(6f, 1f), GridCell(6f, 0f),
        // 11 (Top middle turn)
        GridCell(7f, 0f),
        // 12..17 (Downward Green side; 13 is Green start)
        GridCell(8f, 0f), GridCell(8f, 1f), GridCell(8f, 2f), GridCell(8f, 3f), GridCell(8f, 4f), GridCell(8f, 5f),
        // 18..23 (Rightward toward east)
        GridCell(9f, 6f), GridCell(10f, 6f), GridCell(11f, 6f), GridCell(12f, 6f), GridCell(13f, 6f), GridCell(14f, 6f),
        // 24 (East middle turn)
        GridCell(14f, 7f),
        // 25..30 (Leftward Yellow side; 26 is Yellow start)
        GridCell(14f, 8f), GridCell(13f, 8f), GridCell(12f, 8f), GridCell(11f, 8f), GridCell(10f, 8f), GridCell(9f, 8f),
        // 31..36 (Downward toward south)
        GridCell(8f, 9f), GridCell(8f, 10f), GridCell(8f, 11f), GridCell(8f, 12f), GridCell(8f, 13f), GridCell(8f, 14f),
        // 37 (South middle turn)
        GridCell(7f, 14f),
        // 38..43 (Upward Blue side; 39 is Blue start)
        GridCell(6f, 14f), GridCell(6f, 13f), GridCell(6f, 12f), GridCell(6f, 11f), GridCell(6f, 10f), GridCell(6f, 9f),
        // 44..49 (Leftward toward west)
        GridCell(5f, 8f), GridCell(4f, 8f), GridCell(3f, 8f), GridCell(2f, 8f), GridCell(1f, 8f), GridCell(0f, 8f),
        // 50 (West middle turn)
        GridCell(0f, 7f),
        // 51 (Just before Red start)
        GridCell(0f, 6f),
    )

    val homeStretches: Map<LudoColor, List<GridCell>> = mapOf(
        LudoColor.RED to listOf(
            GridCell(1f, 7f), GridCell(2f, 7f), GridCell(3f, 7f), GridCell(4f, 7f), GridCell(5f, 7f),
        ),
        LudoColor.GREEN to listOf(
            GridCell(7f, 1f), GridCell(7f, 2f), GridCell(7f, 3f), GridCell(7f, 4f), GridCell(7f, 5f),
        ),
        LudoColor.YELLOW to listOf(
            GridCell(13f, 7f), GridCell(12f, 7f), GridCell(11f, 7f), GridCell(10f, 7f), GridCell(9f, 7f),
        ),
        LudoColor.BLUE to listOf(
            GridCell(7f, 13f), GridCell(7f, 12f), GridCell(7f, 11f), GridCell(7f, 10f), GridCell(7f, 9f),
        ),
    )

    /** 4 base pedestal positions per home yard (centered nicely inside each 6x6 corner). */
    val basePedestals: Map<LudoColor, List<GridCell>> = mapOf(
        LudoColor.RED to listOf(
            GridCell(1.75f, 1.75f), GridCell(3.25f, 1.75f),
            GridCell(1.75f, 3.25f), GridCell(3.25f, 3.25f),
        ),
        LudoColor.GREEN to listOf(
            GridCell(10.75f, 1.75f), GridCell(12.25f, 1.75f),
            GridCell(10.75f, 3.25f), GridCell(12.25f, 3.25f),
        ),
        LudoColor.YELLOW to listOf(
            GridCell(10.75f, 10.75f), GridCell(12.25f, 10.75f),
            GridCell(10.75f, 12.25f), GridCell(12.25f, 12.25f),
        ),
        LudoColor.BLUE to listOf(
            GridCell(1.75f, 10.75f), GridCell(3.25f, 10.75f),
            GridCell(1.75f, 12.25f), GridCell(3.25f, 12.25f),
        ),
    )

    /** Finished home resting positions inside each color's center crown triangle. */
    private val finishedHomeSlots: Map<LudoColor, List<GridCell>> = mapOf(
        LudoColor.RED to listOf(
            GridCell(6.28f, 6.65f), GridCell(6.28f, 7.35f),
            GridCell(6.60f, 6.85f), GridCell(6.60f, 7.15f),
        ),
        LudoColor.GREEN to listOf(
            GridCell(6.65f, 6.28f), GridCell(7.35f, 6.28f),
            GridCell(6.85f, 6.60f), GridCell(7.15f, 6.60f),
        ),
        LudoColor.YELLOW to listOf(
            GridCell(7.72f, 6.65f), GridCell(7.72f, 7.35f),
            GridCell(7.40f, 6.85f), GridCell(7.40f, 7.15f),
        ),
        LudoColor.BLUE to listOf(
            GridCell(6.65f, 7.72f), GridCell(7.35f, 7.72f),
            GridCell(6.85f, 7.40f), GridCell(7.15f, 7.40f),
        ),
    )

    fun cellForToken(token: LudoToken): GridCell {
        return cellForProgress(token.color, token.tokenIndex, token.progress)
    }

    fun cellForProgress(color: LudoColor, tokenIndex: Int, progress: Int): GridCell {
        return when {
            progress < 0 -> basePedestals.getValue(color)[tokenIndex.coerceIn(0, 3)]
            progress in 0..50 -> outerTrack[(color.startTrackIndex + progress) % 52]
            progress in 51..55 -> homeStretches.getValue(color)[progress - 51]
            else -> finishedHomeSlots.getValue(color)[tokenIndex.coerceIn(0, 3)]
        }
    }

    /** Returns normalized [0..1] center position on the 15x15 board canvas. */
    fun normalizedCenter(cell: GridCell): Pair<Float, Float> {
        return ((cell.col + 0.5f) / GRID_SIZE) to ((cell.row + 0.5f) / GRID_SIZE)
    }

    fun isSafeGlobalSquare(trackIndex: Int?): Boolean {
        return trackIndex != null && trackIndex in safeTrackIndices
    }
}
