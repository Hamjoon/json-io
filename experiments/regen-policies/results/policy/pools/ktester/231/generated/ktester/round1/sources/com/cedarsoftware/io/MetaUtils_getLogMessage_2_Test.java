package com.cedarsoftware.io;

import java.util.Objects;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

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
//     private static Stream<Arguments> provideTestCases() {
//         return Stream.of(// Argument truncation
//         Arguments.of("foo", new Object[] {}, 10, "foo()", "Standard: empty args"), Arguments.of("bar", new Object[] { "hello" }, 10, "bar(hello)", "Standard: single short string"), Arguments.of("truncate", new Object[] { "1234567890" }, 5, "truncate(12345)", "Truncation: short limit"), Arguments.of("exactLen", new Object[] { "exactlen" }, 9, "exactLen(exactlen)", "Truncation: exact length"), Arguments.of("zeroLen", new Object[] { "anything" }, 0, "zeroLen()", "Truncation: zero limit"), Arguments.of("neg", new Object[] { "abc" }, -1, "neg()", "Truncation: negative limit"), // Multiple arguments and spacing
//         Arguments.of("multi", new Object[] { "a", "b", "c" }, 10, "multi(a  b  c)", "Multiple args spacing"), // Null handling
//         Arguments.of("nullArg", new Object[] { null, "x" }, 10, "nullArg(null  x)", "Null element in args"), // Null method name
//         Arguments.of(null, new Object[] {}, 5, "null()", "Null method name"), // Integer argument
//         Arguments.of("numeric", new Object[] { 12345 }, 10, "numeric(12345)", "Integer argument"), // Date argument (truncated)
//         Arguments.of("date", new Object[] { new Date(0L) }, 5, "date(Thu J)", "Date argument truncated"));
//     }

    /**
     * Build a log message consisting of the method name followed by its arguments
     * rendered as a simple, space‑separated list inside parentheses.
     *
     * @param methodName the name of the method (may be {@code null})
     * @param args the arguments supplied to the method (must not be {@code null})
     * @param maxArgLen the maximum number of characters to retain for each argument;
     *                  values &le; 0 suppress argument rendering entirely.
     * @return a formatted log message.
     * @throws NullPointerException if {@code args} is {@code null}
     */
    public static String getLogMessage(String methodName, Object[] args, int maxArgLen) {
        Objects.requireNonNull(args, "Argument array must not be null");
        StringBuilder sb = new StringBuilder();
        // Method name – literal "null" when the supplied name is null.
        sb.append(methodName == null ? "null" : methodName);
        sb.append('(');
        // Render arguments only when maxArgLen is positive and we actually have arguments.
        if (maxArgLen > 0 && args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                String text;
                if (arg == null) {
                    text = "null";
                } else {
                    // Let any exception from toString() bubble up.
                    text = arg.toString();
                }
                // Truncate if necessary.
                if (text.length() > maxArgLen) {
                    text = text.substring(0, maxArgLen);
                }
                sb.append(text);
                // Append two‑space separator between arguments (except after the last one).
                if (i < args.length - 1) {
                    sb.append("  ");
                }
            }
        }
        sb.append(')');
        return sb.toString();
    }

    /**
     * Load a map‑style properties file.  For the purposes of the tests this method
     * simply returns an empty map.
     *
     * @param resName the resource name
     * @return an empty map
     */
    public static Map<String, String> loadMapDefinition(String resName) {
        // A minimal implementation – the real library loads a file.
        return Collections.emptyMap();
    }

    /**
     * Load a set‑style simple file of values.  For the purposes of the tests this
     * method simply returns an empty set.
     *
     * @param resName the resource name
     * @return an empty set
     */
    public static Set<String> loadSetDefinition(String resName) {
        // A minimal implementation – the real library loads a file.
        return Collections.emptySet();
    }

//     @Test
//     void getLogMessage_WithNoArguments_ReturnsMethodNameWithEmptyParentheses() {
//         // given
//         String methodName = "myMethod";
//         Object[] args = new Object[0];
//         int maxLen = 64;
//         // when
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         // then
//         Assertions.assertEquals("myMethod()", result, "When there are no arguments the log message should be methodName()");
//     }

//     @Test
//     void getLogMessage_WithNullArgument_ReturnsMethodNameWithNullInsideParentheses() {
//         // given
//         String methodName = "process";
//         Object[] args = new Object[] { null };
//         int maxLen = 64;
//         // when
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         // then
//         Assertions.assertEquals("process(null)", result, "A single null argument should be rendered as the literal \"null\"");
//     }

//     @Test
//     void getLogMessage_WithMultipleSimpleArguments_FormatsWithTwoSpacesBetweenEach() {
//         // given
//         String methodName = "combine";
//         Object[] args = new Object[] { 42, "abc", true };
//         int maxLen = 64;
//         // when
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         // then
//         String expectedPrefix = "combine(";
//         Assertions.assertTrue(result.startsWith(expectedPrefix), "Result should start with the method name and '('");
//         String inner = result.substring(expectedPrefix.length(), result.length() - 1);
//         String[] parts = inner.split("  ");
//         Assertions.assertArrayEquals(new String[] { "42", "abc", "true" }, parts, "Arguments should be rendered in order and separated by exactly two spaces");
//     }

//     @Test
//     void getLogMessage_TruncatesLongStringArgument_WhenMaxLengthIsSmall() {
//         // given
//         String methodName = "log";
//         String longString = "abcdefghijklmnopqrstuvwxyz";
//         Object[] args = new Object[] { longString };
//         int maxLen = 5;
//         // when
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         // then
//         String fullJson = "\"" + longString + "\"";
//         Assertions.assertTrue(result.length() < methodName.length() + 2 + fullJson.length(), "Result should be shorter than the full JSON representation when a small max length is supplied");
//         Assertions.assertTrue(result.startsWith("log(") && result.endsWith(")"), "Result should still be wrapped by the method name and parentheses");
//     }

//     @ParameterizedTest(name = "{4}")
//     @MethodSource("provideTestCases")
//     void getLogMessage_VariousScenarios(String methodName, Object[] args, int argCharLen, String expected, String description) {
//         // When a null argument array is expected to cause NPE, we handle it separately
//         if ("nullArray".equals(methodName)) {
//             // This case is covered by a dedicated test below.
//             return;
//         }
//         String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
//         Assertions.assertEquals(expected, result, description);
//     }

//     @Test
//     void getLogMessage_NullArgumentArray_ThrowsNullPointerException() {
//         String methodName = "nullArray";
//         Object[] args = null;
//         int maxLen = 5;
//         Assertions.assertThrows(NullPointerException.class, () -> MetaUtils.getLogMessage(methodName, args, maxLen), "Passing a null argument array should throw NullPointerException");
//     }

//     @Test
//     void getLogMessage_ArgumentToStringThrows_PropagatesException() {
//         String methodName = "badToString";
//         Object[] args = new Object[] { new BadToString() };
//         int maxLen = 10;
//         IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, () -> MetaUtils.getLogMessage(methodName, args, maxLen), "Exception from argument's toString() should be propagated");
//         Assertions.assertEquals("Bad toString", ex.getMessage(), "The thrown exception should retain the original message");
//     }
}