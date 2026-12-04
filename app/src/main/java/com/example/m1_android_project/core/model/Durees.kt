package com.example.m1_android_project.core.model

import kotlin.math.roundToInt

/** Durée lue dans une étape, sa position servira au minuteur du mode cuisine */
data class Duree(
    val debut: Int,
    val fin: Int,
    val secondes: IntRange,
    val repos: Boolean,
    val parFace: Boolean = false,
    val nuit: Boolean = false,
)

/** Temps écrits dans les étapes, null quand elles n'en disent rien */
data class Temps(val preparationMinutes: Int?, val reposMinutes: Int?, val uneNuit: Boolean) {
    val connu: Boolean get() = preparationMinutes != null || reposMinutes != null || uneNuit
}

/** Borne haute des fourchettes, une durée « par face » compte deux fois */
fun lireTemps(etapes: List<String>): Temps {
    val durees = etapes.flatMap(::lireDurees)
    val actives = durees.filterNot { it.repos }
    val repos = durees.filter { it.repos && !it.nuit }
    return Temps(
        preparationMinutes = actives.ifEmpty { null }?.sumOf { it.secondes.last * if (it.parFace) 2 else 1 }?.enMinutes(),
        reposMinutes = repos.ifEmpty { null }?.sumOf { it.secondes.last }?.enMinutes(),
        uneNuit = durees.any { it.nuit },
    )
}

/** Seules les durées à attendre : ni conservation, ni repère, ni méthode alternative */
fun lireDurees(etape: String): List<Duree> = duree.findAll(etape).mapNotNull { classer(etape, it) }.toList()

private fun classer(etape: String, trouve: MatchResult): Duree? {
    val texte = trouve.value.lowercase()
    val debutPhrase = etape.lastIndexOfAny(charArrayOf('.', ';', '!', '?', '('), trouve.range.first - 1) + 1
    val avant = etape.substring(debutPhrase, trouve.range.first)
    val suite = etape.substring(trouve.range.last + 1)
    val apres = suite.substring(0, suite.indexOfAny(charArrayOf('.', ';', '!', '?', ')')).takeIf { it >= 0 } ?: suite.length)
    val enJours = jours.containsMatchIn(texte)
    val nuit = texte == "overnight"

    if (texte == "a second") return null
    if (repereAvant.containsMatchIn(avant) || repereApres.containsMatchIn(apres)) return null
    // « 5 minutes before serving » est un repère, « stand for 5 minutes before serving » une durée
    if (relatif.containsMatchIn(apres) && !pendant.containsMatchIn(avant)) return null
    if (alternativeAvant.containsMatchIn(avant) || siEnvie.containsMatchIn(apres)) return null
    // « 1 hr 30 mins… this can take up to 3 hrs » prolonge la même cuisson
    val jusqua = jusquA.find(avant)
    if (jusqua != null && duree.containsMatchIn(avant.substring(0, jusqua.range.first))) return null
    // « Cook for 10 mins, or barbecue for 20 mins » : la seconde est une autre méthode
    val ou = ouAvant.find(avant)
    if (ou != null && duree.containsMatchIn(avant.substring(0, ou.range.first))) return null
    if (enJours && conservation.containsMatchIn(avant + texte + apres)) return null

    // Le dernier verbe avant la durée décide, une virgule proche ne coupe pas « simmer until tender, about 20 min »
    val proposition = avant.substring(avant.lastIndexOf(',', avant.length - 25) + 1)
    val cuisson = verbesCuisson.findAll(proposition).lastOrNull()?.range?.last ?: -1
    val attente = verbesRepos.findAll(proposition).lastOrNull()?.range?.last ?: -1
    val repos = nuit || attente > cuisson || (attente < 0 && cuisson < 0 && verbesRepos.containsMatchIn(apres.take(25)))
    // Des jours de cuisson sont l'âge d'un ingrédient, pas une durée
    if (enJours && !repos) return null

    return Duree(
        debut = trouve.range.first,
        fin = trouve.range.last + 1,
        secondes = if (nuit) NUIT else secondes(texte),
        repos = repos,
        parFace = parFace.containsMatchIn(apres),
        nuit = nuit,
    )
}

