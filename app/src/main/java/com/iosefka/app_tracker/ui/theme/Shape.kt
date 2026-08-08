package com.iosefka.app_tracker.ui.theme

import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Angular, P5-style: Material widgets (dialogs, menus, text fields) get sliced corners.
val AngularShapes = Shapes(
    extraSmall = CutCornerShape(topEnd = 6.dp, bottomStart = 6.dp),
    small = CutCornerShape(topEnd = 8.dp, bottomStart = 8.dp),
    medium = CutCornerShape(topEnd = 10.dp, bottomStart = 10.dp),
    large = CutCornerShape(topEnd = 14.dp, bottomStart = 14.dp),
    extraLarge = CutCornerShape(topEnd = 18.dp, bottomStart = 18.dp),
)
