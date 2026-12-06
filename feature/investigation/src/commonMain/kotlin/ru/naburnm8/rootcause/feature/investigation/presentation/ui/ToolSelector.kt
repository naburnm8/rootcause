package ru.naburnm8.rootcause.feature.investigation.presentation.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.border
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.surface
import ru.naburnm8.rootcause.core.ds.text
import ru.naburnm8.rootcause.feature.investigation.presentation.uimodel.InvestigationToolUiModel

@Composable
fun ToolSelector(
    selected: InvestigationToolUiModel?,
    tools: List<InvestigationToolUiModel>,
    unlockedToolIds: Set<String>,
    onSelect: (InvestigationToolUiModel) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Инструменты", color = text, fontWeight = FontWeight.SemiBold)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tools.forEach { tool ->
                val unlocked = tool.id in unlockedToolIds
                val active = tool == selected
                Surface(
                    modifier = Modifier.clickable(enabled = unlocked) { onSelect(tool) },
                    color = if (active) Color(0xFF304E79) else surface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (active) text else border)
                ) {
                    Text(
                        (if (unlocked) "" else "⌁ ") + tool.title,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        color = if (unlocked) text else muted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}