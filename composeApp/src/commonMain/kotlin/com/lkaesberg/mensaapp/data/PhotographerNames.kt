package com.lkaesberg.mensaapp.data

/**
 * Anonymous photographer names like "Hungriger Knödel". The server knows a
 * photographer only as a number made from their install's id
 * (photographer_seed in the photo_info / photo_leaderboard RPCs); this turns
 * it into a name in the reader's language. The lists line up word for word,
 * so the same photographer is "Hungry Dumpling" in English. All German nouns
 * are masculine, so the adjectives are in the matching form.
 *
 * Changing the lists or their order renames everybody: only append, and
 * always to both languages at once.
 */
object PhotographerNames {
    private val adjectivesDe = listOf(
        "Hungriger", "Flinker", "Knuspriger", "Mutiger", "Fröhlicher", "Neugieriger", "Gemütlicher", "Schlauer",
        "Wilder", "Leiser", "Eiliger", "Verschlafener", "Pfiffiger", "Würziger", "Goldener", "Lässiger",
        "Tapferer", "Heiterer", "Kecker", "Munterer", "Kühner", "Feiner", "Flauschiger", "Hellwacher",
        "Treuer", "Wackerer", "Sonniger", "Kleiner", "Großer", "Pünktlicher", "Gelassener", "Satter",
    )
    private val adjectivesEn = listOf(
        "Hungry", "Swift", "Crispy", "Brave", "Cheerful", "Curious", "Cozy", "Clever",
        "Wild", "Quiet", "Hasty", "Sleepy", "Nifty", "Spicy", "Golden", "Laid-back",
        "Valiant", "Jolly", "Cheeky", "Lively", "Bold", "Fancy", "Fluffy", "Wide-awake",
        "Loyal", "Plucky", "Sunny", "Little", "Big", "Punctual", "Calm", "Well-fed",
    )
    private val nounsDe = listOf(
        "Knödel", "Pfannkuchen", "Hamster", "Igel", "Dachs", "Fuchs", "Uhu", "Biber",
        "Waschbär", "Pinguin", "Löffel", "Feinschmecker", "Koch", "Kürbis", "Spargel", "Brokkoli",
        "Keks", "Pudding", "Krapfen", "Toast", "Muffin", "Apfel", "Pfeffer", "Kakao",
        "Espresso", "Burger", "Strudel", "Eintopf", "Tofu", "Lachs", "Spatz", "Otter",
    )
    private val nounsEn = listOf(
        "Dumpling", "Pancake", "Hamster", "Hedgehog", "Badger", "Fox", "Owl", "Beaver",
        "Raccoon", "Penguin", "Spoon", "Foodie", "Chef", "Pumpkin", "Asparagus", "Broccoli",
        "Cookie", "Pudding", "Doughnut", "Toast", "Muffin", "Apple", "Pepper", "Cocoa",
        "Espresso", "Burger", "Strudel", "Stew", "Tofu", "Salmon", "Sparrow", "Otter",
    )

    /** How many different names there are. */
    val count: Int get() = adjectivesDe.size * nounsDe.size

    /** The name for the photographer number [seed] from the server. */
    fun name(seed: Int, locale: Locale): String {
        val n = seed.toLong() and 0xFFFFFFFFL
        val adjective = (n % adjectivesDe.size).toInt()
        val noun = ((n / adjectivesDe.size) % nounsDe.size).toInt()
        return when (locale) {
            Locale.De -> "${adjectivesDe[adjective]} ${nounsDe[noun]}"
            Locale.En -> "${adjectivesEn[adjective]} ${nounsEn[noun]}"
        }
    }

    internal fun listsLineUp(): Boolean =
        adjectivesDe.size == adjectivesEn.size && nounsDe.size == nounsEn.size &&
            adjectivesDe.toSet().size == adjectivesDe.size && nounsDe.toSet().size == nounsDe.size
}
