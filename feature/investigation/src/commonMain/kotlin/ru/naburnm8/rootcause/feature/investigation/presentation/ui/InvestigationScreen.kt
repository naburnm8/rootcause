package ru.naburnm8.rootcause.feature.investigation.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.background
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.text
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.case.CaseDefinition
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.player.PlayerProgress
import ru.naburnm8.rootcause.engine.runner.RunnerScreen
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.InvestigationTab
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.InvestigationTabButton
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui.CluesTabUi
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui.HistoryTabUi
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui.HypothesesTabUi
import ru.naburnm8.rootcause.feature.investigation.presentation.uimodel.InvestigationToolUiModel
import ru.naburnm8.rootcause.feature.issuedetails.presentation.ui.TimeBudgetCard

@Composable
fun InvestigationScreen(
    modifier: Modifier = Modifier,
    caseState: CaseState,
    caseDefinition: CaseDefinition,
    runnerScreen: RunnerScreen,
    progress: PlayerProgress,
    investigationTools: List<InvestigationToolUiModel>,
    reduce: (CaseState, PlayerProgress, GameAction) -> Unit,
) {
    var selectedTool by remember { mutableStateOf(investigationTools.firstOrNull()) }
    var tab by remember { mutableStateOf<InvestigationTab?>(null) }

    val dispatch: (GameAction) -> Unit = { action ->
        reduce(caseState, progress, action)
    }

    Scaffold(
        modifier = modifier,
        containerColor = background,
        topBar = {
            InvestigationHeader(
                definition = caseDefinition,
                onHistoryClick = { tab = InvestigationTab.HISTORY }
            )
        },
        bottomBar = {
            InvestigationBottomBar(
                clueCount = caseState.revealedClueIds.size,
                hypothesisCount = caseState.discoveredHypothesisIds.size,
                onOpenClues = { tab = InvestigationTab.CLUES },
                onOpenHypotheses = { tab = InvestigationTab.HYPOTHESES }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TimeBudgetCard(
                    spentMinutes = caseState.elapsedMinutes,
                    softDeadlineMinutes = caseDefinition.softDeadline,
                    hardDeadlineMinutes = caseDefinition.hardDeadline
                )
            }
            item {
                ToolSelector(
                    selected = selectedTool,
                    unlockedToolIds = progress.unlockedToolIds,
                    tools = investigationTools,
                    onSelect = { selectedTool = it }
                )
            }
            item {
                selectedTool?.let {
                    ActiveToolPanel(
                        tool = it,
                        screen = runnerScreen,
                        diagnostics = caseDefinition.diagnostics,
                        state = caseState,
                        progress = progress,
                        dispatch = dispatch
                    )
                }


            }
        }
    }

    when (tab) {
        InvestigationTab.CLUES -> CluesTabUi(
            clues = caseDefinition.clues.filter { it.id in caseState.revealedClueIds },
            onDismiss = { tab = null }
        )
        InvestigationTab.HYPOTHESES -> HypothesesTabUi(
            definition = caseDefinition,
            state = caseState,
            progress = progress,
            onAction = dispatch,
            onDismiss = { tab = null }
        )
        InvestigationTab.HISTORY -> HistoryTabUi(
            entries = caseState.log,
            onDismiss = { tab = null }
        )
        null -> Unit
    }
}

@Composable
private fun InvestigationHeader(
    modifier: Modifier = Modifier,
    definition: CaseDefinition,
    onHistoryClick: () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("${definition.id} · Investigation", color = text,
                fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(definition.title, color = muted, fontSize = 12.sp)
        }
        TextButton(onClick = onHistoryClick) { Text("История") }
    }
}

@Composable
private fun InvestigationBottomBar(
    modifier: Modifier = Modifier,
    clueCount: Int,
    hypothesisCount: Int,
    onOpenClues: () -> Unit,
    onOpenHypotheses: () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth().background(background)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        InvestigationTabButton(
            modifier = Modifier.weight(1f),
            title ="Улики",
            hint = "$clueCount",
            onClick = onOpenClues
        )
        InvestigationTabButton(
            modifier = Modifier.weight(1f),
            title = "Гипотезы",
            hint = "$hypothesisCount",
            onClick = onOpenHypotheses
        )
        InvestigationTabButton(
            modifier = Modifier.weight(1f),
            title = "Фиксы",
            hint = "",
            enabled = false,
            onClick = {})
    }
}