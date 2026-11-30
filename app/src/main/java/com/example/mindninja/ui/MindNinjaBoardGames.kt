package com.example.mindninja.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindninja.engine.MindNinjaPuzzleEngines
import com.example.mindninja.model.NinjaThemePreset
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MistSilver
import com.example.ui.theme.PrismWhite
import com.example.ui.theme.SpaceBlack

// ==================== 1. SUDOKU BOARD (4x4 & 6x6) ====================

@Composable
fun SudokuBoardView(
    state: MindNinjaPuzzleEngines.SudokuState,
    hintsLeft: Int,
    theme: NinjaThemePreset,
    onSelectCell: (Int) -> Unit,
    onEnterDigit: (Int) -> Unit,
    onUseHint: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "${state.size}×${state.size} SUDOKU • ${state.filledCount}/${state.totalCells}",
                style = MaterialTheme.typography.labelMedium,
                color = theme.primaryColor,
            )
            Text(
                text = "Mistakes: ${state.mistakes}",
                style = MaterialTheme.typography.labelMedium,
                color = if (state.mistakes > 0) theme.accentRed else MistSilver,
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(DeepObsidian)
                .border(1.5.dp, theme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(8.dp),
        ) {
            for (r in 0 until state.size) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    for (c in 0 until state.size) {
                        val idx = r * state.size + c
                        val v = state.board[idx]
                        val locked = idx in state.locked
                        val selected = state.selectedCell == idx
                        val wrong = v != 0 && v != state.solution[idx]
                        val boxTint = ((r / state.boxRows) + (c / state.boxCols)) % 2 == 0
                        val bg = when {
                            selected -> theme.primaryColor.copy(alpha = 0.34f)
                            wrong -> theme.accentRed.copy(alpha = 0.30f)
                            locked -> if (boxTint) Color(0xFF151F3E) else Color(0xFF101830)
                            else -> if (boxTint) Color(0xFF0D142B) else Color(0xFF090F22)
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = when {
                                        selected -> theme.primaryColor
                                        wrong -> theme.accentRed
                                        else -> theme.primaryColor.copy(alpha = 0.22f)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                )
                                .clickable(enabled = !locked) { onSelectCell(idx) }
                                .testTag("sudoku_cell_$idx"),
                        ) {
                            Text(
                                text = if (v == 0) "" else v.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = if (locked) FontWeight.Bold else FontWeight.SemiBold,
                                color = when {
                                    wrong -> theme.accentRed
                                    locked -> PrismWhite
                                    else -> theme.primaryColor
                                },
                            )
                        }
                    }
                }
            }
        }

        // Digit Pad
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            for (d in 1..state.size) {
                Surface(
                    onClick = { onEnterDigit(d) },
                    shape = RoundedCornerShape(12.dp),
                    color = theme.primaryColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.2.dp, theme.primaryColor.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("sudoku_digit_$d"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(d.toString(), style = MaterialTheme.typography.titleMedium, color = PrismWhite)
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Surface(
                onClick = { onEnterDigit(0) },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF1A223D),
                border = BorderStroke(1.dp, MistSilver.copy(alpha = 0.35f)),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("CLEAR CELL", style = MaterialTheme.typography.labelLarge, color = MistSilver)
                }
            }
            Surface(
                onClick = onUseHint,
                enabled = hintsLeft > 0,
                shape = RoundedCornerShape(12.dp),
                color = theme.goldColor.copy(alpha = if (hintsLeft > 0) 0.18f else 0.06f),
                border = BorderStroke(1.dp, theme.goldColor.copy(alpha = if (hintsLeft > 0) 0.7f else 0.2f)),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = theme.goldColor, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AUTO-FILL ($hintsLeft)", style = MaterialTheme.typography.labelLarge, color = theme.goldColor)
                }
            }
        }
    }
}

// ==================== 2. SLIDING / JIGSAW / NUMBER PUZZLE ====================

