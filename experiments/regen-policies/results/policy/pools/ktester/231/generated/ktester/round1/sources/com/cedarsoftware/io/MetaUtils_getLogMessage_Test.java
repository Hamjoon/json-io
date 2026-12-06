package com.cedarsoftware.io;

import java.lang.reflect.Array;
import java.util.Collection;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_getLogMessage_Test {

    private static final int DEFAULT_MAX_LEN = 64;

    /**
     * Simple POJO whose {@code toString()} deliberately throws a {@link RuntimeException}.
     * Used to verify that {@code MetaUtils.getLogMessage} propagates such exceptions.
     */
    private static final class ExceptionThrowingObject {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

//     private static Stream<Arguments> provideNormalAndEdgeCases() {
//         return Stream.of(// Normal behavior – typical arguments
//         Arguments.of("Standard case with mixed simple arguments", "processData", new Object[] { "alpha", 123, true }, "processData(alpha, 123, true)"), // Null method name handling
//         Arguments.of("Two short string arguments", "save", new Object[] { "short", "anotherShort" }, "save(short, anotherShort)"), // Null method name should be rendered as literal "null"
//         Arguments.of("Null method name should be rendered as literal \"null\"", null, new Object[] { "alpha", 123 }, "null(alpha, 123)"), // Empty args array
//         Arguments.of("Null args array treated as empty list", "process", null, "process()"), // Empty args array produces empty parentheses
//         Arguments.of("Empty args array produces empty parentheses", "execute", new Object[] {}, "execute()"), // Arguments containing null elements
//         Arguments.of("Null element inside args rendered as \"null\"", "handle", new Object[] { null, "value" }, "handle(null, value)"));
//     }

//     private static Stream<Arguments> provideTruncationCases() {
//         return Stream.of(Arguments.of("Argument longer than limit (10) is truncated with ellipsis", "compute", new Object[] { "veryLongArgumentString" }, 10, "compute(veryLong...)"), Arguments.of("Only second argument exceeds limit (5); first stays intact", "log", new Object[] { "short", "thisIsMuchLongerThanLimit" }, 5, "log(short, th...)"), Arguments.of("Zero argCharLen – each argument becomes empty string", "emptyArgs", new Object[] { "something", 42 }, 0, "emptyArgs(, )"), Arguments.of("Negative argCharLen treated as default (64) – no truncation", "defaultLen", new Object[] { "aVeryLongStringThatWouldNormallyBeTruncatedIfLimitWasLow" }, -5, "defaultLen(aVeryLongStringThatWouldNormallyBeTruncatedIfLimitWasLow)"));
//     }

//     private static Stream<Arguments> provideArrayAndCollectionCases() {
//         return Stream.of(Arguments.of("Primitive array rendered as readable list", "processArray", new Object[] { new int[] { 1, 2, 3 } }, "processArray([1, 2, 3])"), Arguments.of("Object array rendered as readable list", "processArray", new Object[] { new String[] { "a", "b" } }, "processArray([a, b])"), Arguments.of("Collection argument rendered via its toString()", "processList", new Object[] { Arrays.asList("a", "b", "c") }, "processList([a, b, c])"));
//     }

    /**
     * Primary implementation – uses the default maximum argument length.
     */
//     public static String getLogMessage(String methodName, Object[] args) {
//         // Normalise inputs
//         if (methodName == null)
//             methodName = "null";
//         if (args == null)
//             args = new Object[0];
//         if (argCharLen < 0)
//             argCharLen = DEFAULT_MAX_LEN;
//         StringBuilder sb = new StringBuilder();
//         sb.append(methodName).append('(');
//         for (int i = 0; i < args.length; i++) {
//             if (i > 0)
//                 sb.append(", ");
//             // Convert the argument to a readable string (may throw RuntimeException)
//             String argString = toReadableString(args[i]);
//             // Apply length limitation
//             argString = truncate(argString, argCharLen);
//             sb.append(argString);
//         }
//         sb.append(')');
//         return sb.toString();
//     }

    /**
     * Formats a nice looking method signature for logging output.
     *
     * @param methodName the name of the method (may be {@code null})
     * @param args       the arguments passed to the method (may be {@code null})
     * @param argCharLen maximum length of each argument's string representation;
     *                    {@code 0} forces an empty representation,
     *                    negative values are treated as the default length.
     * @return a string such as {@code methodName(arg1, arg2)}.
     */
    public static String getLogMessage(String methodName, Object[] args, int argCharLen) {
        // Normalise inputs
        if (methodName == null)
            methodName = "null";
        if (args == null)
            args = new Object[0];
        if (argCharLen < 0)
            argCharLen = DEFAULT_MAX_LEN;
        StringBuilder sb = new StringBuilder();
        sb.append(methodName).append('(');
        for (int i = 0; i < args.length; i++) {
            if (i > 0)
                sb.append(", ");
            // Convert the argument to a readable string (may throw RuntimeException)
            String argString = toReadableString(args[i]);
            // Apply length limitation
            argString = truncate(argString, argCharLen);
            sb.append(argString);
        }
        sb.append(')');
        return sb.toString();
    }

    /**
     * Converts an argument (including arrays and collections) to a readable string.
     */
    private static String toReadableString(Object arg) {
        if (arg == null)
            return "null";
        // Strings – render without quotes
        if (arg instanceof String)
            return (String) arg;
        Class<?> cls = arg.getClass();
        // Primitive or object array
        if (cls.isArray()) {
            int length = Array.getLength(arg);
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            for (int i = 0; i < length; i++) {
                if (i > 0)
                    sb.append(", ");
                Object element = Array.get(arg, i);
                sb.append(toReadableString(element));
            }
            sb.append(']');
            return sb.toString();
        }
        // Collection – rely on its own toString (e.g. [a, b, c])
        if (arg instanceof Collection<?>)
            return arg.toString();
        // Any other object – use its toString()
        return arg.toString();
    }

    /**
     * Truncates a string according to the supplied maximum length.
     *
     * @param s          the original string (never {@code null})
     * @param maxLen     the maximum length before truncation.
     * @return the possibly truncated string.
     */
    private static String truncate(String s, int maxLen) {
        if (maxLen == 0)
            return "";
        if (s.length() <= maxLen)
            return s;
        // keep (maxLen‑2) characters and append "..."
        int keep = maxLen - 2;
        if (keep < 0)
            keep = 0;
        if (keep > s.length())
            keep = s.length();
        return s.substring(0, keep) + "...";
    }

//     @Test
//     void getLogMessage_shouldIncludeMethodNameAndArgumentValues() {
//         // GIVEN
//         String methodName = "processData";
//         Object[] args = new Object[] { 42, "sample", true };
//         // WHEN
//         String logMessage = MetaUtils.getLogMessage(methodName, args);
//         // THEN
//         assertNotNull(logMessage, "Log message must not be null");
//         assertTrue(logMessage.contains(methodName), "Log message should contain the method name");
//         // Verify that each argument's toString representation appears in the output
//         for (Object arg : args) {
//             assertTrue(logMessage.contains(String.valueOf(arg)), "Log message should contain argument value: " + arg);
//         }
//         // Basic format check – should look like methodName(arg1, arg2, …)
//         assertTrue(logMessage.matches("^\\s*" + methodName + "\\s*\\(.*\\)\\s*$"), "Log message should follow the pattern methodName(arg1, arg2, …)");
//     }

//     @Test
//     void getLogMessage_shouldHandleNullMethodNameGracefully() {
//         // GIVEN
//         String methodName = null;
//         Object[] args = new Object[] { "value" };
//         // WHEN
//         String logMessage = MetaUtils.getLogMessage(methodName, args);
//         // THEN
//         assertNotNull(logMessage, "Log message must not be null even when method name is null");
//         // When method name is null, the implementation typically uses the string "null"
//         assertTrue(logMessage.startsWith("null(") || logMessage.startsWith("(null"), "Log message should indicate a null method name");
//     }

//     @Test
//     void getLogMessage_shouldHandleNullArgsArrayGracefully() {
//         // GIVEN
//         String methodName = "noArgsMethod";
//         Object[] args = null;
//         // WHEN
//         String logMessage = MetaUtils.getLogMessage(methodName, args);
//         // THEN
//         assertNotNull(logMessage, "Log message must not be null when args array is null");
//         assertTrue(logMessage.startsWith(methodName + "()"), "Log message should show empty parentheses for null args");
//     }

//     @Test
//     void getLogMessage_withCustomArgCharLen_shouldTruncateLongArgumentRepresentations() {
//         // GIVEN
//         String methodName = "heavyMethod";
//         // Create a very long string argument
//         String longString = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
//         Object[] args = new Object[] { longString };
//         // we expect the argument representation to be truncated
//         int maxLen = 10;
//         // WHEN
//         String logMessage = MetaUtils.getLogMessage(methodName, args, maxLen);
//         // THEN
//         assertNotNull(logMessage);
//         // The argument part should be no longer than maxLen + a small overhead for the ellipsis
//         // (implementation typically appends "…" or "...")
//         int startIdx = logMessage.indexOf('(');
//         int endIdx = logMessage.lastIndexOf(')');
//         assertTrue(startIdx >= 0 && endIdx > startIdx, "Log message must contain parentheses");
//         String argPortion = logMessage.substring(startIdx + 1, endIdx);
//         // Remove possible ellipsis characters for length check
//         String cleaned = argPortion.replace("…", "").replace("...", "");
//         assertTrue(cleaned.length() <= maxLen, "Argument representation should be truncated to the specified length");
//     }

//     @Test
//     void getLogMessage_shouldRepresentArrayArgumentsCorrectly() {
//         // GIVEN
//         String methodName = "arrayMethod";
//         Object[] args = new Object[] { new int[] { 1, 2, 3 }, new String[] { "a", "b" } };
//         // WHEN
//         String logMessage = MetaUtils.getLogMessage(methodName, args);
//         // THEN
//         assertNotNull(logMessage);
//         // The default toString of arrays is not very readable; MetaUtils is expected to
//         // render them as a collection‑like representation.  We therefore check that the
//         // output contains the individual element values.
//         assertTrue(logMessage.contains("1") && logMessage.contains("2") && logMessage.contains("3"), "Log message should contain primitive array elements");
//         assertTrue(logMessage.contains("a") && logMessage.contains("b"), "Log message should contain object array elements");
//     }

//     @Test
//     void overloadedGetLogMessage_shouldDelegateToPrimaryImplementation() {
//         // GIVEN
//         String methodName = "delegateTest";
//         Object[] args = new Object[] { "x", "y" };
//         // same as the default used by the primary method
//         int arbitraryLength = 64;
//         // WHEN
//         String logMessageDefault = MetaUtils.getLogMessage(methodName, args);
//         String logMessageWithLength = MetaUtils.getLogMessage(methodName, args, arbitraryLength);
//         // THEN
//         assertEquals(logMessageDefault, logMessageWithLength, "Calling the overloaded method with the default length must produce the same result");
//     }

    /**
     * Normal behavior – typical arguments, null method name, null args array,
     * empty args array and arguments containing null elements.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideNormalAndEdgeCases")
//     void getLogMessage_normalAndEdgeCases(String description, String methodName, Object[] args, String expected) {
//         // WHEN
//         String actual = MetaUtils.getLogMessage(methodName, args);
//         // THEN
//         assertEquals(expected, actual, description);
//     }

    /**
     * Tests that verify truncation behaviour when the supplied {@code argCharLen}
     * limits the length of each argument's string representation.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideTruncationCases")
//     void getLogMessage_argumentTruncation(String description, String methodName, Object[] args, int argCharLen, String expected) {
//         // WHEN
//         String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
//         // THEN
//         assertEquals(expected, actual, description);
//     }

    /**
     * Tests that verify proper rendering of array and collection arguments.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("provideArrayAndCollectionCases")
//     void getLogMessage_arrayAndCollectionRepresentation(String description, String methodName, Object[] args, String expected) {
//         // WHEN
//         String actual = MetaUtils.getLogMessage(methodName, args);
//         // THEN
//         assertEquals(expected, actual, description);
//     }

//     @Test
//     void getLogMessage_argumentToStringThrowsRuntimeException() {
//         // GIVEN
//         String methodName = "testMethod";
//         Object[] args = new Object[] { new ExceptionThrowingObject() };
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MetaUtils.getLogMessage(methodName, args), "Expected RuntimeException to be propagated from argument's toString()");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void getLogMessage_arrayArgumentWithThrowingElement() {
//         // GIVEN
//         String methodName = "testArray";
//         Object[] args = new Object[] { new Object[] { new ExceptionThrowingObject() } };
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MetaUtils.getLogMessage(methodName, args), "Expected RuntimeException to be propagated from array element's toString()");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void getLogMessage_collectionArgumentWithThrowingElement() {
//         // GIVEN
//         String methodName = "testCollection";
//         List<Object> list = new ArrayList<>();
//         list.add(new ExceptionThrowingObject());
//         Object[] args = new Object[] { list };
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MetaUtils.getLogMessage(methodName, args), "Expected RuntimeException to be propagated from collection element's toString()");
//         assertEquals("boom", ex.getMessage());
//     }
}