package com.example.tabletenniscalendar.data

/**
 * A table-tennis club available in the local club catalogue.
 */
data class Club(
    val name: String,
    val ffttNumber: String,
    val departmentCode: String
)

/**
 * Local club catalogue. The Hauts-de-Seine entries were collected from a public
 * Smartping response on 24 December 2026 and should be refreshed when an
 * official FFTT API agreement is available.
 */
object ClubCatalog {
    private val hautsDeSeineClubs = listOf(
        Club("ACsIOM", "08921519", "92"),
        Club("ANTONY SP TENNIS DE TABLE", "08920031", "92"),
        Club("ASNIERES TT", "08920646", "92"),
        Club("ASSOC. SPORTIVE FONTENAISIENNE", "08920140", "92"),
        Club("BOIS COLOMBES SPORTS", "08920075", "92"),
        Club("BOULOGNE BILLANCOURT AC", "08920049", "92"),
        Club("BOURG LA REINE AS", "08920389", "92"),
        Club("CHATENAY MALABRY T T ASV", "08920063", "92"),
        Club("CLAMART CSM", "08920111", "92"),
        Club("CLICHY SUR SEINE CS", "08920066", "92"),
        Club("CNRS BELLEVUE SPORTS", "08920076", "92"),
        Club("COLOMBES ES", "08920137", "92"),
        Club("COM BAGNEUX", "08920294", "92"),
        Club("COURBEVOIE SPORT TENNIS DE TABLE", "08920025", "92"),
        Club("DASSAULT SPORTS", "08921522", "92"),
        Club("ENTENTE SPORTIVE RENAULT GROUP", "08921344", "92"),
        Club("FORTUNEO CMA", "08921526", "92"),
        Club("GENNEVILLIERS CSM", "08921393", "92"),
        Club("INSEE PARIS CLUB", "08921524", "92"),
        Club("ISSY-LES-MOULINEAUX", "08921190", "92"),
        Club("LA GARENNE COLOMBES AE", "08920126", "92"),
        Club("LES VOLTIGEURS DE BILLANCOURT", "08920505", "92"),
        Club("LEVALLOIS SPORTING CLUB TT", "08921458", "92"),
        Club("MEUDON AS", "08920067", "92"),
        Club("NANTERRE ES", "08920234", "92"),
        Club("NEUILLY AS ST PIERRE", "08920312", "92"),
        Club("PLESSIS ROBINSON TT", "08920503", "92"),
        Club("PUTEAUX TT CSM", "08921256", "92"),
        Club("RUEIL ATHLETIC CLUB TT", "08920309", "92"),
        Club("SCEAUX T.T.", "08921164", "92"),
        Club("SM MONTROUGE", "08921182", "92"),
        Club("STADE DE VANVES", "08921316", "92"),
        Club("SUEZ", "08921322", "92"),
        Club("SURESNES ASTT", "08921244", "92"),
        Club("TennisTable Municipal Chatillon", "08920151", "92"),
        Club("USM MALAKOFF", "08920018", "92"),
        Club("VILLENEUVE LA GARENNE", "08921099", "92")
    )

    fun clubsForDepartment(departmentCode: String): List<Club> =
        when (departmentCode) {
            "92" -> hautsDeSeineClubs
            else -> emptyList()
        }
}
