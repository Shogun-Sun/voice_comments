package shogun.sun.voice_comments.services.storage

import VoiceCommentEntry
import com.intellij.openapi.components.Service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.*

@Service(Service.Level.PROJECT)
class AudioStorageService(private val project: Project) {
    private val jsonFile = getOrCreateStoragePath().resolve("comments_map.json").toFile()
    private val gson = com.google.gson.Gson()

    fun getOrCreateStoragePath(): Path {
        val projectBaseDir = project.guessProjectDir()?.path
            ?: throw IllegalStateException("Project directory not found")

        val storagePath = Path.of(projectBaseDir, ".idea", "voice_comments")

        if (Files.notExists(storagePath)) {
            Files.createDirectories(storagePath)
        }

        return storagePath
    }

    fun saveRecordedFile(tempFile: File, editor: Editor, lineNumber: Int): String {
        val storageDir = getOrCreateStoragePath()
        val fileNameInEditor = editor.virtualFile?.nameWithoutExtension ?: "unknown"
        val uniqueId = UUID.randomUUID().toString().take(6)

        val finalFileName = "${fileNameInEditor}_$uniqueId.wav"
        val finalPath = storageDir.resolve(finalFileName)

        Files.move(tempFile.toPath(), finalPath, StandardCopyOption.REPLACE_EXISTING)

        return finalPath.toAbsolutePath().toString()
    }

    fun deleteAudioFile(path: String) {
        try {
            Files.deleteIfExists(Path.of(path))
        } catch (e: Exception) {
            println("Error: ${e.message}")
        }
    }

    fun saveCommentEntry(entry: VoiceCommentEntry) {
        val entries = getAllEntries().toMutableList()
        entries.add(entry)
        jsonFile.writeText(gson.toJson(entries))
    }

    fun removeCommentEntry(audioPath: String) {
        val fileName = Path.of(audioPath).fileName.toString()
        val entries = getAllEntries().filter { it.audioFileName != fileName }
        jsonFile.writeText(gson.toJson(entries))
    }

    fun getAllEntries(): List<VoiceCommentEntry> {
        if (!jsonFile.exists()) return emptyList()
        return try {
            val type = object : com.google.gson.reflect.TypeToken<List<VoiceCommentEntry>>() {}.type
            gson.fromJson(jsonFile.readText(), type)
        } catch (e: Exception) { emptyList() }
    }


}
