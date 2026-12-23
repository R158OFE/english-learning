package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.ui.theme.PixelSun
import com.example.ui.theme.PixelSunText
import com.example.ui.theme.TextPrimary

private val WORD_CLEAN_REGEX = Regex("[^A-Za-z0-9'\\-]")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveTappableText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
    textColor: Color = TextPrimary,
    highlightedWords: Set<String> = emptySet(),
    activeWord: String? = null,
    onWordTap: (word: String, contextSentence: String) -> Unit
) {
    val tokens = remember(text) {
        text.split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val lowerHighlights = remember(highlightedWords) {
        highlightedWords.map { it.lowercase() }.toSet()
    }
    val activeLower = activeWord?.lowercase()

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        tokens.forEach { rawToken ->
            val clean = rawToken.replace(WORD_CLEAN_REGEX, "")
            val cleanLower = clean.lowercase()
            val isHighlighted = cleanLower.isNotBlank() && (cleanLower == activeLower || cleanLower in lowerHighlights)
            val isKey = cleanLower.isNotBlank() && cleanLower in lowerHighlights

            Text(
                text = rawToken,
                style = style.copy(
                    fontWeight = if (isHighlighted) FontWeight.SemiBold else style.fontWeight,
                    textDecoration = if (isKey && !isHighlighted) TextDecoration.Underline else TextDecoration.None
                ),
                color = if (isHighlighted) PixelSunText else textColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isHighlighted) PixelSun else Color.Transparent)
                    .clickable(enabled = clean.isNotBlank()) {
                        onWordTap(clean, text)
                    }
                    .padding(horizontal = 2.dp, vertical = 1.dp)
            )
        }
    }
}
