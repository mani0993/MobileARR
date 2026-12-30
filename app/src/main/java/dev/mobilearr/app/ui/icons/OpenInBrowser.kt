package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: open_in_browser (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.OpenInBrowser: ImageVector
    get() {
        if (_OpenInBrowser != null) return _OpenInBrowser!!
        _OpenInBrowser = ImageVector.Builder(
            name = "OpenInBrowser",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(200f, -120f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(120f, -200f)
                    verticalLineToRelative(-560f)
                    quadToRelative(0f, -33f, 23.5f, -56.5f)
                    reflectiveQuadTo(200f, -840f)
                    horizontalLineToRelative(560f)
                    quadToRelative(33f, 0f, 56.5f, 23.5f)
                    reflectiveQuadTo(840f, -760f)
                    verticalLineToRelative(560f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(760f, -120f)
                    horizontalLineTo(640f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(600f, -160f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(640f, -200f)
                    horizontalLineToRelative(120f)
                    verticalLineToRelative(-480f)
                    horizontalLineTo(200f)
                    verticalLineToRelative(480f)
                    horizontalLineToRelative(120f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(360f, -160f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(320f, -120f)
                    horizontalLineTo(200f)
                    close()
                    moveToRelative(240f, -40f)
                    verticalLineToRelative(-206f)
                    lineToRelative(-35f, 35f)
                    quadToRelative(-12f, 12f, -28.5f, 11.5f)
                    reflectiveQuadTo(348f, -332f)
                    quadToRelative(-11f, -12f, -11.5f, -28f)
                    reflectiveQuadToRelative(11.5f, -28f)
                    lineToRelative(104f, -104f)
                    quadToRelative(6f, -6f, 13f, -8.5f)
                    reflectiveQuadToRelative(15f, -2.5f)
                    quadToRelative(8f, 0f, 15f, 2.5f)
                    reflectiveQuadToRelative(13f, 8.5f)
                    lineToRelative(104f, 104f)
                    quadToRelative(12f, 12f, 11.5f, 28f)
                    reflectiveQuadTo(612f, -332f)
                    quadToRelative(-12f, 12f, -28.5f, 12.5f)
                    reflectiveQuadTo(555f, -331f)
                    lineToRelative(-35f, -35f)
                    verticalLineToRelative(206f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(480f, -120f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(440f, -160f)
                    close()
                }
            }
        }.build()
        return _OpenInBrowser!!
    }

private var _OpenInBrowser: ImageVector? = null
