package app.somewhere.personal.data

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import app.somewhere.personal.reminders.cancelTaskReminder
import app.somewhere.personal.reminders.scheduleTaskReminder
import android.util.Base64
import java.io.File

private val Context.somewhereSettings by preferencesDataStore(name = "somewhere_settings")

@Entity(tableName = "entries", primaryKeys = ["collection", "id"])
data class StoredEntry(
    val collection: String,
    val id: String,
    val payload: String,
    val updatedAt: Long
)

@Dao
interface StoredEntryDao {
    @Query("SELECT * FROM entries ORDER BY updatedAt DESC")
    fun observeAll(): kotlinx.coroutines.flow.Flow<List<StoredEntry>>

    @Query("SELECT * FROM entries")
    suspend fun getAll(): List<StoredEntry>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: StoredEntry)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<StoredEntry>)

    @Query("DELETE FROM entries WHERE collection = :collection AND id = :id")
    suspend fun delete(collection: String, id: String)

    @Query("DELETE FROM entries")
    suspend fun clear()
}

@Database(entities = [StoredEntry::class], version = 1, exportSchema = false)
abstract class SomewhereDatabase : RoomDatabase() {
    abstract fun entries(): StoredEntryDao
}

data class NativeSettings(
    val theme: String = "system",
    val haptics: Boolean = true,
    val reminders: Boolean = false
)

class SomewhereViewModel(application: Application) : AndroidViewModel(application) {
    private val db = Room.databaseBuilder(
        application,
        SomewhereDatabase::class.java,
        "somewhere-native.db"
    ).build()
    private val dao = db.entries()

    private val _records = MutableStateFlow<List<StoredEntry>>(emptyList())
    val records: StateFlow<List<StoredEntry>> = _records.asStateFlow()

    private val _settings = MutableStateFlow(NativeSettings())
    val settings: StateFlow<NativeSettings> = _settings.asStateFlow()

    init {
        viewModelScope.launch {
            dao.observeAll().collect { _records.value = it }
        }
        viewModelScope.launch {
            application.somewhereSettings.data
                .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
                .collect { prefs ->
                    _settings.value = NativeSettings(
                        theme = prefs[stringPreferencesKey("theme")] ?: "system",
                        haptics = prefs[booleanPreferencesKey("haptics")] ?: true,
                        reminders = prefs[booleanPreferencesKey("reminders")] ?: false
                    )
                }
        }
    }

    fun entries(collection: String): List<StoredEntry> =
        _records.value.filter { it.collection == collection }
            .sortedByDescending { it.updatedAt }

    fun find(collection: String, id: String): StoredEntry? =
        _records.value.firstOrNull { it.collection == collection && it.id == id }

    fun put(collection: String, obj: JSONObject) {
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        obj.put("id", id)
        if (!obj.has("createdAt")) obj.put("createdAt", System.currentTimeMillis())
        obj.put("updatedAt", System.currentTimeMillis())
        val updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
        viewModelScope.launch(Dispatchers.IO) {
            dao.upsert(StoredEntry(collection, id, obj.toString(), updatedAt))
            if (collection == "tasks") {
                val context = getApplication<Application>()
                if (obj.optBoolean("done")) cancelTaskReminder(context, id)
                else if (_settings.value.reminders && obj.optString("due").isNotBlank()) {
                    scheduleTaskReminder(context, id, obj.optString("due"), obj.optString("text"))
                }
            }
        }
    }

