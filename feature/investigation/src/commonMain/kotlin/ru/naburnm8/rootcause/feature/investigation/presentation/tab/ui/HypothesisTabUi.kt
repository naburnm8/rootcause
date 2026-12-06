package ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import ru.naburnm8.rootcause.core.ds.border
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.raised
import ru.naburnm8.rootcause.core.ds.success
import ru.naburnm8.rootcause.core.ds.text
import ru.naburnm8.rootcause.core.ds.warning
import ru.naburnm8.rootcause.engine.GameAction
import ru.naburnm8.rootcause.engine.case.CaseClue
import ru.naburnm8.rootcause.engine.case.CaseDefinition
import ru.naburnm8.rootcause.engine.case.CaseState
import ru.naburnm8.rootcause.engine.case.CaseStatus
import ru.naburnm8.rootcause.engine.case.hypothesis.Hypothesis
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisVerificationOutcome
import ru.naburnm8.rootcause.engine.case.hypothesis.HypothesisVerificationRecord
import ru.naburnm8.rootcause.engine.player.PlayerProgress

@Composable
internal fun HypothesesTabUi(
    modifier: Modifier = Modifier,
    definition: CaseDefinition,
    state: CaseState,
    progress: PlayerProgress,
    onAction: (GameAction) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedClues by remember(definition.id) { mutableStateOf(emptySet<String>()) }
    val clues = definition.clues.filter { it.id in state.revealedClueIds }
    val discovered = definition.hypotheses.filter { it.id in state.discoveredHypothesisIds }

    InvestigationTabUi(
        modifier = modifier,
        title = "Гипотезы",
        onDismiss = onDismiss
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text(
                    "Сопоставь обнаруженные улики. Неоткрытые гипотезы скрыты.",
                    color = muted
                )
            }
            items(clues, key = { "clue:${it.id}" }) { clue ->
                ClueSelectionRow(
                    clue = clue,
                    checked = clue.id in selectedClues,
                    onCheckedChange = { checked ->
                        selectedClues = if (checked) selectedClues + clue.id else selectedClues - clue.id
                    }
                )
            }
            item {
                Button(
                    onClick = {
                        onAction(GameAction.CombineClues(selectedClues))
                        selectedClues = emptySet()
                    },
                    enabled = selectedClues.size >= 2 && state.status == CaseStatus.ACTIVE
                ) { Text("Сопоставить улики · 1 мин") }
            }
            if (state.lastResult.isNotEmpty()) {
                item {
                    Text(state.lastResult, color = muted, fontSize = 12.sp)
                }
            }
            item { HorizontalDivider(color = border) }
            item {
                Text("Сформированные гипотезы", color = text,
                    fontWeight = FontWeight.Bold)
            }
            if (discovered.isEmpty()) {
                item { Text("Пока нет сформированных гипотез", color = muted) }
            }
            items(discovered, key = { "hypothesis:${it.id}" }) { hypothesis ->
                HypothesisCard(
                    hypothesis = hypothesis,
                    record = state.verificationRecords[hypothesis.id],
                    unlockedToolIds = progress.unlockedToolIds,
                    enabled = state.status == CaseStatus.ACTIVE,
                    onVerify = { optionId ->
                        onAction(GameAction.VerifyHypothesis(hypothesis.id, optionId))
                    }
                )
            }
        }
    }
}

@Composable
private fun ClueSelectionRow(
    modifier: Modifier = Modifier,
    clue: CaseClue,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text("${clue.id} · ${clue.title}", color = text, fontSize = 13.sp)
    }
}

@Composable
private fun HypothesisCard(
    modifier: Modifier = Modifier,
    hypothesis: Hypothesis,
    record: HypothesisVerificationRecord?,
    unlockedToolIds: Set<String>,
    enabled: Boolean,
    onVerify: (String) -> Unit
) {
    Surface(
        modifier = modifier,
        color = raised,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(hypothesis.title, color = text, fontWeight = FontWeight.Bold)
            Text(hypothesis.description, color = muted, fontSize = 13.sp)
            // Current CaseState stores discovery IDs only, not the selected supporting combination.
            // Do not claim that the first authored combination was necessarily used.
            Text("Основания: сопоставление улик (точная комбинация пока не сохраняется)",
                color = muted, fontSize = 11.sp)
            if (record != null) {
                val confirmed = record.outcome == HypothesisVerificationOutcome.CONFIRMED
                Text(if (confirmed) "Подтверждена" else "Опровергнута",
                    color = if (confirmed) success else warning
                )
                Text(record.result, color = muted, fontSize = 12.sp)
            } else {
                val options = hypothesis.verificationOptions.filter { it.toolId in unlockedToolIds }
                if (options.isEmpty()) {
                    Text("Доступных способов проверки пока нет", color = muted)
                }
                options.forEach { option ->
                    OutlinedButton(onClick = { onVerify(option.id) }, enabled = enabled) {
                        Text("Проверить: ${option.toolId} · ${option.minutes} мин")
                    }
                }
            }
        }
    }
}