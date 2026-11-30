package com.example.arrowpuzzle.engine

import com.example.arrowpuzzle.model.ArrowAnimal
import com.example.arrowpuzzle.model.ArrowDifficulty
import com.example.arrowpuzzle.model.ArrowDir
import com.example.arrowpuzzle.model.ArrowLevelSpec
import com.example.arrowpuzzle.model.ArrowPiece
import com.example.arrowpuzzle.model.ArrowPuzzleBoard
import com.example.arrowpuzzle.model.ArrowStyle
import com.example.arrowpuzzle.model.ArrowTier
import com.example.arrowpuzzle.model.GridPoint
import kotlin.math.abs
import kotlin.random.Random

/**
 * Deterministic 500-level catalog + mathematically guaranteed-solvable polyline arrow generator
 * with exact ray-cast collision detection and topological deadlock elimination.
 */
object ArrowPuzzleGenerator {

    private val vividPalette = listOf(
        0xFF2563EB, 0xFF7C3AED, 0xFF0D9488, 0xFFEA580C,
        0xFFDB2777, 0xFF059669, 0xFFD97706, 0xFF4F46E5,
    )

    private val monochromeInk = 0xFF1E293B

    /**
     * Generates deterministic specification for any of the 500 levels (1..500).
     */
    fun specForLevel(levelNumber: Int): ArrowLevelSpec {
        val lvl = levelNumber.coerceIn(1, 500)
        val diff = ArrowDifficulty.forLevel(lvl)
        val tier = ArrowTier.forLevel(lvl)
        val animals = ArrowAnimal.entries

        // Boss levels every 25th level (25, 50, ..., 500)
        val isBoss = lvl % 25 == 0
        // Distribute all 17 styles and all 30 animals richly across all 500 levels
        val style = when {
            isBoss -> ArrowStyle.BOSS_PUZZLE
            lvl == 1 || lvl == 2 -> ArrowStyle.CLASSIC_ESCAPE
            lvl % 5 == 0 || lvl % 5 == 3 -> ArrowStyle.ANIMAL_SHAPE
            else -> {
                val rotation = listOf(
                    ArrowStyle.CLASSIC_ESCAPE,
                    ArrowStyle.GEOMETRIC_SHAPE,
                    ArrowStyle.NUMBER_SHAPE,
                    ArrowStyle.ALPHABET_SHAPE,
                    ArrowStyle.CIRCULAR,
                    ArrowStyle.SPIRAL,
                    ArrowStyle.ZIGZAG,
                    ArrowStyle.SYMMETRICAL,
                    ArrowStyle.MULTI_LAYER,
                    ArrowStyle.HIDDEN_SHAPE,
                    ArrowStyle.LARGE_MAZE,
                    ArrowStyle.TIME_CHALLENGE,
                    ArrowStyle.LIMITED_MOVES,
                    ArrowStyle.REVERSE_DIRECTION,
                )
                rotation[(lvl * 3) % rotation.size]
            }
        }

        val animal = when (style) {
            ArrowStyle.ANIMAL_SHAPE -> {
                val seqIdx = ((lvl - 1) / 5) * 2 - ((lvl - 1) / 25) + if (lvl % 5 == 3) 0 else 1
                animals[seqIdx % animals.size]
            }
            ArrowStyle.BOSS_PUZZLE -> animals[((lvl / 25) - 1) % animals.size]
            ArrowStyle.HIDDEN_SHAPE -> animals[(lvl * 7) % animals.size]
            else -> null
        }

        // Progressive scaling across Easy (5-15), Moderate (15-40), Hard (40-100+)
        val (gridW, gridH, targetCount) = when (diff) {
            ArrowDifficulty.EASY -> {
                val t = (lvl - 1) / 149f // 0..1
                val arrows = (5 + (t * 10f).toInt()).coerceIn(5, 15)
                val size = when {
                    lvl <= 12 -> 6
                    lvl <= 45 -> 7
                    lvl <= 95 -> 8
                    else -> 9
                }
                val finalSize = if (animal != null) maxOf(size, 8) else size
                Triple(finalSize, finalSize, arrows)
            }
            ArrowDifficulty.MODERATE -> {
                val t = (lvl - 151) / 199f
                val arrows = (16 + (t * 24f).toInt()).coerceIn(16, 40)
                val size = when {
                    lvl <= 210 -> 11
                    lvl <= 275 -> 13
                    else -> 15
                }
                Triple(size, size, if (isBoss) minOf(44, arrows + 6) else arrows)
            }
            ArrowDifficulty.HARD -> {
                val t = (lvl - 351) / 149f
                val arrows = (42 + (t * 62f).toInt()).coerceIn(42, 108)
                val size = when {
                    lvl <= 395 -> 16
                    lvl <= 440 -> 18
                    lvl <= 475 -> 20
                    else -> 22
                }
                Triple(size, size, if (isBoss) minOf(115, arrows + 10) else arrows)
            }
        }

        val shapeLabel = when (style) {
            ArrowStyle.ANIMAL_SHAPE -> "${animal!!.emoji} ${animal.displayName}"
            ArrowStyle.BOSS_PUZZLE -> "👑 Boss: ${animal!!.displayName}"
            ArrowStyle.HIDDEN_SHAPE -> "❓ Mystery Silhouette"
            ArrowStyle.NUMBER_SHAPE -> "Number ${(lvl * 7) % 10}"
            ArrowStyle.ALPHABET_SHAPE -> "Letter ${('A'.code + ((lvl * 5) % 26)).toChar()}"
            ArrowStyle.GEOMETRIC_SHAPE -> {
                val names = listOf("Mega Arrow", "Heart", "Crown", "Star", "Diamond", "Hexagon")
                names[lvl % names.size]
            }
            else -> style.title
        }

        val timeLimit = when {
            style == ArrowStyle.TIME_CHALLENGE -> (35 + targetCount * 3).coerceIn(45, 240)
            style == ArrowStyle.BOSS_PUZZLE && diff == ArrowDifficulty.HARD -> 240
            else -> null
        }

        val maxMistakes = when {
            style == ArrowStyle.LIMITED_MOVES -> 3
            diff == ArrowDifficulty.EASY -> 5
            diff == ArrowDifficulty.MODERATE -> 4
            else -> 3
        }

        return ArrowLevelSpec(
            levelNumber = lvl,
            difficulty = diff,
            tier = tier,
            style = style,
            animal = animal,
            shapeLabel = shapeLabel,
            gridWidth = gridW,
            gridHeight = gridH,
            targetArrowCount = targetCount,
            timeLimitSeconds = timeLimit,
            maxMistakes = maxMistakes,
            isReverseMode = style == ArrowStyle.REVERSE_DIRECTION,
            isHiddenShape = style == ArrowStyle.HIDDEN_SHAPE,
            seed = 918273645L xor (lvl.toLong() * 2654435761L),
        )
    }

