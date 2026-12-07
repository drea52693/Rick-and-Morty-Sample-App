# Rick and Morty Character Directory

A Kotlin and Jetpack Compose Android sample for browsing the [Rick and Morty API](https://rickandmortyapi.com/). Open the app to see the cast, search by name, or combine status and species filters. Each character has a detail screen and an Android share action.

| Directory with the Alive filter applied | Rick Sanchez’s detail screen |
| --- | --- |
| <img src="docs/screenshots/directory.webp" width="300" alt="Character directory with the Alive status filter selected and matching character portraits"> | <img src="docs/screenshots/detail.webp" width="300" alt="Rick Sanchez’s portrait, species, status, and origin on the detail screen"> |

## Try the app

1. Open the project in Android Studio with JDK 17 and Android SDK 36.
2. Run the `app` configuration on a device or emulator with Android 8.0 (API 26) or later. The directory uses the public API and needs an internet connection.
3. Search for **Rick**, select **Alive**, and tap **Load more characters** at the end of the grid. Open a character, rotate the device, and use Back to return to the results.

To install a debug build from a terminal, run `./gradlew installDebug`. On Windows, use `gradlew.bat`.

## Implementation

- **Search and paging.** A ViewModel debounces typing, cancels obsolete requests, and asks Retrofit for one page at a time. A failed next page leaves the current cards visible and retries with the same filters.
- **UI state.** Compose collects `StateFlow` with lifecycle awareness. The adaptive grid uses stable character IDs. A saved state handle retains search criteria, and the navigation host saves the selected character so an open detail screen can be restored without a second request.
- **Data.** Retrofit decodes the API with Kotlin serialization. The repository maps the API’s no-match HTTP 404 to an empty page. Coil loads character portraits.

## Verification

```sh
./gradlew assembleDebug testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

The second command requires a running emulator or connected device. JVM tests cover request parameters, pagination, retry, and cancellation. Compose tests exercise the directory, search, filters, detail sharing controls, and saved-state restoration.

[MIT License](LICENSE)
