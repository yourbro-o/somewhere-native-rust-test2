package app.somewhere.personal.ui

import app.somewhere.personal.core.SomewhereRust

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.somewhere.personal.data.SomewhereViewModel
import app.somewhere.personal.data.StoredEntry
import app.somewhere.personal.data.json
import app.somewhere.personal.data.newRecord
import app.somewhere.personal.data.text
import app.somewhere.personal.reminders.scheduleTaskReminder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class Route(val page: String, val id: String? = null, val folderId: String? = null)
private data class SectionStyle(val accent: Color, val tile: Color, val ink: Color)

private val DarkBg = Color(0xFF15131F)
private val DarkSurface = Color(0xFF211E30)
private val LightBg = Color(0xFFF5F2F9)
private val LightSurface = Color(0xFFFFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SomewhereApp(vm: SomewhereViewModel) {
    val context = LocalContext.current
    val records by vm.records.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val dark = when (settings.theme) {
        "light" -> false
        "dark" -> true
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    fun paletteFor(isDark: Boolean) = if (isDark) darkColorScheme(
        primary = Color(0xFFC5A7FF), secondary = Color(0xFF7ADAC9), background = DarkBg,
        surface = DarkSurface, onBackground = Color(0xFFF5F0FF), onSurface = Color(0xFFF5F0FF),
        surfaceVariant = Color(0xFF2A263B), outline = Color(0xFF49435C)
    ) else lightColorScheme(
        primary = Color(0xFF8054BD), secondary = Color(0xFF287E73), background = LightBg,
        surface = LightSurface, onBackground = Color(0xFF262133), onSurface = Color(0xFF262133),
        surfaceVariant = Color(0xFFF0EBF5), outline = Color(0xFFDED6E8)
    )

    val stack = remember { mutableStateListOf(Route("home")) }
    val route = stack.last()
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingPhotoPerson by remember { mutableStateOf<String?>(null) }
    var pendingAudioSong by remember { mutableStateOf<String?>(null) }
    var pendingCoverSong by remember { mutableStateOf<String?>(null) }
    var legacyTransferOpen by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val player = remember { MediaPlayer() }
    var playingSong by rememberSaveable { mutableStateOf("") }
    var isPlaying by rememberSaveable { mutableStateOf(false) }

    fun go(page: String, id: String? = null, folderId: String? = null) {
        if (stack.lastOrNull()?.page == page && stack.lastOrNull()?.id == id && stack.lastOrNull()?.folderId == folderId) return
        stack.add(Route(page, id, folderId))
    }
    fun root(page: String) { stack.clear(); stack.add(Route(page)) }
    fun back() { if (searchOpen) searchOpen = false else if (stack.size > 1) stack.removeAt(stack.lastIndex) else root("home") }

    BackHandler(enabled = searchOpen || stack.size > 1) { back() }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(vm.exportJson()) } }
            }.onSuccess { Toast.makeText(context, "Backup exported", Toast.LENGTH_SHORT).show() }
                .onFailure { Toast.makeText(context, "Could not export backup", Toast.LENGTH_LONG).show() }
        }
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setReminders(granted)
        if (!granted) Toast.makeText(context, "Notifications permission was not granted", Toast.LENGTH_SHORT).show()
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                val json = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("No file data") }
                vm.importJson(json)
            }.onSuccess { count -> Toast.makeText(context, "Restored $count records", Toast.LENGTH_LONG).show() }
                .onFailure { Toast.makeText(context, "Restore failed: ${it.message}", Toast.LENGTH_LONG).show() }
        }
    }
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val id = pendingPhotoPerson
        if (uri != null && id != null) scope.launch {
            runCatching { copyUriToInternal(context, uri, "people", "person-$id") }
                .onSuccess { path -> vm.update("people", id) { it.put("photoPath", path) } }
                .onFailure { Toast.makeText(context, "Could not save photo", Toast.LENGTH_SHORT).show() }
            pendingPhotoPerson = null
        }
    }
    val audioLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val id = pendingAudioSong
        if (uri != null && id != null) scope.launch {
            runCatching { copyUriToInternal(context, uri, "music", "track-$id") }
                .onSuccess { path -> vm.update("music", id) { it.put("audioPath", path).put("audio", true).put("fileName", File(path).name) } }
                .onFailure { Toast.makeText(context, "Could not copy audio", Toast.LENGTH_SHORT).show() }
            pendingAudioSong = null
        }
    }
    val coverLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val id = pendingCoverSong
        if (uri != null && id != null) scope.launch {
            runCatching { copyUriToInternal(context, uri, "music", "cover-$id") }
                .onSuccess { path -> vm.update("music", id) { it.put("coverPath", path).remove("cover") } }
                .onFailure { Toast.makeText(context, "Could not save artwork", Toast.LENGTH_SHORT).show() }
            pendingCoverSong = null
        }
    }

    Crossfade(targetState = dark, animationSpec = tween(720), label = "somewhere-theme-transition") { themeDark ->
        val palette = paletteFor(themeDark)
        MaterialTheme(colorScheme = palette) {
        Surface(color = palette.background, modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.statusBars,
                topBar = {
                    TopAppBar(
                        title = {
                            if (searchOpen) {
                                OutlinedTextField(
                                    value = searchQuery, onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                                    placeholder = { Text("Find anything…") }
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("somewhere", fontWeight = FontWeight.ExtraBold, fontSize = 23.sp, letterSpacing = (-1).sp)
                                    Text(".", color = palette.primary, fontWeight = FontWeight.ExtraBold, fontSize = 23.sp)
                                }
                            }
                        },
                        actions = {
                            IconButton(onClick = { if (searchOpen) { searchOpen = false; searchQuery = "" } else searchOpen = true }) {
                                Icon(if (searchOpen) Icons.Default.Close else Icons.Default.Search, contentDescription = "Search")
                            }
                            if (!searchOpen) IconButton(onClick = { vm.setTheme(if (dark) "light" else "dark") }) {
                                Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Change theme")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
                    )
                },
                bottomBar = {
                    NavigationBar(containerColor = palette.surface) {
                        val navItems = listOf(
                            Triple("home", "Home", Icons.Default.Home),
                            Triple("tasks", "Tasks", Icons.Default.TaskAlt),
                            Triple("writing", "Writing", Icons.Default.Edit),
                            Triple("music", "Music", Icons.Default.MusicNote),
                            Triple("people", "People", Icons.Default.People),
                            Triple("more", "More", Icons.Default.MoreHoriz)
                        )
                        navItems.forEach { (key, label, icon) ->
                            val active = route.page == key || (route.page in listOf("journal", "notes", "entry") && key == "writing")
                            NavigationBarItem(
                                selected = active,
                                onClick = { if (key == "home" || key == "tasks" || key == "writing" || key == "music" || key == "people" || key == "more") root(key) },
                                icon = { Icon(icon, contentDescription = null) },
                                label = { Text(label, fontSize = 10.sp, maxLines = 1) }
                            )
                        }
                    }
                }
            ) { padding ->
                AnimatedContent(
                    targetState = if (searchOpen) Route("search") else route,
                    transitionSpec = {
                        (fadeIn(tween(190)) + slideInHorizontally(tween(190)) { it / 18 }) togetherWith
                            (fadeOut(tween(140)) + slideOutHorizontally(tween(140)) { -it / 24 })
                    },
                    label = "somewhere-screen",
                    modifier = Modifier.padding(padding)
                ) { target ->
                    when (target.page) {
                        "home" -> HomeScreen(records, ::go, vm)
                        "tasks" -> TasksScreen(vm, records, haptics = settings.haptics, onDelete = { pendingDelete = it }, onArchiveCompleted = vm::archiveCompletedTasks, onRemind = { task ->
                            if (settings.reminders) scheduleTaskReminder(context, task.first, task.second, task.third)
                        })
                        "writing" -> WritingScreen(records, ::go)
                        "journal" -> JournalScreen(vm, records, ::go)
                        "entry" -> EntryScreen(vm, target.id.orEmpty(), records)
                        "notes" -> NotesScreen(vm, records, target.folderId, ::go)
                        "note" -> NoteScreen(vm, target.id.orEmpty(), records)
                        "projects" -> ProjectsScreen(vm, records, ::go)
                        "project" -> ProjectScreen(vm, target.id.orEmpty(), records)
                        "music" -> MusicScreen(vm, records, target.folderId, ::go)
                        "song" -> SongScreen(vm, target.id.orEmpty(), records,
                            onPickAudio = { id -> pendingAudioSong = id; audioLauncher.launch(arrayOf("audio/*")) },
                            onPickCover = { id -> pendingCoverSong = id; coverLauncher.launch("image/*") },
                            onPlay = { song ->
                                val path = song.text("audioPath")
                                if (path.isBlank() || !File(path).exists()) Toast.makeText(context, "Attach the audio file first", Toast.LENGTH_SHORT).show()
                                else runCatching {
                                    player.reset(); player.setDataSource(path); player.prepare(); player.start(); playingSong = song.text("id"); isPlaying = true
                                }.onFailure { Toast.makeText(context, "Could not play this audio", Toast.LENGTH_SHORT).show() }
                            }, isPlaying = isPlaying && playingSong == target.id, onPause = {
                                runCatching { if (player.isPlaying) player.pause() }; isPlaying = false
                            })
                        "people" -> PeopleScreen(vm, records, ::go)
                        "person" -> PersonScreen(vm, target.id.orEmpty(), records,
                            onPickPhoto = { id -> pendingPhotoPerson = id; photoLauncher.launch("image/*") })
                        "library" -> LibraryScreen(vm, records, target.folderId, ::go)
                        "more" -> MoreScreen(::go)
                        "archive" -> ArchiveScreen(vm, records)
                        "settings" -> SettingsScreen(vm, settings, export = { exportLauncher.launch("somewhere-backup.json") }, import = { importLauncher.launch(arrayOf("application/json", "text/*")) }, legacyTransfer = { legacyTransferOpen = true }, onReminderToggle = { enabled ->
                            if (!enabled) vm.setReminders(false)
                            else if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) vm.setReminders(true)
                            else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        })
                        "search" -> SearchScreen(searchQuery, records, ::go)
                        else -> HomeScreen(records, ::go, vm)
                    }
                }
            }
        }
        }
    }

    if (legacyTransferOpen) LegacyMigrationDialog(vm, onClose = { legacyTransferOpen = false })

    pendingDelete?.let { (collection, id) ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete this item?") },
            text = { Text("This cannot be undone. Export a backup first if you may need it later.") },
            confirmButton = { TextButton(onClick = { vm.delete(collection, id); pendingDelete = null }) { Text("Delete", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } }
        )
    }

    DisposableEffect(Unit) { onDispose { runCatching { player.stop(); player.release() } } }
}

