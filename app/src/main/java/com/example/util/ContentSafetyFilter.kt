package com.example.util

data class ModerationResult(
    val isClean: Boolean,
    val message: String? = null
)

object ContentSafetyFilter {
    private val blockedWords = listOf(
        // Lying / accusation & Indonesian profanity / insults
        "bohong", "pembohong", "penipu", "hoax", "palsu", "munafik",
        "anjing", "anjir", "anjay", "bangsat", "babi", "tolol", "goblok", "goblog",
        "bodoh", "idiot", "monyet", "kunyuk", "kampret", "brengsek", "bajingan",
        "pecundang", "sampah", "banci", "bencong", "pelacur", "lonte", "sundal",
        "kontol", "memek", "ngentot", "jembut", "perek", "jancok", "jancuk",
        "dancok", "cuk", "asu", "bangke", "keparat", "bejat", "cacat", "burik",
        "jelek", "gembel", "miskin", "tololnya", "otakudang", "bego", "oon",
        "bacot", "bacod", "congor", "cocot", "culun", "cupu", "norak", "kampungan",
        "sialan", "laknat", "najis", "setan", "iblis",
        // SARA / hate / discrimination keywords
        "kafir", "pribumi", "nonpribumi", "cina", "chink", "negro", "nigger",
        "islamofobia", "kristenisasi", "sesat", "haramjadah", "rasis", "penista",
        "teroris", "murtad", "yahudi", "komunis", "pki",
        // English profanity / bullying
        "fuck", "fucking", "bitch", "shit", "asshole", "retard", "loser", "stupid",
        "dumbass", "kill yourself", "kys", "faggot", "slut", "whore"
    ).map { it.lowercase() }

    private fun normalize(raw: String): String {
        val sb = StringBuilder()
        var prevChar: Char? = null
        for (ch in raw.lowercase()) {
            val mapped = when (ch) {
                '0' -> 'o'
                '1', '!' -> 'i'
                '3' -> 'e'
                '4', '@' -> 'a'
                '5', '$' -> 's'
                '7' -> 't'
                '8' -> 'b'
                else -> ch
            }
            if (mapped.isLetter() || mapped == ' ') {
                if (mapped != prevChar || mapped == ' ') {
                    sb.append(mapped)
                    prevChar = mapped
                }
            }
        }
        return sb.toString().trim()
    }

    fun checkText(text: String): ModerationResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return ModerationResult(isClean = false, message = "Teksnya jangan kosong ya.")
        }
        val lower = trimmed.lowercase()
        val normalized = normalize(trimmed)
        val normalizedNoSpaces = normalized.replace(" ", "")

        val tokens = normalized.split(Regex("\\s+")).filter { it.isNotBlank() }

        val matched = blockedWords.firstOrNull { bad ->
            lower.contains(bad) ||
                tokens.any { token -> token == bad || (bad.length >= 5 && token.contains(bad)) } ||
                (bad.length >= 5 && normalizedNoSpaces.contains(bad))
        }

        return if (matched != null) {
            ModerationResult(
                isClean = false,
                message = "Ups, pesanmu terdeteksi ada kata bohong, ejekan, atau unsur SARA nih. Yuk, saling semangati pakai kata-kata yang baik ya!"
            )
        } else {
            ModerationResult(isClean = true)
        }
    }
}
