package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: history (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.Restore: ImageVector
    get() {
        if (_Restore != null) return _Restore!!
        _Restore = ImageVector.Builder(
            name = "Restore",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(480f, -120f)
                    quadToRelative(-126f, 0f, -223f, -76.5f)
                    reflectiveQuadTo(131f, -392f)
                    quadToRelative(-4f, -15f, 6f, -27.5f)
                    reflectiveQuadToRelative(27f, -14.5f)
                    quadToRelative(16f, -2f, 29f, 6f)
                    reflectiveQuadToRelative(18f, 24f)
                    quadToRelative(24f, 90f, 99f, 147f)
                    reflectiveQuadToRelative(170f, 57f)
                    quadToRelative(117f, 0f, 198.5f, -81.5f)
                    reflectiveQuadTo(760f, -480f)
                    quadToRelative(0f, -117f, -81.5f, -198.5f)
                    reflectiveQuadTo(480f, -760f)
                    quadToRelative(-69f, 0f, -129f, 32f)
                    reflectiveQuadToRelative(-101f, 88f)
                    horizontalLineToRelative(70f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(360f, -600f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(320f, -560f)
                    horizontalLineTo(160f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(120f, -600f)
                    verticalLineToRelative(-160f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(160f, -800f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(200f, -760f)
                    verticalLineToRelative(54f)
                    quadToRelative(51f, -64f, 124.5f, -99f)
                    reflectiveQuadTo(480f, -840f)
                    quadToRelative(75f, 0f, 140.5f, 28.5f)
                    reflectiveQuadToRelative(114f, 77f)
                    quadToRelative(48.5f, 48.5f, 77f, 114f)
                    reflectiveQuadTo(840f, -480f)
                    quadToRelative(0f, 75f, -28.5f, 140.5f)
                    reflectiveQuadToRelative(-77f, 114f)
                    quadToRelative(-48.5f, 48.5f, -114f, 77f)
                    reflectiveQuadTo(480f, -120f)
                    close()
                    moveToRelative(40f, -376f)
                    lineToRelative(100f, 100f)
                    quadToRelative(11f, 11f, 11f, 28f)
                    reflectiveQuadToRelative(-11f, 28f)
                    quadToRelative(-11f, 11f, -28f, 11f)
                    reflectiveQuadToRelative(-28f, -11f)
                    lineTo(452f, -452f)
                    quadToRelative(-6f, -6f, -9f, -13.5f)
                    reflectiveQuadToRelative(-3f, -15.5f)
                    verticalLineToRelative(-159f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(480f, -680f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(520f, -640f)
                    verticalLineToRelative(144f)
                    close()
                }
            }
        }.build()
        return _Restore!!
    }

private var _Restore: ImageVector? = null