    fun dailySpecialSpec(epochDay: Long): ArrowLevelSpec {
        val animals = ArrowAnimal.entries
        val animal = animals[((epochDay % animals.size) + animals.size).toInt() % animals.size]
        return ArrowLevelSpec(
            levelNumber = 0,
            difficulty = ArrowDifficulty.MODERATE,
            tier = ArrowTier.ARROW_MASTER,
            style = ArrowStyle.DAILY_SPECIAL,
            animal = animal,
            shapeLabel = "📅 Daily ${animal.displayName}",
            gridWidth = 14,
            gridHeight = 14,
            targetArrowCount = 28,
            timeLimitSeconds = null,
            maxMistakes = 5,
            isReverseMode = false,
            isHiddenShape = false,
            seed = epochDay * 73856093L + 19349663L,
        )
    }

    fun customSpec(
        difficulty: ArrowDifficulty,
        style: ArrowStyle,
        animal: ArrowAnimal? = null,
        seed: Long = System.nanoTime(),
    ): ArrowLevelSpec {
        val chosenAnimal = animal ?: if (style == ArrowStyle.ANIMAL_SHAPE || style == ArrowStyle.BOSS_PUZZLE || style == ArrowStyle.HIDDEN_SHAPE) {
            ArrowAnimal.entries[Random(seed).nextInt(ArrowAnimal.entries.size)]
        } else {
            null
        }
        val (size, count) = when (difficulty) {
            ArrowDifficulty.EASY -> 9 to 12
            ArrowDifficulty.MODERATE -> 14 to 28
            ArrowDifficulty.HARD -> 18 to 64
        }
        return ArrowLevelSpec(
            levelNumber = -1,
            difficulty = difficulty,
            tier = when (difficulty) {
                ArrowDifficulty.EASY -> ArrowTier.SMART_PLAYER
                ArrowDifficulty.MODERATE -> ArrowTier.ARROW_MASTER
                ArrowDifficulty.HARD -> ArrowTier.GRANDMASTER
            },
            style = style,
            animal = chosenAnimal,
            shapeLabel = chosenAnimal?.let { "${it.emoji} ${it.displayName}" } ?: style.title,
            gridWidth = size,
            gridHeight = size,
            targetArrowCount = count,
            timeLimitSeconds = if (style == ArrowStyle.TIME_CHALLENGE) 45 + count * 2 else null,
            maxMistakes = if (style == ArrowStyle.LIMITED_MOVES) 3 else 5,
            isReverseMode = style == ArrowStyle.REVERSE_DIRECTION,
            isHiddenShape = style == ArrowStyle.HIDDEN_SHAPE,
            seed = seed,
        )
    }

