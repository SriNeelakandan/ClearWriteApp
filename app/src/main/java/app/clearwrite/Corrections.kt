package app.clearwrite

data class Issue(val start: Int, val end: Int, val original: String, val replacement: String?,
                 val message: String, val kind: String) {
    val optional get() = kind in setOf("Style", "Readability", "Enhancement", "WordChoice")
}

data class Session(val text: String, val issues: List<Issue> = emptyList()) {
    fun ignore(i: Issue) = copy(issues = issues - i)

    /** Applies one fix, drops overlapping issues and shifts the ones after it. */
    fun accept(i: Issue): Session {
        val new = i.replacement ?: return this
        if (i !in issues || text.substring(i.start, i.end) != i.original) return this
        val delta = new.length - (i.end - i.start)
        val rest = (issues - i).mapNotNull {
            when {
                it.start >= i.end -> it.copy(start = it.start + delta, end = it.end + delta)
                it.end <= i.start -> it
                else -> null
            }
        }
        return Session(text.replaceRange(i.start, i.end, new), rest)
    }

    /** Definite errors only; optional suggestions are never bulk-applied. */
    fun acceptAll(): Session {
        var s = this
        while (true) {
            val next = s.issues.firstOrNull { !it.optional && it.replacement != null } ?: return s
            s = s.accept(next)
        }
    }
}
