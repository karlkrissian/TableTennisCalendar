package com.example.tabletenniscalendar.data

private data class FfttTournament(
    val title: String,
    val club: String,
    val department: String,
    val location: String,
    val month: Int,
    val day: Int,
    val endDay: Int?,
    val approval: String
)

// Snapshot of the FFTT tournament search supplied on 2 January 2027.
internal fun buildFfttTournaments2027(countryCode: String): List<Competition> {
    val tournaments = listOf(
        FfttTournament("TOURNOI NATIONAL B SAINTE PAZANNE", "PAZENAISE T.T.", "44", "Les Fraiches, 44680 Sainte-Pazanne", 1, 2, 3, "2643/2026-B"),
        FfttTournament("Tournoi National Visual", "CESSON O.C.", "35", "1d boulevard de Dézerseul, 35510 Cesson-Sévigné", 1, 2, 3, "2644/2026-B"),
        FfttTournament("Tournoi regional de Montrond-les-Bains", "TT MONTROND LES BAINS", "42", "Gymnase François Magat, rue des Montagnes du Soir, 42210 Montrond-les-Bains", 1, 2, null, "2609/2026-R"),
        FfttTournament("Tournoi de l'ASTT Laigné", "LAIGNE ASTT", "53", "Salle des Sports, 53200 Laigné", 1, 3, null, "2619/2026-R"),
        FfttTournament("ASPTT REIMS TROPHEE GRIEDER", "REIMS ASPTT", "51", "Gymnase Géo André, avenue François Mauriac, 51100 Reims", 1, 3, null, "2686/2026-R"),
        FfttTournament("Tournoi national B du Chambéry TT 2027", "CHAMBERY TENNIS DE TABLE", "73", "Avenue Docteur Desfrancois, 73000 Chambéry", 1, 9, null, "2631/2026-B"),
        FfttTournament("LE MANS SARTHE TT - CREDIT MUTUEL", "LE MANS SARTHE TENNIS DE TABLE", "72", "Salle Micheline Ostermeyer, 51 rue Garnier Pagès, 72000 Le Mans", 1, 9, 10, "2613/2026-B"),
        FfttTournament("Tournoi National du Kochersberg 2027", "Avenir KOCHERSBERG TT", "67", "Rue Principale, 67370 Willgottheim", 1, 9, null, "2679/2026-B"),
        FfttTournament("3ème Tournoi National \"Ville de Castelsarrasin\"", "CERCLE ATHLETIQUE CASTELSARRASIN", "82", "10 rue Joseph Flamens, 82100 Castelsarrasin", 1, 9, 10, "2652/2026-B"),
        FfttTournament("16ème tournoi national de tennis de table de Dieppe", "DIEPPE UNIVERSITAIRE CLUB", "76", "Maison des sports, 20bis avenue Léon Gambetta, 76200 Dieppe", 1, 9, 10, "2645/2026-B"),
        FfttTournament("Tournoi national B de la Chapelaine Tennis de Table", "CHAPELAINE (LA)", "44", "Allée des Favrières, 44240 La Chapelle-sur-Erdre", 1, 9, null, "2646/2026-B"),
        FfttTournament("Open de Provence 2027", "PPC PERNOIS", "84", "Complexe Sportif Paul de Vivie, 391 avenue René Char, 84210 Pernes-les-Fontaines", 1, 9, 10, "2678/2026-B"),
        FfttTournament("Tournoi régional Janvier 2027 - La Ville aux Dames", "E.S. LA VILLE-AUX-DAMES TT", "37", "1 rue Colette, 37700 La Ville-aux-Dames", 1, 9, null, "2510/2025-R"),
        FfttTournament("Tournoi des rois", "Poitiers Stade Poitevin TT", "86", "Gymnase Aliénor d'Aquitaine, 41 rue Pierre de Coubertin, 86000 Poitiers", 1, 9, 10, "2649/2026-R"),
        FfttTournament("TOURNOI REGIONAL DU CJF TENNIS DE TABLE", "CERCLE JULES FERRY TT", "45", "105 rue des Fossés, 45400 Fleury-les-Aubrais", 1, 10, null, "2507/2025-R"),
        FfttTournament("3E TOURNOI NATIONAL TT BEAUVAIS", "BEAUVAIS TT", "60", "10 rue Louis Roger, 60000 Beauvais", 2, 13, 14, "2654/2026-B"),
        FfttTournament("MONQUI PONG CONTENDER 2027", "MONQUI PONG", "69", "6 chemin Saint Laurent, 69650 Quincieux", 2, 13, 14, "2639/2026-B"),
        FfttTournament("Tournoi régional d'Albi 2027", "ASPTT ALBI tennis de table", "81", "Gymnase de Caussels, 26 avenue de Saint-Juéry, 81000 Albi", 2, 13, null, "2678/2026-R"),
        FfttTournament("TOURNOI DEPARTEMENTAL DU TT CIRIERES", "TT CIRIERES", "79", "Rue du Soleil Levant, 79140 Cirières", 2, 19, null, "2677/2026-D"),
        FfttTournament("6ème tournoi national du club pongiste fourasin", "Fouras CP", "17", "Avenue du stade, 17450 Fouras", 2, 20, 21, "2661/2026-B"),
        FfttTournament("Open jeunes d'Yvetot", "CP YVETOT", "76", "Rue Rétimare, 76190 Yvetot", 2, 20, 21, "2659/2026-I"),
        FfttTournament("Tournoi National de Périgné", "Perigne TT", "79", "Rue Clément Pineau, 79500 Melle", 2, 20, null, "2681/2026-B"),
        FfttTournament("Tournoi National B Saint-Avertin 2027", "ST-AVERTIN SPORTS TT", "37", "Complexe Sportif Henri DEPIERRE, 31 rue Frédéric Joliot-Curie, 37550 Saint-Avertin", 2, 20, 21, "2673/2026-B"),
        FfttTournament("TOURNOI NATIONAL DE CLERMONT-FERRAND - Challenge Patrick Neyrat 2026", "STADE CLERMONTOIS", "63", "4 parc de l'Artière, 63122 Ceyrat", 2, 20, 21, "2660/2026-B"),
        FfttTournament("Tournoi US MIOS TT (33)", "U S MIOSSAISE PING PONG", "33", "Impasse des Colibris, 33380 Mios", 2, 20, null, "2663/2026-B"),
        FfttTournament("Tournoi national US Arnage Tennis de Table", "ARNAGE US", "72", "197 allée du Bord de Sarthe, 72230 Arnage", 2, 20, 21, "2676/2026-B"),
        FfttTournament("TOURNOI NATIONAL B DU FOS VILLENEUVE D'ASCQ TENNIS DE TABLE", "VILLENEUVE D'ASCQ FOS", "59", "Allée de la Frange, 59650 Villeneuve-d'Ascq", 2, 20, 21, "2674/2026-B"),
        FfttTournament("Tournoi national B de l'Entente Mortainaise", "MORTAINAISE ENT TT", "50", "Salle du Cosec, route de la Petite Chapelle, 50140 Mortain-Bocage", 2, 20, 21, "2675/2026-B"),
        FfttTournament("GECK'OPEN XIII 2027", "TT LES GECKOS", "74", "884 route des Granges, 32 rue du Collège, 74930 Reignier-Ésery", 2, 20, null, "2624/2026-R"),
        FfttTournament("Tournoi Régional Orvault Sport Tennis de Table 2027", "ORVAULT SPORT TENNIS DE TABLE", "44", "108 avenue Claude Antoine Peccot, 44700 Orvault", 2, 20, 21, "2632/2026-R"),
        FfttTournament("37ème Tournoi régional du TT Saint Romain de Jalionas", "ST ROMAIN DE JALIONAS", "38", "Gymnase, impasse Martelin, 38460 Saint-Romain-de-Jalionas", 2, 21, null, "2687/2026-R"),
        FfttTournament("TOURNOI NATIONAL B DE PONTIVY", "PONTIVY-ST THURIAU-MALGUENAC TT", "56", "Complexe sportif Kerantre, rue Jef le Penven, 56300 Pontivy", 2, 27, 28, "2665/2026-B"),
        FfttTournament("Tournoi national du Bouscat", "US BOUSCATAISE Tennis de Table", "33", "30 avenue Aristide Briand, 33110 Le Bouscat", 2, 27, 28, "2664/2026-B"),
        FfttTournament("TOURNOI DE TENNIS DE TABLE DE LA CAPELLE", "LA CAPELLE TT", "02", "Halle Michel Flandre, rue Edouard Mambour, 02260 La Capelle", 2, 27, null, "2669/2026-B"),
        FfttTournament("#4 Open de PERTUIS", "PERTUIS SUD LUBERON TT", "84", "457 avenue de Verdun, 84120 Pertuis", 2, 27, 28, "2682/2026-B"),
        FfttTournament("2éme Open du Grand Besançon", "TT ROCHE-BESANCON", "25", "3 avenue des Montboucons, 25000 Besançon", 2, 27, 28, "2683/2026-B"),
        FfttTournament("2e tournoi régional de Surgères", "Surgeres ACP", "17", "Gymnases n°1 et n°2, rue du Stade, 17700 Surgères", 2, 28, null, "2625/2026-R"),
        FfttTournament("Tournoi Régional", "RINXENT-HYDREQUENT TT", "62", "Rue Jules Guesde, 62720 Rinxent", 2, 28, null, "2672/2026-R"),
        FfttTournament("Tournoi ESLP du 20 Mars 2027", "ENTENTE PONGISTE SLP", "33", "Lieu dit Les Boutinards, 33910 Sablons", 3, 20, null, "2648/2026-R"),
        FfttTournament("3ème TOURNOI NATIONAL B DE NIORT TT", "Niort Tennis de Table", "79", "11bis rue Georges Clémenceau, 79000 Niort", 3, 21, 22, "2685/2026-B"),
        FfttTournament("18 ème Open international Grand Cognac", "Cognac UA", "16", "Complexe omnisport des Vauzelles, 19 rue des Vauzelles, 16100 Châteaubernard", 3, 27, 29, "2677/2026-I"),
        FfttTournament("Tournoi Régional du CTT DÉOLS", "CTT.DEOLS", "36", "Complexe Sportif Marcel Lemoine, avenue Paul Langevin, 36130 Déols", 4, 4, null, "2582/2026-R"),
        FfttTournament("Tournoi de Tennis de Table", "T.T. GERMINOIS", "18", "Rue Pierre Ferdonnet, 18390 Saint-Germain-du-Puy", 4, 24, null, "2670/2026-R"),
        FfttTournament("32éme Tournoi Ludovic Bayart", "TT PARCAY-MESLAY", "37", "27 rue de la Pinotière, 37210 Parçay-Meslay", 5, 15, 17, "2557/2026-R"),
        FfttTournament("TOURNOI REGIONAL ES ORMES TT", "ORMES EVEIL SPORTIF", "45", "Salle Seigneuret, chemin des Plantes, 45140 Ormes", 6, 6, null, "2595/2026-R")
    )

    return tournaments.map { tournament ->
        val id = "fftt_2027_${tournament.approval.replace('/', '_').replace('-', '_').lowercase()}"
        val level = when (tournament.approval.last()) {
            'B' -> LocalizedText("National B", "National B")
            'R' -> LocalizedText("Régional", "Regional")
            'D' -> LocalizedText("Départemental", "Departmental")
            'I' -> LocalizedText("International", "International")
            else -> error("Unknown FFTT tournament level: ${tournament.approval}")
        }
        Competition(
            id = id,
            sport = Sport.TABLE_TENNIS,
            type = CompetitionType.CLUB_NATIONAL,
            additionalTypes = when (tournament.approval.last()) {
                'B' -> setOf(CompetitionType.NATIONAL)
                'R' -> setOf(CompetitionType.REGIONAL)
                else -> emptySet()
            },
            countryCode = countryCode,
            departmentCode = tournament.department,
            leagueName = tournament.club,
            title = LocalizedText(tournament.title, tournament.title),
            format = LocalizedText("Tournoi", "Tournament"),
            level = level,
            description = LocalizedText(
                "Homologation FFTT : ${tournament.approval}. Vérifiez les informations auprès de l'organisateur.",
                "FFTT approval: ${tournament.approval}. Check the details with the organizer."
            ),
            isIndividual = true,
            sessions = listOf(
                CompetitionSession(
                    id = "${id}_main",
                    label = LocalizedText("Tournoi", "Tournament"),
                    date = CalendarDate(2027, tournament.month, tournament.day),
                    endDate = tournament.endDay?.let { CalendarDate(2027, tournament.month, it) },
                    startTime = "",
                    location = tournament.location
                )
            ),
            sourceUrl = "https://malicence.fftt.com/consultation/tournois"
        )
    }
}
