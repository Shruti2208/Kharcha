package com.example.kharcha.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal enum class HomeDestination(val label: String, val glyph: HomeGlyph) {
    Home("Home", HomeGlyph.House),
    Analytics("Analytics", HomeGlyph.Chart),
    History("History", HomeGlyph.History),
    Settings("Settings", HomeGlyph.Settings),
}

@Composable
internal fun HomeHeader(
    onChooseCategory: () -> Unit,
    onNotifications: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlyphButton(HomeGlyph.Menu, "Filter by category", onChooseCategory)
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KharchaFeather(Modifier.size(32.dp, 28.dp))
            Text(
                text = "Kharcha",
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { heading() },
            )
        }
        GlyphButton(HomeGlyph.Bell, "Notifications", onNotifications)
    }
}

@Composable
internal fun HomeNavigation(onChoose: (HomeDestination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    HorizontalDivider(color = colors.outlineVariant)
    Row(
        modifier = Modifier.fillMaxWidth().background(colors.surface)
            .padding(horizontal = 9.dp, vertical = 4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (destination in HomeDestination.entries) {
            val isHome = destination == HomeDestination.Home
            val tint = if (isHome) colors.onPrimaryContainer else colors.onSurfaceVariant
            Surface(
                modifier = Modifier.weight(1f).selectable(
                    selected = isHome,
                    role = Role.Tab,
                    onClick = { onChoose(destination) },
                ),
                shape = RoundedCornerShape(16.dp),
                color = if (isHome) colors.primaryContainer else colors.surface,
                contentColor = tint,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    HomeIcon(destination.glyph, tint, Modifier.size(20.dp))
                    Text(destination.label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
internal fun GlyphButton(glyph: HomeGlyph, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.semantics { contentDescription = label }) {
        HomeIcon(glyph, MaterialTheme.colorScheme.onSurface, Modifier.size(20.dp))
    }
}

@Composable
internal fun SheetHeading(title: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        GlyphButton(HomeGlyph.Close, "Close", onClose)
    }
}
