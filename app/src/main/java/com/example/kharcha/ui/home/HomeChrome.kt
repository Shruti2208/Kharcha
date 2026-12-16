package com.example.kharcha.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kharcha.R

internal enum class HomeDestination(val label: String, val glyph: HomeGlyph) {
    Home("Home", HomeGlyph.House),
    Analytics("Analytics", HomeGlyph.Chart),
    History("History", HomeGlyph.History),
    Settings("Settings", HomeGlyph.Settings),
}

@Composable
internal fun HomeHeader(
    filtersActive: Boolean,
    onOpenFilters: () -> Unit,
    onNotifications: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val showFeather = LocalDensity.current.fontScale < 1.3f
    val filtersLabel = stringResource(R.string.home_more_filters)
    val activeLabel = stringResource(R.string.home_filters_active)
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onOpenFilters,
            modifier = Modifier.semantics {
                contentDescription = filtersLabel
                if (filtersActive) stateDescription = activeLabel
            },
        ) {
            Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                val tint = if (filtersActive) colors.primary else colors.onSurface
                HomeIcon(HomeGlyph.Sliders, tint, Modifier.size(20.dp))
                if (filtersActive) {
                    Box(Modifier.align(Alignment.TopEnd).size(6.dp).background(tint, CircleShape))
                }
            }
        }
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showFeather) KharchaFeather(Modifier.size(32.dp, 28.dp))
            Text(
                text = "Kharcha",
                color = colors.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false).semantics { heading() },
            )
            if (showFeather) Spacer(Modifier.width(32.dp))
        }
        GlyphButton(HomeGlyph.Bell, stringResource(R.string.home_notifications), onNotifications)
    }
}

@Composable
internal fun HomeNavigation(onChoose: (HomeDestination) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val columns = if (LocalDensity.current.fontScale >= 1.3f) 2 else HomeDestination.entries.size
    HorizontalDivider(color = colors.outlineVariant)
    Column(
        modifier = Modifier.fillMaxWidth().background(colors.surface)
            .padding(horizontal = 9.dp, vertical = 4.dp)
            .selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (destinations in HomeDestination.entries.chunked(columns)) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (destination in destinations) {
                    val isHome = destination == HomeDestination.Home
                    val tint = if (isHome) colors.onPrimaryContainer else colors.onSurfaceVariant
                    Surface(
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).selectable(
                            selected = isHome,
                            role = Role.Tab,
                            onClick = { onChoose(destination) },
                        ),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isHome) colors.primaryContainer else colors.surface,
                        contentColor = tint,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                        ) {
                            HomeIcon(destination.glyph, tint, Modifier.size(20.dp))
                            Text(destination.label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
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