@Composable
private fun HomeScreen(records: List<StoredEntry>, go: (String, String?, String?) -> Unit, vm: SomewhereViewModel) {
    val tasks = records.filter { it.collection == "tasks" }.map { it.json() }
    val done = tasks.count { it.optBoolean("done") }
    val open = tasks.size - done
    val pct = if (tasks.isEmpty()) 0f else done.toFloat() / tasks.size
    val tiles = listOf(
        Triple("writing", "Writing", "Journal, notes and ideas"),
        Triple("tasks", "Tasks", "$open open tasks"),
        Triple("projects", "Projects", "Plans and milestones"),
        Triple("music", "Music", "Your personal music library"),
        Triple("people", "People", "People and shared records"),
        Triple("library", "Library", "Things worth preserving")
    )
    val byCollection = records.groupBy { it.collection }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 16.dp)) {
            Text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()).uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.5.sp)
            Text("A place for everything.", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("A little order to the chaos.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .35f))) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("DAILY MOMENTUM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.1.sp)
                        Text("$done completed · $open to go", fontWeight = FontWeight.SemiBold)
                    }
                    Text("${(pct * 100).roundToInt()}%", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = if (pct >= 1f && tasks.isNotEmpty()) Color(0xFF58A56B) else MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("YOUR SPACES", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.4.sp, modifier = Modifier.padding(bottom = 10.dp))
        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
            modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tiles.size) { index ->
                val tile = tiles[index]
                val style = sectionStyle(tile.first, MaterialTheme.colorScheme.background.luminance() < .4f)
                Card(
                    modifier = Modifier.fillMaxWidth().height(142.dp).clickable { go(tile.first, null, null) },
                    colors = CardDefaults.cardColors(containerColor = style.tile),
                    border = BorderStroke(1.dp, style.accent.copy(alpha = .22f)),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(Modifier.fillMaxSize().padding(15.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Box(Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(style.accent.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
                            Text(tileSymbol(tile.first), color = style.accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(tile.second, fontWeight = FontWeight.Bold, color = style.ink, fontSize = 16.sp)
                            Text(tile.third, color = style.ink.copy(alpha = .72f), style = MaterialTheme.typography.labelSmall, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TasksScreen(vm: SomewhereViewModel, records: List<StoredEntry>, haptics: Boolean, onDelete: (Pair<String, String>) -> Unit, onArchiveCompleted: () -> Unit, onRemind: (Triple<String, String, String>) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    var showDate by remember { mutableStateOf(false) }
    var dueDate by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf("all") }
    val tasks = records.filter { it.collection == "tasks" }.map { it.json() }.sortedByDescending { it.optLong("createdAt") }
    val visible = tasks.filter { filter == "all" || (filter == "open" && !it.optBoolean("done")) || (filter == "done" && it.optBoolean("done")) }
    val completed = tasks.count { it.optBoolean("done") }
    val pct = if (tasks.isEmpty()) 0f else completed.toFloat() / tasks.size
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Tasks", "SMALL ACTIONS · LARGER JOURNEYS", "tasks")
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .35f))) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("What needs doing?") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { showDate = true }) { Icon(Icons.Default.CalendarMonth, null); Spacer(Modifier.width(5.dp)); Text(if (dueDate.isBlank()) "Due date" else dueDate) }
                    Spacer(Modifier.weight(1f))
                    androidx.compose.material3.Button(onClick = {
                        if (text.isNotBlank()) {
                            val task = newRecord("text" to text.trim(), "done" to false, "due" to dueDate, "delPending" to false)
                            vm.put("tasks", task)
                            if (dueDate.isNotBlank()) onRemind(Triple(task.optString("id"), dueDate, text.trim()))
                            text = ""; dueDate = ""
                        }
                    }, enabled = text.isNotBlank()) { Icon(Icons.Default.Add, null); Text("Add task") }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${tasks.size} tasks", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.weight(1f))
                    Text("${(pct * 100).roundToInt()}% complete", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = if (pct >= 1f && tasks.isNotEmpty()) Color(0xFF58A56B) else MaterialTheme.colorScheme.primary, trackColor = MaterialTheme.colorScheme.surfaceVariant)
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("all" to "Everything", "open" to "To do", "done" to "Completed").forEach { (value, label) ->
                FilterChip(selected = filter == value, onClick = { filter = value }, label = { Text(label) })
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(visible, key = { it.optString("id") }) { task ->
                TaskCard(task, haptics = haptics,
                    onDelete = { onDelete("tasks" to task.optString("id")) },
                    onToggle = { vm.update("tasks", task.optString("id")) { it.put("done", !task.optBoolean("done")).put("ready", false).put("delPending", false) } },
                    onSwipe = { direction ->
                        val id = task.optString("id")
                        val currentState = when {
                            task.optBoolean("done") -> SomewhereRust.STATE_DONE
                            task.optBoolean("delPending") -> SomewhereRust.STATE_DELETE_PENDING
                            task.optBoolean("ready") -> SomewhereRust.STATE_READY
                            else -> SomewhereRust.STATE_OPEN
                        }
                        val gesture = if (direction < 0) SomewhereRust.SWIPE_LEFT else SomewhereRust.SWIPE_RIGHT
                        when (SomewhereRust.taskTransition(currentState, gesture)) {
                            SomewhereRust.STATE_READY -> vm.update("tasks", id) {
                                it.put("done", false).put("ready", true).put("delPending", false)
                            }
                            SomewhereRust.STATE_DONE -> vm.update("tasks", id) {
                                it.put("done", true).put("ready", false).put("delPending", false)
                            }
                            SomewhereRust.STATE_DELETE_PENDING -> vm.update("tasks", id) {
                                it.put("done", false).put("delPending", true).put("ready", false)
                            }
                            SomewhereRust.STATE_DELETE_REQUESTED -> onDelete("tasks" to id)
                            SomewhereRust.STATE_OPEN -> vm.update("tasks", id) {
                                it.put("delPending", false).put("ready", false)
                            }
                        }
                    })
            }
            if (visible.isEmpty()) item { EmptyState("☷", "Nothing on this list", "Add a task when something needs doing.") }
            if (completed > 0 && filter != "open") item { EndOfDayCard(completed, onArchiveCompleted) }
        }
    }
    if (showDate) DateInputDialog(initial = dueDate, onDismiss = { showDate = false }, onSave = { dueDate = it; showDate = false })
}

@Composable
private fun EndOfDayCard(completed: Int, onArchive: () -> Unit) {
    val progress = remember { Animatable(0f) }
    val green = Color(0xFF4D965D)
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF5A9B68).copy(alpha = if (MaterialTheme.colorScheme.background.luminance() < .4f) .22f else .12f)),
        border = BorderStroke(1.dp, Color(0xFF5A9B68).copy(alpha = .35f))
    ) {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))) {
            Box(Modifier.fillMaxWidth(progress.value.coerceIn(0f, 1f)).heightIn(min = 76.dp).background(green.copy(alpha = if (MaterialTheme.colorScheme.background.luminance() < .4f) .38f else .22f)))
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("A day well spent", fontWeight = FontWeight.Bold, color = green)
                    Text("Move $completed completed ${if (completed == 1) "task" else "tasks"} to your archive.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(if (progress.value >= .98f) "Confirmed" else "Press and hold to finish the day", style = MaterialTheme.typography.labelSmall, color = green)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(13.dp)).background(green).pointerInput(completed) {
                        detectTapGestures(onPress = {
                            kotlinx.coroutines.coroutineScope {
                                val job = launch { progress.animateTo(1f, tween(900)) }
                                val released = tryAwaitRelease()
                                job.cancel()
                                if (released && progress.value >= .98f) onArchive()
                                else progress.animateTo(0f, tween(220))
                            }
                        })
                    }.padding(horizontal = 16.dp, vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) { Text("Finish day", color = Color.White, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun TaskCard(task: JSONObject, haptics: Boolean, onToggle: () -> Unit, onDelete: () -> Unit, onSwipe: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    fun toggleWithHaptic() { if (haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress); onToggle() }
    var dx by remember(task.optString("id")) { mutableFloatStateOf(0f) }
    val animatedDx by animateFloatAsState(dx, label = "task-swipe")
    val done = task.optBoolean("done")
    val ready = task.optBoolean("ready") && !done
    val delPending = task.optBoolean("delPending") && !done
    val hint = when { dx < -14 || delPending -> "Delete"; dx > 14 || ready -> if (ready) "Swipe again to confirm" else "Complete"; else -> "Swipe right to prepare · swipe again to confirm" }
    val hintColor = if (dx < -14 || delPending) Color(0xFFB84E4E) else Color(0xFF4B9563)
    val tint = when {
        done -> Color(0xFF5CA46A).copy(alpha = if (MaterialTheme.colorScheme.background.luminance() < .4f) .18f else .12f)
        ready -> Color(0xFF5CA46A).copy(alpha = .13f)
        delPending -> Color(0xFFB84E4E).copy(alpha = .10f)
        else -> MaterialTheme.colorScheme.surface
    }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))) {
        Row(Modifier.fillMaxSize().background(hintColor).padding(horizontal = 17.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = if (dx < -14 || delPending) Arrangement.End else Arrangement.Start) {
            Text(hint, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Card(
            modifier = Modifier.fillMaxWidth().offset { IntOffset(animatedDx.roundToInt(), 0) }
                .pointerInput(task.optString("id"), done, ready, delPending) {
                    detectHorizontalDragGestures(onHorizontalDrag = { _, amount -> if (!done) dx = (dx + amount).coerceIn(-160f, 160f) }, onDragEnd = {
                        if (!done) when { dx < -92f -> onSwipe(-1); dx > 92f -> onSwipe(1) }
                        dx = 0f
                    }, onDragCancel = { dx = 0f })
                },
            colors = CardDefaults.cardColors(containerColor = tint),
            border = BorderStroke(1.dp, if (done || ready) Color(0xFF62A872).copy(alpha = .30f) else if (delPending) Color(0xFFB84E4E).copy(alpha = .35f) else MaterialTheme.colorScheme.outline.copy(alpha = .30f))
        ) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Checkbox(checked = done, onCheckedChange = { toggleWithHaptic() }, colors = androidx.compose.material3.CheckboxDefaults.colors(checkedColor = Color(0xFF8054BD), checkmarkColor = Color.White))
                Column(Modifier.weight(1f)) {
                    Text(task.text("text", "Untitled task"), fontWeight = FontWeight.SemiBold, color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                    Text(when { done -> "Confirmed"; delPending -> "Swipe left again to delete · right to cancel"; ready -> "Ready · swipe right to confirm"; task.text("due").isNotBlank() -> "Due ${task.text("due")}"; else -> "In progress" }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { if (done) onToggle() else onDelete() }) { Icon(if (done) Icons.Default.CheckCircle else Icons.Default.Delete, contentDescription = if (done) "Reopen task" else "Delete task", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Composable
private fun DateInputDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    val parts = initial.split("-")
    var day by remember { mutableStateOf(parts.getOrNull(2).orEmpty()) }
    var month by remember { mutableStateOf(parts.getOrNull(1).orEmpty()) }
    var year by remember { mutableStateOf(parts.getOrNull(0).orEmpty()) }
    var error by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set a due date") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Enter the date as day, month and year.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedTextField(day, { day = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f), label = { Text("DD") }, singleLine = true)
                    OutlinedTextField(month, { month = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f), label = { Text("MM") }, singleLine = true)
                    OutlinedTextField(year, { year = it.filter(Char::isDigit).take(4) }, modifier = Modifier.weight(1.4f), label = { Text("YYYY") }, singleLine = true)
                }
                if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = { TextButton(onClick = {
            val d = day.toIntOrNull(); val m = month.toIntOrNull(); val y = year.toIntOrNull()
            if (d == null || m == null || y == null || d !in 1..31 || m !in 1..12 || y !in 1900..2200) error = "Fill all three date boxes correctly."
            else {
                val cal = java.util.Calendar.getInstance().apply { set(y, m - 1, d, 0, 0, 0); set(java.util.Calendar.MILLISECOND, 0) }
                if (cal.get(java.util.Calendar.DAY_OF_MONTH) != d || cal.get(java.util.Calendar.MONTH) != m - 1) error = "That date is not valid."
                else onSave(String.format(Locale.US, "%04d-%02d-%02d", y, m, d))
            }
        }) { Text("Save date") } },
        dismissButton = { Row { TextButton(onClick = { onSave("") }) { Text("Clear") }; TextButton(onClick = onDismiss) { Text("Cancel") } } }
    )
}

@Composable
private fun WritingScreen(records: List<StoredEntry>, go: (String, String?, String?) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Writing", "A HOME FOR WORDS, IDEAS AND REFLECTIONS", "writing")
        Text("Two different ways to write. One quiet place to keep them.", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 16.dp))
        HomeTile("journal", "Journal", "Entries, reflections and moments", records.count { it.collection == "journal" }, Modifier.fillMaxWidth().padding(bottom = 10.dp)) { go("journal", null, null) }
        HomeTile("notes", "Notes", "Thoughts, fragments and information", records.count { it.collection == "notes" }, Modifier.fillMaxWidth()) { go("notes", null, null) }
    }
}

@Composable
private fun JournalScreen(vm: SomewhereViewModel, records: List<StoredEntry>, go: (String, String?, String?) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Journal", "YOUR WORDS, ON YOUR TERMS", "writing")
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Entry title (optional)") }, singleLine = true)
                OutlinedTextField(body, { body = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 125.dp), placeholder = { Text("Begin wherever you are…") }, minLines = 4)
                androidx.compose.material3.Button(onClick = { if (body.isNotBlank()) { vm.put("journal", newRecord("title" to title.trim(), "body" to body.trim())); title = ""; body = "" } }, enabled = body.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Save entry") }
            }
        }
        SectionHeader("Past entries", "${records.count { it.collection == "journal" }} saved")
        LazyColumn(contentPadding = PaddingValues(bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(records.filter { it.collection == "journal" }.sortedByDescending { it.updatedAt }, key = { it.id }) { entry ->
                val obj = entry.json()
                RecordCard(title = obj.text("title").ifBlank { "Untitled entry" }, subtitle = dateLabel(obj.optLong("createdAt")), body = obj.text("body"), section = "writing", onClick = { go("entry", entry.id, null) }, onDelete = { vm.delete("journal", entry.id) })
            }
        }
    }
}

@Composable
private fun EntryScreen(vm: SomewhereViewModel, id: String, records: List<StoredEntry>) {
    val entry = records.firstOrNull { it.collection == "journal" && it.id == id } ?: return
    val obj = entry.json()
    var title by remember(id) { mutableStateOf(obj.text("title")) }
    var body by remember(id) { mutableStateOf(obj.text("body")) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PageTitle("Journal entry", dateLabel(obj.optLong("createdAt")), "writing")
        OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Title") })
        OutlinedTextField(body, { body = it }, modifier = Modifier.fillMaxWidth().weight(1f), minLines = 8)
        androidx.compose.material3.Button(onClick = { vm.update("journal", id) { it.put("title", title).put("body", body) } }, modifier = Modifier.fillMaxWidth()) { Text("Save changes") }
    }
}

@Composable
private fun NotesScreen(vm: SomewhereViewModel, records: List<StoredEntry>, folderId: String?, go: (String, String?, String?) -> Unit) {
    var title by rememberSaveable(folderId) { mutableStateOf("") }
    var body by rememberSaveable(folderId) { mutableStateOf("") }
    val notes = records.filter { it.collection == "notes" }.map { it to it.json() }.filter { it.second.text("folderId") == (folderId ?: "") }
    val folders = records.filter { it.collection == "noteFolders" }.map { it to it.json() }.filter { it.second.text("parentId") == (folderId ?: "") }
    var folderName by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Notes", "THOUGHTS, FRAGMENTS AND INFORMATION", "writing")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(folderName, { folderName = it }, modifier = Modifier.weight(1f), placeholder = { Text("New folder") }, singleLine = true)
            OutlinedButton(onClick = { if (folderName.isNotBlank()) { vm.put("noteFolders", newRecord("name" to folderName.trim(), "parentId" to (folderId ?: ""))); folderName = "" } }) { Icon(Icons.Default.Folder, null) }
        }
        folders.forEach { (entry, obj) -> FolderRow(obj.text("name"), obj.text("id"), "writing") { go("notes", null, obj.text("id")) } }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Note title") }, singleLine = true)
                OutlinedTextField(body, { body = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 85.dp), placeholder = { Text("Put the thought here…") }, minLines = 3)
                androidx.compose.material3.Button(onClick = { if (body.isNotBlank() || title.isNotBlank()) { vm.put("notes", newRecord("title" to title.trim(), "body" to body.trim(), "folderId" to (folderId ?: ""))); title = ""; body = "" } }, modifier = Modifier.fillMaxWidth()) { Text("Save note") }
            }
        }
        SectionHeader("Saved notes", "${notes.size}")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(notes, key = { it.first.id }) { (entry, obj) -> RecordCard(obj.text("title").ifBlank { "Untitled note" }, dateLabel(obj.optLong("createdAt")), obj.text("body"), "writing", { go("note", entry.id, null) }) { vm.delete("notes", entry.id) } }
        }
    }
}

