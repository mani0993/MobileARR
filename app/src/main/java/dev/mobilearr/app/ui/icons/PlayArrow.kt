package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: play_arrow (FILL=1, wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.PlayArrow: ImageVector
    get() {
        if (_PlayArrow != null) return _PlayArrow!!
        _PlayArrow = ImageVector.Builder(
            name = "PlayArrow",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(320f, -273f)
                    verticalLineToRelative(-414f)
                    quadToRelative(0f, -17f, 12f, -28.5f)
                    reflectiveQuadToRelative(28f, -11.5f)
                    quadToRelative(5f, 0f, 10.5f, 1.5f)
                    reflectiveQuadTo(381f, -721f)
                    lineToRelative(326f, 207f)
                    quadToRelative(9f, 6f, 13.5f, 15f)
                    reflectiveQuadToRelative(4.5f, 19f)
                    quadToRelative(0f, 10f, -4.5f, 19f)
                    reflectiveQuadTo(707f, -446f)
                    lineTo(381f, -239f)
                    quadToRelative(-5f, 3f, -10.5f, 4.5f)
                    reflectiveQuadTo(360f, -233f)
                    quadToRelative(-16f, 0f, -28f, -11.5f)
                    reflectiveQuadTo(320f, -273f)
                    close()
                }
            }
        }.build()
        return _PlayArrow!!
    }

private var _PlayArrow: ImageVector? = null
