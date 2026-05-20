# 🎓 Campus Events Explorer

A clean, modern Android app for students to discover and bookmark campus hackathons and workshops. Built with Kotlin, Jetpack Compose, MVVM architecture, and Room.

---

## 📱 Screenshots (Feature Summary)

| Screen | Description |
|--------|-------------|
| **Home** | Event cards with search + dual filter chips |
| **Event Detail** | Full info + register button (opens browser) |
| **Bookmarks** | Saved events via Room DB, reactively updated |

---

## 🧱 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| Navigation | Jetpack Navigation Compose |
| Local DB | Room (bookmarks only) |
| DI | Hilt |
| Data Source | Local JSON (res/raw/events.json) |
| Async | Kotlin Coroutines + Flow |

---

## 📁 Project Structure

```
app/src/main/java/com/campusevents/explorer/
│
├── CampusEventsApp.kt          # @HiltAndroidApp Application class
├── MainActivity.kt             # Single Activity, edge-to-edge
│
├── model/
│   └── Event.kt                # Domain model + filter enums
│
├── data/
│   ├── AppModule.kt            # Hilt DI providers (DB, DAO, Gson)
│   ├── database/
│   │   ├── BookmarkEntity.kt   # Room entity + DAO
│   │   └── CampusEventsDatabase.kt
│   ├── datasource/
│   │   └── LocalEventDataSource.kt  # Reads + caches events.json
│   ├── repository/
│   │   └── EventRepository.kt  # Single data access point
│   └── notification/
│       ├── EventNotificationReceiver.kt
│       └── NotificationScheduler.kt
│
├── navigation/
│   ├── Screen.kt               # Sealed class route definitions
│   └── AppNavGraph.kt          # NavHost + bottom navigation bar
│
└── ui/
    ├── theme/
    │   └── Theme.kt            # Material3 colors + typography
    ├── components/
    │   └── EventComponents.kt  # EventCard, badges, chips, etc.
    ├── screens/
    │   ├── HomeScreen.kt       # Event list + search + filters
    │   ├── EventDetailScreen.kt
    │   └── BookmarksScreen.kt
    └── viewmodels/
        ├── HomeViewModel.kt
        ├── EventDetailViewModel.kt
        └── BookmarksViewModel.kt
```

---

## ✨ Features

### 1. Home Screen
- Card-based event list with title, college, date, category badge, mode badge
- **Search bar** filters by title or college name (real-time)
- **Category chips**: All / Hackathon / Workshop
- **Mode chips**: All / Online / Offline
- Bookmark toggle on each card

### 2. Event Detail Screen
- Full event info: title, organizer, date, time, location, description
- Prize pool card (if applicable)
- **Register Now** button opens the external registration URL via `Intent.ACTION_VIEW`
- Bookmark reminder card

### 3. Bookmarks
- Persisted via Room Database
- Reactive — updates automatically when bookmarks change in any screen
- Remove bookmark by tapping the icon

### 4. 🌟 Smart Feature: Upcoming Events First
Events are automatically sorted by date (ascending) so the next upcoming event always appears at the top. A subtle banner communicates this to users.

**Bonus**: When an event is bookmarked, a notification is scheduled for 9 AM the day before the event using `AlarmManager`.

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 35
- Kotlin 2.0+

### Steps

1. **Clone / open the project** in Android Studio

2. **Sync Gradle**
   ```
   File → Sync Project with Gradle Files
   ```

3. **Run on device or emulator** (API 26+)
   ```
   Run → Run 'app'
   ```

No API keys, no Firebase setup, no internet required — everything runs from the local JSON.

---

## 📄 Data Model

```kotlin
data class Event(
    val id: Int,
    val title: String,
    val college: String,
    val description: String,
    val date: String,           // "YYYY-MM-DD"
    val time: String,           // "09:00 AM"
    val location: String,
    val isOnline: Boolean,
    val category: String,       // "Hackathon" | "Workshop"
    val registrationLink: String,
    val organizer: String,
    val prize: String
)
```

### Adding More Events
Edit `app/src/main/res/raw/events.json` — follow the existing JSON structure. The app parses it automatically on first launch.

---

## 🗄️ Room Database

```
Table: bookmarks
─────────────────────────────────────────
eventId      INTEGER PRIMARY KEY
title        TEXT
college      TEXT
date         TEXT
category     TEXT
isOnline     INTEGER (0/1)
bookmarkedAt INTEGER (timestamp ms)
```

---

## 🔔 Notification Flow

1. User bookmarks an event
2. `NotificationScheduler.scheduleEventReminder()` calculates: `eventDate - 1 day @ 9 AM`
3. `AlarmManager.setAndAllowWhileIdle()` schedules the alarm
4. At trigger time, `EventNotificationReceiver` fires and calls `NotificationManager.notify()`
5. Tapping the notification opens the app (navigates to event)

---

## 🎨 UI Design Decisions

- **Material 3** with a deep indigo primary (`#4F46E5`) for an academic, focused feel
- **Category badges**: orange for hackathons, green for workshops (distinct at a glance)
- **Mode badges**: blue for online, amber for offline
- **Edge-to-edge** display with `enableEdgeToEdge()`
- **AnimatedContent** on bookmark icon toggle for smooth feedback
- Bottom navigation shows only on top-level screens (hidden on detail)

---

## 🧪 Architecture Notes

- **Single source of truth**: `EventRepository` is the only data access layer
- **Unidirectional data flow**: UI → ViewModel → Repository → DataSource/DB → Flow back to UI
- **StateFlow** for ViewModel state; `collectAsState()` in composables
- **combine()** in `HomeViewModel` merges three filter flows reactively
- **Room Flow** ensures bookmark changes propagate instantly across all screens

---

## 📦 Dependencies Summary

```toml
compose-bom = "2024.08.00"
navigation-compose = "2.7.7"
room = "2.6.1"
hilt = "2.51.1"
hilt-navigation-compose = "1.2.0"
gson = "2.10.1"
coil-compose = "2.6.0"
core-splashscreen = "1.0.1"
```

---

## 🔮 Future Enhancements (Not Implemented)

- Firebase Firestore as remote data source
- Deep link from notification directly to EventDetail
- Share event via Intent
- Calendar export (ICS file)
- Filter by date range
