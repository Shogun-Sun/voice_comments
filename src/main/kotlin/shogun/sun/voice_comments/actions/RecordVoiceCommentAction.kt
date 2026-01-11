package shogun.sun.voice_comments.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.editor.Editor
import shogun.sun.voice_comments.ui.VoiceRecordDialog

class RecordVoiceCommentAction : AnAction("Record Voice Comment") {
    override fun actionPerformed(e: AnActionEvent) {
        val editor : Editor = e.getData(CommonDataKeys.EDITOR) ?: return

        val caretOffset = editor.caretModel.offset
        val document = editor.document
        val lineNumber = document.getLineNumber(caretOffset) + 1

        VoiceRecordDialog(lineNumber, editor).show()
    }
}