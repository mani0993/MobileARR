package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: search (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Search: ImageVector
    get() {
        if (_Search != null) return _Search!!
        _Search = ImageVector.Builder(
            name = "Search",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(380f, -320f)
                    quadToRelative(-109f, 0f, -184.5f, -75.5f)
                    reflectiveQuadTo(120f, -580f)
                    quadToRelative(0f, -109f, 75.5f, -184.5f)
                    reflectiveQuadTo(380f, -840f)
                    quadToRelative(109f, 0f, 184.5f, 75.5f)
                    reflectiveQuadTo(640f, -580f)
                    quadToRelative(0f, 44f, -14f, 83f)
                    reflectiveQuadToRelative(-38f, 69f)
                    lineToRelative(224f, 224f)
                    quadToRelative(11f, 11f, 11f, 28f)
                    reflectiveQuadToRelative(-11f, 28f)
                    quadToRelative(-11f, 11f, -28f, 11f)
                    reflectiveQuadToRelative(-28f, -11f)
                    lineTo(532f, -372f)
                    quadToRelative(-30f, 24f, -69f, 38f)
                    reflectiveQuadToRelative(-83f, 14f)
                    close()
                    moveToRelative(0f, -80f)
                    quadToRelative(75f, 0f, 127.5f, -52.5f)
                    reflectiveQuadTo(560f, -580f)
                    quadToRelative(0f, -75f, -52.5f, -127.5f)
                    reflectiveQuadTo(380f, -760f)
                    quadToRelative(-75f, 0f, -127.5f, 52.5f)
                    reflectiveQuadTo(200f, -580f)
                    quadToRelative(0f, 75f, 52.5f, 127.5f)
                    reflectiveQuadTo(380f, -400f)
                    close()
                }
            }
        }.build()
        return _Search!!
    }

private var _Search: ImageVector? = null
