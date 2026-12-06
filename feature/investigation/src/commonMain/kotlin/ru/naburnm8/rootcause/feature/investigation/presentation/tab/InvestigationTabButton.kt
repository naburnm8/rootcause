package ru.naburnm8.rootcause.feature.investigation.presentation.tab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.border
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.surface
import ru.naburnm8.rootcause.core.ds.text

@Composable
fun InvestigationTabButton(
    modifier: Modifier = Modifier,
    title: String,
    hint: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(modifier = modifier.clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(12.dp), color = surface,
        border = BorderStroke(1.dp, border)) {
        Column(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = if (enabled) text else muted,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold
            )
            Text(
                text = hint,
                color = muted,
                fontSize = 10.sp
            )
        }
    }
}