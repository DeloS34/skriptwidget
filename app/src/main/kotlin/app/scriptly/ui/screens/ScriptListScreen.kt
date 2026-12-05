package app.scriptly.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import app.scriptly.ScriptlyApp

@Composable
fun ScriptListScreen(onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    val vm: ScriptsViewModel = viewModel(factory = viewModelFactory { initializer { ScriptsViewModel(ScriptlyApp.instance.repo) } })
    val scripts by vm.scripts.collectAsState()
    var query by remember { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { vm.refresh() }

    val importer = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { u ->
            val text = ctx.contentResolver.openInputStream(u)?.bufferedReader()?.use { it.readText() }.orEmpty()
            vm.import((u.lastPathSegment ?: "Imported").substringAfterLast('/').removeSuffix(".js"), text)
        }
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        uri?.let { ctx.contentResolver.openOutputStream(it)?.use(vm::export) }
    }
    val filtered = scripts.filter { it.name.contains(query, true) || it.source.contains(query, true) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(start = 22.dp, end = 16.dp, top = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SCRIPTLY", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Your scripts", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            }
            TextButton(onClick = { importer.launch("*/*") }) { Text("Import") }
            TextButton(onClick = { exporter.launch("scriptly-backup.zip") }) { Text("Export") }
        }
        Surface(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp), shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
            Row(Modifier.padding(horizontal = 15.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("⌕", fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(10.dp))
                androidx.compose.material3.TextField(value = query, onValueChange = { query = it }, placeholder = { Text("Search scripts") }, singleLine = true,
                    modifier = Modifier.weight(1f), colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface, unfocusedContainerColor = MaterialTheme.colorScheme.surface, focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent, unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent))
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Library", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("${scripts.size} scripts", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (scripts.isEmpty()) "⌘" else "⌕", fontSize = 42.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (scripts.isEmpty()) "No scripts yet" else "No matches", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Text(if (scripts.isEmpty()) "Create your first JavaScript script" else "Try another search", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 22.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered, key = { it.name }) { script ->
                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.height(154.dp).clickable { onOpen(script.name) }) {
                        Column(Modifier.fillMaxSize().padding(15.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                                    Text("JS", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.weight(1f))
                                Box(Modifier.clip(CircleShape).clickable { toDelete = script.name }.padding(5.dp)) { Text("···", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold) }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(script.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(5.dp))
                            Text(script.source.lineSequence().firstOrNull().orEmpty().removePrefix("//"), fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.weight(1f))
                            Text("JAVASCRIPT  ·  EDIT", fontSize = 9.sp, letterSpacing = 1.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
        FloatingActionButton(onClick = { onOpen(vm.create()) }, modifier = Modifier.navigationBarsPadding().padding(end = 22.dp, bottom = 18.dp), shape = CircleShape, containerColor = MaterialTheme.colorScheme.primary, contentColor = androidx.compose.ui.graphics.Color.White) { Text("+", fontSize = 28.sp) }
    }
    toDelete?.let { n ->
        AlertDialog(onDismissRequest = { toDelete = null }, title = { Text("Delete $n?") }, text = { Text("This script will be removed from your library.") },
            confirmButton = { TextButton({ vm.delete(n); toDelete = null }) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton({ toDelete = null }) { Text("Cancel") } })
    }
}