    /**
     * Generates a complete, collision-validated, 100%-solvable ArrowPuzzleBoard for [spec].
     */
    fun generateBoard(spec: ArrowLevelSpec): ArrowPuzzleBoard {
        val rng = Random(spec.seed)
        val shape = buildMaskForSpec(spec)
        val allMaskCells = shape.allCells.toMutableSet()

        // Ensure mask has enough cells to comfortably pack targetArrowCount arrows of length >= 2
        if (allMaskCells.size < spec.targetArrowCount * 2) {
            for (r in 0 until spec.gridHeight) {
                for (c in 0 until spec.gridWidth) {
                    if (allMaskCells.size >= spec.targetArrowCount * 2 + 4) break
                    allMaskCells.add(GridPoint(r, c))
                }
            }
        }

        // Compute ideal snake length based on total mask cells and target arrow count
        val rawSegments = packMaskIntoPolylines(
            mask = allMaskCells,
            gridW = spec.gridWidth,
            gridH = spec.gridHeight,
            targetArrowCount = spec.targetArrowCount,
            difficulty = spec.difficulty,
            rng = rng,
        )

        var pieces = rawSegments.mapIndexed { idx, cells ->
            buildPiece(
                id = idx + 1,
                cells = cells,
                spec = spec,
                shape = shape,
                colorIndex = idx,
            )
        }

        // Guarantee 100% solvability via exact topological peeling + proven boundary deadlock resolution
        pieces = makeGuaranteedSolvable(
            initial = pieces,
            spec = spec,
            shape = shape,
            gridW = spec.gridWidth,
            gridH = spec.gridHeight,
        )

        // Trim/cap Easy levels cleanly if deadlock splits created extra pieces above the Easy band
        if (spec.difficulty == ArrowDifficulty.EASY && pieces.size > 15) {
            pieces = trimSolvableTail(pieces, 15, spec.gridWidth, spec.gridHeight)
        }

        return ArrowPuzzleBoard(
            spec = spec,
            arrows = pieces,
            primaryMask = shape.primary,
            secondaryMask = shape.secondary + shape.accent,
        )
    }

    // ==================== EXACT COLLISION & SOLVER ENGINE ====================

