package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: live_tv (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.LiveTv: ImageVector
    get() {
        if (_LiveTv != null) return _LiveTv!!
        _LiveTv = ImageVector.Builder(
            name = "LiveTv",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveToRelative(442f, -380f)
                    lineToRelative(166f, -106f)
                    quadToRelative(18f, -12f, 18f, -34f)
                    reflectiveQuadToRelative(-18f, -34f)
                    lineTo(442f, -660f)
                    quadToRelative(-20f, -13f, -41f, -2f)
                    reflectiveQuadToRelative(-21f, 35f)
                    verticalLineToRelative(214f)
                    quadToRelative(0f, 24f, 21f, 35f)
                    reflectiveQuadToRelative(41f, -2f)
                    close()
                    moveTo(160f, -200f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(80f, -280f)
                    verticalLineToRelative(-480f)
                    quadToRelative(0f, -33f, 23.5f, -56.5f)
                    reflectiveQuadTo(160f, -840f)
                    horizontalLineToRelative(640f)
                    quadToRelative(33f, 0f, 56.5f, 23.5f)
                    reflectiveQuadTo(880f, -760f)
                    verticalLineToRelative(480f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(800f, -200f)
                    horizontalLineTo(640f)
                    verticalLineToRelative(40f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(600f, -120f)
                    horizontalLineTo(360f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(320f, -160f)
                    verticalLineToRelative(-40f)
                    horizontalLineTo(160f)
                    close()
                    moveToRelative(0f, -80f)
                    horizontalLineToRelative(640f)
                    verticalLineToRelative(-480f)
                    horizontalLineTo(160f)
                    verticalLineToRelative(480f)
                    close()
                    moveToRelative(0f, 0f)
                    verticalLineToRelative(-480f)
                    verticalLineToRelative(480f)
                    close()
                }
            }
        }.build()
        return _LiveTv!!
    }

private var _LiveTv: ImageVector? = null
