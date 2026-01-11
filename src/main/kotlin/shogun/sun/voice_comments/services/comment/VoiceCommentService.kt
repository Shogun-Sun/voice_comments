package shogun.sun.voice_comments.services.comment

import VoiceCommentEntry
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.event.EditorMouseListener
import com.intellij.openapi.editor.event.EditorMouseEvent
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.util.Key
import shogun.sun.voice_comments.services.storage.AudioStorageService
import shogun.sun.voice_comments.ui.AudioPlayInlayRenderer
import java.nio.file.Path

@Service(Service.Level.PROJECT)
class VoiceCommentService(private val project: Project) {
    private val LISTENER_ADDED_KEY = Key.create<Boolean>("shogun.sun.voice_comments.listener_added")

    fun insertComment(editor: Editor, lineNumber: Int, audioFilePath: String, isRestoring: Boolean = false) {
        val document = editor.document
        val lineEndOffset = document.getLineEndOffset(lineNumber)

        val renderer = AudioPlayInlayRenderer(project, audioFilePath)

        val inlay = editor.inlayModel.addInlineElement(lineEndOffset, true, renderer)

        if (!isRestoring) {
            val projectDir = project.guessProjectDir()?.path ?: ""
            val filePath = editor.virtualFile?.path ?: "unknown"
            val relativePath = filePath.removePrefix(projectDir)

            project.service<AudioStorageService>().saveCommentEntry(
                VoiceCommentEntry(relativePath, lineEndOffset, Path.of(audioFilePath).fileName.toString())
            )
        }

        setupMouseListener(editor)
    }

    private fun setupMouseListener(editor: Editor) {
        if (editor.getUserData(LISTENER_ADDED_KEY) == true) return

        editor.addEditorMouseListener(object : EditorMouseListener {
            override fun mouseClicked(e: EditorMouseEvent) {
                val mousePoint = e.mouseEvent.point
                val mouseInlay = editor.inlayModel.getElementAt(mousePoint) ?: return

                if (mouseInlay.renderer is AudioPlayInlayRenderer) {
                    val r = mouseInlay.renderer as AudioPlayInlayRenderer
                    val bounds = mouseInlay.bounds ?: return
                    r.handleInternalClick(mouseInlay, mousePoint.x, bounds.x)
                    e.consume()
                }
            }
        })

        editor.putUserData(LISTENER_ADDED_KEY, true)
    }
}
