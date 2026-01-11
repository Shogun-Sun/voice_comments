package shogun.sun.voice_comments.lifecycle

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileEditorManagerListener
import com.intellij.openapi.fileEditor.TextEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.components.service
import shogun.sun.voice_comments.services.comment.VoiceCommentService
import shogun.sun.voice_comments.services.storage.AudioStorageService

class VoiceCommentsLoader : ProjectActivity {

    override suspend fun execute(project: Project) {
        val fileEditorManager = FileEditorManager.getInstance(project)

        ApplicationManager.getApplication().invokeLater {
            fileEditorManager.openFiles.forEach { file ->
                restoreForFile(project, file, fileEditorManager)
            }
        }

        project.messageBus.connect().subscribe(FileEditorManagerListener.FILE_EDITOR_MANAGER, object : FileEditorManagerListener {
            override fun fileOpened(source: FileEditorManager, file: VirtualFile) {
                ApplicationManager.getApplication().invokeLater {
                    restoreForFile(project, file, source)
                }
            }
        })
    }

    private fun restoreForFile(project: Project, file: VirtualFile, source: FileEditorManager) {
        val storage = project.service<AudioStorageService>()
        val commentService = project.service<VoiceCommentService>()
        val projectDir = project.guessProjectDir()?.path ?: return

        val entries = storage.getAllEntries()
        val currentFileRelPath = file.path.removePrefix(projectDir)

        val fileEntries = entries.filter { it.relativePath == currentFileRelPath }
        if (fileEntries.isEmpty()) return

        val editor = (source.getSelectedEditor(file) as? TextEditor)?.editor ?: return

        fileEntries.forEach { entry ->
            val audioPath = storage.getOrCreateStoragePath().resolve(entry.audioFileName).toString()

            if (entry.offset <= editor.document.textLength) {
                val line = editor.document.getLineNumber(entry.offset)
                commentService.insertComment(editor, line, audioPath, isRestoring = true)
            }
        }
    }
}
