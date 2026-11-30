package com.example.mindninja.engine

import com.example.mindninja.model.NinjaDifficulty
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure, deterministic, mathematically validated engines for all tactile board,
 * memory, visual-grid, and reflex games in MIND NINJA.
 */
object MindNinjaPuzzleEngines {

    // ==================== 1. SUDOKU (4x4 & 6x6) ====================
    data class SudokuState(
        val size: Int, // 4 or 6
        val boxRows: Int, // 2
        val boxCols: Int, // 2 for 4x4, 3 for 6x6
        val solution: List<Int>,
        val board: List<Int>, // 0 = empty
        val locked: Set<Int>,
        val selectedCell: Int? = null,
        val mistakes: Int = 0,
        val hintsUsed: Int = 0,
    ) {
        val isSolved: Boolean get() = board == solution
        val filledCount: Int get() = board.count { it != 0 }
        val totalCells: Int get() = size * size
    }

    fun createSudoku(diff: NinjaDifficulty, rng: Random = Random.Default): SudokuState {
        val isSix = diff.ordinal >= NinjaDifficulty.MODERATE.ordinal
        val size = if (isSix) 6 else 4
        val boxRows = 2
        val boxCols = if (isSix) 3 else 2

        // Base valid Latin/box Sudoku pattern, then permute digits + row bands + col bands
        val base = if (isSix) {
            listOf(
                1, 2, 3, 4, 5, 6,
                4, 5, 6, 1, 2, 3,
                2, 3, 1, 5, 6, 4,
                5, 6, 4, 2, 3, 1,
                3, 1, 2, 6, 4, 5,
                6, 4, 5, 3, 1, 2,
            )
        } else {
            listOf(
                1, 2, 3, 4,
                3, 4, 1, 2,
                2, 1, 4, 3,
                4, 3, 2, 1,
            )
        }

        val digitMap = (1..size).toList().shuffled(rng)
        val solution = base.map { digitMap[it - 1] }
        val blanks = when (diff) {
            NinjaDifficulty.BEGINNER -> 5
            NinjaDifficulty.EASY -> 8
            NinjaDifficulty.MODERATE -> 14
            NinjaDifficulty.HARD -> 18
            NinjaDifficulty.NINJA_MASTER -> 22
        }.coerceAtMost(solution.size - size)

        val emptyIndices = solution.indices.toList().shuffled(rng).take(blanks).toSet()
        val board = solution.mapIndexed { i, v -> if (i in emptyIndices) 0 else v }
        val locked = solution.indices.filter { it !in emptyIndices }.toSet()
        return SudokuState(size, boxRows, boxCols, solution, board, locked)
    }

    // ==================== 2. SLIDING / NUMBER / JIGSAW PUZZLE ====================
    data class SlidingPuzzleState(
        val gridSize: Int, // 3 or 4
        val tiles: List<Int>, // 0 = empty space, 1..N-1 = numbered tiles
        val moves: Int = 0,
        val isJigsawThemed: Boolean = false,
    ) {
        val isSolved: Boolean
            get() = tiles.dropLast(1).withIndex().all { (i, v) -> v == i + 1 } && tiles.last() == 0
    }

    fun createSlidingPuzzle(diff: NinjaDifficulty, isJigsaw: Boolean, rng: Random = Random.Default): SlidingPuzzleState {
        val n = if (diff.ordinal >= NinjaDifficulty.HARD.ordinal) 4 else 3
        val arr = IntArray(n * n) { if (it == n * n - 1) 0 else it + 1 }
        var emptyIdx = n * n - 1
        var lastEmpty = -1
        val scrambleSteps = when (diff) {
            NinjaDifficulty.BEGINNER -> 10
            NinjaDifficulty.EASY -> 18
            NinjaDifficulty.MODERATE -> 30
            NinjaDifficulty.HARD -> 36
            NinjaDifficulty.NINJA_MASTER -> 52
        }
        repeat(scrambleSteps) {
            val r = emptyIdx / n
            val c = emptyIdx % n
            val neighbors = buildList {
                if (r > 0) add((r - 1) * n + c)
                if (r < n - 1) add((r + 1) * n + c)
                if (c > 0) add(r * n + (c - 1))
                if (c < n - 1) add(r * n + (c + 1))
            }.filter { it != lastEmpty }
            val pick = neighbors[rng.nextInt(neighbors.size)]
            arr[emptyIdx] = arr[pick]
            arr[pick] = 0
            lastEmpty = emptyIdx
            emptyIdx = pick
        }
        // Ensure not accidentally solved after scramble
        val state = SlidingPuzzleState(n, arr.toList(), 0, isJigsaw)
        return if (state.isSolved) {
            val swap = arr.toMutableList()
            val last = n * n - 1
            swap[last] = swap[last - 1]
            swap[last - 1] = 0
            state.copy(tiles = swap)
        } else {
            state
        }
    }