    fun delete(collection: String, id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (collection == "tasks") cancelTaskReminder(getApplication<Application>(), id)
            dao.delete(collection, id)
        }
    }

    fun archiveCompletedTasks() {
        viewModelScope.launch(Dispatchers.IO) {
            val completed = dao.getAll().filter { row ->
                row.collection == "tasks" && runCatching { JSONObject(row.payload).optBoolean("done") }.getOrDefault(false)
            }
            if (completed.isEmpty()) return@launch
            completed.forEach { cancelTaskReminder(getApplication<Application>(), it.id) }
            db.withTransaction {
                dao.upsertAll(completed.map { row -> row.copy(collection = "archive", updatedAt = System.currentTimeMillis()) })
                completed.forEach { dao.delete("tasks", it.id) }
            }
        }
    }

    fun update(collection: String, id: String, transform: (JSONObject) -> Unit) {
        val found = find(collection, id) ?: return
        val obj = try { JSONObject(found.payload) } catch (_: Exception) { return }
        transform(obj)
        put(collection, obj)
    }

    fun setTheme(value: String) {
        viewModelScope.launch {
            getApplication<Application>().somewhereSettings.edit {
                it[stringPreferencesKey("theme")] = value
            }
        }
    }

    fun setHaptics(value: Boolean) {
        viewModelScope.launch {
            getApplication<Application>().somewhereSettings.edit {
                it[booleanPreferencesKey("haptics")] = value
            }
        }
    }

    fun setReminders(value: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            context.somewhereSettings.edit { it[booleanPreferencesKey("reminders")] = value }
            val tasks = dao.getAll().filter { it.collection == "tasks" }
            for (row in tasks) {
                val task = runCatching { JSONObject(row.payload) }.getOrNull() ?: continue
                val id = task.optString("id")
                if (!value || task.optBoolean("done") || task.optString("due").isBlank()) {
                    cancelTaskReminder(context, id)
                } else {
                    scheduleTaskReminder(context, id, task.optString("due"), task.optString("text"))
                }
            }
        }
    }

    override fun onCleared() {
        db.close()
        super.onCleared()
    }

    suspend fun importJson(json: String): Int = withContext(Dispatchers.IO) {
        val root = JSONObject(json)
        val collections = listOf(
            "archive", "tasks", "journal", "notes", "noteFolders", "projects",
            "music", "musicFolders", "people", "library", "libraryFolders"
        )
        require(collections.any { root.has(it) }) { "This file does not contain Somewhere organiser data." }
        val imported = mutableListOf<StoredEntry>()
        val attachmentDir = File(getApplication<Application>().filesDir, "people").apply { mkdirs() }
        for (collection in collections) {
            val array = root.optJSONArray(collection) ?: continue
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
                obj.put("id", id)
                // Older Somewhere versions stored a compressed profile photo as a data URL.
                if (collection == "people") {
                    val photo = obj.optString("photo")
                    if (photo.startsWith("data:image") && obj.optString("photoPath").isBlank()) {
                        runCatching {
                            val bytes = Base64.decode(photo.substringAfter("base64,"), Base64.DEFAULT)
                            val file = File(attachmentDir, "person-$id.jpg")
                            file.writeBytes(bytes)
                            obj.put("photoPath", file.absolutePath)
                            obj.remove("photo")
                        }
                    }
                } else if (collection == "music") {
                    val cover = obj.optString("cover")
                    if (cover.startsWith("data:image") && obj.optString("coverPath").isBlank()) {
                        runCatching {
                            val dir = File(getApplication<Application>().filesDir, "music").apply { mkdirs() }
                            val bytes = Base64.decode(cover.substringAfter("base64,"), Base64.DEFAULT)
                            val file = File(dir, "cover-$id.jpg")
                            file.writeBytes(bytes)
                            obj.put("coverPath", file.absolutePath)
                            obj.remove("cover")
                        }
                    }
                }
                val updated = obj.optLong("updatedAt", obj.optLong("createdAt", System.currentTimeMillis()))
                imported += StoredEntry(collection, id, obj.toString(), updated)
            }
        }
        db.withTransaction {
            dao.clear()
            if (imported.isNotEmpty()) dao.upsertAll(imported)
        }
        imported.size
    }

    fun exportJson(): String {
        val root = JSONObject()
        val collections = listOf(
            "archive", "tasks", "journal", "notes", "noteFolders", "projects",
            "music", "musicFolders", "people", "library", "libraryFolders"
        )
        for (collection in collections) {
            val array = JSONArray()
            _records.value.filter { it.collection == collection }
                .sortedBy { it.updatedAt }
                .forEach { entry ->
                    try { array.put(JSONObject(entry.payload)) } catch (_: Exception) { }
                }
            root.put(collection, array)
        }
        root.put("exportedAt", System.currentTimeMillis())
        root.put("format", "somewhere-native-backup-v1")
        return root.toString(2)
    }

    suspend fun attachLegacyBlob(key: String, path: String, fileName: String) = withContext(Dispatchers.IO) {
        when {
            key.startsWith("audio-") -> {
                val id = key.removePrefix("audio-")
                val row = dao.getAll().firstOrNull { it.collection == "music" && it.id == id } ?: return@withContext
                val obj = JSONObject(row.payload).put("audioPath", path).put("fileName", fileName).put("audio", true)
                dao.upsert(row.copy(payload = obj.toString(), updatedAt = System.currentTimeMillis()))
            }
            else -> {
                val rows = dao.getAll().filter { it.collection == "people" }
                for (row in rows) {
                    val person = JSONObject(row.payload)
                    val records = person.optJSONArray("records") ?: continue
                    var changed = false
                    for (i in 0 until records.length()) {
                        val rec = records.optJSONObject(i) ?: continue
                        if (rec.optString("fileId") == key) {
                            rec.put("filePath", path)
                            rec.put("fileName", fileName)
                            changed = true
                        }
                    }
                    if (changed) dao.upsert(row.copy(payload = person.toString(), updatedAt = System.currentTimeMillis()))
                }
            }
        }
    }
}

fun StoredEntry.json(): JSONObject = JSONObject(payload)

fun newRecord(vararg pairs: Pair<String, Any?>): JSONObject {
    val obj = JSONObject()
    pairs.forEach { (key, value) -> obj.put(key, value) }
    obj.put("id", UUID.randomUUID().toString())
    obj.put("createdAt", System.currentTimeMillis())
    obj.put("updatedAt", System.currentTimeMillis())
    return obj
}

fun JSONObject.text(key: String, fallback: String = ""): String = optString(key, fallback).takeUnless { it == "null" } ?: fallback
