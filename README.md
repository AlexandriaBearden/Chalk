# Chalk

**Find a gym that fits your workout when you travel.** Chalk is a native Android portfolio app built with Kotlin, Jetpack Compose, Material 3 and Room.

A traveler with an hour before checkout might need a squat rack, a shower and a day pass under $25. Chalk puts the price, distance and reasons for each recommendation together so the traveler can compare options quickly.

## The Austin demo

The app uses five fictional gyms and illustrative, AI-generated interiors. All searches use the Austin dataset regardless of the destination entered. Prices, distances, ratings and availability are sample values. The embedded street map works offline. Directions open Google Maps for a named public landmark after confirmation.

| Welcome | Search | Results |
| --- | --- | --- |
| ![Chalk welcome screen](screenshots/chalk-landing.png) | ![Workout and amenity choices](screenshots/chalk-home.png) | ![Featured gym with match reasons](screenshots/chalk-gym-results.png) |

| Map | Gym details | Profile |
| --- | --- | --- |
| ![Filtered map pins](screenshots/chalk-map.png) | ![Gym details and landmark directions](screenshots/chalk-gym-details.png) | ![Training preferences](screenshots/chalk-profile.png) |

| Saved | Swipe left | Undo |
| --- | --- | --- |
| ![Saved gym card](screenshots/chalk-saved-gyms.png) | ![Trash button revealed](screenshots/chalk-swipe.png) | ![Undo a removal](screenshots/chalk-undo.png) |

These images are Android 15 test renders of the Compose UI using a 412 × 892 dp viewport.

## Try the demo

1. Tap **Get Started** and open **Profile**. Select Strength, Showers and a $25 day-pass limit.
2. Return to **Search**, enter Austin and tap **Find gyms**. Open Iron House Fitness to see the match details.
3. Save the gym. Go back and switch to **Map** to inspect the neighborhood. **Directions** previews the landmark before leaving Chalk.
4. Return to Search and open **Saved**. Swipe left on the card, tap the trash can and tap **Undo** to bring it back.

## How recommendations work

The budget and radius exclude gyms over either limit. Every selected must-have is required. A gym must offer at least one selected workout when the workout list is nonempty. The remaining gyms are sorted by number of matches, then by higher rating and shorter distance. Both the list and map use these results.

## Code guide

| Component | Responsibility |
| --- | --- |
| MainActivity.kt | Screen navigation, demo records and shared UI state |
| Gym.kt and TrainingProfile.kt | Ranking, limits and local preference storage |
| ChalkDatabase.kt and SavedGymDao.kt | Room database and reactive saved-gym queries |
| GymMap.kt and AustinArea.kt | Local map, neighborhood pins and directions links |
| ChalkComponents.kt and SwipeSavedGym.kt | Screen transitions, bookmark actions and undo |

Profile settings persist in SharedPreferences. Search edits apply to the current search. Saved gyms persist in Room and remain accessible when filters change.

## Run locally

Use Android Studio with Android SDK 36, JDK 17 or 21 and a device or emulator running Android 8.0 or later. Open the repository root, sync Gradle and run the app module. No account or Maps API key is required. The first build and Robolectric test run need internet access for dependencies.

On Windows, run the following from the repository root.

~~~powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
~~~

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Tests cover ranking, budget and radius limits, map destinations, profile persistence, swipe removal and undo.

## Map data and future work

The Austin basemap uses U.S. Census Bureau 2024 TIGER/Line data for Travis County, Texas ([roads](https://www2.census.gov/geo/tiger/TIGER2024/ROADS/tl_2024_48453_roads.zip) and [area water](https://www2.census.gov/geo/tiger/TIGER2024/AREAWATER/tl_2024_48453_areawater.zip)).

Future work includes live place search, verified gym amenities and day-pass availability, directions to verified business addresses, and optional ranking based on saved gyms.
