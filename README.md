# Todo App

A small Android app for keeping track of todos. Add tasks, mark them complete, or swipe to delete them and use **Undo** if needed. To try the app with sample data, open **Add todo** and choose **More options → Download demo todos**.

The app uses Kotlin, Jetpack Compose, and Material 3 in a single app module. ViewModels manage screen state, and Room is the source of truth for the todo list. The repository uses Retrofit and OkHttp to import demo items from JSONPlaceholder into Room. Everyday todo actions work offline.

## Run the tests

Run the local unit and Robolectric Compose tests from the project root. These cover ViewModels, UI state, repository behavior, and individual screens and components.

```sh
./gradlew :app:testDebugUnitTest
```

Run the end-to-end UI tests on an unlocked phone or emulator. They exercise adding and managing a todo and importing demo todos with a fake network service.

```sh
./gradlew :app:connectedDebugAndroidTest
```
