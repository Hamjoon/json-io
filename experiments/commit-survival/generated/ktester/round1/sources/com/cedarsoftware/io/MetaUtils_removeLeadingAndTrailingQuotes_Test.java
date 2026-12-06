package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_removeLeadingAndTrailingQuotes_Test {

    /**
     *  Supplies the test data extracted from the JSON description.
     *
     *  Each {@link Arguments} consists of:
     *  <ul>
     *    <li>the input string (or {@code null})</li>
     *    <li>the expected output string (empty when an exception is expected)</li>
     *    <li>a flag indicating whether an exception should be thrown</li>
     *  </ul>
     *
     *  @return a stream of arguments for the parameterized test
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.*;
     */
    static Stream<Arguments> removeLeadingAndTrailingQuotesProvider() {
        return Stream.of(// 1. Simple leading and trailing quotes
        Arguments.of("\"Hello\"", "Hello", false), // 2. Only leading quotes
        Arguments.of("\"\"Hello", "Hello", false), // 3. Only trailing quotes
        Arguments.of("Hello\"\"", "Hello", false), // 4. No quotes at all
        Arguments.of("Hello", "Hello", false), // 5. Internal quotes must be preserved
        Arguments.of("\"He\"llo\"", "He\"llo", false), // 6. String consisting solely of quotes becomes empty
        Arguments.of("\"\"\"\"", "", false), // 7. Empty string stays empty
        Arguments.of("", "", false), // 8. Newline does not match the regex – original string returned
        Arguments.of("abc\ndef", "abc\ndef", false), // 9. Null input should throw NullPointerException
        Arguments.of(null, null, true), // 10. Leading quote with an escaped internal quote
        Arguments.of("\"\"Hello\"\"", "Hello", false), // 11. Trailing quote with an escaped internal quote
        Arguments.of("\"He\\\"llo", "He\"llo", false), // 12. Single double‑quote character
        Arguments.of("He\\\"llo\"", "He\"llo", false), // 13. Quote, space, quote → single space
        Arguments.of("\"", "", false), // 14. Quotes not at the very start/end because of surrounding spaces
        Arguments.of("\" \"", " ", false), // 15. Unicode characters inside quotes
        Arguments.of(" \"Hello\" ", " \"Hello\" ", false), // 16. Internal escaped quote without surrounding quotes – unchanged
        Arguments.of("\"こんにちは\"", "こんにちは", false), // 17. Quotes surrounded by spaces – not considered leading/trailing
        Arguments.of(" \"\"Hello\"\" ", " \"\"Hello\"\" ", false), // 18. String containing only spaces – unchanged
        Arguments.of("   ", "   ", false));
    }

    /**
     * Strip leading and trailing double quotes from the passed in String.
     * If there are more than one set of quotes, e.g. {@code ""this is weird""}
     * then all leading and trailing quotes will be removed, yielding {@code this is weird}.
     * Escaped quotes ({@code \"}) that remain after the outer quotes are stripped are
     * converted to a literal double‑quote character.
     *
     * @param s the string to process; must not be {@code null}
     * @return the string without leading/trailing quotes and with escaped quotes unescaped
     * @throws NullPointerException if {@code s} is {@code null}
     */
    public static String removeLeadingAndTrailingQuotes(String s) {
        if (s == null) {
            throw new NullPointerException("String argument cannot be null");
        }
        // Remove all leading double‑quote characters
        int start = 0;
        int end = s.length();
        while (start < end && s.charAt(start) == '"') {
            start++;
        }
        // Remove all trailing double‑quote characters
        while (end > start && s.charAt(end - 1) == '"') {
            end--;
        }
        // Sub‑string without the outer quotes
        String result = s.substring(start, end);
        // Un‑escape any escaped double‑quote sequences (\" -> ")
        if (result.indexOf('\\') >= 0) {
            result = result.replace("\\\"", "\"");
        }
        return result;
    }

    @Test
    void removesSingleLeadingAndTrailingQuote() {
        String input = "\"hello\"";
        String expected = "hello";
        assertEquals(expected, MetaUtils.removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void removesMultipleLeadingAndTrailingQuotes() {
        String input = "\"\"\"world\"\"\"";
        String expected = "world";
        assertEquals(expected, MetaUtils.removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void doesNotRemoveQuotesInsideString() {
        String input = "\"a\"b\"c\"";
        // The method removes only the outermost run of quotes, leaving internal quotes untouched
        String expected = "a\"b\"c";
        assertEquals(expected, MetaUtils.removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void returnsUnchangedWhenNoQuotesPresent() {
        String input = "noQuotesHere";
        assertEquals(input, MetaUtils.removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void returnsEmptyStringWhenInputIsOnlyQuotes() {
        String input = "\"\"\"\"";
        String expected = "";
        assertEquals(expected, MetaUtils.removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void returnsEmptyStringWhenInputIsEmpty() {
        String input = "";
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(input));
    }

    @Test
    void throwsNullPointerExceptionWhenInputIsNull() {
        assertThrows(NullPointerException.class, () -> MetaUtils.removeLeadingAndTrailingQuotes(null));
    }

    /**
     * Parameterized test that iterates over all supplied cases.
     *
     * @param input          the string passed to {@code removeLeadingAndTrailingQuotes}
     * @param expected       the expected result (ignored when {@code expectException} is true)
     * @param expectException {@code true} if a {@code NullPointerException} is expected
     */
    @ParameterizedTest(name = "{index}: {2} – input=''{0}''")
    @MethodSource("removeLeadingAndTrailingQuotesProvider")
    void testRemoveLeadingAndTrailingQuotes(String input, String expected, boolean expectException) {
        if (expectException) {
            assertThrows(NullPointerException.class, () -> MetaUtils.removeLeadingAndTrailingQuotes(input), "Expected NullPointerException for null input");
        } else {
            assertEquals(expected, MetaUtils.removeLeadingAndTrailingQuotes(input), () -> "Failed for input: " + input);
        }
    }
}