package app.sanskript.keyboardview

import org.junit.Assert.assertEquals
import org.junit.Test

class TextTransformUtilsTest {

    @Test
    fun toUppercaseTransform() {
        val input = "hello world"
        val result = TextTransformUtils.toUppercase(input)
        assertEquals("HELLO WORLD", result)
    }

    @Test
    fun toLowercaseTransform() {
        val input = "HELLO WORLD"
        val result = TextTransformUtils.toLowercase(input)
        assertEquals("hello world", result)
    }

    @Test
    fun toTitleCaseTransform() {
        val input = "hello world, this is keyboard os"
        val result = TextTransformUtils.toTitleCase(input)
        assertEquals("Hello World, This Is Keyboard Os", result)
    }

    @Test
    fun toSentenceCaseTransform() {
        val input = "hello world. this is keyboard os"
        val result = TextTransformUtils.toSentenceCase(input)
        assertEquals("Hello world. This is keyboard os", result)
    }

    @Test
    fun toToggleCaseTransform() {
        val input = "Hello World"
        val result = TextTransformUtils.toToggleCase(input)
        assertEquals("hELLO wORLD", result)
    }

    @Test
    fun nextTransformedTextCycle() {
        val originalLower = "hello world"
        val step1 = TextTransformUtils.nextTransformedText(originalLower)
        assertEquals("HELLO WORLD", step1)

        val step2 = TextTransformUtils.nextTransformedText(step1)
        assertEquals("hello world", step2)
    }
}
