package com.example.m1_android_project.core.model

/** Les pays de TheMealDB (décembre 2026) par cuisine voisine, pour un dessert proche quand le pays n'en a pas */
enum class Region(vararg codes: String) {
    IlesBritanniques("GB", "IE"),
    EuropeDuNord("NO", "DK", "EE"),
    EuropeDeLOuest("FR", "BE", "NL", "AT", "AD"),
    Mediterranee("ES", "IT", "PT", "GR", "HR", "AL"),
    EuropeDeLEst("PL", "RU", "UA", "BG", "SK"),
    MoyenOrientEtMaghreb("TR", "SA", "SY", "AM", "AZ", "DZ", "TN", "MA", "EG"),
    Afrique("KE", "BW", "AO"),
    AsieDuSud("IN", "BD", "AF"),

    // Ni la Chine ni le Japon n'ont de dessert
    ExtremeOrient("CN", "JP", "VN", "TH", "KH", "LA", "MY", "PH"),
    AmeriqueDuNord("US", "CA"),
    Caraibes("JM", "DM", "KY", "BB", "AW", "AG", "BS", "CU"),
    AmeriqueLatine("MX", "CO", "VE", "BR", "AR", "CL", "UY", "CR"),
    Oceanie("AU"),
    ;

    val pays: Set<String> = codes.toSet()
}

fun regionDe(codePays: String?): Region? = Region.entries.firstOrNull { codePays in it.pays }
