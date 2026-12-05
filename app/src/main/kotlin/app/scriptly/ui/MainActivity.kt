package app.scriptly.ui

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.scriptly.ui.screens.EditorScreen
import app.scriptly.ui.screens.ScriptListScreen
import app.scriptly.ui.screens.SettingsScreen
import app.scriptly.ui.screens.WidgetsScreen
import app.scriptly.ui.theme.ScriptlyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ScriptlyRoot() }
    }
}

@Composable
private fun ScriptlyRoot() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("appearance", 0) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    ScriptlyTheme(dark = dark) {
        val nav = rememberNavController()
        val entry by nav.currentBackStackEntryAsState()
        val route = entry?.destination?.route
        val showBar = route != null && route != "editor/{name}"
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBar) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(selected = route == "scripts", onClick = { nav.navigate("scripts") { launchSingleTop = true; popUpTo("scripts") { inclusive = false } } }, icon = { Text("⌘") }, label = { Text("Scripts") })
                    NavigationBarItem(selected = route == "widgets", onClick = { nav.navigate("widgets") { launchSingleTop = true; popUpTo("scripts") { inclusive = false } } }, icon = { Text("▦") }, label = { Text("Widgets") })
                    NavigationBarItem(selected = route == "settings", onClick = { nav.navigate("settings") { launchSingleTop = true; popUpTo("scripts") { inclusive = false } } }, icon = { Text("⚙") }, label = { Text("Settings") })
                }
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = "scripts", modifier = Modifier.padding(padding)) {
                composable("scripts") { ScriptListScreen(onOpen = { nav.navigate("editor/${Uri.encode(it)}") }) }
                composable("widgets") { WidgetsScreen(onOpenScript = { nav.navigate("editor/${Uri.encode(it)}") }) }
                composable("settings") { SettingsScreen(dark = dark, onDarkChange = { dark = it; prefs.edit().putBoolean("dark", it).apply() }) }
                composable("editor/{name}") { e -> EditorScreen(name = e.arguments?.getString("name").orEmpty(), onBack = { nav.popBackStack() }) }
            }
        }
    }
}
