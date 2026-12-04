# SummarizeNotes

An Android Kotlin note-taking application with local persistence and built-in extractive text summarization.

## Features

- Create, edit, pin, and delete notes
- Recycle bin with restore and permanent-delete actions
- TextRank-style extractive summaries for note content
- Accessible summary mode and configurable summary text size
- Local Room database for notes and reading-session logs
- Material Design Android UI using fragments and view binding

## Requirements

- Android Studio
- Android SDK with API 35 installed
- JDK 11 or newer

Open the project in Android Studio and run the `app` configuration on an emulator or Android device.

## Project structure

- `app/src/main/java` — activities, fragments, Room entities/DAOs, repository, and summarizer
- `app/src/main/res` — layouts, themes, colors, and launcher resources
- `app/schemas` — exported Room database schemas

## Author

Redwan Ibney Hasan
