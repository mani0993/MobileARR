package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: stop (FILL=1, wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Stop: ImageVector
    get() {
        if (_Stop != null) return _Stop!!
        _Stop = ImageVector.Builder(
            name = "Stop",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(240f, -320f)
                    verticalLineToRelative(-320f)
                    quadToRelative(0f, -33f, 23.5f, -56.5f)
                    reflectiveQuadTo(320f, -720f)
                    horizontalLineToRelative(320f)
                    quadToRelative(33f, 0f, 56.5f, 23.5f)
                    reflectiveQuadTo(720f, -640f)
                    verticalLineToRelative(320f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(640f, -240f)
                    horizontalLineTo(320f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(240f, -320f)
                    close()
                }
            }
        }.build()
        return _Stop!!
    }

private var _Stop: ImageVector? = null
