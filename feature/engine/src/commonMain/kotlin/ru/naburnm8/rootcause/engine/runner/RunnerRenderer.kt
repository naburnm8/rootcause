package ru.naburnm8.rootcause.engine.runner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.background
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.text

@Composable
fun RunnerScreen.Composable(
    modifier: Modifier = Modifier,
    enabled: Boolean,
    onEvent: (String) -> Unit,
) {
    Surface(
        modifier = modifier,
        color = background,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            nodes.forEach { node ->
                when (node) {
                    is RunnerNode.Title -> Text(node.value, color = text,
                        fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    is RunnerNode.Body -> Text(node.value, color = muted)
                    is RunnerNode.Info -> Row(
                        Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(node.label, color = muted)
                        Text(node.value, color = text)
                    }
                    is RunnerNode.Action -> Button(
                        onClick = { onEvent(node.eventId) },
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(node.label) }
                }
            }
        }
    }
}