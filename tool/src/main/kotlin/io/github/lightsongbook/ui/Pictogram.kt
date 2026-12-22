package io.github.lightsongbook.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import com.thelightphone.sdk.ui.LightThemeTokens
import com.thelightphone.sdk.ui.gridUnitsAsDp

private const val VIEWPORT = 48f

/** Line drawings (48 × 48) for the large buttons; the SDK has no matching icons. */
enum class Pictogram(val pathData: String) {
    NOTES(
        "M17 37V11L39 7V33 M17 18L39 14 M6.6 37A5.2 4.2 0 1 0 17 37A5.2 4.2 0 1 0 6.6 37Z " +
            "M28.6 33A5.2 4.2 0 1 0 39 33A5.2 4.2 0 1 0 28.6 33Z"
    ),
    SETLIST("M10 6H38V42H10Z M23 16H32 M23 24H32 M23 32H32 M15.5 16H17 M15.5 24H17 M15.5 32H17"),
    HEADPHONES(
        "M7 32V25A17 17 0 0 1 41 25V32 M7 29H10.5A3 3 0 0 1 13.5 32V38A3 3 0 0 1 10.5 41H10A3 3 0 0 1 7 38Z " +
            "M41 29H37.5A3 3 0 0 0 34.5 32V38A3 3 0 0 0 37.5 41H38A3 3 0 0 0 41 38Z"
    ),
    TUNING_FORK("M16 5V19A8 8 0 0 0 32 19V5 M24 27V43 M8 9C6 13 6 17 8 21 M40 9C42 13 42 17 40 21"),
}

@Composable
fun PictogramView(pictogram: Pictogram, sizeUnits: Float, modifier: Modifier = Modifier) {
    val path = remember(pictogram) { PathParser().parsePathString(pictogram.pathData).toPath() }
    val color = LightThemeTokens.colors.content
    Canvas(modifier.size(sizeUnits.gridUnitsAsDp())) {
        scale(size.minDimension / VIEWPORT, pivot = Offset.Zero) {
            drawPath(path, color, style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