@Composable
fun SlidingBoardView(
    state: MindNinjaPuzzleEngines.SlidingPuzzleState,
    theme: NinjaThemePreset,
    onTileTap: (Int) -> Unit,
) {
    val mosaicColors = listOf(
        Color(0xFF00E5FF), Color(0xFFC048FF), Color(0xFF10D978), Color(0xFFFFD54F),
        Color(0xFFFF3B5C), Color(0xFF38BDF8), Color(0xFFE040FB), Color(0xFFFF7A59),
        Color(0xFF2DD4BF), Color(0xFFA78BFA), Color(0xFF34D399), Color(0xFFFBBF24),
        Color(0xFFFB7185), Color(0xFF60A5FA), Color(0xFFC084FC),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = if (state.isJigsawThemed) {
                "Slide color mosaic tiles into order 1 → ${state.gridSize * state.gridSize - 1} • Moves: ${state.moves}"
            } else {
                "Tap any tile next to the gap to order 1 → ${state.gridSize * state.gridSize - 1} • Moves: ${state.moves}"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MistSilver,
            textAlign = TextAlign.Center,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(DeepObsidian)
                .border(1.5.dp, theme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                .padding(12.dp),
        ) {
            for (r in 0 until state.gridSize) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    for (c in 0 until state.gridSize) {
                        val idx = r * state.gridSize + c
                        val value = state.tiles[idx]
                        val inPlace = value == idx + 1
                        val tileTint = if (state.isJigsawThemed && value > 0) {
                            mosaicColors[(value - 1) % mosaicColors.size]
                        } else if (inPlace) {
                            Color(0xFF10D978)
                        } else {
                            theme.primaryColor
                        }

                        if (value == 0) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SpaceBlack.copy(alpha = 0.7f)),
                            )
                        } else {
                            Surface(
                                onClick = { onTileTap(idx) },
                                shape = RoundedCornerShape(14.dp),
                                color = tileTint.copy(alpha = if (state.isJigsawThemed) 0.34f else 0.18f),
                                border = BorderStroke(1.6.dp, tileTint),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .testTag("sliding_tile_$idx"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = value.toString(),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = PrismWhite,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 3. WATER SORT PUZZLE ====================

@Composable
fun WaterSortBoardView(
    state: MindNinjaPuzzleEngines.WaterSortState,
    theme: NinjaThemePreset,
    onTubeTap: (Int) -> Unit,
) {
    val liquidColors = listOf(
        Color(0xFF00E5FF),
        Color(0xFFFF3B5C),
        Color(0xFFFFD54F),
        Color(0xFF10D978),
        Color(0xFFC048FF),
        Color(0xFFFF7A59),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Tap a tube to pick up top liquid, then tap a matching or empty tube • Moves: ${state.moves}",
            style = MaterialTheme.typography.bodyMedium,
            color = MistSilver,
            textAlign = TextAlign.Center,
        )

        val rows = state.tubes.withIndex().chunked(4)
        rows.forEach { rowChunk ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth(),
            ) {
                rowChunk.forEach { (tubeIdx, layers) ->
                    val isSelected = state.selectedTube == tubeIdx
                    val isComplete = layers.size == state.capacity && layers.distinct().size == 1
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset(y = if (isSelected) (-10).dp else 0.dp)
                            .clickable { onTubeTap(tubeIdx) }
                            .testTag("water_tube_$tubeIdx"),
                    ) {
                        Column(
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .width(56.dp)
                                .height(148.dp)
                                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 8.dp, topEnd = 8.dp))
                                .background(DeepObsidian.copy(alpha = 0.9f))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.6.dp,
                                    color = when {
                                        isSelected -> theme.goldColor
                                        isComplete -> Color(0xFF10D978)
                                        else -> PrismWhite.copy(alpha = 0.45f)
                                    },
                                    shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 8.dp, topEnd = 8.dp),
                                )
                                .padding(4.dp),
                        ) {
                            layers.reversed().forEach { colorId ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(31.dp)
                                        .padding(vertical = 1.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(liquidColors[colorId % liquidColors.size]),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isComplete) "✓" else "T${tubeIdx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isComplete) Color(0xFF10D978) else MistSilver,
                        )
                    }
                }
            }
        }
    }
}

