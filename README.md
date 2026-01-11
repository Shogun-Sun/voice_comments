# Voice Comments for IntelliJ IDEA

Simple plugin that allows you to attach audio notes to specific lines of code. Stop writing long text comments—just record a short voice message to explain complex logic or leave a "note to self".

## Features

- **Contextual Audio:** Playback and delete controls are added directly to the end of the code line.
- **Project-Level Persistence:** Audio files are stored in the `.idea/voice_comments` folder.
- **Git Friendly:** Metadata is saved in a JSON map, so you can share your voice comments with teammates via Git.
- **Auto-Restore:** All comment icons are automatically restored when you reopen the project or the IDE.

## How to Use

1. **Record:** Right-click on any line of code and select **"Record Voice Comment"**.
2. **Control:** A semi-transparent recording window will appear. Record your message.
3. **Insert:** Click **"Insert Comment"** to add an interactive icon to the line.
4. **Play:** Click the **Play** (triangle) icon to listen. You can pause and resume playback.
5. **Delete:** Click the **Trash** icon to permanently remove the audio file and the comment from the project.

The plugin stores everything inside your project's `.idea` directory:
- `.idea/voice_comments/` — directory containing `.wav` files.
- `.idea/voice_comments/comments_map.json` — metadata mapping audio files to code files and offsets.