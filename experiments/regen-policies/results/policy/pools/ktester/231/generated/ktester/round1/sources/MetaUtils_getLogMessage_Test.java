package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MetaUtils_getLogMessage_Test {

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

    private static Stream<Arguments> provideNormalAndEdgeCases() {
        return Stream.of(// Normal behavior – typical arguments
        Arguments.of("Standard case with mixed simple arguments", "processData", new Object[] { "alpha", 123, true }, "processData(alpha, 123, true)"), Arguments.of("Two short string arguments", "save", new Object[] { "short", "anotherShort" }, "save(short, anotherShort)"), // Null method name handling
        Arguments.of("Null method name should be rendered as literal \"null\"", null, new Object[] { "alpha", 123 }, "null(alpha, 123)"), // Null args array handling
        Arguments.of("Null args array treated as empty list", "process", null, "process()"), // Empty args array
        Arguments.of("Empty args array produces empty parentheses", "execute", new Object[] {}, "execute()"), // Arguments containing null elements
        Arguments.of("Null element inside args rendered as \"null\"", "handle", new Object[] { null, "value" }, "handle(null, value)"));
    }

    private static Stream<Arguments> provideTruncationCases() {
        return Stream.of(Arguments.of("Argument longer than limit (10) is truncated with ellipsis", "compute", new Object[] { "veryLongArgumentString" }, 10, "compute(veryLong...)"), Arguments.of("Only second argument exceeds limit (5); first stays intact", "log", new Object[] { "short", "thisIsMuchLongerThanLimit" }, 5, "log(short, th...)"), Arguments.of("Zero argCharLen – each argument becomes empty string", "emptyArgs", new Object[] { "something", 42 }, 0, "emptyArgs(, )"), Arguments.of("Negative argCharLen treated as default (64) – no truncation", "defaultLen", new Object[] { "aVeryLongStringThatWouldNormallyBeTruncatedIfLimitWasLow" }, -5, "defaultLen(aVeryLongStringThatWouldNormallyBeTruncatedIfLimitWasLow)"));
    }

    private static Stream<Arguments> provideArrayAndCollectionCases() {
        return Stream.of(Arguments.of("Primitive array rendered as readable list", "processArray", new Object[] { new int[] { 1, 2, 3 } }, "processArray([1, 2, 3])"), Arguments.of("Object array rendered as readable list", "processArray", new Object[] { new String[] { "a", "b" } }, "processArray([a, b])"), Arguments.of("Collection argument rendered via its toString()", "processList", new Object[] { Arrays.asList("a", "b", "c") }, "processList([a, b, c])"));
    }

    @Test
    void getLogMessage_shouldIncludeMethodNameAndArgumentValues() {
        // GIVEN
        String methodName = "processData";
        Object[] args = new Object[] { 42, "sample", true };
        // WHEN
        String logMessage = MetaUtils.getLogMessage(methodName, args);
        // THEN
        assertNotNull(logMessage, "Log message must not be null");
        assertTrue(logMessage.contains(methodName), "Log message should contain the method name");
        // Verify that each argument's toString representation appears in the output
        for (Object arg : args) {
            assertTrue(logMessage.contains(String.valueOf(arg)), "Log message should contain argument value: " + arg);
        }
        // Basic format check – should look like methodName(arg1, arg2, …)
        assertTrue(logMessage.matches("^\\s*" + methodName + "\\s*\\(.*\\)\\s*$"), "Log message should follow the pattern methodName(arg1, arg2, …)");
    }

    @Test
    void getLogMessage_shouldHandleNullMethodNameGracefully() {
        // GIVEN
        String methodName = null;
        Object[] args = new Object[] { "value" };
        // WHEN
        String logMessage = MetaUtils.getLogMessage(methodName, args);
        // THEN
        assertNotNull(logMessage, "Log message must not be null even when method name is null");
        // When method name is null, the implementation typically uses the string "null"
        assertTrue(logMessage.startsWith("null(") || logMessage.startsWith("(null"), "Log message should indicate a null method name");
    }

    @Test
    void getLogMessage_shouldHandleNullArgsArrayGracefully() {
        // GIVEN
        String methodName = "noArgsMethod";
        Object[] args = null;
        // WHEN
        String logMessage = MetaUtils.getLogMessage(methodName, args);
        // THEN
        assertNotNull(logMessage, "Log message must not be null when args array is null");
        assertTrue(logMessage.startsWith(methodName + "()"), "Log message should show empty parentheses for null args");
    }

    @Test
    void getLogMessage_withCustomArgCharLen_shouldTruncateLongArgumentRepresentations() {
        // GIVEN
        String methodName = "heavyMethod";
        // Create a very long string argument
        String longString = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        Object[] args = new Object[] { longString };
        // we expect the argument representation to be truncated
        int maxLen = 10;
        // WHEN
        String logMessage = MetaUtils.getLogMessage(methodName, args, maxLen);
        // THEN
        assertNotNull(logMessage);
        // The argument part should be no longer than maxLen + a small overhead for the ellipsis
        // (implementation typically appends "…" or "...")
        int startIdx = logMessage.indexOf('(');
        int endIdx = logMessage.lastIndexOf(')');
        assertTrue(startIdx >= 0 && endIdx > startIdx, "Log message must contain parentheses");
        String argPortion = logMessage.substring(startIdx + 1, endIdx);
        // Remove possible ellipsis characters for length check
        String cleaned = argPortion.replace("…", "").replace("...", "");
        assertTrue(cleaned.length() <= maxLen, "Argument representation should be truncated to the specified length");
    }

    @Test
    void getLogMessage_shouldRepresentArrayArgumentsCorrectly() {
        // GIVEN
        String methodName = "arrayMethod";
        Object[] args = new Object[] { new int[] { 1, 2, 3 }, new String[] { "a", "b" } };
        // WHEN
        String logMessage = MetaUtils.getLogMessage(methodName, args);
        // THEN
        assertNotNull(logMessage);
        // The default toString of arrays is not very readable; MetaUtils is expected to
        // render them as a collection‑like representation.  We therefore check that the
        // output contains the individual element values.
        assertTrue(logMessage.contains("1") && logMessage.contains("2") && logMessage.contains("3"), "Log message should contain primitive array elements");
        assertTrue(logMessage.contains("a") && logMessage.contains("b"), "Log message should contain object array elements");
    }

    @Test
    void overloadedGetLogMessage_shouldDelegateToPrimaryImplementation() {
        // GIVEN
        String methodName = "delegateTest";
        Object[] args = new Object[] { "x", "y" };
        // same as the default used by the primary method
        int arbitraryLength = 64;
        // WHEN
        String logMessageDefault = MetaUtils.getLogMessage(methodName, args);
        String logMessageWithLength = MetaUtils.getLogMessage(methodName, args, arbitraryLength);
        // THEN
        assertEquals(logMessageDefault, logMessageWithLength, "Calling the overloaded method with the default length must produce the same result");
    }

    /**
     * Normal behavior – typical arguments, null method name, null args array,
     * empty args array and arguments containing null elements.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalAndEdgeCases")
    void getLogMessage_normalAndEdgeCases(String description, String methodName, Object[] args, String expected) {
        // WHEN
        String actual = MetaUtils.getLogMessage(methodName, args);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Tests that verify truncation behaviour when the supplied {@code argCharLen}
     * limits the length of each argument's string representation.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideTruncationCases")
    void getLogMessage_argumentTruncation(String description, String methodName, Object[] args, int argCharLen, String expected) {
        // WHEN
        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
        // THEN
        assertEquals(expected, actual, description);
    }

    /**
     * Tests that verify proper rendering of array and collection arguments.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideArrayAndCollectionCases")
    void getLogMessage_arrayAndCollectionRepresentation(String description, String methodName, Object[] args, String expected) {
        // WHEN
        String actual = MetaUtils.getLogMessage(methodName, args);
        // THEN
        assertEquals(expected, actual, description);
    }

    @Test
    void getLogMessage_argumentToStringThrowsRuntimeException() {
        // GIVEN
        String methodName = "testMethod";
        Object[] args = new Object[] { new ExceptionThrowingObject() };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MetaUtils.getLogMessage(methodName, args), "Expected RuntimeException to be propagated from argument's toString()");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getLogMessage_arrayArgumentWithThrowingElement() {
        // GIVEN
        String methodName = "testArray";
        Object[] args = new Object[] { new Object[] { new ExceptionThrowingObject() } };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MetaUtils.getLogMessage(methodName, args), "Expected RuntimeException to be propagated from array element's toString()");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getLogMessage_collectionArgumentWithThrowingElement() {
        // GIVEN
        String methodName = "testCollection";
        List<Object> list = new ArrayList<>();
        list.add(new ExceptionThrowingObject());
        Object[] args = new Object[] { list };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> MetaUtils.getLogMessage(methodName, args), "Expected RuntimeException to be propagated from collection element's toString()");
        assertEquals("boom", ex.getMessage());
    }
}
