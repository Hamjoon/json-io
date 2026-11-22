package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;

class MetaUtils_getLogMessage_2_Test {

    /**
     * Helper class whose {@code toString()} deliberately throws an exception.
     */
    private static final class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("Bad toString");
        }
    }

    /**
     * Supplies all test cases from the JSON description.
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// Standard cases
        Arguments.of("foo", new Object[] {}, 10, "foo()", "Standard: empty args"), Arguments.of("bar", new Object[] { "hello" }, 10, "bar(hello)", "Standard: single short string"), // Argument truncation
        Arguments.of("truncate", new Object[] { "1234567890" }, 5, "truncate(12345)", "Truncation: short limit"), Arguments.of("exactLen", new Object[] { "exactlen" }, 9, "exactLen(exactlen)", "Truncation: exact length"), Arguments.of("zeroLen", new Object[] { "anything" }, 0, "zeroLen()", "Truncation: zero limit"), Arguments.of("neg", new Object[] { "abc" }, -1, "neg()", "Truncation: negative limit"), // Multiple arguments and spacing
        Arguments.of("multi", new Object[] { "a", "b", "c" }, 10, "multi(a  b  c)", "Multiple args spacing"), // Null handling
        Arguments.of("nullArg", new Object[] { null, "x" }, 10, "nullArg(null  x)", "Null element in args"), Arguments.of(null, new Object[] {}, 5, "null()", "Null method name"), // Non‑string arguments
        Arguments.of("numeric", new Object[] { 12345 }, 10, "numeric(12345)", "Integer argument"), Arguments.of("date", new Object[] { new Date(0L) }, 5, "date(Thu J)", "Date argument truncated"));
    }

    @Test
    void getLogMessage_WithNoArguments_ReturnsMethodNameWithEmptyParentheses() {
        // given
        String methodName = "myMethod";
        Object[] args = new Object[0];
        int maxLen = 64;
        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // then
        assertEquals("myMethod()", result, "When there are no arguments the log message should be methodName()");
    }

    @Test
    void getLogMessage_WithNullArgument_ReturnsMethodNameWithNullInsideParentheses() {
        // given
        String methodName = "process";
        Object[] args = new Object[] { null };
        int maxLen = 64;
        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // then
        // The private helper should render a null argument as the literal string "null"
        assertEquals("process(null)", result, "A single null argument should be rendered as the literal \"null\"");
    }

    @Test
    void getLogMessage_WithMultipleSimpleArguments_FormatsWithTwoSpacesBetweenEach() {
        // given
        String methodName = "combine";
        Object[] args = new Object[] { 42, "abc", true };
        int maxLen = 64;
        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // then
        // Expected pattern: combine(42  "abc"  true)
        // The JSON‑like representation for a String is quoted, numbers and booleans are plain.
        String expectedPrefix = "combine(";
        assertTrue(result.startsWith(expectedPrefix), "Result should start with the method name and '('");
        // Remove the prefix and trailing ')'
        String inner = result.substring(expectedPrefix.length(), result.length() - 1);
        // Split on two spaces – the implementation always appends exactly two spaces after each arg
        String[] parts = inner.split("  ");
        assertArrayEquals(new String[] { "42", "\"abc\"", "true" }, parts, "Arguments should be rendered in order and separated by exactly two spaces");
    }

    @Test
    void getLogMessage_TruncatesLongStringArgument_WhenMaxLengthIsSmall() {
        // given
        String methodName = "log";
        // a long string that will be longer than the supplied max length
        String longString = "abcdefghijklmnopqrstuvwxyz";
        Object[] args = new Object[] { longString };
        // force truncation inside the private helper
        int maxLen = 5;
        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // then
        // The private helper should truncate the JSON representation to at most maxLen characters.
        // We cannot call the private method directly, but we can assert that the produced string
        // is shorter than the full JSON representation of the long string.
        // naive full JSON representation
        String fullJson = "\"" + longString + "\"";
        assertTrue(result.length() < methodName.length() + 2 + fullJson.length(), "Result should be shorter than the full JSON representation when a small max length is supplied");
        assertTrue(result.startsWith("log(") && result.endsWith(")"), "Result should still be wrapped by the method name and parentheses");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("provideTestCases")
    void getLogMessage_VariousScenarios(String methodName, Object[] args, int argCharLen, String expected, String description) {
        // When a null argument array is expected to cause NPE, we handle it separately
        if ("nullArray".equals(methodName)) {
            // This case is covered by a dedicated test below.
            return;
        }
        String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
        assertEquals(expected, result, description);
    }

    @Test
    void getLogMessage_NullArgumentArray_ThrowsNullPointerException() {
        String methodName = "nullArray";
        Object[] args = null;
        int maxLen = 5;
        assertThrows(NullPointerException.class, () -> MetaUtils.getLogMessage(methodName, args, maxLen), "Passing a null argument array should throw NullPointerException");
    }

    @Test
    void getLogMessage_ArgumentToStringThrows_PropagatesException() {
        String methodName = "badToString";
        Object[] args = new Object[] { new BadToString() };
        int maxLen = 10;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MetaUtils.getLogMessage(methodName, args, maxLen), "Exception from argument's toString() should be propagated");
        assertEquals("Bad toString", ex.getMessage(), "The thrown exception should retain the original message");
    }
}
