# Calendrier de tennis de table en France — TableTennisCalendar

**TableTennisCalendar** est une application Android de calendrier des compétitions de tennis de table (ping) en France. Consultez les dates de tournois et compétitions, trouvez les épreuves correspondant à votre catégorie et à votre département, puis ajoutez les rendez-vous qui vous intéressent à votre calendrier.

L’application couvre des compétitions internationales, nationales, régionales et départementales, ainsi que des tournois de clubs et des épreuves amicales. Les calendriers départementaux disponibles incluent notamment les Hauts-de-Seine et Paris. L’interface est proposée en français et en anglais.

## Fonctionnalités

- Calendrier mensuel des dates des compétitions sélectionnées.
- Catalogue pour parcourir les compétitions et choisir celles à suivre ou auxquelles participer.
- Filtres par niveau, type de compétition, catégorie d’âge, catégorie de joueur, pays et département.
- Détails des épreuves, liens vers les pages officielles et coefficient FFTT lorsqu’il est renseigné.
- Notes de match et liens personnels enregistrés pour chaque événement.
- Préférences de club et accès au moteur de recherche officiel des clubs FFTT.

## À propos des données

Les calendriers sont actuellement intégrés à l’application et ne sont pas synchronisés en temps réel. Les références aux sources officielles, notamment la FFTT et les ligues ou comités départementaux, sont associées aux calendriers lorsqu’elles sont disponibles. Vérifiez les informations auprès de l’organisateur avant une compétition : les dates et détails peuvent changer.

TableTennisCalendar est un projet indépendant et n’est pas une application officielle de la FFTT.

## English

**TableTennisCalendar** is an Android table tennis calendar app for finding competitions and tournaments in France. Browse events by month, filter by competition level, age category and department, and follow the dates that matter to you. The app includes international, national, regional and departmental events, with calendars for areas including Hauts-de-Seine and Paris. It also provides event details, official-source links where available, FFTT coefficients when listed, and personal match notes. The interface is available in French and English.

Competition schedules are currently bundled with the app rather than updated in real time. Check with the organizer for the latest event details.

## Développement / Development

Le projet utilise Kotlin, Jetpack Compose et Material 3. / Built with Kotlin, Jetpack Compose and Material 3.

Build the debug APK:

```sh
./gradlew assembleDebug
```

Run unit tests:

```sh
./gradlew testDebugUnitTest
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

Package name: `com.example.tabletenniscalendar`  
Application name: `TableTennisCalendar`