    /**
     * Checks if [arrow] has a completely unobstructed exit path off the board.
     * Exact ray-cast from activeExitOrigin along activeMoveDir across all remaining arrows (including self).
     */
    fun isArrowFree(
        arrow: ArrowPiece,
        remainingArrows: List<ArrowPiece>,
        gridW: Int,
        gridH: Int,
    ): Boolean {
        val occupied = HashSet<GridPoint>(remainingArrows.size * 4)
        for (a in remainingArrows) {
            occupied.addAll(a.cells)
        }
        return isArrowFreeWithOccupancy(arrow, occupied, gridW, gridH)
    }

    fun isArrowFreeWithOccupancy(
        arrow: ArrowPiece,
        occupied: Set<GridPoint>,
        gridW: Int,
        gridH: Int,
    ): Boolean {
        val origin = arrow.activeExitOrigin
        val dir = arrow.activeMoveDir
        var r = origin.row + dir.dr
        var c = origin.col + dir.dc
        while (r in 0 until gridH && c in 0 until gridW) {
            if (GridPoint(r, c) in occupied) return false
            r += dir.dr
            c += dir.dc
        }
        return true
    }

    /**
     * Returns distance (in grid cells) to the first blocking cell if blocked, or null if completely free.
     */
    fun distanceToBlocker(
        arrow: ArrowPiece,
        remainingArrows: List<ArrowPiece>,
        gridW: Int,
        gridH: Int,
    ): Int? {
        val occupied = HashSet<GridPoint>(remainingArrows.size * 4)
        for (a in remainingArrows) occupied.addAll(a.cells)
        val origin = arrow.activeExitOrigin
        val dir = arrow.activeMoveDir
        var r = origin.row + dir.dr
        var c = origin.col + dir.dc
        var steps = 0
        while (r in 0 until gridH && c in 0 until gridW) {
            if (GridPoint(r, c) in occupied) return steps
            r += dir.dr
            c += dir.dc
            steps++
        }
        return null
    }

    /**
     * Finds one guaranteed valid movable arrow ID for Hint highlights.
     */
    fun findHintArrowId(
        remainingArrows: List<ArrowPiece>,
        gridW: Int,
        gridH: Int,
    ): Int? {
        val occupied = HashSet<GridPoint>(remainingArrows.size * 4)
        for (a in remainingArrows) occupied.addAll(a.cells)
        return remainingArrows.firstOrNull { isArrowFreeWithOccupancy(it, occupied, gridW, gridH) }?.id
    }

    /**
     * Full forward topological peeling solver.
     * Returns the ordered list of arrow IDs that clear the entire board, or null if any deadlock exists.
     */
    fun solveBoard(
        arrows: List<ArrowPiece>,
        gridW: Int,
        gridH: Int,
    ): List<Int>? {
        val remaining = arrows.toMutableList()
        val order = ArrayList<Int>(arrows.size)
        val occupied = HashSet<GridPoint>(arrows.size * 4)
        for (a in remaining) occupied.addAll(a.cells)

        while (remaining.isNotEmpty()) {
            var progressed = false
            val it = remaining.iterator()
            while (it.hasNext()) {
                val arrow = it.next()
                if (isArrowFreeWithOccupancy(arrow, occupied, gridW, gridH)) {
                    order.add(arrow.id)
                    occupied.removeAll(arrow.cells.toSet())
                    it.remove()
                    progressed = true
                }
            }
            if (!progressed) return null
        }
        return order
    }

    // ==================== INTERNAL PACKING & DEADLOCK BREAKER ====================