    fun tapSlidingTile(state: SlidingPuzzleState, index: Int): SlidingPuzzleState {
        if (state.isSolved) return state
        val emptyIdx = state.tiles.indexOf(0)
        val n = state.gridSize
        val dist = abs(index / n - emptyIdx / n) + abs(index % n - emptyIdx % n)
        if (dist != 1) return state
        val next = state.tiles.toMutableList()
        next[emptyIdx] = next[index]
        next[index] = 0
        return state.copy(tiles = next, moves = state.moves + 1)
    }

    // ==================== 3. WATER SORT PUZZLE ====================
    data class WaterSortState(
        val tubes: List<List<Int>>, // bottom -> top color IDs (0..numColors-1), max 4 per tube
        val selectedTube: Int? = null,
        val moves: Int = 0,
        val capacity: Int = 4,
    ) {
        val isSolved: Boolean
            get() = tubes.all { tube ->
                tube.isEmpty() || (tube.size == capacity && tube.distinct().size == 1)
            }
    }

    fun createWaterSort(diff: NinjaDifficulty, rng: Random = Random.Default): WaterSortState {
        val colorCount = when (diff) {
            NinjaDifficulty.BEGINNER -> 3
            NinjaDifficulty.EASY -> 4
            NinjaDifficulty.MODERATE -> 5
            NinjaDifficulty.HARD -> 5
            NinjaDifficulty.NINJA_MASTER -> 6
        }
        val capacity = 4
        // Create shuffled pool of colorCount * 4 layers, plus 2 empty helper tubes (always solvable with 2 empty tubes!)
        val pool = mutableListOf<Int>()
        for (c in 0 until colorCount) repeat(capacity) { pool.add(c) }
        pool.shuffle(rng)
        val tubes = MutableList(colorCount) { i ->
            pool.subList(i * capacity, (i + 1) * capacity).toList()
        }
        tubes.add(emptyList())
        tubes.add(emptyList())
        val st = WaterSortState(tubes = tubes, capacity = capacity)
        return if (st.isSolved) createWaterSort(diff, Random(rng.nextLong())) else st
    }

    fun tapWaterTube(state: WaterSortState, tubeIndex: Int): WaterSortState {
        if (state.isSolved) return state
        val sel = state.selectedTube
        if (sel == null) {
            if (state.tubes[tubeIndex].isEmpty()) return state
            return state.copy(selectedTube = tubeIndex)
        }
        if (sel == tubeIndex) return state.copy(selectedTube = null)

        val src = state.tubes[sel].toMutableList()
        val dst = state.tubes[tubeIndex].toMutableList()
        if (src.isEmpty() || dst.size >= state.capacity) return state.copy(selectedTube = null)

        val topColor = src.last()
        if (dst.isNotEmpty() && dst.last() != topColor) {
            return state.copy(selectedTube = tubeIndex)
        }

        // Pour all contiguous top matching layers that fit
        var poured = 0
        while (src.isNotEmpty() && src.last() == topColor && dst.size < state.capacity) {
            dst.add(src.removeAt(src.lastIndex))
            poured++
        }
        if (poured == 0) return state.copy(selectedTube = null)
        val nextTubes = state.tubes.toMutableList()
        nextTubes[sel] = src
        nextTubes[tubeIndex] = dst
        return state.copy(tubes = nextTubes, selectedTube = null, moves = state.moves + 1)
    }

    // ==================== 4. TOWER OF HANOI ====================
    data class HanoiState(
        val discCount: Int,
        val pegs: List<List<Int>>, // bottom -> top disc radii (larger = wider)
        val selectedPeg: Int? = null,
        val moves: Int = 0,
    ) {
        val optimalMoves: Int get() = (1 shl discCount) - 1
        val isSolved: Boolean get() = pegs[2].size == discCount
    }

