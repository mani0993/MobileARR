package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: download_for_offline (FILL=1, wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.DownloadForOfflineFilled: ImageVector
    get() {
        if (_DownloadForOfflineFilled != null) return _DownloadForOfflineFilled!!
        _DownloadForOfflineFilled = ImageVector.Builder(
            name = "DownloadForOfflineFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(320f, -280f)
                    horizontalLineToRelative(320f)
                    quadToRelative(17f, 0f, 28.5f, -11.5f)
                    reflectiveQuadTo(680f, -320f)
                    quadToRelative(0f, -17f, -11.5f, -28.5f)
                    reflectiveQuadTo(640f, -360f)
                    horizontalLineTo(320f)
                    quadToRelative(-17f, 0f, -28.5f, 11.5f)
                    reflectiveQuadTo(280f, -320f)
                    quadToRelative(0f, 17f, 11.5f, 28.5f)
                    reflectiveQuadTo(320f, -280f)
                    close()
                    moveToRelative(120f, -274f)
                    lineToRelative(-36f, -35f)
                    quadToRelative(-11f, -11f, -27.5f, -11f)
                    reflectiveQuadTo(348f, -588f)
                    quadToRelative(-11f, 11f, -11f, 28f)
                    reflectiveQuadToRelative(11f, 28f)
                    lineToRelative(104f, 104f)
                    quadToRelative(12f, 12f, 28f, 12f)
                    reflectiveQuadToRelative(28f, -12f)
                    lineToRelative(104f, -104f)
                    quadToRelative(11f, -11f, 11.5f, -27.5f)
                    reflectiveQuadTo(612f, -588f)
                    quadToRelative(-11f, -11f, -27.5f, -11.5f)
                    reflectiveQuadTo(556f, -589f)
                    lineToRelative(-36f, 35f)
                    verticalLineToRelative(-126f)
                    quadToRelative(0f, -17f, -11.5f, -28.5f)
                    reflectiveQuadTo(480f, -720f)
                    quadToRelative(-17f, 0f, -28.5f, 11.5f)
                    reflectiveQuadTo(440f, -680f)
                    verticalLineToRelative(126f)
                    close()
                    moveToRelative(40f, 474f)
                    quadToRelative(-83f, 0f, -156f, -31.5f)
                    reflectiveQuadTo(197f, -197f)
                    quadToRelative(-54f, -54f, -85.5f, -127f)
                    reflectiveQuadTo(80f, -480f)
                    quadToRelative(0f, -83f, 31.5f, -156f)
                    reflectiveQuadTo(197f, -763f)
                    quadToRelative(54f, -54f, 127f, -85.5f)
                    reflectiveQuadTo(480f, -880f)
                    quadToRelative(83f, 0f, 156f, 31.5f)
                    reflectiveQuadTo(763f, -763f)
                    quadToRelative(54f, 54f, 85.5f, 127f)
                    reflectiveQuadTo(880f, -480f)
                    quadToRelative(0f, 83f, -31.5f, 156f)
                    reflectiveQuadTo(763f, -197f)
                    quadToRelative(-54f, 54f, -127f, 85.5f)
                    reflectiveQuadTo(480f, -80f)
                    close()
                }
            }
        }.build()
        return _DownloadForOfflineFilled!!
    }

private var _DownloadForOfflineFilled: ImageVector? = null
