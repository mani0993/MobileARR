package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: refresh (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Refresh: ImageVector
    get() {
        if (_Refresh != null) return _Refresh!!
        _Refresh = ImageVector.Builder(
            name = "Refresh",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(480f, -160f)
                    quadToRelative(-134f, 0f, -227f, -93f)
                    reflectiveQuadToRelative(-93f, -227f)
                    quadToRelative(0f, -134f, 93f, -227f)
                    reflectiveQuadToRelative(227f, -93f)
                    quadToRelative(69f, 0f, 132f, 28.5f)
                    reflectiveQuadTo(720f, -690f)
                    verticalLineToRelative(-70f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(760f, -800f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(800f, -760f)
                    verticalLineToRelative(200f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(760f, -520f)
                    horizontalLineTo(560f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(520f, -560f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(560f, -600f)
                    horizontalLineToRelative(128f)
                    quadToRelative(-32f, -56f, -87.5f, -88f)
                    reflectiveQuadTo(480f, -720f)
                    quadToRelative(-100f, 0f, -170f, 70f)
                    reflectiveQuadToRelative(-70f, 170f)
                    quadToRelative(0f, 100f, 70f, 170f)
                    reflectiveQuadToRelative(170f, 70f)
                    quadToRelative(68f, 0f, 124.5f, -34.5f)
                    reflectiveQuadTo(692f, -367f)
                    quadToRelative(8f, -14f, 22.5f, -19.5f)
                    reflectiveQuadToRelative(29.5f, -0.5f)
                    quadToRelative(16f, 5f, 23f, 21f)
                    reflectiveQuadToRelative(-1f, 30f)
                    quadToRelative(-41f, 80f, -117f, 128f)
                    reflectiveQuadToRelative(-169f, 48f)
                    close()
                }
            }
        }.build()
        return _Refresh!!
    }

private var _Refresh: ImageVector? = null