@Composable
private fun NoteScreen(vm: SomewhereViewModel, id: String, records: List<StoredEntry>) {
    val entry = records.firstOrNull { it.collection == "notes" && it.id == id } ?: return
    val obj = entry.json()
    var title by remember(id) { mutableStateOf(obj.text("title")) }
    var body by remember(id) { mutableStateOf(obj.text("body")) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PageTitle("Note", dateLabel(obj.optLong("createdAt")), "writing")
        OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Title") }, singleLine = true)
        OutlinedTextField(body, { body = it }, modifier = Modifier.fillMaxWidth().weight(1f), minLines = 8)
        androidx.compose.material3.Button(onClick = { vm.update("notes", id) { it.put("title", title).put("body", body) } }, modifier = Modifier.fillMaxWidth()) { Text("Save changes") }
    }
}

@Composable
private fun ProjectsScreen(vm: SomewhereViewModel, records: List<StoredEntry>, go: (String, String?, String?) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var desc by rememberSaveable { mutableStateOf("") }
    val projects = records.filter { it.collection == "projects" }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Projects", "IDEAS WITH ROOM TO GROW", "projects")
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Project name") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("What is this project about?") }, minLines = 2)
                androidx.compose.material3.Button(onClick = { if (name.isNotBlank()) { vm.put("projects", newRecord("name" to name.trim(), "description" to desc.trim(), "notes" to "", "progress" to 0)); name = ""; desc = "" } }, modifier = Modifier.fillMaxWidth()) { Text("Create project") }
            }
        }
        SectionHeader("Your projects", "${projects.size}")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(projects, key = { it.id }) { entry ->
                val obj = entry.json(); val progress = obj.optInt("progress", 0)
                Card(Modifier.fillMaxWidth().clickable { go("project", entry.id, null) }, colors = CardDefaults.cardColors(containerColor = sectionStyle("projects", MaterialTheme.colorScheme.background.luminance() < .4f).tile)) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(obj.text("name", "Untitled project"), fontWeight = FontWeight.Bold)
                        Text(obj.text("description"), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape), color = sectionStyle("projects", MaterialTheme.colorScheme.background.luminance() < .4f).accent)
                        Text("$progress% complete", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectScreen(vm: SomewhereViewModel, id: String, records: List<StoredEntry>) {
    val entry = records.firstOrNull { it.collection == "projects" && it.id == id } ?: return
    val obj = entry.json()
    var notes by remember(id) { mutableStateOf(obj.text("notes")) }
    val progress = obj.optInt("progress", 0).coerceIn(0, 100)
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PageTitle(obj.text("name", "Project"), "PROJECT WORKSPACE", "projects")
        Text(obj.text("description"), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(colors = CardDefaults.cardColors(containerColor = sectionStyle("projects", MaterialTheme.colorScheme.background.luminance() < .4f).tile)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { Text("Progress", fontWeight = FontWeight.SemiBold); Spacer(Modifier.weight(1f)); Text("$progress%", fontWeight = FontWeight.Bold, color = sectionStyle("projects", MaterialTheme.colorScheme.background.luminance() < .4f).accent) }
                LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = sectionStyle("projects", MaterialTheme.colorScheme.background.luminance() < .4f).accent)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { vm.update("projects", id) { it.put("progress", (progress - 10).coerceAtLeast(0)) } }) { Text("− 10%") }
                    androidx.compose.material3.Button(onClick = { vm.update("projects", id) { it.put("progress", (progress + 10).coerceAtMost(100)) } }) { Text("＋ 10%") }
                }
            }
        }
        Text("Project notes", fontWeight = FontWeight.SemiBold)
        OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth().weight(1f), minLines = 6)
        androidx.compose.material3.Button(onClick = { vm.update("projects", id) { it.put("notes", notes) } }, modifier = Modifier.fillMaxWidth()) { Text("Save notes") }
    }
}