    fun createHanoi(diff: NinjaDifficulty): HanoiState {
        val discs = when (diff) {
            NinjaDifficulty.BEGINNER -> 3
            NinjaDifficulty.EASY -> 3
            NinjaDifficulty.MODERATE -> 4
            NinjaDifficulty.HARD -> 5
            NinjaDifficulty.NINJA_MASTER -> 5
        }
        val firstPeg = (discs downTo 1).toList()
        return HanoiState(discs, listOf(firstPeg, emptyList(), emptyList()))
    }

    fun tapHanoiPeg(state: HanoiState, pegIndex: Int): HanoiState {
        if (state.isSolved) return state
        val sel = state.selectedPeg
        if (sel == null) {
            return if (state.pegs[pegIndex].isEmpty()) state else state.copy(selectedPeg = pegIndex)
        }
        if (sel == pegIndex) return state.copy(selectedPeg = null)
        val src = state.pegs[sel]
        val dst = state.pegs[pegIndex]
        if (src.isEmpty()) return state.copy(selectedPeg = null)
        val disc = src.last()
        if (dst.isNotEmpty() && dst.last() < disc) {
            return state.copy(selectedPeg = null) // illegal: larger on smaller
        }
        val nextPegs = state.pegs.map { it.toMutableList() }
        nextPegs[sel].removeAt(nextPegs[sel].lastIndex)
        nextPegs[pegIndex].add(disc)
        return state.copy(pegs = nextPegs, selectedPeg = null, moves = state.moves + 1)
    }

    // ==================== 5. MAZE CHALLENGE (Procedural DFS Perfect Maze) ====================
    data class MazeState(
        val size: Int, // odd dimension: 7, 9, 11
        val grid: List<List<Int>>, // 1 = wall, 0 = path
        val playerRow: Int = 1,
        val playerCol: Int = 1,
        val goalRow: Int,
        val goalCol: Int,
        val steps: Int = 0,
    ) {
        val isSolved: Boolean get() = playerRow == goalRow && playerCol == goalCol
    }

    fun createMaze(diff: NinjaDifficulty, rng: Random = Random.Default): MazeState {
        val size = when (diff) {
            NinjaDifficulty.BEGINNER -> 7
            NinjaDifficulty.EASY -> 9
            NinjaDifficulty.MODERATE -> 9
            NinjaDifficulty.HARD -> 11
            NinjaDifficulty.NINJA_MASTER -> 11
        }
        val grid = MutableList(size) { MutableList(size) { 1 } }
        val stack = ArrayDeque<Pair<Int, Int>>()
        grid[1][1] = 0
        stack.addLast(1 to 1)
        val dirs = listOf(-2 to 0, 2 to 0, 0 to -2, 0 to 2)
        while (stack.isNotEmpty()) {
            val (r, c) = stack.last()
            val candidates = dirs.mapNotNull { (dr, dc) ->
                val nr = r + dr
                val nc = c + dc
                if (nr in 1 until size - 1 && nc in 1 until size - 1 && grid[nr][nc] == 1) {
                    Triple(nr, nc, (r + dr / 2) to (c + dc / 2))
                } else {
                    null
                }
            }
            if (candidates.isEmpty()) {
                stack.removeLast()
            } else {
                val (nr, nc, wall) = candidates[rng.nextInt(candidates.size)]
                grid[wall.first][wall.second] = 0
                grid[nr][nc] = 0
                stack.addLast(nr to nc)
            }
        }
        return MazeState(size, grid.map { it.toList() }, 1, 1, size - 2, size - 2, 0)
    }

    fun moveMazePlayer(state: MazeState, dRow: Int, dCol: Int): MazeState {
        if (state.isSolved) return state
        val nr = state.playerRow + dRow
        val nc = state.playerCol + dCol
        if (nr !in 0 until state.size || nc !in 0 until state.size) return state
        if (state.grid[nr][nc] == 1) return state
        return state.copy(playerRow = nr, playerCol = nc, steps = state.steps + 1)
    }

    // ==================== 6. WORD SEARCH ====================
    data class WordSearchState(
        val gridSize: Int,
        val letters: List<Char>, // row-major size*size
        val targetWords: List<String>,
        val wordCells: Map<String, Set<Int>>,
        val foundWords: Set<String> = emptySet(),
        val selectedCells: List<Int> = emptyList(),
    ) {
        val isSolved: Boolean get() = foundWords.size == targetWords.size
    }

