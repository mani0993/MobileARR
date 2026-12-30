package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: play_circle (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.PlayCircle: ImageVector
    get() {
        if (_PlayCircle != null) return _PlayCircle!!
        _PlayCircle = ImageVector.Builder(
            name = "PlayCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveToRelative(426f, -330f)
                    lineToRelative(195f, -125f)
                    quadToRelative(14f, -9f, 14f, -25f)
                    reflectiveQuadToRelative(-14f, -25f)
                    lineTo(426f, -630f)
                    quadToRelative(-15f, -10f, -30.5f, -1.5f)
                    reflectiveQuadTo(380f, -605f)
                    verticalLineToRelative(250f)
                    quadToRelative(0f, 18f, 15.5f, 26.5f)
                    reflectiveQuadTo(426f, -330f)
                    close()
                    moveToRelative(54f, 250f)
                    quadToRelative(-83f, 0f, -156f, -31.5f)
                    reflectiveQuadTo(197f, -197f)
                    quadToRelative(-54f, -54f, -85.5f, -127f)
                    reflectiveQuadTo(80f, -480f)
                    quadToRelative(0f, -83f, 31.5f, -156f)
                    reflectiveQuadTo(197f, -763f)
                    quadToRelative(54f, -54f, 127f, -85.5f)
                    reflectiveQuadTo(480f, -880f)
                    quadToRelative(83f, 0f, 156f, 31.5f)
                    reflectiveQuadTo(763f, -763f)
                    quadToRelative(54f, 54f, 85.5f, 127f)
                    reflectiveQuadTo(880f, -480f)
                    quadToRelative(0f, 83f, -31.5f, 156f)
                    reflectiveQuadTo(763f, -197f)
                    quadToRelative(-54f, 54f, -127f, 85.5f)
                    reflectiveQuadTo(480f, -80f)
                    close()
                    moveToRelative(0f, -80f)
                    quadToRelative(134f, 0f, 227f, -93f)
                    reflectiveQuadToRelative(93f, -227f)
                    quadToRelative(0f, -134f, -93f, -227f)
                    reflectiveQuadToRelative(-227f, -93f)
                    quadToRelative(-134f, 0f, -227f, 93f)
                    reflectiveQuadToRelative(-93f, 227f)
                    quadToRelative(0f, 134f, 93f, 227f)
                    reflectiveQuadToRelative(227f, 93f)
                    close()
                    moveToRelative(0f, -320f)
                    close()
                }
            }
        }.build()
        return _PlayCircle!!
    }

private var _PlayCircle: ImageVector? = null