@Composable
private fun MusicScreen(vm: SomewhereViewModel, records: List<StoredEntry>, folderId: String?, go: (String, String?, String?) -> Unit) {
    var title by rememberSaveable(folderId) { mutableStateOf("") }
    var artist by rememberSaveable(folderId) { mutableStateOf("") }
    var folderName by remember { mutableStateOf("") }
    val tracks = records.filter { it.collection == "music" }.map { it to it.json() }.filter { it.second.text("folderId") == (folderId ?: "") }
    val folders = records.filter { it.collection == "musicFolders" }.map { it to it.json() }.filter { it.second.text("parentId") == (folderId ?: "") }
    val style = sectionStyle("music", MaterialTheme.colorScheme.background.luminance() < .4f)
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Music", "A HOME FOR EVERY SOUND", "music")
        Card(colors = CardDefaults.cardColors(containerColor = style.tile), border = BorderStroke(1.dp, style.accent.copy(alpha = .25f))) {
            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR SOUND LIBRARY", style = MaterialTheme.typography.labelSmall, color = style.accent, letterSpacing = 1.2.sp)
                Text("Collect the songs you want to keep.", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = style.ink)
                Text("Create a placeholder now. Add the audio whenever you find it.", color = style.ink.copy(alpha = .72f), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Song title") }, singleLine = true)
                OutlinedTextField(artist, { artist = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Artist (optional)") }, singleLine = true)
                androidx.compose.material3.Button(onClick = { if (title.isNotBlank()) { vm.put("music", newRecord("title" to title.trim(), "artist" to artist.trim(), "album" to "", "genre" to "", "year" to "", "notes" to "", "lyrics" to "", "audio" to false, "finalised" to false, "favourite" to false, "folderId" to (folderId ?: ""))); title = ""; artist = "" } }, modifier = Modifier.fillMaxWidth()) { Text("＋ Add a song") }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(folderName, { folderName = it }, modifier = Modifier.weight(1f), placeholder = { Text("New music folder") }, singleLine = true)
            OutlinedButton(onClick = { if (folderName.isNotBlank()) { vm.put("musicFolders", newRecord("name" to folderName.trim(), "parentId" to (folderId ?: ""))); folderName = "" } }) { Icon(Icons.Default.Folder, null) }
        }
        folders.forEach { (_, obj) -> FolderRow(obj.text("name"), obj.text("id"), "music") { go("music", null, obj.text("id")) } }
        SectionHeader("Songs in your library", "${tracks.size} shown")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(tracks, key = { it.first.id }) { (entry, obj) ->
                RecordCard(obj.text("title", "Untitled"), obj.text("artist").ifBlank { "Artist not added" }, if (obj.optBoolean("audio")) "Audio attached" else "Waiting for audio", "music", { go("song", entry.id, null) }, null)
            }
        }
    }
}

@Composable
private fun SongScreen(vm: SomewhereViewModel, id: String, records: List<StoredEntry>, onPickAudio: (String) -> Unit, onPickCover: (String) -> Unit, onPlay: (JSONObject) -> Unit, isPlaying: Boolean, onPause: () -> Unit) {
    val entry = records.firstOrNull { it.collection == "music" && it.id == id } ?: return
    val obj = entry.json()
    var title by remember(id) { mutableStateOf(obj.text("title")) }
    var artist by remember(id) { mutableStateOf(obj.text("artist")) }
    var album by remember(id) { mutableStateOf(obj.text("album")) }
    var genre by remember(id) { mutableStateOf(obj.text("genre")) }
    var year by remember(id) { mutableStateOf(obj.text("year")) }
    var notes by remember(id) { mutableStateOf(obj.text("notes")) }
    var lyrics by remember(id) { mutableStateOf(obj.text("lyrics")) }
    val style = sectionStyle("music", MaterialTheme.colorScheme.background.luminance() < .4f)
    val coverBitmap = remember(obj.text("coverPath").ifBlank { obj.text("cover") }) { loadPhoto(obj.text("coverPath").ifBlank { obj.text("cover") }) }
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        PageTitle(title.ifBlank { "Track" }, "TRACK DETAILS & COLLECTION", "music")
        Card(colors = CardDefaults.cardColors(containerColor = style.tile)) {
            Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR TRACK", color = style.accent, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.2.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(style.accent.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
                        if (coverBitmap != null) androidx.compose.foundation.Image(coverBitmap.asImageBitmap(), contentDescription = "Track artwork", modifier = Modifier.fillMaxSize())
                        else Icon(Icons.Default.MusicNote, null, tint = style.accent, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(artist.ifBlank { "Unknown artist" }, color = style.ink.copy(alpha = .7f)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Button(onClick = { onPickAudio(id) }) { Text(if (obj.optBoolean("audio")) "Replace audio" else "＋ Add audio") }
                    OutlinedButton(onClick = { onPickCover(id) }) { Text("Artwork") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = obj.optBoolean("favourite"), onClick = { vm.update("music", id) { it.put("favourite", !it.optBoolean("favourite")) } }, label = { Text("Favourite") })
                    FilterChip(selected = obj.optBoolean("finalised"), onClick = { vm.update("music", id) { it.put("finalised", !it.optBoolean("finalised")) } }, label = { Text("Finalised") })
                    Spacer(Modifier.weight(1f))
                    OutlinedButton(onClick = { if (isPlaying) onPause() else onPlay(obj) }) { Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null); Text(if (isPlaying) "Pause" else "Play") }
                }
            }
        }
        Text("Song information", fontWeight = FontWeight.SemiBold)
        OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Title") }, singleLine = true)
        OutlinedTextField(artist, { artist = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Artist") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(album, { album = it }, modifier = Modifier.weight(1f), label = { Text("Album") }, singleLine = true)
            OutlinedTextField(year, { year = it }, modifier = Modifier.weight(.6f), label = { Text("Year") }, singleLine = true)
        }
        OutlinedTextField(genre, { genre = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Genre") }, singleLine = true)
        OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Notes") }, minLines = 2)
        OutlinedTextField(lyrics, { lyrics = it }, modifier = Modifier.fillMaxWidth().weight(1f), label = { Text("Lyrics / text") }, minLines = 3)
        androidx.compose.material3.Button(onClick = { vm.update("music", id) { it.put("title", title).put("artist", artist).put("album", album).put("genre", genre).put("year", year).put("notes", notes).put("lyrics", lyrics) } }, modifier = Modifier.fillMaxWidth()) { Text("Save song details") }
    }
}

@Composable
private fun PeopleScreen(vm: SomewhereViewModel, records: List<StoredEntry>, go: (String, String?, String?) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var relation by rememberSaveable { mutableStateOf("") }
    val people = records.filter { it.collection == "people" }.sortedByDescending { it.updatedAt }
    val style = sectionStyle("people", MaterialTheme.colorScheme.background.luminance() < .4f)
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("People", "PEOPLE, CONNECTIONS & THINGS THEY SHARE", "people")
        Card(colors = CardDefaults.cardColors(containerColor = style.tile), border = BorderStroke(1.dp, style.accent.copy(alpha = .2f))) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add someone", fontWeight = FontWeight.Bold, color = style.ink)
                Text("Keep their details and preserve what they share with you.", color = style.ink.copy(alpha = .72f), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Their name") }, singleLine = true)
                OutlinedTextField(relation, { relation = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Relation (optional)") }, singleLine = true)
                androidx.compose.material3.Button(onClick = { if (name.isNotBlank()) { vm.put("people", newRecord("name" to name.trim(), "relation" to relation.trim(), "nickname" to "", "email" to "", "phone" to "", "birthday" to "", "location" to "", "notes" to "", "photoPath" to "", "records" to JSONArray())); name = ""; relation = "" } }, modifier = Modifier.fillMaxWidth()) { Text("＋ Add person") }
            }
        }
        SectionHeader("People", "${people.size}")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(people, key = { it.id }) { entry ->
                val obj = entry.json()
                Card(Modifier.fillMaxWidth().clickable { go("person", entry.id, null) }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .3f))) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PersonPhoto(obj.text("photoPath"), obj.text("name"), style.accent, 46)
                        Column(Modifier.weight(1f)) { Text(obj.text("name"), fontWeight = FontWeight.Bold); Text("${obj.text("relation", "Person")} · ${obj.optJSONArray("records")?.length() ?: 0} saved records", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        Icon(Icons.Default.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonScreen(vm: SomewhereViewModel, id: String, records: List<StoredEntry>, onPickPhoto: (String) -> Unit) {
    val entry = records.firstOrNull { it.collection == "people" && it.id == id } ?: return
    val obj = entry.json()
    var showEdit by remember { mutableStateOf(false) }
    var recordTitle by remember { mutableStateOf("") }
    var recordBody by remember { mutableStateOf("") }
    val photo = obj.text("photoPath")
    val style = sectionStyle("people", MaterialTheme.colorScheme.background.luminance() < .4f)
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle(obj.text("name", "Person"), "PERSONAL DETAILS & SHARED RECORDS", "people")
        Card(colors = CardDefaults.cardColors(containerColor = style.tile), border = BorderStroke(1.dp, style.accent.copy(alpha = .2f))) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    PersonPhoto(photo, obj.text("name"), style.accent, 58)
                    Column(Modifier.weight(1f)) { Text(obj.text("name"), fontWeight = FontWeight.Bold, fontSize = 18.sp); Text(obj.text("relation").ifBlank { "Person" }, color = style.ink.copy(alpha = .72f)) }
                    IconButton(onClick = { showEdit = true }) { Icon(Icons.Default.Edit, "Edit details") }
                }
                listOf("Nickname" to "nickname", "Email" to "email", "Phone" to "phone", "Birthday" to "birthday", "Location" to "location").filter { obj.text(it.second).isNotBlank() }.forEach { (label, key) ->
                    Row { Text(label, color = style.ink.copy(alpha = .7f), modifier = Modifier.width(82.dp), style = MaterialTheme.typography.labelMedium); Text(obj.text(key), color = style.ink, fontWeight = FontWeight.Medium) }
                }
                if (obj.text("notes").isNotBlank()) Text(obj.text("notes"), color = style.ink.copy(alpha = .85f))
                OutlinedButton(onClick = { showEdit = true }, modifier = Modifier.fillMaxWidth()) { Text("Edit details / profile photo") }
            }
        }
        SectionHeader("Add to their record", "Messages, links and notes")
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(recordTitle, { recordTitle = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Record title (optional)") }, singleLine = true)
                OutlinedTextField(recordBody, { recordBody = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Preserve a message, link or note…") }, minLines = 2)
                androidx.compose.material3.Button(onClick = {
                    if (recordTitle.isNotBlank() || recordBody.isNotBlank()) {
                        vm.update("people", id) { p ->
                            val arr = p.optJSONArray("records") ?: JSONArray()
                            arr.put(newRecord("type" to "Note", "title" to recordTitle.trim(), "body" to recordBody.trim(), "url" to "", "fileName" to "", "fileId" to ""))
                            p.put("records", arr)
                        }
                        recordTitle = ""; recordBody = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Save to their records") }
            }
        }
        val shared = obj.optJSONArray("records") ?: JSONArray()
        SectionHeader("Shared records", "${shared.length()} preserved")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items((0 until shared.length()).mapNotNull { shared.optJSONObject(it) }, key = { it.optString("id") }) { r ->
                RecordCard(r.text("title").ifBlank { r.text("type", "Record") }, dateLabel(r.optLong("createdAt")), r.text("body"), "people", null) {
                    vm.update("people", id) { p ->
                        val old = p.optJSONArray("records") ?: JSONArray(); val next = JSONArray()
                        for (i in 0 until old.length()) { val item = old.optJSONObject(i) ?: continue; if (item.optString("id") != r.optString("id")) next.put(item) }
                        p.put("records", next)
                    }
                }
            }
        }
    }
    if (showEdit) PersonEditDialog(obj, onDismiss = { showEdit = false }, onPickPhoto = { onPickPhoto(id) }, onSave = { updated -> vm.put("people", updated); showEdit = false })
}

@Composable
private fun PersonEditDialog(person: JSONObject, onDismiss: () -> Unit, onPickPhoto: () -> Unit, onSave: (JSONObject) -> Unit) {
    val id = person.text("id")
    var name by remember(id) { mutableStateOf(person.text("name")) }
    var relation by remember(id) { mutableStateOf(person.text("relation")) }
    var nickname by remember(id) { mutableStateOf(person.text("nickname")) }
    var email by remember(id) { mutableStateOf(person.text("email")) }
    var phone by remember(id) { mutableStateOf(person.text("phone")) }
    var birthday by remember(id) { mutableStateOf(person.text("birthday")) }
    var location by remember(id) { mutableStateOf(person.text("location")) }
    var notes by remember(id) { mutableStateOf(person.text("notes")) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit person") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                PersonPhoto(person.text("photoPath"), name, sectionStyle("people", MaterialTheme.colorScheme.background.luminance() < .4f).accent, 54)
                OutlinedButton(onClick = onPickPhoto, modifier = Modifier.fillMaxWidth()) { Text("Add / change profile photo") }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    item { EditField(name, { name = it }, "Name") }
                    item { EditField(relation, { relation = it }, "Relation") }
                    item { EditField(nickname, { nickname = it }, "Nickname") }
                    item { EditField(email, { email = it }, "Email") }
                    item { EditField(phone, { phone = it }, "Phone") }
                    item { EditField(birthday, { birthday = it }, "Birthday") }
                    item { EditField(location, { location = it }, "Location") }
                    item { EditField(notes, { notes = it }, "Notes", minLines = 3) }
                }
            }
        },
        confirmButton = { TextButton(onClick = {
            val updated = JSONObject(person.toString()).put("name", name.trim()).put("relation", relation.trim()).put("nickname", nickname.trim()).put("email", email.trim()).put("phone", phone.trim()).put("birthday", birthday.trim()).put("location", location.trim()).put("notes", notes)
            onSave(updated)
        }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LibraryScreen(vm: SomewhereViewModel, records: List<StoredEntry>, folderId: String?, go: (String, String?, String?) -> Unit) {
    var title by rememberSaveable(folderId) { mutableStateOf("") }
    var body by rememberSaveable(folderId) { mutableStateOf("") }
    var folderName by remember { mutableStateOf("") }
    val entries = records.filter { it.collection == "library" }.map { it to it.json() }.filter { it.second.text("folderId") == (folderId ?: "") }
    val folders = records.filter { it.collection == "libraryFolders" }.map { it to it.json() }.filter { it.second.text("parentId") == (folderId ?: "") }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Library", "KEEP WHAT YOU WANT TO FIND AGAIN", "library")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(folderName, { folderName = it }, modifier = Modifier.weight(1f), placeholder = { Text("New folder") }, singleLine = true)
            OutlinedButton(onClick = { if (folderName.isNotBlank()) { vm.put("libraryFolders", newRecord("name" to folderName.trim(), "parentId" to (folderId ?: ""))); folderName = "" } }) { Icon(Icons.Default.Folder, null) }
        }
        folders.forEach { (_, obj) -> FolderRow(obj.text("name"), obj.text("id"), "library") { go("library", null, obj.text("id")) } }
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Title or reference") }, singleLine = true)
                OutlinedTextField(body, { body = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Link, description, quote or source…") }, minLines = 3)
                androidx.compose.material3.Button(onClick = { if (title.isNotBlank()) { vm.put("library", newRecord("title" to title.trim(), "body" to body.trim(), "folderId" to (folderId ?: ""))); title = ""; body = "" } }, modifier = Modifier.fillMaxWidth()) { Text("Add to library") }
            }
        }
        SectionHeader("Saved items", "${entries.size}")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(entries, key = { it.first.id }) { (entry, obj) -> RecordCard(obj.text("title"), dateLabel(obj.optLong("createdAt")), obj.text("body"), "library", null) { vm.delete("library", entry.id) } }
        }
    }
}

@Composable
private fun MoreScreen(go: (String, String?, String?) -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        PageTitle("More spaces", "ADDITIONAL TOOLS & YOUR PREFERENCES", "spaces")
        HomeTile("projects", "Projects", "Plans, goals and milestones", 0, Modifier.fillMaxWidth().padding(bottom = 9.dp)) { go("projects", null, null) }
        HomeTile("library", "Library", "Saved references", 0, Modifier.fillMaxWidth().padding(bottom = 9.dp)) { go("library", null, null) }
        HomeTile("archive", "Archive", "Completed tasks and older items", 0, Modifier.fillMaxWidth().padding(bottom = 9.dp)) { go("archive", null, null) }
        HomeTile("spaces", "Settings", "Theme, backups and privacy", 0, Modifier.fillMaxWidth()) { go("settings", null, null) }
    }
}

@Composable
private fun ArchiveScreen(vm: SomewhereViewModel, records: List<StoredEntry>) {
    val archived = records.filter { it.collection == "archive" }.sortedByDescending { it.updatedAt }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Archive", "COMPLETED TASKS, KEPT FOR LATER", "library")
        if (archived.isEmpty()) {
            EmptyState("▣", "Nothing archived yet", "Finish a day from Tasks to move completed tasks here.")
        } else {
            SectionHeader("Archived tasks", "${archived.size} saved")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                items(archived, key = { it.id }) { entry ->
                    val obj = entry.json()
                    RecordCard(obj.text("text").ifBlank { obj.text("title", "Archived item") }, dateLabel(entry.updatedAt), "Completed task", "library", null) {
                        vm.delete("archive", entry.id)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(vm: SomewhereViewModel, settings: app.somewhere.personal.data.NativeSettings, export: () -> Unit, import: () -> Unit, legacyTransfer: () -> Unit, onReminderToggle: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        PageTitle("Settings", "MAKE THIS SPACE YOURS", "spaces")
        SettingCard("Appearance", "Choose a theme for your space.") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("system" to "Auto", "dark" to "Dark", "light" to "Light").forEach { (value, label) ->
                    FilterChip(selected = settings.theme == value, onClick = { vm.setTheme(value) }, label = { Text(label) })
                }
            }
        }
        SettingCard("Backups", "Export or restore your organiser records as JSON.") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.Button(onClick = export, modifier = Modifier.weight(1f)) { Icon(Icons.Default.CloudDownload, null); Text("Export") }
                OutlinedButton(onClick = import, modifier = Modifier.weight(1f)) { Icon(Icons.Default.CloudUpload, null); Text("Restore") }
            }
            Text("Audio and attachments are stored as files on this device. JSON backups preserve records and metadata, not the audio files themselves.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SettingCard("Motion & interaction", "Native haptics are handled by Android.") {
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Haptic feedback", modifier = Modifier.weight(1f)); Switch(checked = settings.haptics, onCheckedChange = vm::setHaptics) }
        }
        SettingCard("Notifications", "Task reminders are scheduled on this device.") {
            Row(verticalAlignment = Alignment.CenterVertically) { Text("Due-date reminders at 9:00 AM", modifier = Modifier.weight(1f)); Switch(checked = settings.reminders, onCheckedChange = onReminderToggle) }
            Text("Android may delay background reminders depending on battery settings. Notifications require permission on Android 13 and newer.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SettingCard("Privacy & storage", "Your entries remain on this device. No account or cloud service is required.") {
            Text("The native app stores organiser records in a local SQLite database. Keep private information off shared devices and export backups somewhere safe.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SettingCard("Move from the previous version", "Try to bring across your existing Somewhere v8 data on this phone.") {
            Text("This reads the previous app's private WebView storage on the same app installation. It cannot transfer data from another phone. Keep a v8 JSON backup as a fallback.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = legacyTransfer, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.CloudDownload, null); Text("Import previous app data") }
        }
    }
}

@Composable
private fun SearchScreen(query: String, records: List<StoredEntry>, go: (String, String?, String?) -> Unit) {
    val q = query.trim().lowercase()
    val searchable = records.mapNotNull { entry ->
        val obj = runCatching { entry.json() }.getOrNull() ?: return@mapNotNull null
        val title = obj.text("title").ifBlank { obj.text("name").ifBlank { obj.text("text") } }
        val body = obj.toString()
        if (q.isNotBlank() && !body.lowercase().contains(q)) return@mapNotNull null
        val target = when (entry.collection) {
            "tasks" -> "tasks"
            "archive" -> "archive"
            "journal" -> "entry"
            "notes" -> "note"
            "noteFolders" -> "notes"
            "projects" -> "project"
            "music", "musicFolders" -> "song"
            "people" -> "person"
            "library", "libraryFolders" -> "library"
            else -> "home"
        }
        Triple(entry, title.ifBlank { entry.collection }, target)
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        PageTitle("Search", "FIND SOMETHING YOU SAVED", "spaces")
        if (q.isBlank()) EmptyState("⌕", "Search your space", "Start typing in the search field above.")
        else if (searchable.isEmpty()) EmptyState("⌕", "No matches found", "Try a name, song title, project, note or task.")
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(searchable, key = { it.first.collection + it.first.id }) { (entry, title, target) ->
                RecordCard(title, entry.collection.replaceFirstChar { it.uppercase() }, entry.json().toString().take(120), target, { go(target, entry.id, null) }, null)
            }
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String, section: String) {
    val style = sectionStyle(section, MaterialTheme.colorScheme.background.luminance() < .4f)
    Column(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 14.dp)) {
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.accent, letterSpacing = 1.35.sp, fontWeight = FontWeight.SemiBold)
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, letterSpacing = (-.7).sp)
    }
}

@Composable
private fun SectionHeader(title: String, detail: String) {
    Row(Modifier.fillMaxWidth().padding(top = 17.dp, bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text(detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HomeTile(section: String, title: String, desc: String, count: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val style = sectionStyle(section, MaterialTheme.colorScheme.background.luminance() < .4f)
    Card(modifier.clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = style.tile), border = BorderStroke(1.dp, style.accent.copy(alpha = .22f)), shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(style.accent.copy(alpha = .15f)), contentAlignment = Alignment.Center) { Text(tileSymbol(section), color = style.accent, fontSize = 20.sp) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold, color = style.ink); Text(desc, style = MaterialTheme.typography.bodySmall, color = style.ink.copy(alpha = .72f)); if (count > 0) Text("$count saved", style = MaterialTheme.typography.labelSmall, color = style.ink.copy(alpha = .62f)) }
        }
    }
}

@Composable
private fun RecordCard(title: String, subtitle: String, body: String, section: String, onClick: (() -> Unit)?, onDelete: (() -> Unit)?) {
    val style = sectionStyle(section, MaterialTheme.colorScheme.background.luminance() < .4f)
    Card(
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, style.accent.copy(alpha = .18f))
    ) {
        Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(4.dp).height(48.dp).clip(CircleShape).background(style.accent))
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (body.isNotBlank()) Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            if (onDelete != null) IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun FolderRow(name: String, id: String, section: String, onClick: () -> Unit) {
    val style = sectionStyle(section, MaterialTheme.colorScheme.background.luminance() < .4f)
    Card(Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable(onClick = onClick), colors = CardDefaults.cardColors(containerColor = style.tile), border = BorderStroke(1.dp, style.accent.copy(alpha = .18f))) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Folder, null, tint = style.accent)
            Spacer(Modifier.width(10.dp)); Text(name, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium); Text("›", color = style.accent, fontSize = 22.sp)
        }
    }
}

@Composable
private fun SettingCard(title: String, description: String, content: @Composable Column.() -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .25f))) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content(this)
        }
    }
}