    fun createWordSearch(diff: NinjaDifficulty, rng: Random = Random.Default): WordSearchState {
        val gridSize = if (diff.ordinal >= NinjaDifficulty.MODERATE.ordinal) 7 else 6
        val wordBank = listOf("NINJA", "BRAIN", "LOGIC", "FOCUS", "POWER", "SPARK", "QUIZ", "MIND", "FAST", "GOLD", "CODE", "STAR", "APEX")
            .filter { it.length <= gridSize }
        val targetCount = (3 + diff.ordinal / 2).coerceAtMost(5)
        val grid = CharArray(gridSize * gridSize) { ' ' }
        val chosenWords = mutableListOf<String>()
        val wordCells = LinkedHashMap<String, Set<Int>>()

        for (word in wordBank.shuffled(rng)) {
            if (chosenWords.size >= targetCount) break
            var placed = false
            for (attempt in 0 until 40) {
                val horizontal = rng.nextBoolean()
                val r = if (horizontal) rng.nextInt(gridSize) else rng.nextInt(gridSize - word.length + 1)
                val c = if (horizontal) rng.nextInt(gridSize - word.length + 1) else rng.nextInt(gridSize)
                val cells = word.indices.map { k ->
                    val rr = if (horizontal) r else r + k
                    val cc = if (horizontal) c + k else c
                    rr * gridSize + cc
                }
                val fits = cells.withIndex().all { (i, idx) -> grid[idx] == ' ' || grid[idx] == word[i] }
                if (fits) {
                    cells.forEachIndexed { i, idx -> grid[idx] = word[i] }
                    chosenWords.add(word)
                    wordCells[word] = cells.toSet()
                    placed = true
                    break
                }
            }
            if (!placed) continue
        }

        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        for (i in grid.indices) {
            if (grid[i] == ' ') grid[i] = alphabet[rng.nextInt(alphabet.length)]
        }
        return WordSearchState(gridSize, grid.toList(), chosenWords, wordCells)
    }

    fun tapWordSearchCell(state: WordSearchState, idx: Int): WordSearchState {
        if (state.isSolved) return state
        val nextSel = if (idx in state.selectedCells) {
            state.selectedCells - idx
        } else {
            state.selectedCells + idx
        }
        val selSet = nextSel.toSet()
        val matchedWord = state.wordCells.entries.firstOrNull { (w, cells) ->
            w !in state.foundWords && selSet == cells
        }?.key
        return if (matchedWord != null) {
            state.copy(foundWords = state.foundWords + matchedWord, selectedCells = emptyList())
        } else if (nextSel.size > 7) {
            state.copy(selectedCells = listOf(idx))
        } else {
            state.copy(selectedCells = nextSel)
        }
    }

    // ==================== 7. CONNECT THE DOTS ====================
    data class ConnectDotsState(
        val nodes: List<Pair<Float, Float>>, // normalized 0.1..0.9 coordinates
        val nextExpected: Int = 1, // 1..nodes.size
        val shapeName: String = "Neon Star",
    ) {
        val isSolved: Boolean get() = nextExpected > nodes.size
    }

    fun createConnectDots(diff: NinjaDifficulty, rng: Random = Random.Default): ConnectDotsState {
        val count = when (diff) {
            NinjaDifficulty.BEGINNER -> 6
            NinjaDifficulty.EASY -> 8
            NinjaDifficulty.MODERATE -> 10
            NinjaDifficulty.HARD -> 12
            NinjaDifficulty.NINJA_MASTER -> 14
        }
        val starMode = rng.nextBoolean()
        val nodes = List(count) { i ->
            val angle = -PI / 2.0 + (2.0 * PI * i / count)
            val radius = if (starMode && i % 2 == 1) 0.19 else 0.37
            val x = (0.5 + radius * cos(angle)).toFloat()
            val y = (0.5 + radius * sin(angle)).toFloat()
            x to y
        }
        return ConnectDotsState(nodes, 1, if (starMode) "Shuriken Star ($count pts)" else "Neon Polygon ($count pts)")
    }

    // ==================== 8. BLOCK PUZZLE (6x6 Polyomino Clear) ====================
    data class BlockPiece(
        val id: Int,
        val cells: List<Pair<Int, Int>>, // relative (dr, dc)
        val colorHex: Long,
    )

