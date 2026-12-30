package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: delete_sweep (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.DeleteSweep: ImageVector
    get() {
        if (_DeleteSweep != null) return _DeleteSweep!!
        _DeleteSweep = ImageVector.Builder(
            name = "DeleteSweep",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(200f, -200f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(120f, -280f)
                    verticalLineToRelative(-360f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(80f, -680f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(120f, -720f)
                    horizontalLineToRelative(120f)
                    verticalLineToRelative(-20f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(280f, -780f)
                    horizontalLineToRelative(80f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(400f, -740f)
                    verticalLineToRelative(20f)
                    horizontalLineToRelative(120f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(560f, -680f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(520f, -640f)
                    verticalLineToRelative(360f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(440f, -200f)
                    horizontalLineTo(200f)
                    close()
                    moveToRelative(440f, -40f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(600f, -280f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(640f, -320f)
                    horizontalLineToRelative(80f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(760f, -280f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(720f, -240f)
                    horizontalLineToRelative(-80f)
                    close()
                    moveToRelative(0f, -160f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(600f, -440f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(640f, -480f)
                    horizontalLineToRelative(160f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(840f, -440f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(800f, -400f)
                    horizontalLineTo(640f)
                    close()
                    moveToRelative(0f, -160f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(600f, -600f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(640f, -640f)
                    horizontalLineToRelative(200f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(880f, -600f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(840f, -560f)
                    horizontalLineTo(640f)
                    close()
                    moveToRelative(-440f, -80f)
                    verticalLineToRelative(360f)
                    horizontalLineToRelative(240f)
                    verticalLineToRelative(-360f)
                    horizontalLineTo(200f)
                    close()
                }
            }
        }.build()
        return _DeleteSweep!!
    }

private var _DeleteSweep: ImageVector? = null
