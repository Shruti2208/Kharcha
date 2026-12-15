package com.example.kharcha.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import com.example.kharcha.ui.theme.ChampagneGold
import com.example.kharcha.ui.theme.SoftPeach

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
