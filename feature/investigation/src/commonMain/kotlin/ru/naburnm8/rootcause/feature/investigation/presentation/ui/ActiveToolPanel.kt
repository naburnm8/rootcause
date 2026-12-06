package ru.naburnm8.rootcause.feature.investigation.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import rootcause.feature.investigation.generated.resources.Res
import rootcause.feature.investigation.generated.resources.diagnostic_cost
import rootcause.feature.investigation.generated.resources.diagnostic_done
import ru.naburnm8.rootcause.core.ds.border
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.surface
import ru.naburnm8.rootcause.core.ds.text
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.case.CaseDiagnosticAction
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.player.PlayerProgress
import ru.naburnm8.rootcause.engine.runner.RunnerScreen
import ru.naburnm8.rootcause.engine.runner.Composable
import ru.naburnm8.rootcause.feature.investigation.presentation.uimodel.InvestigationToolUiModel

@Composable
fun ActiveToolPanel(
    modifier: Modifier = Modifier,
    tool: InvestigationToolUiModel,
    screen: RunnerScreen,
    diagnostics: List<CaseDiagnosticAction>,
    state: CaseState,
    progress: PlayerProgress,
    dispatch: (GameAction) -> Unit
) {
    Surface(
        modifier = modifier,
        color = surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(tool.title, fontWeight = FontWeight.Bold, color = text)
            when (tool) {
                is InvestigationToolUiModel.AppRunner -> screen.Composable(
                    enabled = state.status == CaseStatus.ACTIVE,
                    onEvent = { dispatch(GameAction.RunnerEvent(it)) }
                )
                else -> {
                    val actions = diagnostics.filter { it.toolId == tool.id }
                    if (tool.id !in progress.unlockedToolIds) {
                        Text("Инструмент пока не открыт", color = muted)
                    } else if (actions.isEmpty()) {
                        Text("Для этого инструмента нет специальных действий в сценарии", color = muted)
                    } else {
                        actions.forEach { action ->
                            val completed = !action.repeatable && action.id in state.performedDiagnosticIds
                            OutlinedButton(
                                onClick = { dispatch(GameAction.Diagnose(action.id)) },
                                enabled = state.status == CaseStatus.ACTIVE,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (completed) stringResource(Res.string.diagnostic_done, action.title)
                                    else stringResource(Res.string.diagnostic_cost, action.title, action.costMinutes)
                                )
                            }
                        }
                    }
                }
            }
            if (state.lastResult.isNotEmpty()) {
                HorizontalDivider(color = border)
                Text(state.lastResult, color = muted, fontSize = 12.sp)
            }
        }
    }
}