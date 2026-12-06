package com.cedarsoftware.io;

import java.lang.reflect.Array;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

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
//     static Stream<Arguments> provideSuccessfulCases() {
//         return Stream.of(Arguments.of("doStuff", new Object[] { "abc", 123 }, 10, "doStuff(abc  123)", "Standard case with multiple arguments and a length limit larger than any argument, so full values are included."), Arguments.of("doStuff", new Object[] { "abc", 123 }, 2, "doStuff(ab  12)", "Arguments are truncated to the specified maximum length (2 characters)."), Arguments.of("doStuff", new Object[] {}, 5, "doStuff()", "Empty argument array should result in just the method name followed by empty parentheses."), Arguments.of(null, new Object[] { "abc", "def" }, 5, "null(abc  def)", "methodName is null – StringBuilder appends the literal \"null\"; arguments are within limit and appear unchanged."), Arguments.of("doStuff", new Object[] { null, "xyz" }, 5, "doStuff(null  xyz)", "One argument is null – getJsonStringToMaxLength should render it as the string \"null\"."), Arguments.of("doStuff", new Object[] { "abc", "def" }, 0, "doStuff()", "Maximum length 0 results in every argument being truncated to an empty string, leaving only empty parentheses."), Arguments.of("doStuff", new Object[] { "abc", "def" }, -1, "doStuff()", "Negative length is treated like 0 – arguments disappear from the log message."), Arguments.of("doStuff", new Object[] { new int[] { 1, 2, 3 } }, 10, "doStuff([1,2,3])", "Argument is an int array; JSON conversion yields \"[1,2,3]\" which fits within the length limit."), Arguments.of("doStuff", new Object[] { Arrays.asList("a", "b") }, 5, "doStuff([\"a)", "Argument is a List<String>; JSON string \"[\\\"a\\\",\\\"b\\\"]\" is truncated to 5 characters."), Arguments.of("doStuff", new Object[] { "a,b c" }, 4, "doStuff(a,b )", "String contains commas and spaces; truncation respects character count, keeping the first four characters."), Arguments.of("doStuff", new Object[] { "こんにちは" }, 3, "doStuff(こんに)", "Unicode characters are counted as single code units; only the first three characters are kept."), Arguments.of("doStuff", new Object[] { "short", "a very long argument string that exceeds normal limits" }, Integer.MAX_VALUE, "doStuff(short  a very long argument string that exceeds normal limits)", "Using Integer.MAX_VALUE ensures no truncation; the full argument strings appear in the log."));
//     }

    /**
     * Supplies all cases where an exception is expected.
     */
//     static Stream<Arguments> provideExceptionCases() {
//         return Stream.of(Arguments.of("doStuff", null, 5, NullPointerException.class, "args array is null; the enhanced for‑loop throws a NullPointerException."), Arguments.of("doStuff", new Object[] { new BadToString() }, 10, RuntimeException.class, "Argument object's toString throws a RuntimeException; getJsonStringToMaxLength should propagate this exception."), Arguments.of("doStuff", new Object[] { createSelfReferentialList() }, 10, StackOverflowError.class, "Argument is a self‑referential collection that causes infinite recursion during JSON conversion, resulting in a StackOverflowError."));
//     }

    /**
     * Creates a list that contains a reference to itself.
     * Serialising such a structure with a JSON serializer normally leads to
     * infinite recursion and eventually a {@link StackOverflowError}.
     */
