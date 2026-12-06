package ru.naburnm8.rootcause.core.ds.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ru.naburnm8.rootcause.core.ds.text

@Composable
fun SectionTitle(
    modifier: Modifier = Modifier,
    label: String
) {
    Text(
        modifier = modifier,
        text = label,
        fontWeight = FontWeight.Bold,
        color = text,
        fontSize = 16.sp
    )
}