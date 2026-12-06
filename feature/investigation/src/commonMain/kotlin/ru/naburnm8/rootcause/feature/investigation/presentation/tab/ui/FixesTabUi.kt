package ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui

import org.jetbrains.compose.resources.stringResource
import rootcause.feature.investigation.generated.resources.Res
import rootcause.feature.investigation.generated.resources.fix_applied
import rootcause.feature.investigation.generated.resources.fix_cost
import rootcause.feature.investigation.generated.resources.fix_test
import rootcause.feature.investigation.generated.resources.fixes_hint
import rootcause.feature.investigation.generated.resources.fixes_title
import rootcause.feature.investigation.generated.resources.submit_fix
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.text
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.case.CaseFix
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisVerificationOutcome
import ru.naburnm8.rootcause.engine.player.PlayerProgress

@Composable
internal fun FixesTabUi(
    fixes: List<CaseFix>,
    state: CaseState,
    progress: PlayerProgress,
    onAction: (GameAction) -> Unit,
    onDismiss: () -> Unit
) {
    val availableFixes = fixes.filter { fix ->
        (fix.hypothesisId == null ||
            state.verificationRecords[fix.hypothesisId]?.outcome == HypothesisVerificationOutcome.CONFIRMED) &&
            fix.requiredSkillsIds.all { (progress.skills[it] ?: 0) > 0 }
    }
    val activeFix = fixes.firstOrNull { it.id == state.activeFixId }
    val active = state.status == CaseStatus.ACTIVE
    InvestigationTabUi(title = stringResource(Res.string.fixes_title), onDismiss = onDismiss) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (availableFixes.isEmpty()) {
                item { Text(stringResource(Res.string.fixes_hint), color = muted) }
            }
            items(availableFixes, key = { it.id }) { fix ->
                if (fix.id == activeFix?.id) {
                    Text(stringResource(Res.string.fix_applied, fix.title), color = text)
                } else {
                    OutlinedButton(
                        enabled = active,
                        onClick = { onAction(GameAction.ImplementFix(fix.id)) }
                    ) { Text(stringResource(Res.string.fix_cost, fix.title, fix.implementationMinutes)) }
                }
            }
            if (activeFix != null) {
                item {
                    OutlinedButton(
                        enabled = active && state.fixTestPassed == null,
                        onClick = { onAction(GameAction.TestFix) }
                    ) { Text(stringResource(Res.string.fix_test, activeFix.testMinutes)) }
                }
            }
            if (state.fixTestPassed != null && activeFix != null) {
                item { Text(activeFix.testResult, color = text) }
            }
            if (state.fixTestPassed == true && state.status != CaseStatus.SUBMITTED) {
                item {
                    Button(onClick = {
                        onAction(GameAction.SubmitFix)
                        onDismiss()
                    }) { Text(stringResource(Res.string.submit_fix)) }
                }
            }
            if (state.lastResult.isNotEmpty() && state.lastResult != activeFix?.testResult) {
                item { Text(state.lastResult, color = muted) }
            }
        }
    }
}
