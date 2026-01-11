package shogun.sun.voice_comments.services.timer

import javax.swing.Timer

class RecordingTimerService(
    private val onTick: (formattedTime: String) -> Unit
) {

    private var seconds = 0

    private val timer = Timer(1000) {
        seconds++
        onTick(TimeFormatter.format(seconds))
    }

    fun start() {
        timer.start()
    }

    fun stop() {
        timer.stop()
    }

    fun reset() {
        stop()
        seconds = 0
        onTick(TimeFormatter.format(seconds))
    }

    fun isRunning(): Boolean = timer.isRunning
}
