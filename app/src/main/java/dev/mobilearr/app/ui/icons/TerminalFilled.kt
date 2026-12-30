package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: terminal (FILL=1, wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.TerminalFilled: ImageVector
    get() {
        if (_TerminalFilled != null) return _TerminalFilled!!
        _TerminalFilled = ImageVector.Builder(
            name = "TerminalFilled",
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
                    horizontalLineToRelative(640f)
                    quadToRelative(33f, 0f, 56.5f, 23.5f)
                    reflectiveQuadTo(880f, -720f)
                    verticalLineToRelative(480f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(800f, -160f)
                    horizontalLineTo(160f)
                    close()
                    moveToRelative(0f, -80f)
                    horizontalLineToRelative(640f)
                    verticalLineToRelative(-400f)
                    horizontalLineTo(160f)
                    verticalLineToRelative(400f)
                    close()
                    moveToRelative(187f, -200f)
                    lineToRelative(-76f, -76f)
                    quadToRelative(-12f, -12f, -11.5f, -28f)
                    reflectiveQuadToRelative(12.5f, -28f)
                    quadToRelative(12f, -11f, 28f, -11.5f)
                    reflectiveQuadToRelative(28f, 11.5f)
                    lineToRelative(104f, 104f)
                    quadToRelative(12f, 12f, 12f, 28f)
                    reflectiveQuadToRelative(-12f, 28f)
                    lineTo(328f, -308f)
                    quadToRelative(-11f, 11f, -27.5f, 11.5f)
                    reflectiveQuadTo(272f, -308f)
                    quadToRelative(-11f, -11f, -11f, -28f)
                    reflectiveQuadToRelative(11f, -28f)
                    lineToRelative(75f, -76f)
                    close()
                    moveToRelative(173f, 160f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(480f, -320f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(520f, -360f)
                    horizontalLineToRelative(160f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(720f, -320f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(680f, -280f)
                    horizontalLineTo(520f)
                    close()
                }
            }
        }.build()
        return _TerminalFilled!!
    }

private var _TerminalFilled: ImageVector? = null
