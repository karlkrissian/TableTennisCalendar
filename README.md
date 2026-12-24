# TableTennisCalendar

TableTennisCalendar is an Android application for planning table-tennis competitions.

## Features

- Calendar of selected competitions with monthly navigation.
- Filters for international, national, regional, departmental and friendly events.
- Age-category filtering, including all-age competitions for eligible veterans.
- Department-specific calendars, including Hauts-de-Seine and Paris schedules.
- Optional Championnat de Paris selection for clubs in Île-de-France.
- Individual competition selection from the catalog.
- FFTT coefficient display when an official value is available.
- Club name preference with a link to the official FFTT club finder.
- French and English interface support.

## Development

The project uses Kotlin, Jetpack Compose and Material 3.

Build the debug APK:

```powershell
.\gradlew.bat app:assembleDebug
```

Run unit tests:

```powershell
.\gradlew.bat app:testDebugUnitTest
```

The application package is `com.example.tabletenniscalendar`. The user-facing application name is
`TableTennisCalendar`.

## Data sources

Competition schedules are currently maintained as static data in the app. Official source links
are kept alongside the relevant schedule definitions, including the FFTT and departmental league
documents.
