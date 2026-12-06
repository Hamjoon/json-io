package com.cedarsoftware.io.reflect.factories;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IsMethodAccessorFactory_createIsName_Test {

    private static Stream<Arguments> provideSuccessfulCases() {
        return Stream.of(// Standard lower‑case first character
        Arguments.of("name", "isName", "Standard case: lower‑case first character should be capitalised and prefixed with \"is\"."), // First character already uppercase – still prefixed
        Arguments.of("IsActive", "isIsActive", "First character already uppercase; method still prefixes \"is\" and leaves the rest unchanged."), // Single‑character lower case
        Arguments.of("a", "isA", "Single‑character field name; capitalises the only character and prefixes \"is\"."), // Single‑character upper case
        Arguments.of("Z", "isZ", "Single‑character uppercase field name; result should be \"is\" followed by the same character."), // Non‑alphabetic first character
        Arguments.of("1value", "is1value", "Non‑alphabetic first character; method treats it like any other character and simply prefixes \"is\"."), // Already starts with \"is\" (lower‑case)
        Arguments.of("isActive", "isIsActive", "Field name already starts with \"is\" in lower‑case; the method still prefixes \"is\" and capitalises the first character."), // Leading underscore
        Arguments.of("_private", "is_private", "Field name begins with an underscore; underscore is unchanged by toUpperCase, so the result is \"is_private\"."), // German sharp‑s (ß) – no uppercase mapping
        Arguments.of("ßtest", "isßtest", "German sharp‑s (ß) has no uppercase mapping in Java; it remains unchanged, producing \"isßtest\"."), // Emoji as first character (surrogate pair)
        Arguments.of("😀smile", "is😀smile", "Field name starts with an emoji (a surrogate pair). toUpperCase leaves the surrogate unchanged, yielding \"is😀smile\"."), // Leading space
        Arguments.of(" name", "is name", "Field name has a leading space; space is unchanged by toUpperCase, so the result is \"is name\"."), // Two‑character field name \"is\"
        Arguments.of("is", "isIs", "Two‑character field name \"is\"; first character capitalised and prefixed, resulting in \"isIs\"."), // Typical camel‑case
        Arguments.of("camelCaseField", "isCamelCaseField", "Typical camel‑case field name; verifies correct capitalisation of the first letter and prefixing."), // Greek capital letter (already uppercase)
        Arguments.of("Ωmega", "isΩmega", "Field name starts with a Greek capital letter; toUpperCase leaves it unchanged, yielding \"isΩmega\"."), // Single space character
        Arguments.of(" ", "is ", "Field name consists of a single space character; space is unchanged, so the result is \"is \"."));
    }

    private static Stream<Arguments> provideFailureCases() {
        return Stream.of(// Empty string – charAt(0) fails
        Arguments.of("", StringIndexOutOfBoundsException.class, "Empty string should cause a StringIndexOutOfBoundsException because charAt(0) is invalid."), // Null argument – NPE
        Arguments.of(null, NullPointerException.class, "Null argument should result in a NullPointerException when the method attempts to access charAt(0)."));
    }

    @Test
    void createIsName_normalFieldName() {
        // given
        String fieldName = "active";
        // when
        String result = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals("isActive", result, "The method should prepend 'is' and capitalize the first character.");
    }

    @Test
    void createIsName_singleCharacterFieldName() {
        // given
        String fieldName = "x";
        // when
        String result = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals("isX", result, "A single‑character field name should be capitalized and prefixed with 'is'.");
    }

    @Test
    void createIsName_alreadyCapitalizedFieldName() {
        // given
        String fieldName = "Enabled";
        // when
        String result = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals("isEnabled", result, "If the first character is already uppercase, it should remain unchanged after prefixing.");
    }

    @Test
    void createIsName_fieldNameWithMultipleWords() {
        // given
        String fieldName = "isValidNow";
        // when
        String result = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals("isIsValidNow", result, "The method does not attempt to de‑duplicate the prefix; it simply adds 'is' in front.");
    }

    @Test
    void createIsName_emptyStringThrowsException() {
        // given
        String fieldName = "";
        // when / then
        assertThrows(StringIndexOutOfBoundsException.class, () -> IsMethodAccessorFactory.createIsName(fieldName), "Calling createIsName with an empty string should throw StringIndexOutOfBoundsException.");
    }

    @Test
    void createIsName_nullThrowsException() {
        // given
        String fieldName = null;
        // when / then
        assertThrows(NullPointerException.class, () -> IsMethodAccessorFactory.createIsName(fieldName), "Calling createIsName with null should throw NullPointerException.");
    }

    /**
     * Successful conversions – the method should return the expected accessor name.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulCases")
    void createIsName_success(String fieldName, String expected, String description) {
        // when
        String actual = IsMethodAccessorFactory.createIsName(fieldName);
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Failure cases – the method is expected to throw a specific exception.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideFailureCases")
    void createIsName_failure(String fieldName, Class<? extends Throwable> exceptionClass, String description) {
        // when / then
        assertThrows(exceptionClass, () -> IsMethodAccessorFactory.createIsName(fieldName), description);
    }
}