// ==================== 4. TOWER OF HANOI ====================

@Composable
fun HanoiBoardView(
    state: MindNinjaPuzzleEngines.HanoiState,
    theme: NinjaThemePreset,
    onPegTap: (Int) -> Unit,
) {
    val discColors = listOf(
        Color(0xFF00E5FF),
        Color(0xFF10D978),
        Color(0xFFFFD54F),
        Color(0xFFC048FF),
        Color(0xFFFF3B5C),
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Move all ${state.discCount} discs to Peg 3 • Never place a larger disc on a smaller one\nMoves: ${state.moves} (Optimal: ${state.optimalMoves})",
            style = MaterialTheme.typography.bodyMedium,
            color = MistSilver,
            textAlign = TextAlign.Center,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DeepObsidian)
                .border(1.4.dp, theme.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(12.dp),
        ) {
            state.pegs.forEachIndexed { pegIdx, discs ->
                val isSelected = state.selectedPeg == pegIdx
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) theme.goldColor.copy(alpha = 0.14f) else Color(0xFF0B1226))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) theme.goldColor else theme.primaryColor.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(14.dp),
                        )
                        .clickable { onPegTap(pegIdx) }
                        .padding(vertical = 10.dp, horizontal = 4.dp)
                        .testTag("hanoi_peg_$pegIdx"),
                ) {
                    // Vertical Peg Rod
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(155.dp)
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (pegIdx == 2) theme.goldColor.copy(alpha = 0.65f) else MistSilver.copy(alpha = 0.35f)),
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        discs.reversed().forEach { radius ->
                            val frac = 0.38f + (radius.toFloat() / state.discCount.toFloat()) * 0.56f
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .height(24.dp)
                                    .padding(vertical = 2.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(discColors[(radius - 1) % discColors.size]),
                            ) {
                                Text(radius.toString(), style = MaterialTheme.typography.labelSmall, color = SpaceBlack, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (pegIdx == 2) "GOAL 3" else "PEG ${pegIdx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (pegIdx == 2) theme.goldColor else MistSilver,
                        )
                    }
                }
            }
        }
    }
}

// ==================== 5. MAZE CHALLENGE ====================

@Composable
fun MazeBoardView(
    state: MindNinjaPuzzleEngines.MazeState,
    theme: NinjaThemePreset,
    onMove: (Int, Int) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Guide the Cyan Ninja Orb to the Gold Exit Portal • Steps: ${state.steps}",
            style = MaterialTheme.typography.bodyMedium,
            color = MistSilver,
            textAlign = TextAlign.Center,
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(18.dp))
                .background(SpaceBlack)
                .border(1.5.dp, theme.primaryColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
        ) {
            val cell = size.width / state.size
            for (r in 0 until state.size) {
                for (c in 0 until state.size) {
                    if (state.grid[r][c] == 1) {
                        drawRect(
                            color = Color(0xFF1A254B),
                            topLeft = Offset(c * cell, r * cell),
                            size = Size(cell, cell),
                        )
                    }
                }
            }
            // Goal Portal
            drawCircle(
                color = theme.goldColor,
                radius = cell * 0.36f,
                center = Offset((state.goalCol + 0.5f) * cell, (state.goalRow + 0.5f) * cell),
            )
            // Player Ninja Orb
            drawCircle(
                color = theme.primaryColor,
                radius = cell * 0.38f,
                center = Offset((state.playerCol + 0.5f) * cell, (state.playerRow + 0.5f) * cell),
            )
        }

        // Tactile D-Pad (56dp touch targets)
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
                onClick = { onMove(-1, 0) },
                shape = RoundedCornerShape(14.dp),
                color = theme.primaryColor.copy(alpha = 0.2f),
                border = BorderStroke(1.2.dp, theme.primaryColor),
                modifier = Modifier.size(56.dp).testTag("maze_up"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Move Up", tint = PrismWhite, modifier = Modifier.size(30.dp))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    onClick = { onMove(0, -1) },
                    shape = RoundedCornerShape(14.dp),
                    color = theme.primaryColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.2.dp, theme.primaryColor),
                    modifier = Modifier.size(56.dp).testTag("maze_left"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Move Left", tint = PrismWhite, modifier = Modifier.size(30.dp))
                    }
                }
                Surface(
                    onClick = { onMove(1, 0) },
                    shape = RoundedCornerShape(14.dp),
                    color = theme.primaryColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.2.dp, theme.primaryColor),
                    modifier = Modifier.size(56.dp).testTag("maze_down"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Move Down", tint = PrismWhite, modifier = Modifier.size(30.dp))
                    }
                }
                Surface(
                    onClick = { onMove(0, 1) },
                    shape = RoundedCornerShape(14.dp),
                    color = theme.primaryColor.copy(alpha = 0.2f),
                    border = BorderStroke(1.2.dp, theme.primaryColor),
                    modifier = Modifier.size(56.dp).testTag("maze_right"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Move Right", tint = PrismWhite, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }
    }
}

