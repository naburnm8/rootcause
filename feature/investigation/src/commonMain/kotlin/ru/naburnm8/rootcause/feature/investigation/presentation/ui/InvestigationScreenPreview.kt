package ru.naburnm8.rootcause.feature.investigation.presentation.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import ru.naburnm8.rootcause.core.ds.RootCauseTheme
import ru.naburnm8.rootcause.engine.CaseEngine
import ru.naburnm8.rootcause.engine.case.duplicateOrderPreviewCase
import ru.naburnm8.rootcause.engine.player.PlayerProgress
import ru.naburnm8.rootcause.feature.investigation.presentation.uimodel.InvestigationToolUiModel


@Composable
@Preview
private fun InvestigationScreenPreview() {
    val engine = remember { CaseEngine(duplicateOrderPreviewCase()) }
    val progress = remember { PlayerProgress() }

    var caseState by remember(engine) { mutableStateOf(engine.initialState()) }

    val definition = engine.definition

    val screen = engine.screen(caseState)

    val mockTools = listOf(
        InvestigationToolUiModel.AppRunner,
        InvestigationToolUiModel.GenericTool(
            id = "network",
            title = "Network"
        ),
        InvestigationToolUiModel.GenericTool(
            id = "logcat",
            title = "Logcat"
        ),
        InvestigationToolUiModel.GenericTool(
            id = "profiler",
            title = "Profiler"
        )
    )

    RootCauseTheme {
        InvestigationScreen(
            caseState = caseState,
            caseDefinition = definition,
            runnerScreen = screen,
            progress = progress,
            reduce = { state, progress, action ->
                caseState = engine.reduce(state, progress, action)
            },
            investigationTools = mockTools
        )
    }
}