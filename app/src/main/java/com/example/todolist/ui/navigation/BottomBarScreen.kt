package com.example.todolist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.Saver
import androidx.navigation3.runtime.NavKey
import com.example.todolist.R
import kotlinx.serialization.Serializable

@Composable
fun getBottomBarItems(): List<BottomBarScreen> {
    return listOf(
        BottomBarScreen.Dashboard,
        BottomBarScreen.History,
    )
}

@Serializable
sealed class IconType {
    @Serializable
    data class Drawable(val resId: Int) : IconType()
}

@Serializable
sealed class BottomBarScreen(
    val icon: IconType,
    val title: String,
    val activeIcon: IconType,
): NavKey {
    @Serializable
    data object Dashboard : BottomBarScreen(
        icon = IconType.Drawable(R.drawable.home_24px_baseline),
        title = "Home",
        activeIcon = IconType.Drawable(R.drawable.home_24px)
    )

    @Serializable
    data object History : BottomBarScreen(
        icon = IconType.Drawable(R.drawable.dashboard_24px),
        title = "Dashboard",
        activeIcon = IconType.Drawable(R.drawable.dashboard_24px_filled)
    )
}


val BottomBarScreenSaver = Saver<BottomBarScreen, String>(
    save = { screen ->
        when (screen) {
            is BottomBarScreen.Dashboard -> "Dashboard"
            is BottomBarScreen.History -> "History"
        }
    },
    restore = { raw ->
        when (raw) {
            "Dashboard" -> BottomBarScreen.Dashboard
            "History" -> BottomBarScreen.History
            else -> BottomBarScreen.Dashboard // fallback aman
        }
    }
)
