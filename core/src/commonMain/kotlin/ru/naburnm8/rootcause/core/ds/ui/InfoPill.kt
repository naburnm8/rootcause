package ru.naburnm8.rootcause.core.ds.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun InfoPill(
    modifier: Modifier = Modifier,
    label: String,
    tint: Color
) {
    Surface(
        modifier = modifier,
        color = tint.copy(alpha = .13f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(label, color = tint, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp))
    }
}