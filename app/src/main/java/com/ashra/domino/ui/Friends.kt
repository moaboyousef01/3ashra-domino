package com.ashra.domino.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import com.ashra.domino.data.*
import kotlinx.coroutines.launch

@Composable fun AddFriend(dao: AppDao) {
    val scope = rememberCoroutineScope()
    var name by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    OutlinedTextField(name, { name = it; error = false }, Modifier.fillMaxWidth(), label = { Text("اسم الصديق") },
        singleLine = true, isError = error, supportingText = { if (error) Text("الاسم موجود بالفعل") })
    Big("إضافة الاسم", cleanName(name).isNotEmpty()) {
        scope.launch { if (dao.add(Friend(name = cleanName(name))) == -1L) error = true else name = "" }
    }
}

@Composable fun Friends(dao: AppDao) {
    val list by dao.friends().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Friend?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Title("الأصدقاء")
        AddFriend(dao)
        LazyColumn { items(list, key = { it.id }) { f ->
            TextButton({ editing = f }, Modifier.fillMaxWidth().height(56.dp)) { Text(f.name, fontSize = 20.sp) }
        } }
    }
    editing?.let { f ->
        var newName by remember(f.id) { mutableStateOf(f.name) }
        var error by remember(f.id) { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text("تعديل الاسم") },
            text = { OutlinedTextField(newName, { newName = it; error = false }, singleLine = true, isError = error,
                supportingText = { if (error) Text("الاسم موجود بالفعل") }) },
            confirmButton = { TextButton({
                val n = cleanName(newName)
                if (n.isNotEmpty()) scope.launch { if (dao.rename(f.copy(name = n)) == 0) error = true else editing = null }
            }) { Text("حفظ") } },
            dismissButton = { TextButton({ editing = null; scope.launch { dao.delete(f) } }) { Text("حذف الاسم") } }
        )
    }
}
