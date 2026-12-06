package com.cedarsoftware.io.reflect.factories;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class IsMethodAccessorFactory_createIsName_Test {

    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(Arguments.of("Typical lower‑case field name – first character is capitalised and prefixed with \"is\"", "fieldName", "isFieldName"), Arguments.of("Simple lower‑case name – verifies basic transformation.", "name", "isName"), Arguments.of("Camel‑cased name – ensures only the first character is altered.", "myField", "isMyField"));
    }

    private static Stream<Arguments> provideSingleCharacterCases() {
        return Stream.of(Arguments.of("Single lower‑case character – substring(1) yields empty string.", "a", "isA"), Arguments.of("Single upper‑case character – already capitalised, only prefix added.", "Z", "isZ"));
    }

    private static Stream<Arguments> provideNonLetterStartCases() {
        return Stream.of(Arguments.of("First character is a digit – toUpperCase leaves it unchanged.", "1value", "is1value"), Arguments.of("First character is a symbol – unchanged after toUpperCase.", "$value", "is$value"), Arguments.of("First character is a whitespace – remains whitespace after toUpperCase.", " name", "is name"));
    }

    private static Stream<Arguments> provideUnicodeCases() {
        return Stream.of(Arguments.of("Unicode lower‑case character – should be converted to its upper‑case counterpart.", "éclair", "isÉclair"), Arguments.of("German sharp‑s (ß) has no single‑character upper case; toUpperCase returns the same char.", "ßtest", "isßtest"));
    }

    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(Arguments.of("Empty string should trigger StringIndexOutOfBoundsException at charAt(0).", "", StringIndexOutOfBoundsException.class), Arguments.of("Null argument leads to NullPointerException when accessing charAt(0).", null, NullPointerException.class));
    }

    @Test
    void createIsName_normalFieldName_returnsCorrectMethodName() {
        // given
        String fieldName = "active";
        // when
        String result = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals("isActive", result);
    }

    @Test
    void createIsName_singleLetterFieldName_returnsIsCapitalLetter() {
        // given
        String fieldName = "x";
        // when
        String result = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals("isX", result);
    }

    @Test
    void createIsName_fieldNameStartingWithUppercase_keepsUppercase() {
        // given
        String fieldName = "Enabled";
        // when
        String result = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals("isEnabled", result);
    }

    @Test
    void createIsName_nullFieldName_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> IsMethodAccessorFactory.createIsName(null));
    }

    @Test
    void createIsName_emptyString_throwsStringIndexOutOfBoundsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> IsMethodAccessorFactory.createIsName(""));
    }

    // ---------- Normal cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalCases")
    @DisplayName("Normal field names – verify correct transformation")
    void createIsName_normalCases(String description, String fieldName, String expected) {
        // when
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals(expected, actual, description);
    }

    // ---------- Single character ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSingleCharacterCases")
    @DisplayName("Single‑character field names")
    void createIsName_singleCharacter(String description, String fieldName, String expected) {
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        assertEquals(expected, actual, description);
    }

    // ---------- Non‑letter starting characters ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNonLetterStartCases")
    @DisplayName("Field names starting with non‑letter characters")
    void createIsName_nonLetterStart(String description, String fieldName, String expected) {
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        assertEquals(expected, actual, description);
    }

    // ---------- Unicode characters ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideUnicodeCases")
    @DisplayName("Unicode characters in field names")
    void createIsName_unicodeCharacters(String description, String fieldName, String expected) {
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        assertEquals(expected, actual, description);
    }

    // ---------- Exceptional cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionCases")
    @DisplayName("Exception‑throwing inputs")
    void createIsName_exceptions(String description, String fieldName, Class<? extends Throwable> expectedException) {
        Executable call = () -> IsMethodAccessorFactory.createIsName(fieldName);
        assertThrows(expectedException, call, description);
    }
}
