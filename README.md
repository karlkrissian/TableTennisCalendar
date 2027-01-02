# Calendrier de tennis de table en France — TableTennisCalendar

**TableTennisCalendar** est une application Android de calendrier des compétitions de tennis de table (ping) en France. Consultez les dates de tournois et compétitions, trouvez les épreuves correspondant à votre catégorie et à votre département, puis ajoutez les rendez-vous qui vous intéressent à votre calendrier.

L’application couvre des compétitions internationales, nationales, régionales et départementales, ainsi que des tournois de clubs et des épreuves amicales. Les calendriers départementaux disponibles incluent notamment les Hauts-de-Seine et Paris. L’interface est proposée en français et en anglais.

## Fonctionnalités

- Calendrier mensuel des dates des compétitions sélectionnées.
- Catalogue pour parcourir les compétitions et choisir celles à suivre ou auxquelles participer.
- Filtres par niveau, type de compétition, catégorie d’âge, catégorie de joueur, pays et département.
- Détails des épreuves, liens vers les pages officielles et coefficient FFTT lorsqu’il est renseigné.
- Événements personnels avec heure, lieu, description, URL, rappels et ajout de matchs.
- Suggestions et favoris pour les noms et lieux d’événements.
- Notes de match avec scores par manche, résultat, photos et caractéristiques de la raquette adverse.
- Saisie compacte des joueurs en simple et en double, profils favoris réutilisables et recherche rapide sur le site FFTT.
- Résumé de saison et onglet dédié aux matchs enregistrés.
- Calendrier 2026-2027 des épreuves corporatives d’Île-de-France.
- Tournois 2027 figurant dans un export de la [liste FFTT](https://malicence.fftt.com/consultation/tournois) du 2 janvier 2027, et tournois franciliens annoncés par [tournois-ping.fr](https://www.tournois-ping.fr/region/ile-de-france).
- Préférences de club et accès au moteur de recherche officiel des clubs FFTT.

## Captures d’écran

| Calendrier | Compétitions |
| --- | --- |
| ![Calendrier](docs/screenshots/calendar.png) | ![Compétitions](docs/screenshots/competitions.png) |

| Résumé des matchs | Préférences |
| --- | --- |
| ![Résumé des matchs](docs/screenshots/matches.png) | ![Préférences](docs/screenshots/preferences.png) |

## À propos des données

Les calendriers sont actuellement intégrés à l’application et ne sont pas synchronisés en temps réel. Les références aux sources officielles, notamment la FFTT, les ligues ou comités départementaux et la [Commission Corporative d’Île-de-France](http://idf.corpo.free.fr/Calcomp.pdf), sont associées aux calendriers lorsqu’elles sont disponibles. Vérifiez les informations auprès de l’organisateur avant une compétition : les dates et détails peuvent changer.

Les tournois FFTT de l’export sont classés sous « Tournois de clubs », ou « Tournois d’Île-de-France » pour les fiches franciliennes déjà présentes. Les tournois de niveau national ou régional apparaissent également dans la catégorie correspondante, sans être dupliqués. L’export couvre la recherche du 2 janvier 2027 au 1er janvier 2028 ; il s’agit d’un instantané, pas d’une liste actualisée automatiquement. Les horaires non fournis restent à confirmer.

Certaines épreuves n’ont pas de date fiable : elles portent la mention « date inconnue » et n’apparaissent pas dans le calendrier. Les tournois sans aucune date connue sont masqués du catalogue. L’application n’est actuellement connectée à aucune API de la FFTT.

TableTennisCalendar est un projet indépendant et n’est pas une application officielle de la FFTT.

## English

**TableTennisCalendar** is an Android table tennis calendar app for finding competitions and tournaments in France. Browse events by month, filter by competition level, age category and department, and follow the dates that matter to you. The app also supports personal events, match scoring and notes, photos, reusable opponent profiles, season summaries and FFTT web lookups. The interface is available in French and English.

Competition schedules are currently bundled with the app rather than updated in real time. Check with the organizer for the latest event details.

Competitions without reliable dates are marked “date unknown” and do not appear on the calendar. Tournaments with no known dates are hidden from the catalog. The app is not currently connected to an FFTT API.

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

Debug package name: `com.example.tabletenniscalendar.debug`
