package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: download (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Download: ImageVector
    get() {
        if (_Download != null) return _Download!!
        _Download = ImageVector.Builder(
            name = "Download",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(480f, -337f)
                    quadToRelative(-8f, 0f, -15f, -2.5f)
                    reflectiveQuadToRelative(-13f, -8.5f)
                    lineTo(308f, -492f)
                    quadToRelative(-12f, -12f, -11.5f, -28f)
                    reflectiveQuadToRelative(11.5f, -28f)
                    quadToRelative(12f, -12f, 28.5f, -12.5f)
                    reflectiveQuadTo(365f, -549f)
                    lineToRelative(75f, 75f)
                    verticalLineToRelative(-286f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(480f, -800f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(520f, -760f)
                    verticalLineToRelative(286f)
                    lineToRelative(75f, -75f)
                    quadToRelative(12f, -12f, 28.5f, -11.5f)
                    reflectiveQuadTo(652f, -548f)
                    quadToRelative(11f, 12f, 11.5f, 28f)
                    reflectiveQuadTo(652f, -492f)
                    lineTo(508f, -348f)
                    quadToRelative(-6f, 6f, -13f, 8.5f)
                    reflectiveQuadToRelative(-15f, 2.5f)
                    close()
                    moveTo(240f, -160f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(160f, -240f)
                    verticalLineToRelative(-80f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(200f, -360f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(240f, -320f)
                    verticalLineToRelative(80f)
                    horizontalLineToRelative(480f)
                    verticalLineToRelative(-80f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(760f, -360f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(800f, -320f)
                    verticalLineToRelative(80f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(720f, -160f)
                    horizontalLineTo(240f)
                    close()
                }
            }
        }.build()
        return _Download!!
    }

private var _Download: ImageVector? = null
