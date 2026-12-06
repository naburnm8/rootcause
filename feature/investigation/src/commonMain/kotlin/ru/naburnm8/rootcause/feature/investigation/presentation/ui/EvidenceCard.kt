package ru.naburnm8.rootcause.feature.investigation.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.raised
import ru.naburnm8.rootcause.core.ds.text
import ru.naburnm8.rootcause.engine.case.CaseClue

@Composable
fun EvidenceCard(
    modifier: Modifier = Modifier,
    clue: CaseClue
) {
    Surface(
        modifier = modifier,
        color = raised,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("${clue.id} · ${clue.title}", color = text)
            Text(clue.source, color = muted, fontSize = 12.sp)
        }
    }
}