package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MetaUtils_length_Test {

    /**
     * Supplies the test cases for {@link #length_VariousInputs_ReturnsExpected}.
     *
     * <p>The cases correspond to the JSON test specification and also include an
     * explicit test for a regular non‑empty string ("abc") that was not covered by
     * the original hand‑written tests.</p>
     *
     * @return a stream of arguments: input string, expected length, description
     */
    private static Stream<Arguments> provideLengthTestCases() {
        return Stream.of(// Null input – should trigger the null‑branch and return 0
        arguments(null, 0, "null input returns 0"), // Empty string – non‑null branch, length 0
        arguments("", 0, "empty string returns 0"), // Regular ASCII string – verifies normal delegation to String.length()
        arguments("abc", 3, "regular ASCII string returns its length"), // Unicode string with surrogate pairs – length counts UTF‑16 code units
        // The string "😀👍🏽" consists of three Unicode code points, but in UTF‑16 it
        // occupies six char units (each surrogate pair contributes two units).
        arguments("😀👍🏽", 6, "Unicode string with surrogate pairs returns UTF‑16 code unit count"));
    }

    @Test
    void length_NullString_ReturnsZero() {
        // given
        String input = null;
        // when
        int result = MetaUtils.length(input);
        // then
        assertEquals(0, result, "length(null) should return 0");
    }

    @Test
    void length_EmptyString_ReturnsZero() {
        // given
        String input = "";
        // when
        int result = MetaUtils.length(input);
        // then
        assertEquals(0, result, "length(\"\") should return 0");
    }

    @Test
    void length_NonEmptyString_ReturnsCorrectLength() {
        // given
        String input = "Hello, World!";
        // when
        int result = MetaUtils.length(input);
        // then
        assertEquals(13, result, "length(\"Hello, World!\") should return 13");
    }

    @Test
    void length_UnicodeString_ReturnsCorrectLength() {
        // given
        // The string contains emojis and characters that are represented by surrogate pairs.
        String input = "😀👍🏽𝔘𝔫𝔦𝔠𝔬𝔡𝔢";
        // when
        int result = MetaUtils.length(input);
        // then
        // The length method counts char units, not code points.
        // The expected length is the number of UTF‑16 code units.
        // delegate to Java's String.length()
        int expectedLength = input.length();
        assertEquals(expectedLength, result, "length of a Unicode string should match String.length()");
    }

    /**
     * Parameterized test that verifies {@link MetaUtils#length(String)} returns the
     * expected length for a variety of input strings, including {@code null},
     * empty strings, normal ASCII strings, and Unicode strings containing
     * surrogate pairs.
     *
     * @param input       the string to evaluate (may be {@code null})
     * @param expected    the expected length according to the contract of the method
     * @param description a short description used as the test display name
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideLengthTestCases")
    void length_VariousInputs_ReturnsExpected(String input, int expected, String description) {
        // when
        int actual = MetaUtils.length(input);
        // then
        assertEquals(expected, actual, () -> String.format("length(%s) should return %d – %s", input == null ? "null" : "\"" + input + "\"", expected, description));
    }
}