@Composable
private fun EditField(value: String, onValue: (String) -> Unit, label: String, minLines: Int = 1) {
    OutlinedTextField(value, onValue, modifier = Modifier.fillMaxWidth(), label = { Text(label) }, minLines = minLines)
}

@Composable
private fun PersonPhoto(path: String, name: String, accent: Color, size: Int) {
    val bitmap = remember(path) { loadPhoto(path) }
    if (bitmap != null) androidx.compose.foundation.Image(bitmap.asImageBitmap(), contentDescription = "$name profile photo", modifier = Modifier.size(size.dp).clip(CircleShape))
    else Box(Modifier.size(size.dp).clip(CircleShape).background(accent.copy(alpha = .18f)), contentAlignment = Alignment.Center) {
        Text(name.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.toString() }.joinToString("").uppercase().ifBlank { "?" }, color = accent, fontWeight = FontWeight.Bold, fontSize = (size / 2.8f).sp)
    }
}

@Composable
private fun EmptyState(symbol: String, title: String, description: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 30.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(symbol, color = MaterialTheme.colorScheme.primary, fontSize = 30.sp)
        Text(title, fontWeight = FontWeight.Bold)
        Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
    }
}

private fun sectionStyle(section: String, dark: Boolean): SectionStyle {
    val values = when (section) {
        "tasks" -> Triple(Color(0xFFB96F64), Color(0xFFF3DFDA), Color(0xFF54322E))
        "writing", "journal", "notes", "entry" -> Triple(Color(0xFF8C68BF), Color(0xFFECE2F7), Color(0xFF392B4B))
        "projects", "project" -> Triple(Color(0xFF5A7FBE), Color(0xFFE1EAF8), Color(0xFF273A59))
        "music", "song" -> Triple(Color(0xFF378E83), Color(0xFFDCEFEB), Color(0xFF1D4541))
        "people", "person" -> Triple(Color(0xFFB66D91), Color(0xFFF3E2EB), Color(0xFF4F2D3E))
        "library" -> Triple(Color(0xFFA78645), Color(0xFFF3EBD8), Color(0xFF4E4028))
        else -> Triple(Color(0xFF54886A), Color(0xFFE0EEE3), Color(0xFF294331))
    }
    val surface = if (dark) when (section) {
        "tasks" -> Color(0xFF34272A)
        "writing", "journal", "notes", "entry" -> Color(0xFF30273D)
        "projects", "project" -> Color(0xFF263246)
        "music", "song" -> Color(0xFF203A3A)
        "people", "person" -> Color(0xFF3A2936)
        "library" -> Color(0xFF3B3428)
        else -> Color(0xFF26362D)
    } else values.second
    return SectionStyle(values.first, surface, if (dark) Color(0xFFF6F1FA) else values.third)
}

