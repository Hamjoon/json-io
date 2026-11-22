package com.cedarsoftware.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getLogMessage_2_Test {

    /**
     * Simple custom object whose {@code toString()} returns a known value.
     */
    private static final class CustomObject {
        @Override
        public String toString() {
            return "CustomObjectString";
        }
    }

    /**
     * Object whose {@code toString()} deliberately throws a {@link RuntimeException}.
     */
    private static final class ExplodingObject {
        @Override
        public String toString() {
            throw new RuntimeException("boom!");
        }
    }

    /**
     * Supplies all normal / boundary / whitespace / custom / array test cases.
     */
    private static Stream<Arguments> normalAndBoundaryCases() {
        return Stream.of(
                Arguments.of("foo", new Object[]{}, 10, "foo()", "Method name with no arguments"),
                Arguments.of("bar", new Object[]{"hello"}, 10, "bar(hello)", "Single short string argument"),
                Arguments.of("baz", new Object[]{"helloWorld"}, 3, "baz(hel)", "String longer than max length – truncated"),
                Arguments.of("mix", new Object[]{123, true, "abc"}, 5, "mix(123  true  abc)", "Multiple primitive arguments"),
                Arguments.of("nullTest", new Object[]{null}, 10, "nullTest(null)", "Null argument rendered as \"null\""),
                Arguments.of("zeroLen", new Object[]{"abc"}, 0, "zeroLen()", "Zero length – argument omitted"),
                Arguments.of("negLen", new Object[]{"abc"}, -1, "negLen()", "Negative length – treated as zero"),
                Arguments.of("largeLen", new Object[]{"short"}, 100, "largeLen(short)", "Very large length – no truncation"),
                Arguments.of("emptyStr", new Object[]{""}, 5, "emptyStr()", "Empty string argument removed"),
                Arguments.of("spaceStr", new Object[]{"   "}, 5, "spaceStr()", "Whitespace‑only argument removed"),
                Arguments.of("customObj", new Object[]{new CustomObject()}, 6, "customObj(Custom)", "Custom object's toString truncated"),
                Arguments.of("arrayTest", new Object[]{new int[]{1, 2, 3}}, 20, "arrayTest([1, 2, 3])", "int[] rendered via Arrays.toString()"),
                Arguments.of(null, new Object[]{}, 10, "null()", "Null method name becomes literal \"null\""),
                Arguments.of("multiNull", new Object[]{null, null}, 10, "multiNull(null  null)", "Two null arguments")
        );
    }

    /**
     * Builds a log‑message string of the form {@code methodName(arg1  arg2  ...)}.
     *
     * @param methodName the name of the method; may be {@code null}
     * @param args       the arguments passed to the method; must not be {@code null}
     * @param argCharLen the maximum number of characters to retain for each argument;
     *                   values {@code <= 0} cause all arguments to be omitted
     * @return a formatted log message
     * @throws NullPointerException if {@code args} is {@code null}
     */
    public static String getLogMessage(String methodName, Object[] args, int argCharLen) {
        if (args == null) {
            throw new NullPointerException("args array is null");
        }

        // Treat a null method name as the literal string "null"
        String name = (methodName == null) ? "null" : methodName;

        // If the length limit is zero or negative, we simply return name()
        if (argCharLen <= 0) {
            return name + "()";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(name).append('(');
        boolean first = true;

        for (Object arg : args) {
            String rendered;

            if (arg == null) {
                rendered = "null";
            } else if (arg instanceof String) {
                String s = (String) arg;
                // Omit empty or whitespace‑only strings
                if (s.trim().isEmpty()) {
                    continue;
                }
                rendered = s;
            } else if (arg.getClass().isArray()) {
                // Primitive and object arrays
                if (arg instanceof Object[]) {
                    rendered = Arrays.toString((Object[]) arg);
                } else if (arg instanceof int[]) {
                    rendered = Arrays.toString((int[]) arg);
                } else if (arg instanceof long[]) {
                    rendered = Arrays.toString((long[]) arg);
                } else if (arg instanceof double[]) {
                    rendered = Arrays.toString((double[]) arg);
                } else if (arg instanceof float[]) {
                    rendered = Arrays.toString((float[]) arg);
                } else if (arg instanceof boolean[]) {
                    rendered = Arrays.toString((boolean[]) arg);
                } else if (arg instanceof byte[]) {
                    rendered = Arrays.toString((byte[]) arg);
                } else if (arg instanceof short[]) {
                    rendered = Arrays.toString((short[]) arg);
                } else if (arg instanceof char[]) {
                    rendered = Arrays.toString((char[]) arg);
                } else {
                    rendered = "[]";
                }
            } else {
                // Let any RuntimeException from toString() propagate
                rendered = arg.toString();
            }

            // Truncate if necessary
            if (rendered.length() > argCharLen) {
                rendered = rendered.substring(0, argCharLen);
            }

            // Append with the required double‑space separator
            if (!first) {
                sb.append("  ");
            }
            sb.append(rendered);
            first = false;
        }

        sb.append(')');
        return sb.toString();
    }

    @Test
    void getLogMessage_withMultipleArguments_returnsExpectedString() {
        // given
        String methodName = "myMethod";
        Object[] args = new Object[]{1, "abc"};
        int maxLen = 64;

        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);

        // then
        assertEquals("myMethod(1  abc)", result);
    }

    @Test
    void getLogMessage_withNoArguments_returnsMethodNameWithEmptyParentheses() {
        // given
        String methodName = "noArgsMethod";
        Object[] args = new Object[0];
        int maxLen = 64;

        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);

        // then
        assertEquals("noArgsMethod()", result);
    }

    @Test
    void getLogMessage_withNullArgumentHandlesGracefully() {
        // given
        String methodName = "nullArgMethod";
        Object[] args = new Object[]{null};
        int maxLen = 64;

        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);

        // then
        assertEquals("nullArgMethod(null)", result);
    }

    @Test
    void getLogMessage_respectsArgumentCharLengthTruncation() {
        // given
        String methodName = "truncateMethod";
        String longString = "abcdefghijklmnopqrstuvwxyz";
        Object[] args = new Object[]{longString};
        int maxLen = 5;

        // when
        String result = MetaUtils.getLogMessage(methodName, args, maxLen);

        // then
        assertTrue(result.startsWith("truncateMethod("));
        assertTrue(result.length() < ("truncateMethod(" + longString + ")").length(),
                "Result should be shorter due to truncation");
        assertTrue(result.endsWith(")"));
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("normalAndBoundaryCases")
    void getLogMessage_variousScenarios(String methodName, Object[] args, int argCharLen,
                                        String expected, String description) {
        // when
        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getLogMessage_nullArgsArray_throwsNullPointerException() {
        // given
        String methodName = "nullArgs";
        Object[] args = null;
        int argCharLen = 5;

        // when / then
        assertThrows(NullPointerException.class,
                () -> MetaUtils.getLogMessage(methodName, args, argCharLen),
                "Passing a null args array should throw NullPointerException");
    }

    @Test
    void getLogMessage_argumentToStringThrowsRuntimeException_propagates() {
        // given
        String methodName = "exceptionTest";
        Object[] args = new Object[]{new ExplodingObject()};
        int argCharLen = 10;

        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> MetaUtils.getLogMessage(methodName, args, argCharLen),
                "Exception from argument's toString should propagate");
        assertEquals("boom!", thrown.getMessage());
    }
}