package app.clearwrite
import org.json.JSONArray

object Engine {
    init { System.loadLibrary("clearwrite") }
    private external fun lint(text: String, dialect: String): String

    fun check(text: String, dialect: String, words: Set<String>): List<Issue> {
        val a = JSONArray(lint(text, dialect))
        return (0 until a.length()).map { n ->
            val o = a.getJSONObject(n)
            val s = o.getInt("start"); val e = o.getInt("end")
            val old = text.substring(s, e)
            val new = if (o.isNull("text")) null else o.getString("text")
            Issue(s, e, old, when (o.getString("op")) {
                "after" -> old + new; "remove" -> ""; else -> new
            }, o.getString("message"), o.getString("kind"))
        }.filterNot { it.kind == "Spelling" && it.original.lowercase() in words }
    }
}
