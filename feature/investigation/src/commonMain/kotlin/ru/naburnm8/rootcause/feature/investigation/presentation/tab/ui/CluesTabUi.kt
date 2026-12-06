package ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.engine.case.CaseClue
import ru.naburnm8.rootcause.feature.investigation.presentation.ui.EvidenceCard

@Composable
internal fun CluesTabUi(
    modifier: Modifier = Modifier,
    clues: List<CaseClue>,
    onDismiss: () -> Unit
) {
    InvestigationTabUi(
        modifier = modifier,
        title = "Найденные улики",
        onDismiss = onDismiss
    ) {
        if (clues.isEmpty()) {
            Text("Пока нет обнаруженных улик", color = muted)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(clues, key = { it.id }) {
                    EvidenceCard(
                        clue = it
                    )
                }
            }
        }
    }
}