    private fun buildMaskForSpec(spec: ArrowLevelSpec): ArrowShapeTemplates.RasterizedShape {
        val w = spec.gridWidth
        val h = spec.gridHeight
        return when (spec.style) {
            ArrowStyle.ANIMAL_SHAPE, ArrowStyle.BOSS_PUZZLE, ArrowStyle.HIDDEN_SHAPE, ArrowStyle.DAILY_SPECIAL ->
                ArrowShapeTemplates.animalShape(spec.animal ?: ArrowAnimal.BUTTERFLY, w, h)
            ArrowStyle.NUMBER_SHAPE ->
                ArrowShapeTemplates.numberShape((spec.levelNumber.coerceAtLeast(1) * 7) % 10, w, h)
            ArrowStyle.ALPHABET_SHAPE ->
                ArrowShapeTemplates.alphabetShape((spec.levelNumber.coerceAtLeast(1) * 5) % 26, w, h).second
            ArrowStyle.GEOMETRIC_SHAPE ->
                ArrowShapeTemplates.geometricShape(spec.levelNumber.coerceAtLeast(0), w, h).second
            ArrowStyle.CIRCULAR ->
                ArrowShapeTemplates.circularShape(w, h, hollow = spec.levelNumber % 2 == 0)
            ArrowStyle.SPIRAL ->
                ArrowShapeTemplates.spiralShape(w, h)
            ArrowStyle.ZIGZAG ->
                ArrowShapeTemplates.zigzagShape(w, h)
            ArrowStyle.SYMMETRICAL ->
                ArrowShapeTemplates.symmetricalShape(spec.levelNumber.coerceAtLeast(0), w, h)
            ArrowStyle.MULTI_LAYER ->
                ArrowShapeTemplates.multiLayerShape(w, h)
            ArrowStyle.LARGE_MAZE ->
                ArrowShapeTemplates.classicBoxShape(w, h, roundedCorners = true)
            else ->
                ArrowShapeTemplates.classicBoxShape(w, h, roundedCorners = spec.levelNumber % 3 != 0)
        }
    }

    private fun packMaskIntoPolylines(
        mask: Set<GridPoint>,
        gridW: Int,
        gridH: Int,
        targetArrowCount: Int,
        difficulty: ArrowDifficulty,
        rng: Random,
    ): List<List<GridPoint>> {
        val unvisited = LinkedHashSet<GridPoint>(mask)
        val avgLen = (mask.size.toFloat() / targetArrowCount.coerceAtLeast(1).toFloat())
        val minLen = 2
        val maxLen = when (difficulty) {
            ArrowDifficulty.EASY -> avgLen.toInt().coerceIn(2, 4)
            ArrowDifficulty.MODERATE -> avgLen.toInt().coerceIn(3, 7)
            ArrowDifficulty.HARD -> avgLen.toInt().coerceIn(3, 9)
        }

        val dirs = ArrowDir.entries.toList()
        val polylines = mutableListOf<List<GridPoint>>()

        // Process cells in randomized frontier order for rich winding snakes
        val seedList = mask.toList().shuffled(rng)
        for (start in seedList) {
            if (start !in unvisited) continue
            // Stop adding extra pieces in Easy mode once we reach targetArrowCount
            if (difficulty == ArrowDifficulty.EASY && polylines.size >= targetArrowCount) break

            val desiredLen = if (maxLen <= minLen) minLen else rng.nextInt(minLen, maxLen + 1)
            val path = mutableListOf(start)
            unvisited.remove(start)
            var lastDir: ArrowDir? = null

            while (path.size < desiredLen) {
                val cur = path.last()
                val neighbors = dirs.mapNotNull { d ->
                    val np = GridPoint(cur.row + d.dr, cur.col + d.dc)
                    if (np in unvisited) d to np else null
                }
                if (neighbors.isEmpty()) break

                // Prefer turning occasionally in Moderate/Hard for authentic snake curves like Screenshot 3 & 4
                val turnChance = when (difficulty) {
                    ArrowDifficulty.EASY -> 0.25f
                    ArrowDifficulty.MODERATE -> 0.55f
                    ArrowDifficulty.HARD -> 0.72f
                }
                val chosen = if (lastDir != null && neighbors.size > 1) {
                    val straight = neighbors.firstOrNull { it.first == lastDir }
                    val turns = neighbors.filter { it.first != lastDir }
                    if (straight != null && rng.nextFloat() >= turnChance) {
                        straight
                    } else {
                        turns[rng.nextInt(turns.size)]
                    }
                } else {
                    neighbors[rng.nextInt(neighbors.size)]
                }

                path.add(chosen.second)
                unvisited.remove(chosen.second)
                lastDir = chosen.first
            }

            if (path.size >= 2) {
                // Choose orientation that is non-self-blocking if possible
                val fwd = path
                val rev = path.reversed()
                val oriented = when {
                    !isSelfBlocking(fwd, gridW, gridH) && !isSelfBlocking(rev, gridW, gridH) ->
                        if (rng.nextBoolean()) fwd else rev
                    !isSelfBlocking(fwd, gridW, gridH) -> fwd
                    !isSelfBlocking(rev, gridW, gridH) -> rev
                    else -> {
                        // Trim tail until non-self-blocking (length >= 2 is always non-self-blocking!)
                        val trimmed = fwd.toMutableList()
                        while (trimmed.size > 2 && isSelfBlocking(trimmed, gridW, gridH)) {
                            unvisited.add(trimmed.removeAt(0))
                        }
                        trimmed
                    }
                }
                polylines.add(oriented)
            }
            // Isolated single cell left over is simply skipped (keeps silhouette crisp & avoids invalid 1-cell arrows)
        }

        // If Easy/Moderate/Hard ended up slightly short of desired arrows because snakes were long, split longest snakes cleanly
        while (polylines.size < targetArrowCount) {
            val longestIdx = polylines.indices.maxByOrNull { polylines[it].size } ?: break
            val seg = polylines[longestIdx]
            if (seg.size < 4) break
            val mid = seg.size / 2
            val left = seg.subList(0, mid).toList()
            val right = seg.subList(mid, seg.size).toList()
            polylines.removeAt(longestIdx)
            polylines.add(left)
            polylines.add(right)
        }

        return polylines
    }