    data class BlockPuzzleState(
        val gridSize: Int = 6,
        val occupied: List<Long>, // 0L = empty, else colorHex
        val tray: List<BlockPiece>,
        val selectedPieceId: Int? = null,
        val linesCleared: Int = 0,
        val targetLines: Int = 3,
        val boardScore: Int = 0,
    ) {
        val isSolved: Boolean get() = linesCleared >= targetLines
    }

    private val blockShapes = listOf(
        listOf(0 to 0) to 0xFF00E5FFL,
        listOf(0 to 0, 0 to 1) to 0xFFC048FFL,
        listOf(0 to 0, 1 to 0) to 0xFF10D978L,
        listOf(0 to 0, 0 to 1, 0 to 2) to 0xFFFFD54FL,
        listOf(0 to 0, 1 to 0, 2 to 0) to 0xFFFF3B5CL,
        listOf(0 to 0, 0 to 1, 1 to 0, 1 to 1) to 0xFF38BDF8L,
        listOf(0 to 0, 1 to 0, 1 to 1) to 0xFFE040FBL,
    )

    fun createBlockPuzzle(diff: NinjaDifficulty, rng: Random = Random.Default): BlockPuzzleState {
        val size = 6
        val target = when (diff) {
            NinjaDifficulty.BEGINNER -> 2
            NinjaDifficulty.EASY -> 3
            NinjaDifficulty.MODERATE -> 4
            NinjaDifficulty.HARD -> 5
            NinjaDifficulty.NINJA_MASTER -> 6
        }
        val tray = generateBlockTray(rng, 1)
        return BlockPuzzleState(
            gridSize = size,
            occupied = List(size * size) { 0L },
            tray = tray,
            selectedPieceId = tray.first().id,
            targetLines = target,
        )
    }

    private fun generateBlockTray(rng: Random, baseId: Int): List<BlockPiece> =
        List(3) { i ->
            val (cells, color) = blockShapes[rng.nextInt(blockShapes.size)]
            BlockPiece(baseId + i, cells, color)
        }

    fun placeBlockPiece(state: BlockPuzzleState, anchorRow: Int, anchorCol: Int, rng: Random = Random.Default): BlockPuzzleState {
        if (state.isSolved) return state
        val piece = state.tray.firstOrNull { it.id == state.selectedPieceId } ?: return state
        val n = state.gridSize
        val targetIndices = piece.cells.map { (dr, dc) ->
            val r = anchorRow + dr
            val c = anchorCol + dc
            if (r !in 0 until n || c !in 0 until n) return state
            val idx = r * n + c
            if (state.occupied[idx] != 0L) return state
            idx
        }
        val grid = state.occupied.toMutableList()
        targetIndices.forEach { grid[it] = piece.colorHex }

        // Check full rows and full columns
        val fullRows = (0 until n).filter { r -> (0 until n).all { c -> grid[r * n + c] != 0L } }
        val fullCols = (0 until n).filter { c -> (0 until n).all { r -> grid[r * n + c] != 0L } }
        fullRows.forEach { r -> for (c in 0 until n) grid[r * n + c] = 0L }
        fullCols.forEach { c -> for (r in 0 until n) grid[r * n + c] = 0L }
        val cleared = fullRows.size + fullCols.size

        val remainingTray = state.tray.filter { it.id != piece.id }
        val nextTray = if (remainingTray.isEmpty()) generateBlockTray(rng, (piece.id + 10)) else remainingTray
        return state.copy(
            occupied = grid,
            tray = nextTray,
            selectedPieceId = nextTray.firstOrNull()?.id,
            linesCleared = state.linesCleared + cleared,
            boardScore = state.boardScore + piece.cells.size * 15 + cleared * 120,
        )
    }

    // ==================== 9. RUBIK'S SLICE SHIFTER (#65) ====================
    data class RubikSliceState(
        val cells: List<Int>, // 3x3 color IDs (0, 1, 2). Solved when each row has 1 uniform color!
        val moves: Int = 0,
    ) {
        val isSolved: Boolean
            get() = (0..2).all { r ->
                val c0 = cells[r * 3]
                cells[r * 3 + 1] == c0 && cells[r * 3 + 2] == c0
            }
    }