// ==================== 6. WORD SEARCH ====================

@Composable
fun WordSearchBoardView(
    state: MindNinjaPuzzleEngines.WordSearchState,
    theme: NinjaThemePreset,
    onCellTap: (Int) -> Unit,
) {
    val foundCellIndices = state.foundWords.flatMap { state.wordCells[it].orEmpty() }.toSet()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Tap all letters of each hidden word (${state.foundWords.size}/${state.targetWords.size} found)",
            style = MaterialTheme.typography.bodyMedium,
            color = MistSilver,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
        ) {
            state.targetWords.forEach { word ->
                val found = word in state.foundWords
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (found) Color(0xFF10D978).copy(alpha = 0.22f) else DeepObsidian)
                        .border(1.dp, if (found) Color(0xFF10D978) else theme.primaryColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = word,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (found) Color(0xFF7AF5B4) else PrismWhite,
                        textDecoration = if (found) TextDecoration.LineThrough else TextDecoration.None,
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(DeepObsidian)
                .border(1.4.dp, theme.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(8.dp),
        ) {
            for (r in 0 until state.gridSize) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until state.gridSize) {
                        val idx = r * state.gridSize + c
                        val selected = idx in state.selectedCells
                        val found = idx in foundCellIndices
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        selected -> theme.goldColor.copy(alpha = 0.38f)
                                        found -> Color(0xFF10D978).copy(alpha = 0.28f)
                                        else -> Color(0xFF0E1630)
                                    },
                                )
                                .border(
                                    1.dp,
                                    when {
                                        selected -> theme.goldColor
                                        found -> Color(0xFF10D978)
                                        else -> theme.primaryColor.copy(alpha = 0.22f)
                                    },
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { onCellTap(idx) }
                                .testTag("wordsearch_cell_$idx"),
                        ) {
                            Text(
                                text = state.letters[idx].toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrismWhite,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== 7. CONNECT THE DOTS ====================

@Composable
fun ConnectDotsBoardView(
    state: MindNinjaPuzzleEngines.ConnectDotsState,
    theme: NinjaThemePreset,
    onDotTap: (Int) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "${state.shapeName} • Tap node #${state.nextExpected.coerceAtMost(state.nodes.size)} next!",
            style = MaterialTheme.typography.titleSmall,
            color = theme.goldColor,
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(22.dp))
                .background(DeepObsidian)
                .border(1.5.dp, theme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(22.dp)),
        ) {
            val widthDp = maxWidth
            val heightDp = maxHeight

            Canvas(modifier = Modifier.fillMaxSize()) {
                val connected = (state.nextExpected - 1).coerceAtMost(state.nodes.size)
                for (i in 0 until (connected - 1)) {
                    val (x1, y1) = state.nodes[i]
                    val (x2, y2) = state.nodes[i + 1]
                    drawLine(
                        color = theme.primaryColor,
                        start = Offset(x1 * size.width, y1 * size.height),
                        end = Offset(x2 * size.width, y2 * size.height),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
                if (state.isSolved && state.nodes.size >= 3) {
                    val (x1, y1) = state.nodes.last()
                    val (x2, y2) = state.nodes.first()
                    drawLine(
                        color = theme.goldColor,
                        start = Offset(x1 * size.width, y1 * size.height),
                        end = Offset(x2 * size.width, y2 * size.height),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            state.nodes.forEachIndexed { idx, (xf, yf) ->
                val num = idx + 1
                val done = num < state.nextExpected
                val isNext = num == state.nextExpected
                val nodeSize = 42.dp
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(
                            x = widthDp * xf - nodeSize / 2,
                            y = heightDp * yf - nodeSize / 2,
                        )
                        .size(nodeSize)
                        .clip(CircleShape)
                        .background(
                            when {
                                done -> Color(0xFF10D978)
                                isNext -> theme.goldColor
                                else -> Color(0xFF162142)
                            },
                        )
                        .border(2.dp, if (isNext) PrismWhite else theme.primaryColor, CircleShape)
                        .clickable { onDotTap(num) }
                        .testTag("connect_dot_$num"),
                ) {
                    Text(
                        text = num.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (done || isNext) SpaceBlack else PrismWhite,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

// ==================== 8. BLOCK PUZZLE (6x6) ====================

@Composable
fun BlockPuzzleBoardView(
    state: MindNinjaPuzzleEngines.BlockPuzzleState,
    theme: NinjaThemePreset,
    onSelectPiece: (Int) -> Unit,
    onPlaceCell: (Int, Int) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Clear ${state.targetLines} full rows or columns • Cleared: ${state.linesCleared}/${state.targetLines}",
            style = MaterialTheme.typography.titleSmall,
            color = theme.primaryColor,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(18.dp))
                .background(DeepObsidian)
                .border(1.5.dp, theme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .padding(8.dp),
        ) {
            for (r in 0 until state.gridSize) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until state.gridSize) {
                        val colorHex = state.occupied[r * state.gridSize + c]
                        val filled = colorHex != 0L
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (filled) Color(colorHex) else Color(0xFF101833))
                                .border(1.dp, if (filled) PrismWhite.copy(alpha = 0.4f) else theme.primaryColor.copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                .clickable { onPlaceCell(r, c) }
                                .testTag("block_cell_${r}_$c"),
                        )
                    }
                }
            }
        }

        Text("Select a block piece below, then tap top-left anchor cell on grid:", style = MaterialTheme.typography.labelSmall, color = MistSilver)

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            state.tray.forEach { piece ->
                val selected = piece.id == state.selectedPieceId
                Surface(
                    onClick = { onSelectPiece(piece.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) Color(piece.colorHex).copy(alpha = 0.22f) else DeepObsidian,
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) Color(piece.colorHex) else MistSilver.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp)
                        .testTag("block_piece_${piece.id}"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (r in 0..2) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    for (c in 0..2) {
                                        val on = (r to c) in piece.cells
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(if (on) Color(piece.colorHex) else Color.Transparent),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 9. RUBIK'S SLICE SHIFTER ====================

@Composable
fun RubikSliceBoardView(
    state: MindNinjaPuzzleEngines.RubikSliceState,
    theme: NinjaThemePreset,
    onShift: (Boolean, Int, Int) -> Unit,
) {
    val cubeColors = listOf(Color(0xFF00E5FF), Color(0xFFFF3B5C), Color(0xFFFFD54F))

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Align each horizontal row to ONE uniform color! • Moves: ${state.moves}",
            style = MaterialTheme.typography.bodyMedium,
            color = MistSilver,
            textAlign = TextAlign.Center,
        )

        // Top Column Up Shift Arrows
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (c in 0..2) {
                Surface(
                    onClick = { onShift(false, c, -1) },
                    shape = RoundedCornerShape(10.dp),
                    color = theme.primaryColor.copy(alpha = 0.18f),
                    modifier = Modifier.size(48.dp).testTag("rubik_col_up_$c"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Shift column $c up", tint = PrismWhite)
                    }
                }
            }
        }

        // 3 Rows with Left/Right Shift Arrows
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (r in 0..2) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = { onShift(true, r, -1) },
                        shape = RoundedCornerShape(10.dp),
                        color = theme.secondaryColor.copy(alpha = 0.22f),
                        modifier = Modifier.size(48.dp).testTag("rubik_row_left_$r"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Shift row $r left", tint = PrismWhite)
                        }
                    }

                    for (c in 0..2) {
                        val colorId = state.cells[r * 3 + c]
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(cubeColors[colorId % cubeColors.size])
                                .border(2.dp, PrismWhite.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                        )
                    }

                    Surface(
                        onClick = { onShift(true, r, 1) },
                        shape = RoundedCornerShape(10.dp),
                        color = theme.secondaryColor.copy(alpha = 0.22f),
                        modifier = Modifier.size(48.dp).testTag("rubik_row_right_$r"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Shift row $r right", tint = PrismWhite)
                        }
                    }
                }
            }
        }

        // Bottom Column Down Shift Arrows
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            for (c in 0..2) {
                Surface(
                    onClick = { onShift(false, c, 1) },
                    shape = RoundedCornerShape(10.dp),
                    color = theme.primaryColor.copy(alpha = 0.18f),
                    modifier = Modifier.size(48.dp).testTag("rubik_col_down_$c"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Shift column $c down", tint = PrismWhite)
                    }
                }
            }
        }
    }
}

// ==================== 10. CARD MATCHING ====================

@Composable
fun CardMatchBoardView(
    state: MindNinjaPuzzleEngines.CardMatchState,
    theme: NinjaThemePreset,
    onCardTap: (Int) -> Unit,
) {
    val cols = 4
    val rows = state.cards.chunked(cols)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "Pairs Matched: ${state.matchesFound}/${state.totalPairs} • Moves: ${state.moves}",
            style = MaterialTheme.typography.titleSmall,
            color = theme.primaryColor,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            rows.forEachIndexed { rIdx, rowCards ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    rowCards.forEachIndexed { cIdx, card ->
                        val index = rIdx * cols + cIdx
                        val revealed = card.isFaceUp || card.isMatched
                        Surface(
                            onClick = { onCardTap(index) },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                card.isMatched -> Color(0xFF10D978).copy(alpha = 0.24f)
                                card.isFaceUp -> theme.primaryColor.copy(alpha = 0.28f)
                                else -> DeepObsidian
                            },
                            border = BorderStroke(
                                1.5.dp,
                                when {
                                    card.isMatched -> Color(0xFF10D978)
                                    card.isFaceUp -> theme.primaryColor
                                    else -> theme.secondaryColor.copy(alpha = 0.45f)
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.95f)
                                .testTag("card_match_$index"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (revealed) card.symbol else "?",
                                    fontSize = if (revealed) 28.sp else 22.sp,
                                    color = if (revealed) PrismWhite else theme.secondaryColor,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== 11. MEMORY GRID (#5 Pattern, #12 Position) ====================

@Composable
fun MemoryGridBoardView(
    state: MindNinjaPuzzleEngines.MemoryGridState,
    theme: NinjaThemePreset,
    onCellTap: (Int) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = if (state.isShowingPattern) {
                "MEMORIZE THE GLOWING TILES! (Round ${state.round}/${state.maxRounds})"
            } else {
                "TAP ALL ${state.targetCells.size} GLOWING POSITIONS! (${state.tappedCells.size}/${state.targetCells.size})"
            },
            style = MaterialTheme.typography.titleSmall,
            color = if (state.isShowingPattern) theme.goldColor else theme.primaryColor,
            textAlign = TextAlign.Center,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(20.dp))
                .background(DeepObsidian)
                .border(1.5.dp, theme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .padding(12.dp),
        ) {
            for (r in 0 until state.gridSize) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until state.gridSize) {
                        val idx = r * state.gridSize + c
                        val lit = (state.isShowingPattern && idx in state.targetCells) || idx in state.tappedCells
                        val wrong = idx in state.wrongCells
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        wrong -> theme.accentRed.copy(alpha = 0.65f)
                                        lit -> theme.primaryColor
                                        else -> Color(0xFF101936)
                                    },
                                )
                                .border(
                                    1.4.dp,
                                    if (lit) PrismWhite else theme.primaryColor.copy(alpha = 0.25f),
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable(enabled = !state.isShowingPattern) { onCellTap(idx) }
                                .testTag("mem_grid_$idx"),
                        )
                    }
                }
            }
        }
    }
}