private fun tileSymbol(section: String): String = when (section) {
    "writing" -> "✎"; "tasks" -> "☷"; "projects" -> "◇"; "music" -> "♫"; "people" -> "♙"; "library", "archive" -> "▣"; else -> "⚙"
}

private fun dateLabel(ms: Long): String = if (ms <= 0L) "" else SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(ms))

private suspend fun copyUriToInternal(context: Context, uri: Uri, folder: String, baseName: String): String = withContext(Dispatchers.IO) {
    val dir = File(context.filesDir, folder).apply { mkdirs() }
    val mime = context.contentResolver.getType(uri).orEmpty()
    val ext = when {
        mime.contains("jpeg") -> ".jpg"
        mime.contains("png") -> ".png"
        mime.contains("webp") -> ".webp"
        mime.contains("mpeg") || mime.contains("mp3") -> ".mp3"
        mime.contains("ogg") -> ".ogg"
        mime.contains("wav") -> ".wav"
        mime.contains("mp4") || mime.contains("m4a") -> ".m4a"
        else -> ".bin"
    }
    val target = File(dir, baseName + ext)
    context.contentResolver.openInputStream(uri).use { input ->
        requireNotNull(input) { "Could not open selected file" }
        target.outputStream().use { output -> input.copyTo(output) }
    }
    target.absolutePath
}

private fun loadPhoto(path: String): android.graphics.Bitmap? = runCatching {
    when {
        path.isBlank() -> null
        path.startsWith("data:image") -> {
            val raw = path.substringAfter("base64,", "")
            val bytes = android.util.Base64.decode(raw, android.util.Base64.DEFAULT)
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
        else -> android.graphics.BitmapFactory.decodeFile(path)
    }
}.getOrNull()

private fun Color.luminance(): Float = (0.2126f * red + 0.7152f * green + 0.0722f * blue)
