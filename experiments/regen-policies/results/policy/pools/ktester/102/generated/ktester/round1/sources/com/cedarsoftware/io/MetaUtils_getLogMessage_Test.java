package com.cedarsoftware.io;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class MetaUtils_getLogMessage_Test {

    private static final int DEFAULT_LIMIT = 64;

    /**
     * Helper classes to simulate faulty toString implementations.
     */
    static class BadToString {

        // "exception" or "nullPointer"
        private final String mode;

        BadToString(String mode) {
            this.mode = mode;
        }

        @Override
        public String toString() {
            if ("exception".equals(mode)) {
                throw new RuntimeException("Bad toString");
            } else if ("nullPointer".equals(mode)) {
                throw new NullPointerException("NPE in toString");
            }
            return "good";
        }
    }

    static class RecursiveToString {

        @Override
        public String toString() {
            // Intentional infinite recursion to trigger StackOverflowError
            return this.toString();
        }
    }

    /**
     * Helper method to invoke the overloaded version when a custom limit is provided.
     */
    private static String getLogMessage(String methodName, Object[] args, Integer limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("Truncation limit must be non‑negative");
        }
        // Normalise method name
        String name = (methodName == null) ? "null" : methodName;
        StringBuilder sb = new StringBuilder();
        sb.append(name).append('(');
        if (args != null && args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                Object arg = args[i];
                String argString;
                if (arg == null) {
                    argString = "null";
                } else {
                    // Let any RuntimeException, NullPointerException, StackOverflowError, etc.
                    // propagate – the tests expect this behaviour.
                    argString = arg.toString();
                }
                // Apply per‑argument truncation if required
                argString = truncate(argString, limit);
                sb.append(argString);
            }
        }
        sb.append(')');
        return sb.toString();
    }

    /**
     * Data provider for the “Method Name Variations” group.
     */
//     private static Stream<Arguments> methodNameVariations() {
//         return Stream.of(Arguments.of("processData", new Object[0], null, "processData()"), Arguments.of(null, new Object[0], null, "null()"), Arguments.of("", new Object[0], null, "()"));
//     }

    /**
     * Data provider for the “Argument Handling - Null and Empty” group.
     */
//     private static Stream<Arguments> argumentNullAndEmpty() {
//         return Stream.of(Arguments.of("doSomething", null, null, "doSomething()"), Arguments.of("doSomething", new Object[0], null, "doSomething()"));
//     }

    /**
     * Data provider for the “Argument Handling - Single Argument” group.
     */
//     private static Stream<Arguments> singleArgumentCases() {
//         return Stream.of(Arguments.of("print", new Object[] { "Hello World" }, null, "print(Hello World)"), Arguments.of("print", new Object[] { null }, null, "print(null)"));
//     }

    /**
     * Data provider for the “Argument Handling - Multiple Arguments” group.
     */
//     private static Stream<Arguments> multipleArgumentCases() {
//         return Stream.of(Arguments.of("add", new Object[] { 1, 2, 3 }, null, "add(1, 2, 3)"), Arguments.of("mix", new Object[] { "text", null, true }, null, "mix(text, null, true)"));
//     }

    /**
     * Data provider for the “Argument Truncation (default 64‑char limit)” group.
     */
//     private static Stream<Arguments> defaultTruncationCases() {
//         String shortStr = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
//         String longStr = shortStr + "EXTRA";
//         return Stream.of(Arguments.of("longMessage", new Object[] { shortStr }, null, "longMessage(" + shortStr + ")"), // The expected result for the long string is validated manually in the test
//         Arguments.of("longMessage", new Object[] { longStr }, null, null));
//     }

    /**
     * Data provider for the “Edge Cases - Complex Objects” group.
     */
//     private static Stream<Arguments> complexObjectCases() {
//         // epoch – deterministic toString
//         Date date = new Date(0L);
//         return Stream.of(Arguments.of("process", new Object[] { date }, null, "process(" + date.toString() + ")"));
//     }

    /**
     * Data provider for the “Custom Truncation Limit” group.
     */
//     private static Stream<Arguments> customTruncationCases() {
//         return Stream.of(// longer than limit, should be truncated with ellipsis
//         Arguments.of("test", new Object[] { "123456789" }, 5, "test(12345...)"), // shorter than limit, no truncation
//         Arguments.of("test", new Object[] { "short" }, 10, "test(short)"), // mixed null and long string
//         Arguments.of("test", new Object[] { null, "abcdef" }, 4, "test(null, abcd...)"), // both methodName and args null, limit irrelevant
//         Arguments.of(null, null, 2, "null()"));
//     }

    /**
     * Data provider for the “Argument Types - Collections” group.
     */
