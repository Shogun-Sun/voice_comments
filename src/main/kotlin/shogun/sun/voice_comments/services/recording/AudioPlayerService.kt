package shogun.sun.voice_comments.services.recording

import com.intellij.openapi.components.Service
import java.io.File
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip
import javax.sound.sampled.LineEvent
import javax.swing.SwingUtilities

@Service(Service.Level.PROJECT)
class AudioPlayerService {
    private var clip: Clip? = null
    private var currentPath: String? = null
    private var pausePosition: Long = 0

    fun playOrPause(path: String, onFinished: () -> Unit) {
        if (currentPath == path && clip != null) {
            if (clip!!.isRunning) {
                pausePosition = clip!!.microsecondPosition
                clip!!.stop()
            } else {
                clip!!.microsecondPosition = pausePosition
                clip!!.start()
            }
            return
        }

        stopAndReset()
        try {
            val file = File(path)
            if (!file.exists()) return

            val audioStream = AudioSystem.getAudioInputStream(file)
            clip = AudioSystem.getClip()
            clip?.open(audioStream)
            currentPath = path

            clip?.addLineListener { event ->
                if (event.type == LineEvent.Type.STOP) {
                    if (clip != null && clip!!.microsecondPosition >= clip!!.microsecondLength) {
                        SwingUtilities.invokeLater {
                            stopAndReset()
                            onFinished()
                        }
                    }
                }
            }
            clip?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopAndReset() {
        clip?.stop()
        clip?.close()
        clip = null
        currentPath = null
        pausePosition = 0
    }
}
