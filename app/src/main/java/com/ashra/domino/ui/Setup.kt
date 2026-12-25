package com.ashra.domino.ui

import androidx.compose.foundation.layout.*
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
import com.ashra.domino.data.AppDao
import kotlinx.coroutines.launch

@Composable fun Setup(dao: AppDao, started: (Long) -> Unit) {
    val friends by dao.friends().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var isTeams by rememberSaveable { mutableStateOf(false) }
    var target by rememberSaveable { mutableStateOf("") }
    var picks by rememberSaveable { mutableStateOf(hashMapOf<Long, Int>()) } // friend id to team
    var saving by remember { mutableStateOf(false) }
    val chosen = friends.filter { it.id in picks }
    val playersOk = if (isTeams) listOf(1, 2).all { t -> chosen.any { picks[it.id] == t } } else chosen.size >= 2
    val points = target.toIntOrNull() ?: 0

    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("قعدة جديدة")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!isTeams, { isTeams = false }, { Text("فردي") })
            FilterChip(isTeams, { isTeams = true }, { Text("فرق") })
        }
        friends.forEach { f ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(f.id in picks, { on -> picks = HashMap(picks).apply { if (on) put(f.id, 1) else remove(f.id) } })
                Text(f.name, Modifier.weight(1f))
                if (isTeams && f.id in picks) listOf(1, 2).forEach { t ->
                    FilterChip(picks[f.id] == t, { picks = HashMap(picks).apply { put(f.id, t) } }, { Text("فريق $t") },
                        Modifier.padding(start = 4.dp))
                }
            }
        }
        AddFriend(dao)
        OutlinedTextField(target, { v -> target = v.filter { it.isDigit() }.take(5) }, Modifier.fillMaxWidth(),
            label = { Text("النقاط المستهدفة للفوز") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (!playersOk) Text(if (isTeams) "اختر لاعبًا على الأقل في كل فريق" else "اختر لاعبَين على الأقل")
        Big("بدء القعدة", playersOk && points > 0 && !saving) {
            saving = true
            scope.launch { started(dao.start(isTeams, points, chosen.map { it.name to picks.getValue(it.id) })) }
        }
    }
}
