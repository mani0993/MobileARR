package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: system_update_alt (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.SystemUpdateAlt: ImageVector
    get() {
        if (_SystemUpdateAlt != null) return _SystemUpdateAlt!!
        _SystemUpdateAlt = ImageVector.Builder(
            name = "SystemUpdateAlt",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(160f, -160f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(80f, -240f)
                    verticalLineToRelative(-480f)
                    quadToRelative(0f, -33f, 23.5f, -56.5f)
                    reflectiveQuadTo(160f, -800f)
                    horizontalLineToRelative(160f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(360f, -760f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(320f, -720f)
                    horizontalLineTo(160f)
                    verticalLineToRelative(480f)
                    horizontalLineToRelative(640f)
                    verticalLineToRelative(-480f)
                    horizontalLineTo(640f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(600f, -760f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(640f, -800f)
                    horizontalLineToRelative(160f)
                    quadToRelative(33f, 0f, 56.5f, 23.5f)
                    reflectiveQuadTo(880f, -720f)
                    verticalLineToRelative(480f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(800f, -160f)
                    horizontalLineTo(160f)
                    close()
                    moveToRelative(280f, -336f)
                    verticalLineToRelative(-264f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(480f, -800f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(520f, -760f)
                    verticalLineToRelative(264f)
                    lineToRelative(76f, -76f)
                    quadToRelative(11f, -11f, 28f, -11f)
                    reflectiveQuadToRelative(28f, 11f)
                    quadToRelative(11f, 11f, 11f, 28f)
                    reflectiveQuadToRelative(-11f, 28f)
                    lineTo(508f, -372f)
                    quadToRelative(-12f, 12f, -28f, 12f)
                    reflectiveQuadToRelative(-28f, -12f)
                    lineTo(308f, -516f)
                    quadToRelative(-11f, -11f, -11f, -28f)
                    reflectiveQuadToRelative(11f, -28f)
                    quadToRelative(11f, -11f, 28f, -11f)
                    reflectiveQuadToRelative(28f, 11f)
                    lineToRelative(76f, 76f)
                    close()
                }
            }
        }.build()
        return _SystemUpdateAlt!!
    }

private var _SystemUpdateAlt: ImageVector? = null
