package com.ashra.domino.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.ashra.domino.data.*
import kotlinx.coroutines.launch

private data class Side(val playerId: Long?, val teamId: Long?, val name: String) {
    fun owns(r: Round) = r.playerId == playerId && r.teamId == teamId
}

@Composable fun SessionDetails(dao: AppDao, id: Long) {
    val session by remember(id) { dao.session(id) }.collectAsState(null)
    val players by remember(id) { dao.players(id) }.collectAsState(emptyList())
    val teams by remember(id) { dao.teams(id) }.collectAsState(emptyList())
    val rounds by remember(id) { dao.rounds(id) }.collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    // null: closed, 0: new round, otherwise the round being edited
    var editing by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleting by rememberSaveable { mutableStateOf<Long?>(null) }
    var ending by rememberSaveable { mutableStateOf(false) }
    val s = session ?: return
    val active = s.endedAt == null && s.target > 0
    val sides = if (s.isTeams) teams.sortedBy { it.number }.map { t ->
        Side(null, t.id, "فريق ${t.number}: " + players.filter { it.teamId == t.id }.joinToString("، ") { it.name })
    } else players.map { Side(it.id, null, it.name) }
    val ranked = sides.map { side -> side to rounds.filter { side.owns(it) }.sumOf { it.points } }.sortedByDescending { it.second }
    val top = ranked.firstOrNull()?.second ?: 0
    val winners = if (s.target > 0 && top >= s.target) ranked.filter { it.second == top } else emptyList()

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Title(if (active) "الدومينو" else "تفاصيل القعدة") }
        item { Text(date(s.startedAt) + if (s.target > 0) "، الهدف ${s.target} نقطة" else "، قعدة قديمة بلا لاعبين") }
        if (winners.isNotEmpty()) item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)) {
                Text((if (winners.size > 1) "تحقق الهدف بالتعادل: " else "تحقق الهدف! الفائز: ") + winners.joinToString(" و ") { it.first.name },
                    Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
            }
        }
        itemsIndexed(ranked) { i, (side, total) ->
            Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${i + 1}. ${side.name}", Modifier.weight(1f))
                Text("$total", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            } }
        }
        if (active) item { Big("جولة جديدة", sides.isNotEmpty()) { editing = 0 } }
        item { Title("سجل الجولات") }
        if (rounds.isEmpty()) item { Text("لا توجد جولات مسجلة.") }
        itemsIndexed(rounds) { i, r ->
            Column {
                Text("جولة ${i + 1}: ${r.points} نقطة لـ ${sides.find { it.owns(r) }?.name.orEmpty()}")
                Text(date(r.createdAt), style = MaterialTheme.typography.bodySmall)
                if (active) Row {
                    TextButton({ editing = r.id }) { Text("تعديل") }
                    TextButton({ deleting = r.id }) { Text("حذف") }
                }
                HorizontalDivider()
            }
        }
        if (active) item { OutlinedButton({ ending = true }, Modifier.fillMaxWidth()) { Text("إنهاء القعدة") } }
    }

    editing?.let { roundId ->
        val old = rounds.find { it.id == roundId }
        if (roundId != 0L && old == null) return@let
        var points by rememberSaveable(roundId) { mutableStateOf(old?.points?.toString() ?: "") }
        var pick by rememberSaveable(roundId) { mutableStateOf(sides.indexOfFirst { old != null && it.owns(old) }) }
        val value = points.toIntOrNull() ?: 0
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (old == null) "جولة جديدة" else "تعديل الجولة") },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(points, { v -> points = v.filter { it.isDigit() }.take(4) }, label = { Text("مجموع النقاط") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                sides.forEachIndexed { i, side ->
                    Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(pick == i, { pick = i }); Text(side.name) }
                }
            } },
            confirmButton = { TextButton({
                val side = sides[pick]
                editing = null
                scope.launch {
                    if (old == null) dao.addRound(id, side.playerId, side.teamId, value, System.currentTimeMillis())
                    else dao.editRound(old.id, id, side.playerId, side.teamId, value)
                }
            }, enabled = value > 0 && pick in sides.indices) { Text("تأكيد إضافة النقاط") } },
            dismissButton = { TextButton({ editing = null }) { Text("إلغاء") } }
        )
    }
    deleting?.let { roundId ->
        Confirm("حذف الجولة؟ سيعاد حساب الإجمالي.", { deleting = null }) { scope.launch { dao.deleteRound(roundId, id) } }
    }
    if (ending) Confirm("إنهاء القعدة؟ لن يمكن تعديل جولاتها بعد ذلك.", { ending = false }) {
        scope.launch { dao.end(id, System.currentTimeMillis()) }
    }
}

@Composable private fun Confirm(message: String, close: () -> Unit, yes: () -> Unit) = AlertDialog(
    onDismissRequest = close, text = { Text(message) },
    confirmButton = { TextButton({ yes(); close() }) { Text("تأكيد") } },
    dismissButton = { TextButton(close) { Text("إلغاء") } }
)
