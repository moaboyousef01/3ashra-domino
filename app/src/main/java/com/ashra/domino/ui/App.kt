package com.ashra.domino.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.*
import androidx.navigation.compose.*
import com.ashra.domino.data.AppDao

private val Navy = Color(0xFF0B1F3A)
private val Gold = Color(0xFFD4AF37)
private val colors = darkColorScheme(primary = Gold, onPrimary = Navy, background = Navy, onBackground = Color.White,
    surface = Navy, onSurface = Color.White, surfaceVariant = Color(0xFF17325A), onSurfaceVariant = Color.White)

@Composable fun App(dao: AppDao) = MaterialTheme(colorScheme = colors) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val nav = rememberNavController()
        Surface(Modifier.fillMaxSize()) {
            Box(Modifier.safeDrawingPadding().padding(20.dp)) {
                NavHost(nav, startDestination = "home") {
                    composable("home") { Home { nav.navigate(it) } }
                    composable("setup") { Setup(dao) { id -> nav.navigate("session/$id") { popUpTo("home") } } }
                    composable("session/{id}") { SessionDetails(dao, it.arguments?.getString("id")?.toLongOrNull() ?: 0) }
                    composable("domino") { History(dao, activeOnly = true) { id -> nav.navigate("session/$id") } }
                    composable("orders") { Pending("الطلبات") }
                    composable("settings") { Pending("الإعدادات") }
                    composable("friends") { Friends(dao) }
                    composable("history") { History(dao) { id -> nav.navigate("session/$id") } }
                }
            }
        }
    }
}

@Composable fun Title(t: String) = Text(t, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)

@Composable fun Big(t: String, enabled: Boolean = true, onClick: () -> Unit) =
    Button(onClick, Modifier.fillMaxWidth().height(60.dp), enabled = enabled) { Text(t, fontSize = 20.sp) }

@Composable private fun Pending(t: String) = Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Title(t); Text("هذا القسم لم يُنفّذ بعد.")
}
