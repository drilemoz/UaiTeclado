package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DiagnosticJournalTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun persistsAcrossInstancesAndOmitsMessages() {
        val dir = temp.newFolder()
        val error = IllegalStateException("TEXTO_PRIVADO", IllegalArgumentException("SENHA_PRIVADA"))
        DiagnosticJournal(dir).apply {
            event("START_VIEW_ENTER")
            failure("UNCAUGHT_EXCEPTION", error)
        }
        val report = DiagnosticJournal(dir).report()
        assertTrue(report.contains("START_VIEW_ENTER"))
        assertTrue(report.contains("UNCAUGHT_EXCEPTION"))
        assertTrue(report.contains("java.lang.IllegalStateException"))
        assertTrue(report.contains("java.lang.IllegalArgumentException"))
        assertFalse(report.contains("TEXTO_PRIVADO"))
        assertFalse(report.contains("SENHA_PRIVADA"))
    }

    @Test fun boundsBothStreamsAndClearsAllGenerations() {
        val dir = temp.newFolder()
        val journal = DiagnosticJournal(dir, 1024)
        repeat(120) { index ->
            journal.event("START_VIEW_ENTER $index " + "x".repeat(100))
            journal.failure("RENDER_FAILURE $index", IllegalStateException("private"))
        }
        assertTrue(dir.listFiles()!!.size <= 4)
        assertTrue(dir.listFiles()!!.all { it.length() <= 1024 })
        assertTrue(journal.report().contains("START_VIEW_ENTER 119"))
        assertTrue(journal.report().contains("RENDER_FAILURE 119"))
        assertTrue(journal.clear())
        assertFalse(DiagnosticJournal(dir).report().contains("RENDER_FAILURE"))
        assertEquals(0, dir.listFiles()!!.size)
    }
}
