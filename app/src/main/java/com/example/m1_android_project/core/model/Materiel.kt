package com.example.m1_android_project.core.model

/** Appareils indispensables, ceux proposés en alternative ne comptent pas */
fun lireMateriel(etapes: List<String>): Set<Equipement> {
    val requis = mutableSetOf<Equipement>()
    for (phrase in etapes.flatMap { it.split(finDePhrase) }) {
        for ((equipement, motif) in motifs) {
            if (equipement !in requis && motif.findAll(phrase).any { !facultatif(phrase, it, motif) }) requis += equipement
        }
        // « over medium heat » vaut aussi pour un barbecue ou un four
        if (motifs.values.none { it.containsMatchIn(phrase) } && chaleur.findAll(phrase).any { !facultatif(phrase, it, chaleur) }) {
            requis += Equipement.Plaques
        }
    }
    return requis
}

// « wok or frying pan » demande des plaques dans les deux cas, « microwave or a pan » ni l'un ni l'autre
private fun facultatif(phrase: String, trouve: MatchResult, motif: Regex): Boolean {
    val avant = phrase.substring(0, trouve.range.first)
    if (conditionnel.containsMatchIn(avant) || siEnvie.containsMatchIn(phrase.substring(trouve.range.last + 1))) return true
    ouAvant.find(avant)?.let { ou -> return !motif.containsMatchIn(avant.substring(maxOf(0, ou.range.first - 40), ou.range.first)) }
    ouApres.find(phrase.substring(trouve.range.last + 1))?.let { ou -> return !motif.containsMatchIn(ou.groupValues[1]) }
    return false
}

private fun motif(texte: String) = Regex("(?:$texte)", RegexOption.IGNORE_CASE)

private val finDePhrase = Regex("(?<=[.;!?])\\s+")

private val conditionnel = Regex(
    "\\b(?:alternatively|another method|instead|optional(?:ly)?|also|could|you can|if (?:you|using|preferred|desired))\\b",
    RegexOption.IGNORE_CASE,
)
private val siEnvie = Regex("\\bif\\s+(?:you\\s+(?:prefer|like|want|wish)|preferred|desired)\\b", RegexOption.IGNORE_CASE)
// « or until golden », « or so » ne proposent pas d'autre appareil
private const val OU = "\\bor\\b(?!\\s+(?:until|so|more|less|longer|overnight|two|three|as)\\b)"
private val ouAvant = Regex("$OU\\s+(?:(?!and\\b|then\\b)[\\w-]+\\s+){0,6}$", RegexOption.IGNORE_CASE)
private val ouApres = Regex("^[\\s,]*(?:[\\w-]+[\\s,]+){0,3}?$OU(.{0,40})", RegexOption.IGNORE_CASE)

private val chaleur = motif("\\b(?:low|medium|high|moderate)(?:-\\w+)?\\s+heat\\b")

private val motifs = mapOf(
    // « grill » seul est le gril du four en anglais britannique
    Equipement.Four to motif(
        "\\b(?:ovens?|oven-?proof|gas(?:\\s+mark)?\\s*\\d|broil\\w*|springform|ramekins?)\\b" +
            "|\\d+\\s*°?\\s*c\\s+fan\\b" +
            "|\\bbak(?:e|es|ed|ing)\\b(?!\\s+(?:powder|soda|beans))" +
            "|\\b(?:baking|roasting)\\s+(?:tray|tin|dish|sheet|pan)s?\\b|\\b(?:loaf|cake|muffin|pie|tart)\\s+tins?\\b" +
            "|\\bunder\\s+(?:the|a|a\\s+hot|a\\s+preheated)\\s+grill\\b|\\bgrill\\s+(?:to|on)\\s+(?:high|medium|hot|very\\s+hot|max)\\b" +
            "|\\b(?:pre-?heat|heat|turn\\s+on)\\s+(?:the\\s+|your\\s+)?grill\\b(?!\\s+(?:pan|plate))",
    ),
    // « pan » américain désigne aussi un moule : pie pan, 23cm pan
    Equipement.Plaques to motif(
        "\\b(?:saucepans?|frying\\s+pans?|skillets?|woks?|griddle\\w*|hob|stove\\w*|burners?|simmer\\w*|saut[ée]\\w*|boils?)\\b" +
            "|(?<!baking |roasting |cake |loaf |sheet |tart |pie |springform |muffin |bundt |grill |griddle |inch |cm )\\bpans?\\b" +
            "|\\bpots?\\b(?!\\s+(?:roast|of))" +
            "|\\bbring\\s+(?:[\\w-]+\\s+){0,6}?to\\s+(?:the\\s+|a\\s+)?boil\\b" +
            "|\\b(?:(?:stir|deep|shallow|pan)-?\\s?)?fr(?:y|ying)\\b",
    ),
    Equipement.MicroOndes to motif("\\bmicrowav\\w*"),
    Equipement.AirFryer to motif("\\bair[- ]?fr(?:y|i)\\w*"),
    // « stir until well blended » se fait à la main, « tomato purée » est un ingrédient
    Equipement.Mixeur to motif(
        "\\b(?:blenders?|food[- ]?processors?|processor|liquidi[sz]\\w*|blitz\\w*|whizz?(?:ed|ing|es)?)\\b" +
            "|\\bblend(?:\\s+[\\w-]+){0,5}\\s+(?:until|to\\s+a)\\s+(?:smooth|paste|pur[ée]e|fine)" +
            "|(?:^|[.,;]\\s*|\\b(?:then|and)\\s+)pur[ée]e\\b",
    ),
    // Le Grill de l'app est le barbecue ou la plancha
    Equipement.Grill to motif(
        "\\b(?:barbecu\\w*|barbequ\\w*|bbq)\\b(?!\\s+(?:sauce|pork|chicken|beef|ribs|seasoning|rub))" +
            "|\\b(?:charcoal|coals|plancha|campfire)\\b|\\b(?:outdoor|gas)\\s+grill\\b|\\bgrill\\s+(?:grates?|plate)\\b|\\bopen\\s+fire\\b" +
            "|(?<!turn )\\b(?:on|onto|over)\\s+(?:the\\s+|a\\s+)?(?:hot\\s+)?grill\\b(?!\\s*(?:pan|rack|tray))",
    ),
)
