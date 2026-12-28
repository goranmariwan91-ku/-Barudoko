package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.BarudokoUiState
import com.example.game.BarudokoViewModel
import com.example.game.GameHapticEvent
import com.example.game.formatElapsedTime
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalBarudokoColors
import com.example.ui.theme.NotoSansArabicFontFamily
import kotlinx.coroutines.flow.collectLatest

@Composable
fun BarudokoScreen(
    viewModel: BarudokoViewModel,
    isDark: Boolean,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = LocalBarudokoColors.current
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(viewModel) {
        viewModel.haptics.collectLatest { event ->
            when (event) {
                GameHapticEvent.TAP_MARK -> haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                GameHapticEvent.PLACE_NUT, GameHapticEvent.HINT, GameHapticEvent.WIN ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                GameHapticEvent.ERROR, GameHapticEvent.LOSE ->
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    0.0f to colors.bgGradStart,
                    0.55f to colors.bgGradMid,
                    1.0f to colors.bgGradEnd,
                    start = Offset(0f, 0f),
                    end = Offset(600f, 1900f),
                ),
            ),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .navigationBarsPadding(),
            ) {
                val isWideLandscape = maxWidth >= 680.dp && maxWidth > maxHeight * 1.1f

                if (isWideLandscape) {
                    LandscapeLayout(
                        state = state,
                        isDark = isDark,
                        onToggleTheme = { viewModel.toggleTheme(isDark) },
                        onCellTap = viewModel::onCellTap,
                        onSwipeStep = viewModel::onSwipeStep,
                        onSwipeEnd = viewModel::onSwipeEnd,
                        onUndo = viewModel::onUndo,
                        onHint = viewModel::onHint,
                        onRestart = viewModel::onRestart,
                    )
                } else {
                    PortraitLayout(
                        state = state,
                        isDark = isDark,
                        onToggleTheme = { viewModel.toggleTheme(isDark) },
                        onCellTap = viewModel::onCellTap,
                        onSwipeStep = viewModel::onSwipeStep,
                        onSwipeEnd = viewModel::onSwipeEnd,
                        onUndo = viewModel::onUndo,
                        onHint = viewModel::onHint,
                        onRestart = viewModel::onRestart,
                    )
                }
            }

            EndGameOverlay(
                visible = state.showEndOverlay,
                outcome = state.outcome,
                level = state.level,
                elapsedMs = state.elapsedMs,
                onNextLevel = viewModel::onNextLevel,
                onRetry = viewModel::onRestart,
            )
        }
    }
}

@Composable
private fun PortraitLayout(
    state: BarudokoUiState,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onCellTap: (Int, Int) -> Unit,
    onSwipeStep: (Int, Int, Int, Int) -> Unit,
    onSwipeEnd: () -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            WordmarkHeader(
                isDark = isDark,
                onToggleTheme = onToggleTheme,
            )

            StatsBar(state = state)

            BarudokoBoard(
                puzzle = state.puzzle,
                grid = state.grid,
                isBusy = state.isBusy,
                badCells = state.badCells,
                hintCells = state.hintCells,
                shakeCell = state.shakeCell,
                shakeTrigger = state.shakeTrigger,
                sparkleCell = state.sparkleCell,
                sparkleTrigger = state.sparkleTrigger,
                onCellTap = onCellTap,
                onSwipeStep = onSwipeStep,
                onSwipeEnd = onSwipeEnd,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(min = 260.dp, max = 460.dp)
                    .padding(vertical = 2.dp),
            )

            HowToSection()

            ActionButtonsRow(
                state = state,
                onUndo = onUndo,
                onHint = onHint,
                onRestart = onRestart,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        }
    }
}

@Composable
private fun LandscapeLayout(
    state: BarudokoUiState,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
    onCellTap: (Int, Int) -> Unit,
    onSwipeStep: (Int, Int, Int, Int) -> Unit,
    onSwipeEnd: () -> Unit,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BarudokoBoard(
            puzzle = state.puzzle,
            grid = state.grid,
            isBusy = state.isBusy,
            badCells = state.badCells,
            hintCells = state.hintCells,
            shakeCell = state.shakeCell,
            shakeTrigger = state.shakeTrigger,
            sparkleCell = state.sparkleCell,
            sparkleTrigger = state.sparkleTrigger,
            onCellTap = onCellTap,
            onSwipeStep = onSwipeStep,
            onSwipeEnd = onSwipeEnd,
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 4.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            WordmarkHeader(
                isDark = isDark,
                onToggleTheme = onToggleTheme,
            )
            StatsBar(state = state)
            HowToSection()
            ActionButtonsRow(
                state = state,
                onUndo = onUndo,
                onHint = onHint,
                onRestart = onRestart,
            )
        }
    }
}

@Composable
private fun StatsBar(state: BarudokoUiState) {
    val colors = LocalBarudokoColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        StatPill(modifier = Modifier.testTag("level_pill")) {
            Text(
                text = stringResource(R.string.stat_level_label),
                fontFamily = NotoSansArabicFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = colors.ink,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = state.level.toString(),
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = colors.ink,
                )
            }
        }

        StatPill(modifier = Modifier.testTag("progress_time_pill")) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Text(
                        text = "${state.pieceCount}/${state.boardSize}",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.ink,
                    )
                    Text(
                        text = "·",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = colors.soft,
                    )
                    Text(
                        text = formatElapsedTime(state.elapsedMs),
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = colors.ink,
                    )
                }
            }
        }

        HeartsPill(
            hearts = state.hearts,
            maxHearts = BarudokoUiState.MAX_HEARTS,
            heartLostTrigger = state.lastHeartLostTrigger,
            modifier = Modifier.testTag("hearts_pill"),
        )
    }
}

@Composable
private fun HowToSection() {
    val colors = LocalBarudokoColors.current
    val nutId = "inline_chestnut"
    val inlineContent = mapOf(
        nutId to InlineTextContent(
            placeholder = Placeholder(
                width = 16.sp,
                height = 16.sp,
                placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
            ),
        ) {
            ChestnutIllustration(modifier = Modifier.size(16.dp))
        },
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.howto_keys_before))
                appendInlineContent(nutId, stringResource(R.string.cd_chestnut))
            },
            inlineContent = inlineContent,
            fontFamily = NotoSansArabicFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            lineHeight = 23.sp,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )
        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.howto_rule_before))
                appendInlineContent(nutId, stringResource(R.string.cd_chestnut))
                append(stringResource(R.string.howto_rule_after))
            },
            inlineContent = inlineContent,
            fontFamily = NotoSansArabicFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 20.sp,
            color = colors.soft,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ActionButtonsRow(
    state: BarudokoUiState,
    onUndo: () -> Unit,
    onHint: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ChunkyActionButton(
            label = stringResource(R.string.action_undo),
            icon = BarudokoActionIcon.UNDO,
            enabled = state.canUndo,
            onClick = onUndo,
            testTag = "undo_button",
            modifier = Modifier.weight(1f),
        )
        ChunkyActionButton(
            label = stringResource(R.string.action_hint),
            icon = BarudokoActionIcon.HINT,
            enabled = state.canHint,
            onClick = onHint,
            testTag = "hint_button",
            badgeCount = state.hints,
            modifier = Modifier.weight(1f),
        )
        ChunkyActionButton(
            label = stringResource(R.string.action_restart),
            icon = BarudokoActionIcon.RESTART,
            enabled = !state.isBusy && state.puzzle != null,
            onClick = onRestart,
            testTag = "restart_button",
            modifier = Modifier.weight(1f),
        )
    }
}