    private fun isSelfBlocking(cells: List<GridPoint>, gridW: Int, gridH: Int): Boolean {
        if (cells.size < 2) return true
        val head = cells.last()
        val prev = cells[cells.lastIndex - 1]
        val dr = head.row - prev.row
        val dc = head.col - prev.col
        val body = cells.toSet()
        var r = head.row + dr
        var c = head.col + dc
        while (r in 0 until gridH && c in 0 until gridW) {
            if (GridPoint(r, c) in body) return true
            r += dr
            c += dc
        }
        return false
    }

    private fun buildPiece(
        id: Int,
        cells: List<GridPoint>,
        spec: ArrowLevelSpec,
        shape: ArrowShapeTemplates.RasterizedShape,
        colorIndex: Int,
    ): ArrowPiece {
        val head = cells.last()
        val prev = cells[cells.lastIndex - 1]
        val dr = head.row - prev.row
        val dc = head.col - prev.col
        val dir = ArrowDir.entries.firstOrNull { it.dr == dr && it.dc == dc } ?: ArrowDir.RIGHT

        val colorHex = when {
            spec.isHiddenShape -> monochromeInk
            spec.style == ArrowStyle.LARGE_MAZE -> monochromeInk
            spec.animal != null -> {
                val animal = spec.animal
                val hasAccent = cells.any { it in shape.accent }
                val hasSecondary = cells.any { it in shape.secondary }
                when {
                    hasAccent -> animal.accentHex
                    hasSecondary -> animal.secondaryHex
                    else -> animal.primaryHex
                }
            }
            else -> vividPalette[abs(colorIndex) % vividPalette.size]
        }

        return ArrowPiece(
            id = id,
            cells = cells,
            exitDir = dir,
            colorHex = colorHex,
            isReverseMode = spec.isReverseMode,
        )
    }

