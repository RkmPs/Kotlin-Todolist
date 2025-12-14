package com.example.todolist.ui.navigation

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.navigation3.runtime.entryProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.todolist.R
import com.example.todolist.ui.screen.navbar.add.AddTaskScreen
import com.example.todolist.ui.screen.navbar.category.CategoryScreen
import com.example.todolist.ui.screen.navbar.dashboard.DashboardScreen
import com.example.todolist.ui.screen.navbar.history.HistoryScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onNavigate: (Screen) -> Unit,
) {
    val context = LocalContext.current
    val backStack = rememberNavBackStack(BottomBarScreen.Dashboard)

    var showExitDialog by remember { mutableStateOf(false) }

    var currentBottomBarScreen: BottomBarScreen by rememberSaveable(
        stateSaver = BottomBarScreenSaver
    ) { mutableStateOf(BottomBarScreen.Dashboard) }

    val sheetState = rememberModalBottomSheetState()
    var showSheet by remember { mutableStateOf(false) }

    Log.d("currentBottomScreen", currentBottomBarScreen.toString())


    BackHandler(enabled = backStack.size == 1) {
        showExitDialog = true
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSheet = true },
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task")
            }
        },
        bottomBar = {
            NavigationBar {
                var bottomItems = getBottomBarItems()
                bottomItems.forEach { destination ->
                    val selected = currentBottomBarScreen == destination
                    if (selected) Log.d("selected", destination.toString())
                    NavigationBarItem(
                        selected = selected,
                        icon = {
                            val iconToUse =
                                if (selected) destination.activeIcon else destination.icon
                            when (iconToUse) {
                                is IconType.Drawable -> {
                                    Icon(
                                        painter = painterResource(id = iconToUse.resId),
                                        contentDescription = destination.title,
                                        tint = LocalContentColor.current
                                    )
                                }
                            }
                        },
                        label = {
                            Text(
                                destination.title,
                                fontSize = 10.sp,
                            )
                        },
                        onClick = {
                            if (backStack.lastOrNull() != destination) {
                                if (backStack.lastOrNull() in bottomItems) {
                                    backStack.removeAt(backStack.lastIndex)
                                }

                                backStack.add(destination)
                                currentBottomBarScreen = destination
                            }
                        },
                    )
                }
            }
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { showExitDialog = true },
            modifier = Modifier
                .padding(it)
                .consumeWindowInsets(it)
                .fillMaxSize(),
            entryDecorators = listOf(
                rememberSavedStateNavEntryDecorator(),
            ),
            entryProvider = entryProvider {

                entry<BottomBarScreen.Dashboard> {
                    CategoryScreen(onCategoryClick = {
                        onNavigate(it)
                    })
                }

                entry<BottomBarScreen.History> {
                    DashboardScreen(
                        navigateTo = { onNavigate(it) },
                    )
                }

            }
        )
    }

    if (showExitDialog) {
        val activity = LocalActivity.current
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Konfirmasi") },
            text = { Text("Apakah kamu ingin keluar dari aplikasi?") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    activity?.finish()
                }) {
                    Text("Keluar",
                        color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // --- TILE: Buat Kategori ---
                FeatureTile(
                    title = "Category",
                    icon = painterResource(R.drawable.assignment_add_24px), // ganti iconmu
                    modifier = Modifier.weight(1f),
                ) {
                    showSheet = false
                    onNavigate(Screen.AddCategory())   // arahkan ke screen kategori
                }

                // --- TILE: Buat Task ---
                FeatureTile(
                    title = "Task",
                    icon = painterResource(R.drawable.add_task_24px), // ganti iconmu
                    modifier = Modifier.weight(1f),
                ) {
                    showSheet = false
                    onNavigate(Screen.AddTask(0)) // arahkan ke screen task
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }


}

@Composable
fun FeatureTile(
    title: String,
    icon: Painter,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .aspectRatio(4f / 3f)         // scale 4:3
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                painter = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}