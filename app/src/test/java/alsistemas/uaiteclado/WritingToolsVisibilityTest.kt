package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class WritingToolsVisibilityTest {
    @Test fun anyOrdinaryTextFieldShowsTheTools() {
        assertTrue(EditorLanguagePolicy.allowsWritingTools(text = true, sensitive = false, noPersonalizedLearning = false))
    }
    @Test fun passwordIncognitoAndNumericFieldsStayProtected() {
        assertFalse(EditorLanguagePolicy.allowsWritingTools(text = true, sensitive = true, noPersonalizedLearning = false))
        assertFalse(EditorLanguagePolicy.allowsWritingTools(text = true, sensitive = false, noPersonalizedLearning = true))
        assertFalse(EditorLanguagePolicy.allowsWritingTools(text = false, sensitive = false, noPersonalizedLearning = false))
    }
}
