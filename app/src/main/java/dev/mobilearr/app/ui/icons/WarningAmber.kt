package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: warning (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.WarningAmber: ImageVector
    get() {
        if (_WarningAmber != null) return _WarningAmber!!
        _WarningAmber = ImageVector.Builder(
            name = "WarningAmber",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(109f, -120f)
                    quadToRelative(-11f, 0f, -20f, -5.5f)
                    reflectiveQuadTo(75f, -140f)
                    quadToRelative(-5f, -9f, -5.5f, -19.5f)
                    reflectiveQuadTo(75f, -180f)
                    lineToRelative(370f, -640f)
                    quadToRelative(6f, -10f, 15.5f, -15f)
                    reflectiveQuadToRelative(19.5f, -5f)
                    quadToRelative(10f, 0f, 19.5f, 5f)
                    reflectiveQuadToRelative(15.5f, 15f)
                    lineToRelative(370f, 640f)
                    quadToRelative(6f, 10f, 5.5f, 20.5f)
                    reflectiveQuadTo(885f, -140f)
                    quadToRelative(-5f, 9f, -14f, 14.5f)
                    reflectiveQuadToRelative(-20f, 5.5f)
                    horizontalLineTo(109f)
                    close()
                    moveToRelative(69f, -80f)
                    horizontalLineToRelative(604f)
                    lineTo(480f, -720f)
                    lineTo(178f, -200f)
                    close()
                    moveToRelative(302f, -40f)
                    quadToRelative(17f, 0f, 28.5f, -11.5f)
                    reflectiveQuadTo(520f, -280f)
                    quadToRelative(0f, -17f, -11.5f, -28.5f)
                    reflectiveQuadTo(480f, -320f)
                    quadToRelative(-17f, 0f, -28.5f, 11.5f)
                    reflectiveQuadTo(440f, -280f)
                    quadToRelative(0f, 17f, 11.5f, 28.5f)
                    reflectiveQuadTo(480f, -240f)
                    close()
                    moveToRelative(0f, -120f)
                    quadToRelative(17f, 0f, 28.5f, -11.5f)
                    reflectiveQuadTo(520f, -400f)
                    verticalLineToRelative(-120f)
                    quadToRelative(0f, -17f, -11.5f, -28.5f)
                    reflectiveQuadTo(480f, -560f)
                    quadToRelative(-17f, 0f, -28.5f, 11.5f)
                    reflectiveQuadTo(440f, -520f)
                    verticalLineToRelative(120f)
                    quadToRelative(0f, 17f, 11.5f, 28.5f)
                    reflectiveQuadTo(480f, -360f)
                    close()
                    moveToRelative(0f, -100f)
                    close()
                }
            }
        }.build()
        return _WarningAmber!!
    }

private var _WarningAmber: ImageVector? = null
