import kotlinx.serialization.Serializable

@Serializable
data class VoiceCommentEntry(
    val relativePath: String,
    val offset: Int,
    val audioFileName: String
)