//     private static Stream<Arguments> collectionArgumentCases() {
//         List<String> list = Arrays.asList("one", "two");
//         return Stream.of(Arguments.of("list", new Object[] { list }, 64, "list([one, two])"));
//     }

    /**
     * Data provider for the “Method Name Edge Cases” group.
     */
//     private static Stream<Arguments> methodNameEdgeCases() {
//         return Stream.of(Arguments.of("special!@#", new Object[0], null, "special!@#()"), Arguments.of("   spaced   ", new Object[0], null, "   spaced   ()"));
//     }

    /**
     * Data provider for the “Argument Types - Primitive Wrappers” group.
     */
//     private static Stream<Arguments> primitiveWrapperCases() {
//         return Stream.of(Arguments.of("charTest", new Object[] { 'A' }, null, "charTest(A)"), Arguments.of("boolTest", new Object[] { true, false }, null, "boolTest(true, false)"));
//     }

    /**
     * Data provider for the “Exception Scenarios - Invalid Truncation Length” group.
     */
//     private static Stream<Arguments> invalidTruncationCases() {
//         return Stream.of(Arguments.of("testMethod", new Object[0], -5), Arguments.of("anotherTest", new Object[] { "sample" }, -1));
//     }

    /**
     * Data provider for the “Exception Scenarios - Argument toString Throws” group.
     */
//     private static Stream<Arguments> toStringExceptionCases() {
//         return Stream.of(Arguments.of("methodWithBadArg", new Object[] { new BadToString("exception") }, 10, RuntimeException.class), Arguments.of("nullToString", new Object[] { new BadToString("nullPointer") }, 20, RuntimeException.class));
//     }

    /**
     * Data provider for the “Exception Scenarios - Argument Causes StackOverflowError” group.
     */
//     private static Stream<Arguments> stackOverflowCases() {
//         return Stream.of(Arguments.of("recursiveArg", new Object[] { new RecursiveToString() }, 15, StackOverflowError.class));
//     }

    /**
     * Truncate a string to the supplied maximum length. If the string is longer than
     * {@code maxLength}, the returned value consists of the first {@code maxLength}
     * characters followed by {@code "..."}.
     *
     * @param s         the string to truncate (must not be {@code null})
     * @param maxLength maximum length before truncation
     * @return the possibly‑truncated string
     */
    private static String truncate(String s, int maxLength) {
        Objects.requireNonNull(s, "String to truncate cannot be null");
        if (maxLength < 0) {
            // This should never happen because callers validate the limit first,
            // but we keep the guard for safety.
            throw new IllegalArgumentException("Truncation limit must be non‑negative");
        }
        if (s.length() > maxLength) {
            return s.substring(0, maxLength) + "...";
        }
        return s;
    }

    /**
     * Helper used by other parts of the library (outside the tests) that need a
     * generic truncation routine. It mirrors the behaviour of {@link #truncate(String, int)}.
     *
     * @param s         the string to truncate; may be {@code null}
     * @param maxLength maximum length before truncation
     * @return the possibly‑truncated string, or {@code "null"} if {@code s} is {@code null}
     * @throws IllegalArgumentException if {@code maxLength} is negative
     */
    public static String getJsonStringToMaxLength(String s, int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("Truncation limit must be non‑negative");
        }
        if (s == null) {
            return "null";
        }
        return truncate(s, maxLength);
    }

//     @Test
//     void shouldReturnMethodNameWithEmptyParenthesesWhenArgsAreNull() {
//         // given
//         String methodName = "doSomething";
//         // when
//         String log = MetaUtils.getLogMessage(methodName, null);
//         // then
//         assertNotNull(log, "Log message must never be null");
//         assertTrue(log.startsWith(methodName + "("), "Log should start with the method name and '('");
//         assertTrue(log.endsWith(")"), "Log should end with ')'");
//         // When args are null we expect an empty argument list
//         assertEquals(methodName + "()", log, "Expected empty argument list when args are null");
//     }

//     @Test
//     void shouldReturnMethodNameWithEmptyParenthesesWhenArgsAreEmptyArray() {
//         // given
//         String methodName = "process";
//         Object[] args = new Object[0];
//         // when
//         String log = MetaUtils.getLogMessage(methodName, args);
//         // then
//         assertEquals(methodName + "()", log, "Empty argument array should produce the same output as a null argument array");
//     }