private fun secondes(texte: String): IntRange {
    val cotes = texte.split(separateur, limit = 2).map { cote ->
        morceau.findAll(cote).map { valeur(it.groupValues[1]) to it.groupValues[2] }.toList()
    }
    // « 5-10 minutes » : le premier nombre prend l'unité du second
    val uniteCommune = cotes.last().last().second
    fun total(morceaux: List<Pair<ClosedFloatingPointRange<Double>, String>>, haut: Boolean) = morceaux.sumOf { (nombre, unite) ->
        (if (haut) nombre.endInclusive else nombre.start) * enSecondes(unite.ifEmpty { uniteCommune })
    }.roundToInt()
    val bas = total(cotes.first(), haut = false)
    return bas..maxOf(bas, total(cotes.last(), haut = true))
}

private fun valeur(nombre: String): ClosedFloatingPointRange<Double> {
    val demi = if (etDemi.containsMatchIn(nombre)) 0.5 else 0.0
    val base = nombre.replace(etDemi, "").trim()
    nombresEnMots[base]?.let { return it.start + demi..it.endInclusive + demi }
    // « 1 1/2 » : l'entier puis la fraction, « 1/2 » seul n'a pas d'entier
    val fraction = fractionFinale.find(base)
    val entier = if (fraction != null) base.substring(0, fraction.range.first) else base
    var total = entierEnTete.find(entier.trim())?.value?.replace(',', '.')?.toDouble() ?: 0.0
    total += fractions.entries.sumOf { (signe, part) -> if (signe in base) part else 0.0 }
    fraction?.let { total += it.groupValues[1].toDouble() / it.groupValues[2].toDouble() }
    return total + demi..total + demi
}

private fun enSecondes(unite: String): Int = when (unite.first()) {
    's' -> 1
    'm' -> 60
    'h' -> 3_600
    'd' -> 86_400
    else -> 604_800
}

private fun Int.enMinutes() = (this + 59) / 60

private val NUIT = 8 * 3_600..12 * 3_600

private val nombresEnMots = mapOf(
    "a couple of" to 2.0..2.0, "couple of" to 2.0..2.0, "half an" to 0.5..0.5, "half a" to 0.5..0.5,
    "a few" to 2.0..5.0, "few" to 2.0..5.0, "several" to 3.0..6.0,
    "another" to 1.0..1.0, "a further" to 1.0..1.0, "an additional" to 1.0..1.0, "an extra" to 1.0..1.0,
    "a" to 1.0..1.0, "an" to 1.0..1.0, "one" to 1.0..1.0, "two" to 2.0..2.0, "three" to 3.0..3.0, "four" to 4.0..4.0,
    "five" to 5.0..5.0, "six" to 6.0..6.0, "seven" to 7.0..7.0, "eight" to 8.0..8.0, "nine" to 9.0..9.0,
    "ten" to 10.0..10.0, "eleven" to 11.0..11.0, "twelve" to 12.0..12.0, "fifteen" to 15.0..15.0,
    "twenty" to 20.0..20.0, "thirty" to 30.0..30.0, "forty" to 40.0..40.0, "forty-five" to 45.0..45.0,
    "sixty" to 60.0..60.0, "ninety" to 90.0..90.0,
)
private val fractions = mapOf("½" to 0.5, "¼" to 0.25, "¾" to 0.75)

// Les plus longs d'abord : « a couple of » avant « a »
private val mots = nombresEnMots.keys.sortedByDescending { it.length }.joinToString("|") { Regex.escape(it) }
private const val UNITE = "(?:seconds?|secs?|minutes?|mins?|hours?|hrs?|days?|weeks?)\\b"
private const val REMPLISSAGE = "(?:\\s+(?:more|additional|extra|or\\s+so))?"
private val NOMBRE = "(?:\\d+(?:[.,]\\d+)?(?:\\s*[½¼¾]|\\s+\\d\\s*[/⁄]\\s*\\d)?|[½¼¾]|\\d\\s*[/⁄]\\s*\\d|(?:$mots)\\b)(?:\\s+and\\s+a\\s+half)?"
private val SIMPLE = "$NOMBRE$REMPLISSAGE\\s*$UNITE(?:\\s*(?:and\\s+)?\\d+\\s*(?:minutes?|mins?)\\b)?"
private val FOURCHETTE = "$NOMBRE(?:\\s*$UNITE)?(?:\\s*[-–]\\s*|\\s+(?:to|or)\\s+)$SIMPLE"

