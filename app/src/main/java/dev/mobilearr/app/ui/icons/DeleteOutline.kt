package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: delete (wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.DeleteOutline: ImageVector
    get() {
        if (_DeleteOutline != null) return _DeleteOutline!!
        _DeleteOutline = ImageVector.Builder(
            name = "DeleteOutline",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 960f,
            viewportHeight = 960f,
        ).apply {
            group(translationY = 960f) {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(280f, -120f)
                    quadToRelative(-33f, 0f, -56.5f, -23.5f)
                    reflectiveQuadTo(200f, -200f)
                    verticalLineToRelative(-520f)
                    quadToRelative(-17f, 0f, -28.5f, -11.5f)
                    reflectiveQuadTo(160f, -760f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(200f, -800f)
                    horizontalLineToRelative(160f)
                    quadToRelative(0f, -17f, 11.5f, -28.5f)
                    reflectiveQuadTo(400f, -840f)
                    horizontalLineToRelative(160f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(600f, -800f)
                    horizontalLineToRelative(160f)
                    quadToRelative(17f, 0f, 28.5f, 11.5f)
                    reflectiveQuadTo(800f, -760f)
                    quadToRelative(0f, 17f, -11.5f, 28.5f)
                    reflectiveQuadTo(760f, -720f)
                    verticalLineToRelative(520f)
                    quadToRelative(0f, 33f, -23.5f, 56.5f)
                    reflectiveQuadTo(680f, -120f)
                    horizontalLineTo(280f)
                    close()
                    moveToRelative(400f, -600f)
                    horizontalLineTo(280f)
                    verticalLineToRelative(520f)
                    horizontalLineToRelative(400f)
                    verticalLineToRelative(-520f)
                    close()
                    moveTo(400f, -280f)
                    quadToRelative(17f, 0f, 28.5f, -11.5f)
                    reflectiveQuadTo(440f, -320f)
                    verticalLineToRelative(-280f)
                    quadToRelative(0f, -17f, -11.5f, -28.5f)
                    reflectiveQuadTo(400f, -640f)
                    quadToRelative(-17f, 0f, -28.5f, 11.5f)
                    reflectiveQuadTo(360f, -600f)
                    verticalLineToRelative(280f)
                    quadToRelative(0f, 17f, 11.5f, 28.5f)
                    reflectiveQuadTo(400f, -280f)
                    close()
                    moveToRelative(160f, 0f)
                    quadToRelative(17f, 0f, 28.5f, -11.5f)
                    reflectiveQuadTo(600f, -320f)
                    verticalLineToRelative(-280f)
                    quadToRelative(0f, -17f, -11.5f, -28.5f)
                    reflectiveQuadTo(560f, -640f)
                    quadToRelative(-17f, 0f, -28.5f, 11.5f)
                    reflectiveQuadTo(520f, -600f)
                    verticalLineToRelative(280f)
                    quadToRelative(0f, 17f, 11.5f, 28.5f)
                    reflectiveQuadTo(560f, -280f)
                    close()
                    moveTo(280f, -720f)
                    verticalLineToRelative(520f)
                    verticalLineToRelative(-520f)
                    close()
                }
            }
        }.build()
        return _DeleteOutline!!
    }

private var _DeleteOutline: ImageVector? = null
