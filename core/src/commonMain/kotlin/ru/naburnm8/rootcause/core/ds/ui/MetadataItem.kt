package ru.naburnm8.rootcause.core.ds.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.muted
import ru.naburnm8.rootcause.core.ds.text

@Composable
fun MetadataItem(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = muted, fontSize = 12.sp)
        Text(value, color = text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}