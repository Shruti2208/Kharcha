package com.example.kharcha.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import com.example.kharcha.ui.theme.ChampagneGold
import com.example.kharcha.ui.theme.DeepRose
import com.example.kharcha.ui.theme.SoftPeach

internal enum class HomeGlyph(val pathData: String) {
    Menu("M3 6H21 M3 12H21 M3 18H21"),
    Bell("M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9 M10 21a2 2 0 0 0 4 0"),
    Calendar("M5 5h14a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V7a2 2 0 0 1 2-2z M16 3v4 M8 3v4 M3 10h18"),
    Previous("m15 5-7 7 7 7"),
    Next("m9 5 7 7-7 7"),
    Plus("M12 4v16 M4 12h16"),
    House("m3 10 9-7 9 7v10H3z M9 20v-7h6v7"),
    People("M15 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2 M15 4a4 4 0 0 1 0 8 M22 21v-2a4 4 0 0 0-4-4 M8.5 12a4 4 0 1 1 0-8 4 4 0 0 1 0 8z"),
    Heart("M20.8 5a5 5 0 0 0-7.1 0L12 6.7 10.3 5a5 5 0 0 0-7.1 7.1l1.7 1.7L12 21l7.1-7.2 1.7-1.7a5 5 0 0 0 0-7.1z"),
    Person("M12 12a4.5 4.5 0 1 0 0-9 4.5 4.5 0 0 0 0 9z M5 21v-2a5 5 0 0 1 5-5h4a5 5 0 0 1 5 5v2z"),
    Chart("M4 20v-7h3v7z M10.5 20V4h3v16z M17 20V9h3v11z"),
    History("M3 11a9 9 0 1 1 2.8 6.5 M3 5v6h6 M12 7v5l3 2"),
    More("M3 4h5v5H3z M16 4h5v5h-5z M3 15h5v5H3z M16 15h5v5h-5z"),
    Settings("M10 3h4l.6 2.5 1.7.9 2.5-.7 2 3.5-1.9 1.8v2l1.9 1.8-2 3.5-2.5-.7-1.7.9L14 21h-4l-.6-2.5-1.7-.9-2.5.7-2-3.5L5 13v-2L3.2 9.2l2-3.5 2.5.7 1.7-.9L10 3z M15 12a3 3 0 1 1-6 0 3 3 0 1 1 6 0z"),
    Delete("M3 6h18 M9 6V3h6v3 M6 6l1 15h10l1-15 M10 10v7 M14 10v7"),
    Close("m6 6 12 12 M18 6 6 18"),
    Search("M17 10a7 7 0 1 1-14 0 7 7 0 1 1 14 0z M15 15l6 6"),
}

@Composable
internal fun HomeIcon(glyph: HomeGlyph, tint: Color, modifier: Modifier = Modifier) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.pathData).toPath() }
    Canvas(modifier.size(22.dp)) {
        scale(size.width / 24f, size.height / 24f, pivot = Offset.Zero) {
            drawPath(path, tint, style = Stroke(1.65f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
internal fun KharchaFeather(modifier: Modifier = Modifier) {
    val plume = remember {
        PathParser().parsePathString(
            "M2 25C6 10 16 3 37 2C34 11 31 13 24 16L31 15C27 22 18 27 9 26L2 31Z",
        ).toPath()
    }
    val vein = remember {
        PathParser().parsePathString("M4 28C13 19 23 13 34 5").toPath()
    }
    Canvas(modifier) {
        scale(size.width / 37f, size.height / 32f, pivot = Offset.Zero) {
            drawPath(plume, Brush.linearGradient(listOf(DeepRose, SoftPeach), end = Offset(37f, 0f)))
            drawPath(vein, Color.White.copy(alpha = 0.85f), style = Stroke(1.35f, cap = StrokeCap.Round))
        }
    }
}

@Composable
internal fun BotanicalSprig(modifier: Modifier = Modifier) {
    val stems = remember {
        PathParser().parsePathString(
            "M4 56C13 33 31 22 55 10 M14 39Q15 25 12 17 M22 32Q34 34 44 28 " +
                "M29 25Q32 16 32 9 M9 47Q21 48 30 43 M41 17Q46 9 46 5",
        ).toPath()
    }
    val leaves = remember {
        PathParser().parsePathString(
            "M12 20Q4 15 9 7Q15 12 12 20Z M30 16Q24 10 32 3Q36 10 30 16Z " +
                "M44 11Q38 6 46 1Q50 5 44 11Z M47 14Q52 6 60 8Q55 15 47 14Z " +
                "M34 32Q39 24 49 26Q43 33 34 32Z M21 46Q27 38 35 41Q30 47 21 46Z",
        ).toPath()
    }
    Canvas(modifier) {
        scale(size.width / 60f, size.height / 57f, pivot = Offset.Zero) {
            drawPath(stems, ChampagneGold, style = Stroke(0.95f, cap = StrokeCap.Round))
            drawPath(leaves, SoftPeach.copy(alpha = 0.53f))
            drawPath(leaves, ChampagneGold.copy(alpha = 0.85f), style = Stroke(0.75f))
        }
    }
}
