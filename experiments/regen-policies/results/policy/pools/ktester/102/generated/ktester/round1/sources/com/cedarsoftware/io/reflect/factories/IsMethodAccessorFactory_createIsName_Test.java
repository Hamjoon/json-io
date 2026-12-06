package com.cedarsoftware.io.reflect.factories;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class IsMethodAccessorFactory_createIsName_Test {

    /**
     * Provides normal (non‑exception) test data.
     *
     * Each {@link Arguments} consists of:
     *   1. The input {@code fieldName}
     *   2. The expected method name returned by {@code createIsName}
     *   3. A short description used as the test name.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Standard lower‑case field
        Arguments.of("active", "isActive", "Standard lower‑case field"), // Upper‑case first character – should stay upper‑case after prefix
        Arguments.of("Active", "isActive", "First character already uppercase"), // Single character
        Arguments.of("x", "isX", "Single‑character field"), // Digit as first character
        Arguments.of("1value", "is1value", "First character is a digit"), // Leading whitespace
        Arguments.of(" name", "is name", "Leading space character"), // Already starts with 'is'
        Arguments.of("isReady", "isIsReady", "Field name already starts with \"is\""), // All‑uppercase name
        Arguments.of("URL", "isURL", "All‑uppercase field name"), // Underscore inside name
        Arguments.of("user_name", "isUser_name", "Underscore in field name"), // Symbol as first character
        Arguments.of("$value", "is$value", "Symbol as first character"), // Unicode emoji (surrogate pair)
        Arguments.of("😀smile", "is😀smile", "Unicode emoji as first character"), // Single whitespace character
        Arguments.of(" ", "is ", "Single space character"), // Tab character at start
        Arguments.of("\tname", "is\tname", "Tab character as first character"), // Very long field name
        Arguments.of("aVeryLongFieldNameThatExceedsTypicalLengths", "isAVeryLongFieldNameThatExceedsTypicalLengths", "Very long field name"));
    }

    /**
     * Provides inputs that are expected to cause exceptions.
     *
     * Each {@link Arguments} consists of:
     *   1. The input {@code fieldName} (may be {@code null})
     *   2. The {@link Class} of the expected exception
     *   3. Description for the test name.
     */
    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(Arguments.of("", StringIndexOutOfBoundsException.class, "Empty string should throw StringIndexOutOfBoundsException"), Arguments.of(null, NullPointerException.class, "Null argument should throw NullPointerException"));
    }

    @Test
    @DisplayName("createIsName should prepend 'is' and capitalize first character")
    void testCreateIsName_NormalCase() {
        String fieldName = "active";
        String expected = "isActive";
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        assertEquals(expected, actual, () -> "Expected createIsName(\"" + fieldName + "\") to return \"" + expected + "\" but got \"" + actual + "\"");
    }

    @Test
    @DisplayName("createIsName should work with a single‑character field name")
    void testCreateIsName_SingleCharacter() {
        String fieldName = "x";
        String expected = "isX";
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("createIsName should not attempt to detect existing 'is' prefix")
    void testCreateIsName_AlreadyStartsWithIs() {
        String fieldName = "isReady";
        String expected = "isIsReady";
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("createIsName should throw StringIndexOutOfBoundsException for empty string")
    void testCreateIsName_EmptyString() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> IsMethodAccessorFactory.createIsName(""));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCasesProvider")
    @DisplayName("createIsName – normal behaviour with diverse inputs")
    void testCreateIsName_NormalBehaviour(String fieldName, String expected, String _description) {
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        assertEquals(expected, actual, () -> "createIsName(\"" + fieldName + "\") should return \"" + expected + "\" but returned \"" + actual + "\"");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCasesProvider")
    @DisplayName("createIsName – exception scenarios")
    void testCreateIsName_Exceptions(String fieldName, Class<? extends Throwable> expectedException, String _description) {
        assertThrows(expectedException, () -> IsMethodAccessorFactory.createIsName(fieldName), () -> "Expected " + expectedException.getSimpleName() + " for input: " + fieldName);
    }
}