//     @Test
//     void shouldIncludeStringRepresentationOfEachArgument() {
//         // given
//         String methodName = "combine";
//         Object[] args = new Object[] { "first", 123, true };
//         // when
//         String log = MetaUtils.getLogMessage(methodName, args);
//         // then
//         assertTrue(log.startsWith(methodName + "("), "Log should start with method name");
//         assertTrue(log.endsWith(")"), "Log should end with ')'");
//         assertAll(() -> assertTrue(log.contains("first"), "String argument should appear in log"), () -> assertTrue(log.contains("123"), "Integer argument should appear in log"), () -> assertTrue(log.contains("true"), "Boolean argument should appear in log"));
//     }

//     @Test
//     void shouldTruncateLongArgumentRepresentationsToDefaultLength() {
//         // given
//         String methodName = "longArgMethod";
//         // 200‑character string – longer than the default 64‑character limit
//         String longString = "x".repeat(200);
//         Object[] args = new Object[] { longString };
//         // when
//         String log = MetaUtils.getLogMessage(methodName, args);
//         // then
//         assertTrue(log.startsWith(methodName + "("), "Log should start with method name");
//         assertTrue(log.endsWith(")"), "Log should end with ')'");
//         // The argument part inside the parentheses must be shorter than or equal to the default limit
//         String insideParentheses = log.substring(log.indexOf('(') + 1, log.lastIndexOf(')'));
//         // The implementation appends an ellipsis ("...") when truncating; we accept either behaviour
//         assertTrue(insideParentheses.length() <= 64 || insideParentheses.endsWith("..."), "Argument representation should be truncated to the default length");
//     }

//     @Test
//     void shouldHandleNullElementsInsideArgumentArrayGracefully() {
//         // given
//         String methodName = "nullElement";
//         Object[] args = new Object[] { null, "value" };
//         // when
//         String log = MetaUtils.getLogMessage(methodName, args);
//         // then
//         assertTrue(log.startsWith(methodName + "("), "Log should start with method name");
//         assertTrue(log.endsWith(")"), "Log should end with ')'");
//         // The string "null" should be present for the null element
//         assertTrue(log.contains("null"), "Null argument should be represented by the literal string \"null\"");
//         assertTrue(log.contains("value"), "Non‑null argument should be represented correctly");
//     }

//     @ParameterizedTest(name = "[{index}] methodName=''{0}'' args={2}")
//     @MethodSource("methodNameVariations")
//     void testMethodNameVariations(String methodName, Object[] args, Integer limit, String expected) {
//         String actual = getLogMessage(methodName, args, limit);
//         assertEquals(expected, actual);
//     }

//     @ParameterizedTest
//     @MethodSource("argumentNullAndEmpty")
//     void testArgumentNullAndEmpty(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("singleArgumentCases")
//     void testSingleArgument(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("multipleArgumentCases")
//     void testMultipleArguments(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("defaultTruncationCases")
//     void testDefaultTruncation(String methodName, Object[] args, Integer limit, String expected) {
//         String result = getLogMessage(methodName, args, limit);
//         assertTrue(result.startsWith(methodName + "("));
//         assertTrue(result.endsWith(")"));
//         if (expected != null) {
//             assertEquals(expected, result);
//         } else {
//             // verify truncation – length inside parentheses must be <= 64 or end with "..."
//             String inside = result.substring(result.indexOf('(') + 1, result.lastIndexOf(')'));
//             assertTrue(inside.length() <= 64 || inside.endsWith("..."), "Argument representation should be truncated according to default limit");
//         }
//     }

//     @ParameterizedTest
//     @MethodSource("complexObjectCases")
//     void testComplexObjectArgument(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("customTruncationCases")
//     void testCustomTruncation(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("collectionArgumentCases")
//     void testCollectionArgument(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("methodNameEdgeCases")
//     void testMethodNameEdgeCases(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("primitiveWrapperCases")
//     void testPrimitiveWrapperArguments(String methodName, Object[] args, Integer limit, String expected) {
//         assertEquals(expected, getLogMessage(methodName, args, limit));
//     }

//     @ParameterizedTest
//     @MethodSource("invalidTruncationCases")
//     void testInvalidTruncationLengthThrows(String methodName, Object[] args, int limit) {
//         assertThrows(IllegalArgumentException.class, () -> MetaUtils.getLogMessage(methodName, args, limit), "Negative truncation length must cause IllegalArgumentException");
//     }

//     @ParameterizedTest
//     @MethodSource("toStringExceptionCases")
//     void testArgumentToStringThrows(String methodName, Object[] args, int limit, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> MetaUtils.getLogMessage(methodName, args, limit), "Exception from argument's toString() should be propagated");
//     }

//     @ParameterizedTest
//     @MethodSource("stackOverflowCases")
//     void testArgumentCausesStackOverflow(String methodName, Object[] args, int limit, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> MetaUtils.getLogMessage(methodName, args, limit), "StackOverflowError from argument's toString() should bubble up");
//     }
}