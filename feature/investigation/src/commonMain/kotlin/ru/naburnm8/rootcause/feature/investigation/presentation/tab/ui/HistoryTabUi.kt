package ru.naburnm8.rootcause.feature.investigation.presentation.tab.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.border
import ru.naburnm8.rootcause.core.ds.text
import ru.naburnm8.rootcause.engine.case.log.CaseLogEntry

@Composable
fun HistoryTabUi(
    modifier: Modifier = Modifier,
    entries: List<CaseLogEntry>,
    onDismiss: () -> Unit
) {
    InvestigationTabUi(
        modifier = modifier,
        title = "История расследования",
        onDismiss = onDismiss
    ) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(entries.asReversed()) { entry ->
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("${entry.minute} мин", color = text, fontSize = 12.sp)
                    Text(entry.message, color = text, fontSize = 14.sp)
                    HorizontalDivider(color = border)
                }
            }
        }
    }
}