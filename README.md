# Note-App

A simple offline notes app for Android. Notes are stored locally in a Room database, so the app works without any network connection.

- **Package:** `uz.bakhrom.note`
- **Min SDK:** 24 (Android 7.0) · **Target SDK:** 34

## Screenshots

| Notes | Editor | Search | About | Dark theme |
| --- | --- | --- | --- | --- |
| ![Notes list](screenshots/notes.png) | ![Note editor](screenshots/editor.png) | ![Search](screenshots/search.png) | ![About screen](screenshots/about.png) | ![Dark theme](screenshots/notes-dark.png) |

## Features

**Notes list**
- Two-column staggered grid of cards with the title, the beginning of the text and the date of the last change
- Newest notes first, with a counter of all notes
- Every note gets one of six card colours that it keeps for life
- Search by title and text as you type, with a "Nothing found" state
- Empty state with a hint when there are no notes yet

**Editor**
- One screen for creating and editing a note: a title and multi-line text
- Changes are saved when you leave the screen — with Save, the back arrow or the system back gesture
- A note needs a title *or* text; a completely empty note is not saved
- Delete with a confirmation dialog
- The date and time of the last change is updated only when something was really changed

**Look**
- Material 3 with a custom warm palette
- Light and dark themes that follow the system setting

**About screen**
- App version, the author's Telegram and GitHub, and links to GITA Academy (Telegram, Instagram, YouTube)

## Tech stack

- Kotlin, View Binding, XML layouts
- Room (entity, DAO, database)
- Hilt for dependency injection
- RecyclerView with `ListAdapter` / `DiffUtil` and `StaggeredGridLayoutManager`
- Material Components (Material 3)

## Project structure

```
uz.bakhrom.note
├── app/                  Hilt application class
├── data/local/room/db/   NoteEntity, NoteDao, NoteDatabase
├── di/                   DbModule (database and DAO providers)
├── domain/repository/    Repository over the DAO
├── ui/adapter/           NoteAdapter
├── ui/screens/           MainActivity, NoteEditorActivity, InfoActivity
└── utils/                Constants
```

## Build and run

Requirements: Android Studio, JDK 17, Android SDK 34.

```bash
git clone https://github.com/bakhromDeveloper/Note-App.git
cd Note-App
./gradlew installDebug
```

## Known limitations

- The database is queried on the main thread (`allowMainThreadQueries`), which is fine for a small notebook but not for large data sets.
- No backup or sync: notes live only on the device.

## Author

Bakhrom Primqulov — [bakhromdeveloper.github.io](https://bakhromdeveloper.github.io)
