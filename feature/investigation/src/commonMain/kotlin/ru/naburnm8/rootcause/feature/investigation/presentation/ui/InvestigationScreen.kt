package ru.naburnm8.rootcause.feature.investigation.presentation.ui

import org.jetbrains.compose.resources.stringResource
import rootcause.feature.investigation.generated.resources.Res
import rootcause.feature.investigation.generated.resources.attempt_expired
import rootcause.feature.investigation.generated.resources.back
import rootcause.feature.investigation.generated.resources.cancel
import rootcause.feature.investigation.generated.resources.restart
import rootcause.feature.investigation.generated.resources.restart_description
import rootcause.feature.investigation.generated.resources.restart_title
import rootcause.feature.investigation.generated.resources.retry_investigation
import rootcause.feature.investigation.generated.resources.return_to_ticket
import rootcause.feature.investigation.generated.resources.submit_fix
import rootcause.feature.investigation.generated.resources.ticket_rating
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.player.PlayerProgress
import ru.naburnm8.rootcause.engine.runner.RunnerScreen
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.InvestigationTab
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.InvestigationTabButton
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui.CluesTabUi
import ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui.FixesTabUi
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
    dispatch: (GameAction) -> Unit,
    onBack: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    var selectedTool by remember { mutableStateOf(investigationTools.firstOrNull()) }
    var tab by remember { mutableStateOf<InvestigationTab?>(null) }

    var confirmRetry by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = background,
        topBar = {
            InvestigationHeader(
                definition = caseDefinition,
                onBack = onBack,
                onHistoryClick = { tab = InvestigationTab.HISTORY }
            )
        },
        bottomBar = {
            InvestigationBottomBar(
                clueCount = caseState.revealedClueIds.size,
                hypothesisCount = caseState.discoveredHypothesisIds.size,
                onOpenClues = { tab = InvestigationTab.CLUES },
                onOpenHypotheses = { tab = InvestigationTab.HYPOTHESES },
                onOpenFixes = { tab = InvestigationTab.FIXES }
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
            when (caseState.status) {
                CaseStatus.ACTIVE -> {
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
                    item {
                        TextButton(onClick = { confirmRetry = true }) { Text(stringResource(Res.string.restart)) }
                    }
                }
                CaseStatus.EXPIRED -> item {
                    Text(stringResource(Res.string.attempt_expired), color = text)
                    if (caseState.fixTestPassed == true) {
                        Button(onClick = { dispatch(GameAction.SubmitFix) }) { Text(stringResource(Res.string.submit_fix)) }
                    }
                    Button(onClick = { confirmRetry = true }) { Text(stringResource(Res.string.retry_investigation)) }
                }
                CaseStatus.SUBMITTED -> item {
                    Text(stringResource(Res.string.ticket_rating, caseState.rating.orEmpty()), color = text, fontSize = 20.sp)
                    val fix = caseDefinition.fixes.firstOrNull { it.id == caseState.activeFixId }
                    if (fix != null) {
                        Text(fix.title, color = text)
                        Text(fix.testResult, color = muted)
                    }
                    Button(onClick = onBack) { Text(stringResource(Res.string.return_to_ticket)) }
                }
            }
        }
    }

    if (confirmRetry) {
        AlertDialog(
            onDismissRequest = { confirmRetry = false },
            title = { Text(stringResource(Res.string.restart_title)) },
            text = { Text(stringResource(Res.string.restart_description)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmRetry = false
                    tab = null
                    selectedTool = investigationTools.firstOrNull()
                    onRetry()
                }) { Text(stringResource(Res.string.restart)) }
            },
            dismissButton = { TextButton(onClick = { confirmRetry = false }) { Text(stringResource(Res.string.cancel)) } }
        )
    }

    when (tab) {
        InvestigationTab.FIXES -> FixesTabUi(
            fixes = caseDefinition.fixes,
            state = caseState,
            progress = progress,
            onAction = dispatch,
            onDismiss = { tab = null }
        )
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
    onBack: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(onClick = onBack) { Text(stringResource(Res.string.back)) }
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
    onOpenHypotheses: () -> Unit,
    onOpenFixes: () -> Unit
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
            onClick = onOpenFixes)
    }
}