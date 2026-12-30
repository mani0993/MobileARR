package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: content_copy (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.ContentCopy: ImageVector
    get() {
        if (_ContentCopy != null) return _ContentCopy!!
        _ContentCopy = ImageVector.Builder(
            name = "ContentCopy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(360f, -240f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(280f, -320f)
                    verticalLineToRelative(-480f)
                    quadToRelative(0f, -33f, 23.5f, -56.5f)
                    reflectiveQuadTo(360f, -880f)
                    horizontalLineToRelative(360f)
                    quadToRelative(33f, 0f, 56.5f, 23.5f)
                    reflectiveQuadTo(800f, -800f)
                    verticalLineToRelative(480f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(720f, -240f)
                    horizontalLineTo(360f)
                    close()
                    moveToRelative(0f, -80f)
                    horizontalLineToRelative(360f)
                    verticalLineToRelative(-480f)
                    horizontalLineTo(360f)
                    verticalLineToRelative(480f)
                    close()
                    moveTo(200f, -80f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(120f, -160f)
                    verticalLineToRelative(-520f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(160f, -720f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(200f, -680f)
                    verticalLineToRelative(520f)
                    horizontalLineToRelative(400f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(640f, -120f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(600f, -80f)
                    horizontalLineTo(200f)
                    close()
                    moveToRelative(160f, -240f)
                    verticalLineToRelative(-480f)
                    verticalLineToRelative(480f)
                    close()
                }
            }
        }.build()
        return _ContentCopy!!
    }

private var _ContentCopy: ImageVector? = null