// ==================== 12. SIMON SEQUENCE / SOUND MEMORY (#7, #11) ====================

@Composable
fun SimonBoardView(
    state: MindNinjaPuzzleEngines.SimonState,
    theme: NinjaThemePreset,
    onPadTap: (Int) -> Unit,
) {
    val padSpecs = listOf(
        Triple("DO", Color(0xFF00E5FF), "C5"),
        Triple("RE", Color(0xFFFF3B5C), "D5"),
        Triple("MI", Color(0xFF10D978), "E5"),
        Triple("SOL", Color(0xFFFFD54F), "G5"),
        Triple("LA", Color(0xFFC048FF), "A5"),
        Triple("HI", Color(0xFFFF7A59), "C6"),
    ).take(state.padCount)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = if (state.isPlayingSequence) {
                if (state.soundFocused) "LISTEN & WATCH THE TONE SEQUENCE…" else "WATCH THE NEON SEQUENCE…"
            } else {
                "YOUR TURN! Repeat step ${state.inputIndex + 1} of ${state.sequence.size} (Round ${state.round}/${state.maxRounds})"
            },
            style = MaterialTheme.typography.titleSmall,
            color = if (state.isPlayingSequence) theme.goldColor else Color(0xFF10D978),
            textAlign = TextAlign.Center,
        )

        val rows = padSpecs.withIndex().chunked(2)
        rows.forEach { chunk ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                chunk.forEach { (padIdx, spec) ->
                    val lit = state.activeFlashPad == padIdx
                    Surface(
                        onClick = { onPadTap(padIdx) },
                        enabled = !state.isPlayingSequence,
                        shape = RoundedCornerShape(20.dp),
                        color = if (lit) spec.second else spec.second.copy(alpha = 0.22f),
                        border = BorderStroke(if (lit) 3.dp else 1.6.dp, if (lit) PrismWhite else spec.second),
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                            .testTag("simon_pad_$padIdx"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                text = if (state.soundFocused) "♫ ${spec.first}" else "PAD ${padIdx + 1}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (lit) SpaceBlack else PrismWhite,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = spec.third,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (lit) SpaceBlack else MistSilver,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==================== 13. VISUAL GRID TAP (#68 Difference, #69 Hidden Objects) ====================

@Composable
fun VisualGridTapBoardView(
    state: MindNinjaPuzzleEngines.VisualGridTapState,
    theme: NinjaThemePreset,
    onCellTap: (Int) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = "${state.targetLabel} (Round ${state.round}/${state.maxRounds})",
            style = MaterialTheme.typography.titleSmall,
            color = theme.goldColor,
            textAlign = TextAlign.Center,
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DeepObsidian)
                .border(1.4.dp, theme.primaryColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .padding(10.dp),
        ) {
            for (r in 0 until state.gridSize) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until state.gridSize) {
                        val idx = r * state.gridSize + c
                        val found = idx in state.foundIndices
                        Surface(
                            onClick = { onCellTap(idx) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (found) Color(0xFF10D978).copy(alpha = 0.30f) else Color(0xFF101936),
                            border = BorderStroke(
                                1.2.dp,
                                if (found) Color(0xFF10D978) else theme.primaryColor.copy(alpha = 0.25f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .testTag("visual_grid_$idx"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = state.cells[idx],
                                    fontSize = if (state.gridSize == 5) 22.sp else 26.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
