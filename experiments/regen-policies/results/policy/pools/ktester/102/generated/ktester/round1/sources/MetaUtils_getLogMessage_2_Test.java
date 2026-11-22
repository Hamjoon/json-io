package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class MetaUtils_getLogMessage_2_Test {

    /**
     * An object whose {@code toString()} deliberately throws a {@link RuntimeException}.
     */
    static class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("Bad toString");
        }
    }

    /**
     * Supplies all cases where a string result is expected.
     */
    static Stream<Arguments> provideSuccessfulCases() {
        return Stream.of(// Normal behavior
        Arguments.of("doStuff", new Object[] { "abc", 123 }, 10, "doStuff(abc  123)", "Standard case with multiple arguments and a length limit larger than any argument, so full values are included."), Arguments.of("doStuff", new Object[] { "abc", 123 }, 2, "doStuff(ab  12)", "Arguments are truncated to the specified maximum length (2 characters)."), Arguments.of("doStuff", new Object[] {}, 5, "doStuff()", "Empty argument array should result in just the method name followed by empty parentheses."), // Null handling – methodName is null
        Arguments.of(null, new Object[] { "abc", "def" }, 5, "null(abc  def)", "methodName is null – StringBuilder appends the literal \"null\"; arguments are within limit and appear unchanged."), // Null handling – one argument null
        Arguments.of("doStuff", new Object[] { null, "xyz" }, 5, "doStuff(null  xyz)", "One argument is null – getJsonStringToMaxLength should render it as the string \"null\"."), // Edge length values
        Arguments.of("doStuff", new Object[] { "abc", "def" }, 0, "doStuff()", "Maximum length 0 results in every argument being truncated to an empty string, leaving only empty parentheses."), Arguments.of("doStuff", new Object[] { "abc", "def" }, -1, "doStuff()", "Negative length is treated like 0 – arguments disappear from the log message."), // Complex argument types
        Arguments.of("doStuff", new Object[] { new int[] { 1, 2, 3 } }, 10, "doStuff([1,2,3])", "Argument is an int array; JSON conversion yields \"[1,2,3]\" which fits within the length limit."), Arguments.of("doStuff", new Object[] { Arrays.asList("a", "b") }, 5, "doStuff([\"a)", "Argument is a List<String>; JSON string \"[\\\"a\\\",\\\"b\\\"]\" is truncated to 5 characters."), // Unicode and special characters
        Arguments.of("doStuff", new Object[] { "a,b c" }, 4, "doStuff(a,b )", "String contains commas and spaces; truncation respects character count, keeping the first four characters."), Arguments.of("doStuff", new Object[] { "こんにちは" }, 3, "doStuff(こんに)", "Unicode characters are counted as single code units; only the first three characters are kept."), // Very large length limit
        Arguments.of("doStuff", new Object[] { "short", "a very long argument string that exceeds normal limits" }, Integer.MAX_VALUE, "doStuff(short  a very long argument string that exceeds normal limits)", "Using Integer.MAX_VALUE ensures no truncation; the full argument strings appear in the log."));
    }

    /**
     * Supplies all cases where an exception is expected.
     */
    static Stream<Arguments> provideExceptionCases() {
        return Stream.of(// args == null → NullPointerException from the enhanced for‑loop
        Arguments.of("doStuff", null, 5, NullPointerException.class, "args array is null; the enhanced for‑loop throws a NullPointerException."), // toString throws RuntimeException
        Arguments.of("doStuff", new Object[] { new BadToString() }, 10, RuntimeException.class, "Argument object's toString throws a RuntimeException; getJsonStringToMaxLength should propagate this exception."), // Self‑referential collection → StackOverflowError during JSON conversion
        Arguments.of("doStuff", new Object[] { createSelfReferentialList() }, 10, StackOverflowError.class, "Argument is a self‑referential collection that causes infinite recursion during JSON conversion, resulting in a StackOverflowError."));
    }

    /**
     * Creates a list that contains a reference to itself.
     * Serialising such a structure with a JSON serializer normally leads to
     * infinite recursion and eventually a {@link StackOverflowError}.
     */
    static List<Object> createSelfReferentialList() {
        List<Object> list = new ArrayList<>();
        // self reference
        list.add(list);
        return list;
    }

    @Test
    void getLogMessage_withNoArguments_returnsMethodNameWithEmptyParentheses() {
        String methodName = "myMethod";
        Object[] args = new Object[0];
        // any value – there are no arguments
        int maxLen = 10;
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        assertEquals("myMethod()", result, "When no arguments are supplied the log message should be methodName()");
    }

    @Test
    void getLogMessage_withSingleSimpleArgument_formatsCorrectly() {
        String methodName = "singleArg";
        Object[] args = new Object[] { "value" };
        // longer than the string length, so no truncation expected
        int maxLen = 20;
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // Expected format: methodName(arg) – the private helper returns the argument's JSON string,
        // which for a plain String without special characters is the same as the raw value.
        assertEquals("singleArg(value)", result);
    }

    @Test
    void getLogMessage_withMultipleSimpleArguments_formatsWithDoubleSpacesBetween() {
        String methodName = "multiArg";
        Object[] args = new Object[] { "alpha", 123, true };
        // larger than any argument representation
        int maxLen = 30;
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // Expected: methodName(arg1  arg2  arg3)
        assertEquals("multiArg(alpha  123  true)", result);
    }

    @Test
    void getLogMessage_trimsTrailingSpacesBeforeAppendingClosingParenthesis() {
        String methodName = "trailingSpace";
        // The method adds a space after each argument; we verify that the final string
        // does not contain an extra space before the closing ')'.
        Object[] args = new Object[] { "one", "two" };
        int maxLen = 10;
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // The string should end with ')', not with a space before it.
        assertTrue(result.endsWith(")"));
        assertFalse(result.matches(".*\\s\\)$"), "There should be no space before the closing parenthesis");
        assertEquals("trailingSpace(one  two)", result);
    }

    @Test
    void getLogMessage_respectsMaximumLengthForLongStringArgument() {
        String methodName = "maxLenTest";
        // 26 chars
        String longString = "abcdefghijklmnopqrstuvwxyz";
        Object[] args = new Object[] { longString };
        // force truncation inside the private helper
        int maxLen = 5;
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);
        // The exact truncation format is defined by the private helper, but we can assert
        // that the resulting argument representation is no longer than maxLen + a small
        // safety margin (the helper may add ellipsis or quotes). We also know the result
        // must start with the method name and end with ')'.
        assertTrue(result.startsWith("maxLenTest("));
        assertTrue(result.endsWith(")"));
        // Extract the argument part between '(' and ')'
        String argPart = result.substring(result.indexOf('(') + 1, result.lastIndexOf(')'));
        // The length of the argument part should not exceed maxLen plus a few extra chars
        // that the helper might add (e.g., quotes or ellipsis). We allow up to maxLen + 10.
        assertTrue(argPart.length() <= maxLen + 10, "Argument representation should be truncated to respect the max length");
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideSuccessfulCases")
    void getLogMessage_successful(String methodName, Object[] args, int argCharLen, String expected, String description) {
        String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("provideExceptionCases")
    void getLogMessage_exceptions(String methodName, Object[] args, int argCharLen, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> MetaUtils.getLogMessage(methodName, args, argCharLen), description);
    }
}