    fun createRubikSlice(diff: NinjaDifficulty, rng: Random = Random.Default): RubikSliceState {
        var st = RubikSliceState(listOf(0, 0, 0, 1, 1, 1, 2, 2, 2), 0)
        val steps = 2 + diff.ordinal * 2
        repeat(steps) {
            if (rng.nextBoolean()) {
                st = shiftRubikRow(st, rng.nextInt(3), 1)
            } else {
                st = shiftRubikCol(st, rng.nextInt(3), 1)
            }
        }
        val clean = st.copy(moves = 0)
        return if (clean.isSolved) shiftRubikCol(clean, 1, 1).copy(moves = 0) else clean
    }

    fun shiftRubikRow(state: RubikSliceState, row: Int, dir: Int): RubikSliceState {
        val next = state.cells.toMutableList()
        val r0 = row * 3
        if (dir > 0) {
            val last = next[r0 + 2]
            next[r0 + 2] = next[r0 + 1]
            next[r0 + 1] = next[r0]
            next[r0] = last
        } else {
            val first = next[r0]
            next[r0] = next[r0 + 1]
            next[r0 + 1] = next[r0 + 2]
            next[r0 + 2] = first
        }
        return state.copy(cells = next, moves = state.moves + 1)
    }

    fun shiftRubikCol(state: RubikSliceState, col: Int, dir: Int): RubikSliceState {
        val next = state.cells.toMutableList()
        if (dir > 0) {
            val last = next[6 + col]
            next[6 + col] = next[3 + col]
            next[3 + col] = next[col]
            next[col] = last
        } else {
            val first = next[col]
            next[col] = next[3 + col]
            next[3 + col] = next[6 + col]
            next[6 + col] = first
        }
        return state.copy(cells = next, moves = state.moves + 1)
    }

    // ==================== 10. CARD MATCHING (#6) ====================
    data class MemoryCardItem(
        val id: Int,
        val symbol: String,
        val isFaceUp: Boolean = false,
        val isMatched: Boolean = false,
    )

    data class CardMatchState(
        val cards: List<MemoryCardItem>,
        val moves: Int = 0,
        val matchesFound: Int = 0,
        val totalPairs: Int,
    ) {
        val isSolved: Boolean get() = matchesFound == totalPairs
    }

    fun createCardMatch(diff: NinjaDifficulty, rng: Random = Random.Default): CardMatchState {
        val symbols = listOf("🥷", "⚡", "💎", "🔥", "🧠", "🚀", "🎯", "👑", "🐉", "🌙")
        val pairs = when (diff) {
            NinjaDifficulty.BEGINNER -> 4
            NinjaDifficulty.EASY -> 6
            NinjaDifficulty.MODERATE -> 6
            NinjaDifficulty.HARD -> 8
            NinjaDifficulty.NINJA_MASTER -> 8
        }
        val deck = (symbols.take(pairs) + symbols.take(pairs)).shuffled(rng)
            .mapIndexed { idx, sym -> MemoryCardItem(idx, sym) }
        return CardMatchState(deck, 0, 0, pairs)
    }

    // ==================== 11. MEMORY GRID (#5 Pattern Memory, #12 Position Memory) ====================
    data class MemoryGridState(
        val gridSize: Int, // 3, 4, or 5
        val targetCells: Set<Int>,
        val tappedCells: Set<Int> = emptySet(),
        val wrongCells: Set<Int> = emptySet(),
        val isShowingPattern: Boolean = true,
        val round: Int = 1,
        val maxRounds: Int = 5,
    ) {
        val isRoundComplete: Boolean get() = targetCells.all { it in tappedCells }
    }

    fun createMemoryGridRound(diff: NinjaDifficulty, round: Int, rng: Random = Random.Default): MemoryGridState {
        val size = when {
            diff.ordinal <= 1 -> 3
            diff == NinjaDifficulty.MODERATE -> 4
            else -> 4
        }
        val litCount = (2 + diff.ordinal + (round - 1)).coerceIn(3, size * size - 2)
        val targets = (0 until size * size).toList().shuffled(rng).take(litCount).toSet()
        return MemoryGridState(size, targets, isShowingPattern = true, round = round, maxRounds = 5)
    }

    // ==================== 12. SIMON SEQUENCE & SOUND MEMORY (#7, #11) ====================
    data class SimonState(
        val padCount: Int, // 4 or 6
        val sequence: List<Int>,
        val inputIndex: Int = 0,
        val activeFlashPad: Int? = null,
        val isPlayingSequence: Boolean = true,
        val round: Int = 1,
        val maxRounds: Int = 5,
        val soundFocused: Boolean = false,
    )

