package app.sanskript.enginetext

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggestionPolicyTest {
    @Test
    fun suggestionsAreDistinctAndCappedAtThree() {
        val policy = SuggestionPolicy()
        val visible = policy.update(listOf("the", "The", "then", "them", "there", "they"))
        assertEquals(listOf("the", "then", "them"), visible)
    }

    @Test
    fun pointerDownFreezesVisibleTargets() {
        val policy = SuggestionPolicy()
        policy.update(listOf("the", "then"))
        policy.onPointerDown()
        assertTrue(policy.isFrozen)
        policy.update(listOf("hello", "help", "held"))
        assertEquals(listOf("the", "then"), policy.visible())
        policy.onPointerUp()
        assertFalse(policy.isFrozen)
        assertEquals(listOf("hello", "help", "held"), policy.visible())
    }

    @Test
    fun dismissedCandidateIsSuppressedForTheWordThenRestored() {
        val policy = SuggestionPolicy()
        policy.update(listOf("the", "then", "them"))
        policy.dismiss("then")
        assertEquals(listOf("the", "them"), policy.visible())
        policy.update(listOf("then", "them", "the"))
        assertEquals(listOf("them", "the"), policy.visible())
        policy.beginWord()
        policy.update(listOf("then", "them", "the"))
        assertEquals(listOf("then", "them", "the"), policy.visible())
    }

    @Test
    fun resetClearsFrozenStateAndDismissals() {
        val policy = SuggestionPolicy()
        policy.update(listOf("the", "then"))
        policy.onPointerDown()
        policy.dismiss("the")
        policy.reset()
        assertFalse(policy.isFrozen)
        assertEquals(emptyList<String>(), policy.visible())
        assertEquals(listOf("the", "then"), policy.update(listOf("the", "then")))
    }
}
