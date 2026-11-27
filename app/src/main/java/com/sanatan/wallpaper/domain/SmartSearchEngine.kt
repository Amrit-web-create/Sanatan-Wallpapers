package com.sanatan.wallpaper.domain

import com.sanatan.wallpaper.data.model.Wallpaper

/** Typo tolerant search over title, category and tags (>= ~62% similarity). */
object SmartSearchEngine {
    private const val THRESHOLD = 0.62
    private val spaces = Regex("\\s+")

    fun normalize(s: String): String =
        s.lowercase().map { if (it.isLetterOrDigit()) it else ' ' }
            .joinToString("").trim().replace(spaces, " ")

    fun similarity(a: String, b: String): Double {
        if (a == b) return 1.0
        if (a.isEmpty() || b.isEmpty()) return 0.0
        return 1.0 - levenshtein(a, b).toDouble() / maxOf(a.length, b.length)
    }

    private fun levenshtein(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        var cur = IntArray(b.length + 1)
        for (i in 1..a.length) {
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(cur[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            val t = prev; prev = cur; cur = t
        }
        return prev[b.length]
    }

    private class Field(val text: String, val tokens: List<String>, val weight: Double)
    private class Entry(val w: Wallpaper, val fields: List<Field>)

    @Volatile private var indexedFor: List<Wallpaper>? = null
    @Volatile private var index: List<Entry> = emptyList()

    /** Normalising every title/tag on every keystroke is the slow part, so it is done once per catalog. */
    private fun indexOf(items: List<Wallpaper>): List<Entry> {
        if (indexedFor === items) return index
        val built = items.map { w ->
            val fields = ArrayList<Field>()
            val t0 = normalize(w.title)
            if (!(t0.length > 20 && !t0.contains(' '))) fields.add(Field(t0, t0.split(" "), 3.0))
            val c = normalize(w.category)
            fields.add(Field(c, c.split(" "), 2.0))
            for (t in w.tags) {
                val n = normalize(t)
                fields.add(Field(n, n.split(" "), 2.5))
            }
            Entry(w, fields.filter { it.text.isNotEmpty() })
        }
        index = built
        indexedFor = items
        return built
    }

    private fun tokenScore(q: String, cand: String): Double {
        if (cand == q) return 1.0
        if (q.length < 3) return if (cand.startsWith(q)) 0.7 else 0.0
        if (cand.length < 3) return 0.0
        if (cand.startsWith(q)) return 0.92
        if (cand.contains(q)) return 0.85
        // lengths too different to ever reach the similarity threshold: skip the expensive distance
        if (kotlin.math.abs(q.length - cand.length) > (1.0 - THRESHOLD) * maxOf(q.length, cand.length)) return 0.0
        val sim = similarity(q, cand)
        return if (sim >= THRESHOLD) sim * 0.9 else 0.0
    }

    fun search(query: String, items: List<Wallpaper>): List<Wallpaper> {
        val qFull = normalize(query)
        if (qFull.isEmpty()) return emptyList()
        val qTokens = qFull.split(" ")
        val need = maxOf(1, (qTokens.size + 1) / 2)
        val scored = ArrayList<Pair<Wallpaper, Double>>()

        for (e in indexOf(items)) {
            var total = 0.0
            var matched = 0
            for (q in qTokens) {
                var best = 0.0
                for (f in e.fields) {
                    for (t in f.tokens) {
                        val sc = tokenScore(q, t) * f.weight
                        if (sc > best) best = sc
                    }
                }
                if (best > 0) { matched++; total += best }
            }
            var phrase = 0.0
            if (qFull.length >= 3) {
                for (f in e.fields) {
                    val sc = similarity(qFull, f.text)
                    if (sc >= THRESHOLD) phrase = maxOf(phrase, sc * f.weight * qTokens.size)
                }
            }
            if (matched >= need || phrase > 0) scored.add(e.w to (total + phrase))
        }
        if (scored.isEmpty()) return related(qTokens, items)
        return scored.sortedByDescending { it.second }.map { it.first }
    }

    /** Loose pass so even odd spellings / 1-2 letter words still show related wallpapers. */
    private fun related(qTokens: List<String>, items: List<Wallpaper>): List<Wallpaper> {
        val scored = ArrayList<Pair<Wallpaper, Double>>()
        for (e in indexOf(items)) {
            var total = 0.0
            for (q in qTokens) {
                var best = 0.0
                val head = q.take(minOf(q.length, 3))
                for (f in e.fields) for (t in f.tokens) {
                    var sc = 0.0
                    if (t.startsWith(head) || t.contains(head)) sc = 0.6
                    else if (kotlin.math.abs(q.length - t.length) <= 3) {
                        val sim = similarity(q, t)
                        if (sim >= 0.45) sc = sim * 0.5
                    }
                    sc *= f.weight
                    if (sc > best) best = sc
                }
                total += best
            }
            if (total > 0) scored.add(e.w to total)
        }
        return scored.sortedByDescending { it.second }.map { it.first }
    }
}
