package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: wifi (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Wifi: ImageVector
    get() {
        if (_Wifi != null) return _Wifi!!
        _Wifi = ImageVector.Builder(
            name = "Wifi",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(480f, -120f)
                    quadToRelative(-42f, 0f, -71f, -29f)
                    reflectiveQuadToRelative(-29f, -71f)
                    quadToRelative(0f, -42f, 29f, -71f)
                    reflectiveQuadToRelative(71f, -29f)
                    quadToRelative(42f, 0f, 71f, 29f)
                    reflectiveQuadToRelative(29f, 71f)
                    quadToRelative(0f, 42f, -29f, 71f)
                    reflectiveQuadToRelative(-71f, 29f)
                    close()
                    moveToRelative(0f, -440f)
                    quadToRelative(75f, 0f, 142.5f, 24f)
                    reflectiveQuadTo(745f, -470f)
                    quadToRelative(20f, 15f, 20.5f, 39.5f)
                    reflectiveQuadTo(748f, -388f)
                    quadToRelative(-17f, 17f, -42f, 17.5f)
                    reflectiveQuadTo(661f, -384f)
                    quadToRelative(-38f, -26f, -84f, -41f)
                    reflectiveQuadToRelative(-97f, -15f)
                    quadToRelative(-51f, 0f, -97f, 15f)
                    reflectiveQuadToRelative(-84f, 41f)
                    quadToRelative(-20f, 14f, -45f, 13f)
                    reflectiveQuadToRelative(-42f, -18f)
                    quadToRelative(-17f, -18f, -17f, -42.5f)
                    reflectiveQuadToRelative(20f, -39.5f)
                    quadToRelative(55f, -42f, 122.5f, -65.5f)
                    reflectiveQuadTo(480f, -560f)
                    close()
                    moveToRelative(0f, -240f)
                    quadToRelative(125f, 0f, 235.5f, 41f)
                    reflectiveQuadTo(914f, -643f)
                    quadToRelative(20f, 17f, 21f, 42f)
                    reflectiveQuadToRelative(-17f, 43f)
                    quadToRelative(-17f, 17f, -42f, 17.5f)
                    reflectiveQuadTo(831f, -556f)
                    quadToRelative(-72f, -59f, -161.5f, -91.5f)
                    reflectiveQuadTo(480f, -680f)
                    quadToRelative(-100f, 0f, -189.5f, 32.5f)
                    reflectiveQuadTo(129f, -556f)
                    quadToRelative(-20f, 16f, -45f, 15.5f)
                    reflectiveQuadTo(42f, -558f)
                    quadToRelative(-18f, -18f, -17f, -43f)
                    reflectiveQuadToRelative(21f, -42f)
                    quadToRelative(88f, -75f, 198.5f, -116f)
                    reflectiveQuadTo(480f, -800f)
                    close()
                }
            }
        }.build()
        return _Wifi!!
    }

private var _Wifi: ImageVector? = null
