package shogun.sun.voice_comments.ui

import com.intellij.icons.AllIcons
import com.intellij.openapi.components.service
import com.intellij.openapi.editor.EditorCustomElementRenderer
import com.intellij.openapi.editor.Inlay
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.project.Project
import com.intellij.util.ui.JBUI
import shogun.sun.voice_comments.services.recording.AudioPlayerService
import shogun.sun.voice_comments.services.storage.AudioStorageService
import java.awt.Graphics
import java.awt.Rectangle

class AudioPlayInlayRenderer(
    private val project: Project,
    private val audioPath: String
) : EditorCustomElementRenderer {

    private var isPlaying = false
    private val gap = JBUI.scale(4)

    override fun calcWidthInPixels(inlay: Inlay<*>): Int {
        return AllIcons.Actions.GC.iconWidth + gap + AllIcons.Actions.Execute.iconWidth + gap
    }

    override fun paint(inlay: Inlay<*>, g: Graphics, targetRegion: Rectangle, textAttributes: TextAttributes) {
        val y = targetRegion.y + (targetRegion.height - AllIcons.Actions.GC.iconHeight) / 2

        AllIcons.Actions.GC.paintIcon(inlay.editor.component, g, targetRegion.x, y)

        val icon = if (isPlaying) AllIcons.Actions.Pause else AllIcons.Actions.Execute

        val secondIconX = targetRegion.x + AllIcons.Actions.GC.iconWidth + gap
        icon.paintIcon(inlay.editor.component, g, secondIconX, y)
    }

    fun handleInternalClick(inlay: Inlay<*>, clickX: Int, startX: Int) {
        val deleteEnd = startX + AllIcons.Actions.GC.iconWidth + (gap / 2)

        if (clickX <= deleteEnd) {
            project.service<AudioPlayerService>().stopAndReset()
            val storageService = project.service<AudioStorageService>()
            storageService.deleteAudioFile(audioPath)
            storageService.removeCommentEntry(audioPath)
            inlay.dispose()
        } else {
            isPlaying = !isPlaying
            inlay.repaint()

            project.service<AudioPlayerService>().playOrPause(audioPath) {
                isPlaying = false
                inlay.repaint()
            }
        }
    }

}
