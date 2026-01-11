package shogun.sun.voice_comments.ui

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import shogun.sun.voice_comments.services.comment.VoiceCommentService
import shogun.sun.voice_comments.services.recording.AudioRecordingService
import shogun.sun.voice_comments.services.storage.AudioStorageService
import shogun.sun.voice_comments.services.timer.RecordingTimerService
import java.awt.Dimension
import javax.swing.Action
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import java.io.File

class VoiceRecordDialog(
    private val lineNumber: Int,
    private val editor: Editor
) : DialogWrapper(false) {

    private val projectInstance: Project = editor.project!!

    private val timeLabel = JLabel("00:00:00")
    private val recordButton = JButton("Start Record")
    private val insertCommentButton = JButton("Insert comment")

    private val timerService = RecordingTimerService { formattedTime -> timeLabel.text = formattedTime }

    init {
        title = "Record Voice Comment (line $lineNumber)"
        isModal = false
        setUndecorated(true)
        init()
    }

    override fun getInitialSize(): Dimension = Dimension(500, 500)

    override fun createCenterPanel(): JComponent {
        val panel = JPanel()
        panel.layout = BoxLayout(panel, BoxLayout.Y_AXIS)

        timeLabel.alignmentX = JLabel.CENTER_ALIGNMENT
        timeLabel.font = timeLabel.font.deriveFont(18f)

        recordButton.alignmentX = JLabel.CENTER_ALIGNMENT
        recordButton.addActionListener {
            onRecordButtonClick()
        }

        insertCommentButton.alignmentX = JLabel.CENTER_ALIGNMENT
        insertCommentButton.addActionListener {
            onInsertCommentClick()
        }

        panel.add(Box.createVerticalStrut(10))
        panel.add(timeLabel)
        panel.add(Box.createVerticalStrut(20))
        panel.add(recordButton)
        panel.add(Box.createVerticalStrut(10))
        panel.add(insertCommentButton)

        return panel
    }

    override fun createActions(): Array<Action> = emptyArray()

    private var blinkingTimer: javax.swing.Timer? = null
    private var bright = true

    private val recordingService = projectInstance.getService(AudioRecordingService::class.java)
    private var lastRecordedFile: File? = null

    private fun onRecordButtonClick() {
        val window = this.peer.window
        val rootPanel = contentPanel
        if(timerService.isRunning()) {
            timerService.stop()

            lastRecordedFile = recordingService.stopRecording()

            blinkingTimer?.stop()
            blinkingTimer = null
            recordButton.text = "Start Record"

            rootPanel.preferredSize = Dimension(500, 500)
            window.opacity = 1.0f
            window.pack()
            window.setLocationRelativeTo(null)

            if(lastRecordedFile != null) {
                insertCommentButton.isEnabled = true
            }
        } else {
            recordingService.startRecording()
            timerService.start()

            recordButton.text = "<html><span style='color:red;'>●</span></html>"

            bright = true
            blinkingTimer = javax.swing.Timer(500) {
                val color = if (bright) "#FF0000" else "#FF8080"
                recordButton.text = "<html><span style='color:$color;'>●</span></html>"
                bright = !bright
            }
            blinkingTimer?.start()

            window.opacity = 0.8f

            rootPanel.preferredSize = Dimension(200, 100)
            window.pack()

            val screen = window.graphicsConfiguration.bounds
            val x = screen.x + screen.width - window.width - 10
            val y = screen.y + 10
            window.setLocation(x, y)
        }
    }

    private fun onInsertCommentClick() {
        val fileToSave = lastRecordedFile ?: return

        val storageService = projectInstance.getService(AudioStorageService::class.java)
        val commentService = projectInstance.getService(VoiceCommentService::class.java)

        val finalAudioPath = storageService.saveRecordedFile(fileToSave, editor, lineNumber)
        commentService.insertComment(editor, lineNumber, finalAudioPath)

        close(OK_EXIT_CODE)
    }
}