package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: backup (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Backup: ImageVector
    get() {
        if (_Backup != null) return _Backup!!
        _Backup = ImageVector.Builder(
            name = "Backup",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveToRelative(440f, -446f)
                    lineToRelative(-36f, 35f)
                    quadToRelative(-11f, 11f, -27.5f, 11f)
                    reflectiveQuadTo(348f, -412f)
                    quadToRelative(-11f, -11f, -11f, -28f)
                    reflectiveQuadToRelative(11f, -28f)
                    lineToRelative(104f, -104f)
                    quadToRelative(12f, -12f, 28f, -12f)
                    reflectiveQuadToRelative(28f, 12f)
                    lineToRelative(104f, 104f)
                    quadToRelative(11f, 11f, 11.5f, 27.5f)
                    reflectiveQuadTo(612f, -412f)
                    quadToRelative(-11f, 11f, -27.5f, 11.5f)
                    reflectiveQuadTo(556f, -411f)
                    lineToRelative(-36f, -35f)
                    verticalLineToRelative(206f)
                    horizontalLineToRelative(220f)
                    quadToRelative(42f, 0f, 71f, -29f)
                    reflectiveQuadToRelative(29f, -71f)
                    quadToRelative(0f, -42f, -29f, -71f)
                    reflectiveQuadToRelative(-71f, -29f)
                    horizontalLineToRelative(-60f)
                    verticalLineToRelative(-80f)
                    quadToRelative(0f, -83f, -58.5f, -141.5f)
                    reflectiveQuadTo(480f, -720f)
                    quadToRelative(-83f, 0f, -141.5f, 58.5f)
                    reflectiveQuadTo(280f, -520f)
                    horizontalLineToRelative(-20f)
                    quadToRelative(-58f, 0f, -99f, 41f)
                    reflectiveQuadToRelative(-41f, 99f)
                    quadToRelative(0f, 58f, 41f, 99f)
                    reflectiveQuadToRelative(99f, 41f)
                    horizontalLineToRelative(60f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(360f, -200f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(320f, -160f)
                    horizontalLineToRelative(-60f)
                    quadToRelative(-91f, 0f, -155.5f, -63f)
                    reflectiveQuadTo(40f, -377f)
                    quadToRelative(0f, -78f, 47f, -139f)
                    reflectiveQuadToRelative(123f, -78f)
                    quadToRelative(25f, -92f, 100f, -149f)
                    reflectiveQuadToRelative(170f, -57f)
                    quadToRelative(117f, 0f, 198.5f, 81.5f)
                    reflectiveQuadTo(760f, -520f)
                    quadToRelative(69f, 8f, 114.5f, 59.5f)
                    reflectiveQuadTo(920f, -340f)
                    quadToRelative(0f, 75f, -52.5f, 127.5f)
                    reflectiveQuadTo(740f, -160f)
                    horizontalLineTo(520f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(440f, -240f)
                    verticalLineToRelative(-206f)
                    close()
                    moveToRelative(40f, 6f)
                    close()
                }
            }
        }.build()
        return _Backup!!
    }

private var _Backup: ImageVector? = null
