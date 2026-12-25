package com.ashra.domino.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ashra.domino.data.AppDao
import java.text.DateFormat
import java.util.*

fun date(ms: Long) = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale("ar", "EG")).format(Date(ms))

@Composable fun History(dao: AppDao, activeOnly: Boolean = false, open: (Long) -> Unit) {
    val all by dao.sessions().collectAsState(emptyList())
    val list = if (activeOnly) all.filter { it.endedAt == null && it.target > 0 } else all
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Title(if (activeOnly) "القعدات النشطة" else "الأرشيف") }
        if (list.isEmpty()) item { Text("لا توجد قعدات بعد. ابدأ قعدة من الرئيسية.") }
        items(list, key = { it.id }) { s ->
            Card({ open(s.id) }, Modifier.fillMaxWidth()) { Text(date(s.startedAt), Modifier.padding(16.dp)) }
        }
    }
}

