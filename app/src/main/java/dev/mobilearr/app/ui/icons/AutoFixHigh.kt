package dev.mobilearr.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Material Symbols Rounded: auto_fix_high (FILL=0, wght=400, grad=0, opsz=24)
 */
val MobileArrIcons.AutoFixHigh: ImageVector
    get() {
        if (_AutoFixHigh != null) return _AutoFixHigh!!
        _AutoFixHigh = ImageVector.Builder(
            name = "AutoFixHigh",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(fill = SolidColor(Color.Black)) {
                moveToRelative(20f, 7f)
                lineToRelative(-0.95f, -2.05f)
                lineTo(17f, 4f)
                lineToRelative(2.05f, -0.95f)
                lineTo(20f, 1f)
                lineToRelative(0.95f, 2.05f)
                lineTo(23f, 4f)
                lineToRelative(-2.05f, 0.95f)
                close()
                moveTo(8.5f, 7f)
                lineToRelative(-0.95f, -2.05f)
                lineTo(5.5f, 4f)
                lineToRelative(2.05f, -0.95f)
                lineTo(8.5f, 1f)
                lineToRelative(0.95f, 2.05f)
                lineTo(11.5f, 4f)
                lineToRelative(-2.05f, 0.95f)
                close()
                moveTo(20f, 18.5f)
                lineToRelative(-0.95f, -2.05f)
                lineTo(17f, 15.5f)
                lineToRelative(2.05f, -0.95f)
                lineToRelative(0.95f, -2.05f)
                lineToRelative(0.95f, 2.05f)
                lineToRelative(2.05f, 0.95f)
                lineToRelative(-2.05f, 0.95f)
                close()
                moveTo(5.1f, 21.7f)
                lineToRelative(-2.8f, -2.8f)
                quadToRelative(-0.3f, -0.3f, -0.3f, -0.725f)
                reflectiveQuadToRelative(0.3f, -0.725f)
                lineTo(13.45f, 6.3f)
                quadToRelative(0.3f, -0.3f, 0.725f, -0.3f)
                reflectiveQuadToRelative(0.725f, 0.3f)
                lineToRelative(2.8f, 2.8f)
                quadToRelative(0.3f, 0.3f, 0.3f, 0.725f)
                reflectiveQuadToRelative(-0.3f, 0.725f)
                lineTo(6.55f, 21.7f)
                quadToRelative(-0.3f, 0.3f, -0.725f, 0.3f)
                reflectiveQuadToRelative(-0.725f, -0.3f)
                close()
                moveToRelative(0.75f, -2.1f)
                lineTo(13f, 12.4f)
                lineTo(11.6f, 11f)
                lineToRelative(-7.2f, 7.15f)
                close()
            }
        }.build()
        return _AutoFixHigh!!
    }

private var _AutoFixHigh: ImageVector? = null
