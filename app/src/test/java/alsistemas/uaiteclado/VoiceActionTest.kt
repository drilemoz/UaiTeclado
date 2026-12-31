package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class VoiceActionTest {
    @Test fun actionsNeedTheWholeUtteranceAndTheSetting() {
        assertEquals(VoiceTextRules.Action.SEND, VoiceTextRules.action("Comando enviar.", true))
        assertEquals(VoiceTextRules.Action.UNDO, VoiceTextRules.action("comando desfazer", true))
        assertNull(VoiceTextRules.action("vou dar o comando enviar agora", true))
        assertNull(VoiceTextRules.action("comando enviar", false))
    }
    @Test fun deletingASentenceKeepsThePreviousOne() {
        val before = "Oi, tudo bem? Chego amanhã. "
        assertEquals("Oi, tudo bem?", before.dropLast(VoiceTextRules.sentenceLength(before)))
    }
}