private val duree = Regex("(?<![\\w.])(?:$FOURCHETTE|$SIMPLE)|\\bovernight\\b", RegexOption.IGNORE_CASE)
private val morceau = Regex("($NOMBRE)$REMPLISSAGE\\s*($UNITE)?", RegexOption.IGNORE_CASE)
private val separateur = Regex("\\s*[-–]\\s*(?=[\\d½¼¾])|\\s+(?:to|or)\\s+(?!so\\b)", RegexOption.IGNORE_CASE)
private val etDemi = Regex("\\s+and\\s+a\\s+half$", RegexOption.IGNORE_CASE)
private val fractionFinale = Regex("(\\d)\\s*[/⁄]\\s*(\\d)$")
private val entierEnTete = Regex("^\\d+(?:[.,]\\d+)?")
private val ouAvant = Regex("\\bor\\s+(?:(?!and\\b|then\\b)[\\w-]+\\s+){0,4}$", RegexOption.IGNORE_CASE)
private val jours = Regex("\\b(?:days?|weeks?)\\b")

private val repereAvant = Regex(
    "\\b(?:after|the first|the last|the final|halfway|every|each|within|in)\\s+(?:about\\s+|around\\s+)?$",
    RegexOption.IGNORE_CASE,
)
private val repereApres = Regex(
    "^\\s*(?:increments?|intervals?|ahead|left|remaining|in advance)\\b",
    RegexOption.IGNORE_CASE,
)
private val relatif = Regex("^\\s*(?:before|after|later)\\b", RegexOption.IGNORE_CASE)
private val pendant = Regex("\\bfor\\s+(?:about\\s+|around\\s+|at\\s+least\\s+|another\\s+)?$", RegexOption.IGNORE_CASE)
private val alternativeAvant = Regex(
    "\\b(?:alternatively|another method|you can|you could|if using|instead)\\b",
    RegexOption.IGNORE_CASE,
)
private val siEnvie = Regex("^[^,]*\\bif\\s+(?:you\\s+(?:prefer|like|want|wish)|preferred|desired)\\b", RegexOption.IGNORE_CASE)
private val jusquA = Regex("\\bup\\s+to\\s+$", RegexOption.IGNORE_CASE)
private val conservation = Regex(
    "\\b(?:keeps?|kept|stores?|stored|lasts?|up to|ahead|in advance|enjoy|eat(?:en)? within|best eaten)\\b",
    RegexOption.IGNORE_CASE,
)
private val parFace = Regex("^\\s*(?:on\\s+)?(?:per|each|a)\\s+side|^\\s*on\\s+(?:both|each)\\s+sides?", RegexOption.IGNORE_CASE)

private val verbesCuisson = Regex(
    "\\b(?:cook\\w*|bak(?:e|es|ed|ing)|roast\\w*|fr(?:y|ies|ied|ying)|stir-fr\\w*|saut[ée]\\w*|simmer\\w*|boil\\w*|grill\\w*" +
        "|broil\\w*|toast\\w*|steam\\w*|poach\\w*|brais\\w*|stew\\w*|heat\\w*|brown\\w*|sear\\w*|blanch\\w*|microwav\\w*" +
        "|reduc\\w*|stir\\w*|whisk\\w*|beat\\w*|knead\\w*|mix\\w*|blend\\w*|process\\w*|whizz\\w*|blitz\\w*|carameli[sz]\\w*" +
        "|smok\\w*|barbecue\\w*|melt\\w*|soften\\w*|wilt\\w*|thicken\\w*|tender|golden|translucent|fragrant|opaque|crisp\\w*" +
        "|bubbl\\w*|pressure)\\b",
    RegexOption.IGNORE_CASE,
)

// « chill » mais pas « chilli », « stand » mais pas « stand mixer »
private val verbesRepos = Regex(
    "\\b(?:rest(?:s|ed|ing)?|chill(?:s|ed|ing)?|fridge|refrigerat\\w*|marinat\\w*|soak\\w*|rise|rising|prove|proving|proof\\w*" +
        "|stand(?:s|ing)?(?!\\s+mixer)|sit|sits|sitting|cool\\w*|set|setting|leave|left|freez\\w*|infus\\w*|steep\\w*" +
        "|ferment\\w*|settle|room temperature)\\b",
    RegexOption.IGNORE_CASE,
)
