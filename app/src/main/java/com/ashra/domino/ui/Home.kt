package com.ashra.domino.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable private fun Logo() {
    val gold = MaterialTheme.colorScheme.primary
    val navy = Color(0xFF0B1F3A)
    Canvas(Modifier.size(56.dp, 104.dp)) {
        drawRoundRect(gold, cornerRadius = CornerRadius(size.width / 6))
        drawLine(navy, Offset(8f, size.height / 2), Offset(size.width - 8f, size.height / 2), 5f)
        // 4 pips over 6 pips = عشرة
        listOf(.28f to .13f, .72f to .13f, .28f to .37f, .72f to .37f,
            .28f to .62f, .72f to .62f, .28f to .75f, .72f to .75f, .28f to .88f, .72f to .88f)
            .forEach { (x, y) -> drawCircle(navy, size.width * .09f, Offset(size.width * x, size.height * y)) }
    }
}

@Composable fun Home(go: (String) -> Unit) = Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally
) {
    Logo()
    Title("عَشرة دومينو")
    Big("بدء قعدة جديدة") { go("setup") }
    listOf(Triple("domino", "الدومينو", Icons.Filled.Star), Triple("orders", "الطلبات", Icons.Filled.ShoppingCart),
        Triple("friends", "الأصدقاء", Icons.Filled.Person), Triple("history", "الأرشيف", Icons.Filled.DateRange),
        Triple("settings", "الإعدادات", Icons.Filled.Settings)).forEach { (route, label, icon) ->
        OutlinedButton({ go(route) }, Modifier.fillMaxWidth().height(60.dp)) {
            Icon(icon, null); Spacer(Modifier.width(12.dp)); Text(label, style = MaterialTheme.typography.titleLarge)
        }
    }
}
