package kz.campusbite.app.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kz.campusbite.app.R

/**
 * Simple runtime translation: every visible text goes through [tr].
 * English is the key; res/raw/i18n.tsv holds Kazakh and Russian.
 * Keys with {0}, {1}… also match texts built from templates.
 */
object I18n {
    val languages = listOf("en" to "English", "kk" to "Қазақша", "ru" to "Русский")
    var lang by mutableStateOf("en")

    private val exact = HashMap<String, Array<String>>()
    private class Pat(val regex: Regex, val order: List<Int>, val values: Array<String>, val weight: Int)
    private val patterns = ArrayList<Pat>()
    private val cache = HashMap<String, String>()
    private val ph = Regex("\\{(\\d)\\}")

    fun load(ctx: Context) {
        if (exact.isNotEmpty()) return
        ctx.resources.openRawResource(R.raw.i18n).bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.forEach { line ->
                if (line.startsWith("#") || line.isBlank()) return@forEach
                val p = line.split('\t')
                if (p.size < 3) return@forEach
                val values = arrayOf(p[1], p[2])
                val en = p[0]
                if (!ph.containsMatchIn(en)) { exact[en] = values; return@forEach }
                val order = ArrayList<Int>()
                val sb = StringBuilder("^")
                var last = 0
                for (m in ph.findAll(en)) {
                    sb.append(Regex.escape(en.substring(last, m.range.first)))
                    sb.append("(.+?)")
                    order += m.groupValues[1].toInt()
                    last = m.range.last + 1
                }
                sb.append(Regex.escape(en.substring(last))).append("$")
                val literal = en.replace(ph, "").length
                if (literal >= 2) patterns += Pat(Regex(sb.toString(), RegexOption.DOT_MATCHES_ALL), order, values, literal)
            }
        }
        patterns.sortByDescending { it.weight }
    }

    fun tr(s: String): String {
        val l = lang
        if (l == "en" || s.isBlank()) return s
        val key = "$l|$s"
        cache[key]?.let { return it }
        val idx = if (l == "kk") 0 else 1
        val r = exact[s]?.get(idx) ?: matchPattern(s, idx) ?: s
        cache[key] = r
        return r
    }

    private fun matchPattern(s: String, idx: Int): String? {
        for (p in patterns) {
            val m = p.regex.matchEntire(s) ?: continue
            var out = p.values[idx]
            p.order.forEachIndexed { gi, n ->
                val v = m.groupValues[gi + 1]
                out = out.replace("{$n}", exact[v]?.get(idx) ?: v)
            }
            return out
        }
        return null
    }
}

fun tr(s: String) = I18n.tr(s)
