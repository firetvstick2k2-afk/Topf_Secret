package de.topfsecret.app.data

/**
 * Split common bakery quantity notation for storage, without converting units
 * or losing the original text. Unrecognized lines are stored in full as names.
 */
internal object BakingIngredientLine {
    data class Parts(val amount: String, val name: String)
    private val number = """(?:\d+(?:[.,]\d+)?(?:\s+\d+\s*/\s*\d+|\s*[¼½¾⅓⅔⅛⅜⅝⅞])?|\d+\s*/\s*\d+|[¼½¾⅓⅔⅛⅜⅝⅞])"""
    private val quantity = """(?:(?:ca\.?|circa|etwa)\s+)?$number(?:\s*(?:[-–—]|bis)\s*$number)?"""
    private val unit = """(?:Kilogramm|Gramm|Milligramm|Milliliter|Liter|Esslöffel|Teelöffel|Tasse(?:n)?|Stück|Stk\.?|Päckchen|Pckg\.?|Pck\.?|Packung(?:en)?|Prise(?:n)?|Becher|Dose(?:n)?|Bund|kg|mg|g|ml|cl|dl|l|EL|TL)"""
    private val withUnit = Regex("""^($quantity\s*$unit)\s+(.+)$""", RegexOption.IGNORE_CASE)
    private val withoutUnit = Regex("""^($quantity)\s+(.+)$""", RegexOption.IGNORE_CASE)

    fun parse(line: String): Parts {
        val raw = line.trim()
        val match = withUnit.matchEntire(raw) ?: withoutUnit.matchEntire(raw)
        return if (match != null) Parts(match.groupValues[1].trim(), match.groupValues[2].trim()) else Parts("", raw)
    }
}