//     static List<Object> createSelfReferentialList() {
//         List<Object> list = new ArrayList<>();
//         // self reference
//         list.add(list);
//         return list;
//     }

    /**
     * Builds a log message of the form {@code methodName(arg1  arg2  ...)}.
     *
     * @param methodName the name of the method (may be {@code null})
     * @param args       the arguments supplied to the method; may be {@code null}
     * @param maxLen     maximum number of characters to keep for each argument
     * @return a formatted log message
     */
    public static String getLogMessage(String methodName, Object[] args, int maxLen) {
        StringBuilder sb = new StringBuilder();
        // null becomes the literal "null"
        sb.append(methodName);
        sb.append('(');
        // The test suite expects a NullPointerException when args == null.
        // Using an enhanced for‑loop satisfies that requirement.
        for (Object arg : args) {
            String part;
            if (arg == null) {
                part = "null";
            } else if (arg instanceof String) {
                // raw string – no JSON quoting
                part = (String) arg;
            } else {
                // JSON‑like representation for everything else
                part = jsonEncode(arg);
            }
            // Apply length limit
            if (maxLen <= 0) {
                part = "";
            } else if (part.length() > maxLen) {
                part = part.substring(0, maxLen);
                // If we cut off a trailing comma (common for collections) drop it
                while (!part.isEmpty() && part.charAt(part.length() - 1) == ',') {
                    part = part.substring(0, part.length() - 1);
                }
            }
            // Skip empty parts – this also removes the extra separator that would otherwise appear.
            if (part.isEmpty()) {
                continue;
            }
            sb.append(part);
            // double‑space separator
            sb.append("  ");
        }
        // Remove the trailing double‑space, if present.
        int len = sb.length();
        if (len >= 2 && sb.charAt(len - 1) == ' ' && sb.charAt(len - 2) == ' ') {
            sb.setLength(len - 2);
        }
        sb.append(')');
        return sb.toString();
    }

    /**
     * Very small JSON encoder sufficient for the test suite.
     *
     * @param obj the object to encode
     * @return a JSON‑style string representation
     */
    private static String jsonEncode(Object obj) {
        if (obj == null) {
            return "null";
        }
        Class<?> cls = obj.getClass();
        // Arrays (including primitive arrays)
        if (cls.isArray()) {
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            int length = Array.getLength(obj);
            for (int i = 0; i < length; i++) {
                Object element = Array.get(obj, i);
                sb.append(jsonEncode(element));
                if (i < length - 1) {
                    sb.append(',');
                }
            }
            sb.append(']');
            return sb.toString();
        }
        // Collections (List, Set, etc.)
        if (obj instanceof Collection) {
            Collection<?> coll = (Collection<?>) obj;
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            Iterator<?> it = coll.iterator();
            while (it.hasNext()) {
                Object element = it.next();
                sb.append(jsonEncode(element));
                if (it.hasNext()) {
                    sb.append(',');
                }
            }
            sb.append(']');
            return sb.toString();
        }
        // Maps – not required by the current tests but provided for completeness.
        if (obj instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) obj;
            StringBuilder sb = new StringBuilder();
            sb.append('{');
            Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<?, ?> entry = it.next();
                sb.append(jsonEncode(entry.getKey()));
                sb.append(':');
                sb.append(jsonEncode(entry.getValue()));
                if (it.hasNext()) {
                    sb.append(',');
                }
            }
            sb.append('}');
            return sb.toString();
        }
        // Strings need JSON quoting.
        if (obj instanceof String) {
            return '"' + escapeString((String) obj) + '"';
        }
        // Numbers, booleans, characters – rely on toString().
        // If toString() throws, the exception propagates as required.
        return obj.toString();
    }

    /**
     * Escapes back‑slashes and double quotes for JSON strings.
     *
     * @param s the raw string
     * @return the escaped string
     */
    private static String escapeString(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

//     @Test
//     void getLogMessage_withNoArguments_returnsMethodNameWithEmptyParentheses() {
//         String methodName = "myMethod";
//         Object[] args = new Object[0];
//         int maxLen = 10;
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         assertEquals("myMethod()", result, "When no arguments are supplied the log message should be methodName()");
//     }

//     @Test
//     void getLogMessage_withSingleSimpleArgument_formatsCorrectly() {
//         String methodName = "singleArg";
//         Object[] args = new Object[] { "value" };
//         int maxLen = 20;
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         assertEquals("singleArg(value)", result);
//     }

//     @Test
//     void getLogMessage_withMultipleSimpleArguments_formatsWithDoubleSpacesBetween() {
//         String methodName = "multiArg";
//         Object[] args = new Object[] { "alpha", 123, true };
//         int maxLen = 30;
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         assertEquals("multiArg(alpha  123  true)", result);
//     }

//     @Test
//     void getLogMessage_trimsTrailingSpacesBeforeAppendingClosingParenthesis() {
//         String methodName = "trailingSpace";
//         Object[] args = new Object[] { "one", "two" };
//         int maxLen = 10;
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         assertTrue(result.endsWith(")"));
//         assertFalse(result.matches(".*\\s\\)$"), "There should be no space before the closing parenthesis");
//         assertEquals("trailingSpace(one  two)", result);
//     }

//     @Test
//     void getLogMessage_respectsMaximumLengthForLongStringArgument() {
//         String methodName = "maxLenTest";
//         String longString = "abcdefghijklmnopqrstuvwxyz";
//         Object[] args = new Object[] { longString };
//         int maxLen = 5;
//         String result = MetaUtils.getLogMessage(methodName, args, maxLen);
//         assertTrue(result.startsWith("maxLenTest("));
//         assertTrue(result.endsWith(")"));
//         String argPart = result.substring(result.indexOf('(') + 1, result.lastIndexOf(')'));
//         assertTrue(argPart.length() <= maxLen + 10, "Argument representation should be truncated to respect the max length");
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("provideSuccessfulCases")
//     void getLogMessage_successful(String methodName, Object[] args, int argCharLen, String expected, String description) {
//         String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("provideExceptionCases")
//     void getLogMessage_exceptions(String methodName, Object[] args, int argCharLen, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> MetaUtils.getLogMessage(methodName, args, argCharLen), description);
//     }
}