    fun createSimonRound(diff: NinjaDifficulty, round: Int, soundFocused: Boolean, rng: Random = Random.Default): SimonState {
        val pads = if (diff.ordinal >= NinjaDifficulty.HARD.ordinal) 6 else 4
        val seqLen = (2 + diff.ordinal + round).coerceAtMost(9)
        val seq = List(seqLen) { rng.nextInt(pads) }
        return SimonState(pads, seq, 0, null, true, round, 5, soundFocused)
    }

    // ==================== 13. VISUAL GRID TAP (#68 Find Difference, #69 Hidden Objects) ====================
    data class VisualGridTapState(
        val gridSize: Int,
        val cells: List<String>,
        val targetIndices: Set<Int>,
        val foundIndices: Set<Int> = emptySet(),
        val targetLabel: String,
        val round: Int = 1,
        val maxRounds: Int = 6,
    )

    fun createVisualGridTap(diff: NinjaDifficulty, isHiddenObject: Boolean, round: Int, rng: Random = Random.Default): VisualGridTapState {
        val size = if (diff.ordinal >= NinjaDifficulty.MODERATE.ordinal) 5 else 4
        val pairs = listOf(
            "🔷" to "💎",
            "🟢" to "🍏",
            "⭐" to "🌟",
            "🔥" to "☄️",
            "🟣" to "🔮",
            "🛡️" to "⚔️",
            "🌙" to "🌛",
            "🎯" to "⭕",
        )
        val (base, target) = pairs[(round + rng.nextInt(pairs.size)) % pairs.size]
        val total = size * size
        val targetCount = if (isHiddenObject) (2 + diff.ordinal / 2).coerceAtMost(4) else 1
        val targets = (0 until total).toList().shuffled(rng).take(targetCount).toSet()
        val cells = List(total) { i -> if (i in targets) target else base }
        val label = if (isHiddenObject) "Find ALL $targetCount hidden $target icons!" else "Spot the ONE different $target icon!"
        return VisualGridTapState(size, cells, targets, emptySet(), label, round, 6)
    }

    // ==================== 14. REACTION TIME TEST (#76) ====================
    enum class ReactionPhase { WAITING_RED, READY_GREEN, RESULT_SHOWN, TOO_EARLY }

    data class ReactionTestState(
        val phase: ReactionPhase = ReactionPhase.WAITING_RED,
        val round: Int = 1,
        val maxRounds: Int = 5,
        val greenShownAtMs: Long = 0L,
        val lastReactionMs: Long? = null,
        val reactionTimesMs: List<Long> = emptyList(),
    )

    // ==================== 15. STROOP & COLOR SWITCHING (#79, #82) ====================
    data class StroopItem(
        val wordText: String,
        val inkColorName: String,
        val inkColorHex: Long,
        val askWordMeaning: Boolean, // false = pick INK color (Stroop), true = pick WORD text (Color Switching)
        val correctAnswer: String,
    )

    fun createStroopItem(diff: NinjaDifficulty, allowSwitching: Boolean, rng: Random = Random.Default): StroopItem {
        val colors = listOf(
            "RED" to 0xFFFF3B5CL,
            "BLUE" to 0xFF00E5FFL,
            "GREEN" to 0xFF10D978L,
            "GOLD" to 0xFFFFD54FL,
        )
        val word = colors[rng.nextInt(colors.size)]
        val ink = colors.filter { it.first != word.first }[rng.nextInt(colors.size - 1)]
        val askWord = allowSwitching && rng.nextBoolean()
        return StroopItem(
            wordText = word.first,
            inkColorName = ink.first,
            inkColorHex = ink.second,
            askWordMeaning = askWord,
            correctAnswer = if (askWord) word.first else ink.first,
        )
    }

    // ==================== 16. FOCUS & MOVING TARGET ARENA (#77, #78, #80, #81, #83, #84, #85) ====================
    data class ArenaOrb(
        val id: Int,
        val xFrac: Float, // 0.12..0.88
        val yFrac: Float, // 0.12..0.88
        val vx: Float,
        val vy: Float,
        val label: String,
        val isTarget: Boolean,
        val sequenceNumber: Int = 0, // >0 for Follow the Sequence (#84)
        val colorHex: Long,
        val isHit: Boolean = false,
    )

