package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: dashboard (FILL=1, wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.DashboardFilled: ImageVector
    get() {
        if (_DashboardFilled != null) return _DashboardFilled!!
        _DashboardFilled = ImageVector.Builder(
            name = "DashboardFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(560f, -600f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(520f, -640f)
                    verticalLineToRelative(-160f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(560f, -840f)
                    horizontalLineToRelative(240f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(840f, -800f)
                    verticalLineToRelative(160f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(800f, -600f)
                    horizontalLineTo(560f)
                    close()
                    moveTo(160f, -440f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(120f, -480f)
                    verticalLineToRelative(-320f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(160f, -840f)
                    horizontalLineToRelative(240f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(440f, -800f)
                    verticalLineToRelative(320f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(400f, -440f)
                    horizontalLineTo(160f)
                    close()
                    moveToRelative(400f, 320f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(520f, -160f)
                    verticalLineToRelative(-320f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(560f, -520f)
                    horizontalLineToRelative(240f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(840f, -480f)
                    verticalLineToRelative(320f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(800f, -120f)
                    horizontalLineTo(560f)
                    close()
                    moveToRelative(-400f, 0f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(120f, -160f)
                    verticalLineToRelative(-160f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(160f, -360f)
                    horizontalLineToRelative(240f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(440f, -320f)
                    verticalLineToRelative(160f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(400f, -120f)
                    horizontalLineTo(160f)
                    close()
                }
            }
        }.build()
        return _DashboardFilled!!
    }

private var _DashboardFilled: ImageVector? = null
