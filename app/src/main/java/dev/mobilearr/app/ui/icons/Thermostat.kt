package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: thermostat (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Thermostat: ImageVector
    get() {
        if (_Thermostat != null) return _Thermostat!!
        _Thermostat = ImageVector.Builder(
            name = "Thermostat",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(560f, -520f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(520f, -560f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(560f, -600f)
                    horizontalLineToRelative(120f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(720f, -560f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(680f, -520f)
                    horizontalLineTo(560f)
                    close()
                    moveToRelative(0f, -160f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(520f, -720f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(560f, -760f)
                    horizontalLineToRelative(240f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(840f, -720f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(800f, -680f)
                    horizontalLineTo(560f)
                    close()
                    moveTo(320f, -120f)
                    quadToRelative(-83f, 0f, -141.5f, -58.5f)
                    reflectiveQuadTo(120f, -320f)
                    quadToRelative(0f, -48f, 21f, -89.5f)
                    reflectiveQuadToRelative(59f, -70.5f)
                    verticalLineToRelative(-240f)
                    quadToRelative(0f, -50f, 35f, -85f)
                    reflectiveQuadToRelative(85f, -35f)
                    quadToRelative(50f, 0f, 85f, 35f)
                    reflectiveQuadToRelative(35f, 85f)
                    verticalLineToRelative(240f)
                    quadToRelative(38f, 29f, 59f, 70.5f)
                    reflectiveQuadToRelative(21f, 89.5f)
                    quadToRelative(0f, 83f, -58.5f, 141.5f)
                    reflectiveQuadTo(320f, -120f)
                    close()
                    moveTo(200f, -320f)
                    horizontalLineToRelative(240f)
                    quadToRelative(0f, -29f, -12.5f, -54f)
                    reflectiveQuadTo(392f, -416f)
                    lineToRelative(-32f, -24f)
                    verticalLineToRelative(-280f)
                    quadToRelative(0f, -17f, -11.5f, -28.5f)
                    reflectiveQuadTo(320f, -760f)
                    quadToRelative(-17f, 0f, -28.5f, 11.5f)
                    reflectiveQuadTo(280f, -720f)
                    verticalLineToRelative(280f)
                    lineToRelative(-32f, 24f)
                    quadToRelative(-23f, 17f, -35.5f, 42f)
                    reflectiveQuadTo(200f, -320f)
                    close()
                }
            }
        }.build()
        return _Thermostat!!
    }

private var _Thermostat: ImageVector? = null