    data class TargetArenaState(
        val activityId: String,
        val instruction: String,
        val orbs: List<ArenaOrb>,
        val nextSequence: Int = 1,
        val hits: Int = 0,
        val targetHitsGoal: Int = 12,
        val wrongTaps: Int = 0,
        val secondsLeft: Int = 25,
    ) {
        val isComplete: Boolean get() = hits >= targetHitsGoal || secondsLeft <= 0
    }

    fun createTargetArena(activityId: String, diff: NinjaDifficulty, rng: Random = Random.Default): TargetArenaState {
        val speedScale = 0.012f + diff.ordinal * 0.006f
        val isSequence = activityId == "follow_the_sequence"
        val isMoving = activityId in setOf("target_tracking", "moving_object_tracking", "distraction_test", "focus_challenge")
        val orbCount = if (isSequence) (5 + diff.ordinal).coerceAtMost(9) else (5 + diff.ordinal)
        val goal = if (isSequence) orbCount else (8 + diff.ordinal * 3)

        val orbs = if (isSequence) {
            List(orbCount) { idx ->
                ArenaOrb(
                    id = idx,
                    xFrac = 0.14f + (idx % 3) * 0.34f + rng.nextFloat() * 0.08f,
                    yFrac = 0.15f + (idx / 3) * 0.28f + rng.nextFloat() * 0.08f,
                    vx = if (diff.ordinal >= 3) (rng.nextFloat() - 0.5f) * speedScale else 0f,
                    vy = if (diff.ordinal >= 3) (rng.nextFloat() - 0.5f) * speedScale else 0f,
                    label = "${idx + 1}",
                    isTarget = true,
                    sequenceNumber = idx + 1,
                    colorHex = 0xFF00E5FFL,
                )
            }
        } else {
            spawnTargetWave(activityId, orbCount, speedScale, isMoving, rng)
        }

        val instruction = when (activityId) {
            "follow_the_sequence" -> "Tap numbered nodes 1 → $orbCount in exact ascending order!"
            "distraction_test" -> "Strike ONLY GOLD targets (★)! Ignore RED decoys (✕)!"
            "attention_test" -> "Tap ONLY CYAN targets (◆)! Ignore all other symbols!"
            "moving_object_tracking", "target_tracking" -> "Track & tap moving glowing target orbs!"
            "quick_tap_challenge" -> "Tap $goal glowing targets as fast as you can!"
            else -> "Stay locked in: tap glowing target orbs ($goal hits)!"
        }
        return TargetArenaState(
            activityId = activityId,
            instruction = instruction,
            orbs = orbs,
            nextSequence = 1,
            hits = 0,
            targetHitsGoal = goal,
            wrongTaps = 0,
            secondsLeft = (28 - diff.ordinal * 2).coerceAtLeast(16),
        )
    }

    fun spawnTargetWave(
        activityId: String,
        count: Int,
        speedScale: Float,
        moving: Boolean,
        rng: Random,
    ): List<ArenaOrb> {
        val targetCount = (count / 2).coerceAtLeast(2)
        return List(count) { i ->
            val isTarget = i < targetCount
            val label = when {
                activityId == "distraction_test" && isTarget -> "★"
                activityId == "distraction_test" -> "✕"
                activityId == "attention_test" && isTarget -> "◆"
                activityId == "attention_test" -> "●"
                isTarget -> "🎯"
                else -> "✕"
            }
            val color = when {
                activityId == "distraction_test" && isTarget -> 0xFFFFD54FL
                isTarget -> 0xFF00E5FFL
                else -> 0xFFFF3B5CL
            }
            ArenaOrb(
                id = rng.nextInt(1_000_000),
                xFrac = 0.14f + rng.nextFloat() * 0.72f,
                yFrac = 0.14f + rng.nextFloat() * 0.72f,
                vx = if (moving) (if (rng.nextBoolean()) 1f else -1f) * speedScale * (0.7f + rng.nextFloat() * 0.6f) else 0f,
                vy = if (moving) (if (rng.nextBoolean()) 1f else -1f) * speedScale * (0.7f + rng.nextFloat() * 0.6f) else 0f,
                label = label,
                isTarget = isTarget,
                colorHex = color,
            )
        }
    }
}
