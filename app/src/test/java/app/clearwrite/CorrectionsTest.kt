package app.clearwrite
import org.junit.Assert.assertEquals
import org.junit.Test

class CorrectionsTest {
    private val a = Issue(0, 2, "He", "They", "m", "Agreement")
    private val b = Issue(3, 5, "go", "went", "m", "Grammar")

    @Test fun offsetsShift() =
        assertEquals("They went home", Session("He go home", listOf(a, b)).acceptAll().text)

    @Test fun optionalNotBulkApplied() =
        assertEquals("He go", Session("He go", listOf(a.copy(kind = "Style"))).acceptAll().text)

    @Test fun unicodeBeforeIssue() =
        assertEquals("😀 went", Session("😀 go", listOf(b)).accept(b).text)
}
