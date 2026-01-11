package shogun.sun.voice_comments.services.recording

import com.intellij.openapi.components.Service
import java.io.File
import javax.sound.sampled.*

@Service(Service.Level.PROJECT)
class AudioRecordingService {

    private var line: TargetDataLine? = null
    private var currentTempFile: File? = null
    private var isRecording = false

    private val format = AudioFormat(44100f, 16, 1, true, false)

    fun startRecording() {
        try {
            val info = DataLine.Info(TargetDataLine::class.java, format)
            if (!AudioSystem.isLineSupported(info)) {
                println("Error: line is not supported.")
                return
            }

            line = AudioSystem.getLine(info) as TargetDataLine
            line?.open(format)
            line?.start()

            isRecording = true
            currentTempFile = File.createTempFile("voice_comment_", ".wav")

            Thread {
                val stream = AudioInputStream(line)
                AudioSystem.write(stream, AudioFileFormat.Type.WAVE, currentTempFile)
            }.start()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopRecording(): File? {
        isRecording = false
        line?.stop()
        line?.close()
        return currentTempFile
    }

    fun isRecording() = isRecording
}