    /**
     * Exact topological peeling + mathematically proven boundary-escape deadlock breaker.
     * Guarantees 100% solvability for every board (normal AND reverse direction modes).
     */
    private fun makeGuaranteedSolvable(
        initial: List<ArrowPiece>,
        spec: ArrowLevelSpec,
        shape: ArrowShapeTemplates.RasterizedShape,
        gridW: Int,
        gridH: Int,
    ): List<ArrowPiece> {
        var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1
        val peeled = mutableListOf<ArrowPiece>()
        val stuck = initial.toMutableList()

        var guard = 0
        while (stuck.isNotEmpty() && guard < 1200) {
            guard++
            // 1. Peel all currently free arrows in `stuck`
            val occupied = HashSet<GridPoint>(stuck.size * 4)
            for (a in stuck) occupied.addAll(a.cells)

            var peeledAny = false
            val it = stuck.iterator()
            while (it.hasNext()) {
                val a = it.next()
                if (isArrowFreeWithOccupancy(a, occupied, gridW, gridH)) {
                    peeled.add(a)
                    occupied.removeAll(a.cells.toSet())
                    it.remove()
                    peeledAny = true
                }
            }
            if (peeledAny || stuck.isEmpty()) continue

            // 2. Try reversing any single arrow in `stuck` to break the cycle without splitting
            var brokeByReverse = false
            for (i in stuck.indices) {
                val orig = stuck[i]
                val reversed = buildPiece(orig.id, orig.cells.reversed(), spec, shape, orig.id)
                if (isArrowFreeWithOccupancy(reversed, occupied, gridW, gridH)) {
                    stuck[i] = reversed
                    brokeByReverse = true
                    break
                }
            }
            if (brokeByReverse) continue

            // 3. Proven Boundary Escape Theorem:
            // Take the top-most, then left-most cell `p` among all cells in `stuck`.
            // Its adjacent neighbor `q` inside its owning arrow MUST be BELOW or RIGHT of `p`.
            // Therefore orienting `(q, p)` to exit at `p` (or `(p, q)` in Reverse Mode) is 100% guaranteed FREE!
            var minRow = Int.MAX_VALUE
            var minCol = Int.MAX_VALUE
            var ownerIdx = -1
            var cellIdxInOwner = -1

            for (i in stuck.indices) {
                val cells = stuck[i].cells
                for (j in cells.indices) {
                    val pt = cells[j]
                    if (pt.row < minRow || (pt.row == minRow && pt.col < minCol)) {
                        minRow = pt.row
                        minCol = pt.col
                        ownerIdx = i
                        cellIdxInOwner = j
                    }
                }
            }

            if (ownerIdx < 0) break
            val owner = stuck.removeAt(ownerIdx)
            val cells = owner.cells
            val p = cells[cellIdxInOwner]
            val neighborIdx = if (cellIdxInOwner > 0) cellIdxInOwner - 1 else 1
            val q = cells[neighborIdx]

            // Build the guaranteed-free 2-cell escape piece
            val escapeCells = if (!spec.isReverseMode) listOf(q, p) else listOf(p, q)
            val escapePiece = buildPiece(nextId++, escapeCells, spec, shape, owner.id)
            peeled.add(escapePiece)

            // Keep any remaining contiguous sub-segments of length >= 2 back in `stuck`
            val lo = minOf(cellIdxInOwner, neighborIdx)
            val hi = maxOf(cellIdxInOwner, neighborIdx)
            val prefix = cells.subList(0, lo)
            val suffix = cells.subList(hi + 1, cells.size)
            if (prefix.size >= 2) {
                stuck.add(buildPiece(nextId++, prefix.toList(), spec, shape, owner.id))
            }
            if (suffix.size >= 2) {
                stuck.add(buildPiece(nextId++, suffix.toList(), spec, shape, owner.id + 1))
            }
        }

        // Re-index IDs cleanly 1..N while keeping deterministic visual order
        return peeled.mapIndexed { idx, piece -> piece.copy(id = idx + 1) }
    }

    /**
     * Safely trims a solvable arrow list down to [maxCount] by dropping the earliest-peeling arrows,
     * which preserves 100% solvability of the remaining suffix!
     */
    private fun trimSolvableTail(
        arrows: List<ArrowPiece>,
        maxCount: Int,
        gridW: Int,
        gridH: Int,
    ): List<ArrowPiece> {
        val solveOrder = solveBoard(arrows, gridW, gridH) ?: return arrows
        val keepIds = solveOrder.takeLast(maxCount).toSet()
        return arrows.filter { it.id in keepIds }.mapIndexed { idx, a -> a.copy(id = idx + 1) }
    }
}
