package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.Callable;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MetaUtils_safelyIgnoreException_Test {

    /**
     * Provides a stream of arguments covering all scenarios described in the
     * supplied JSON test matrix.  The fourth argument indicates whether the
     * expectation is object identity (assertSame) rather than equality
     * (assertEquals).
     */
    private static Stream<Arguments> safelyIgnoreExceptionProvider() {
        return Stream.of(// 1. Callable returns Integer 42, default 99 → expect 42
        Arguments.of((Callable<Integer>) () -> 42, 99, 42, false, "Callable returns 42; default ignored"), // 2. Callable throws checked Exception, default "default" → expect "default"
        Arguments.of((Callable<String>) () -> {
            throw new Exception("checked");
        }, "default", "default", false, "Checked Exception thrown; default returned"), // 3. Callable throws RuntimeException, default null → expect null
        Arguments.of((Callable<Object>) () -> {
            throw new RuntimeException("runtime");
        }, null, null, false, "RuntimeException thrown; null default returned"), // 4. Callable throws Error, default "fallback" → expect "fallback"
        Arguments.of((Callable<String>) () -> {
            throw new AssertionError("error");
        }, "fallback", "fallback", false, "Error thrown; fallback default returned"), // 5. Callable throws custom Throwable, default 123L → expect 123L
        // Callable's call method can only throw Exception, so we wrap the Throwable
        Arguments.of((Callable<Long>) () -> {
            throw new RuntimeException(new Throwable("boom"));
        }, 123L, 123L, false, "Throwable thrown; long default returned"), // 6. Callable returns null, default "nonNullDefault" → expect null
        Arguments.of((Callable<Object>) () -> null, "nonNullDefault", null, false, "Callable returns null; null result returned"), // 7. Callable throws Exception, default null → expect null
        Arguments.of((Callable<Object>) () -> {
            throw new Exception("boom");
        }, null, null, false, "Exception thrown; null default returned"), // 8. Callable returns Date, default other Date → expect callable's Date
        Arguments.of((Callable<Date>) () -> new Date(123456789L), new Date(0L), new Date(123456789L), false, "Callable returns specific Date; that instance returned"), // 9. Callable throws AssertionError, default "assertFallback" → expect "assertFallback"
        Arguments.of((Callable<String>) () -> {
            throw new AssertionError("boom");
        }, "assertFallback", "assertFallback", false, "AssertionError thrown; fallback string returned"), // 10. Callable throws InterruptedException, default 0 → expect 0
        Arguments.of((Callable<Integer>) () -> {
            throw new InterruptedException("interrupted");
        }, 0, 0, false, "InterruptedException thrown; integer default returned"), // 11. Callable returns null, default null → expect null
        Arguments.of((Callable<Object>) () -> null, null, null, false, "Both callable result and default are null"), // 12. Callable returns List.of("a","b"), default new ArrayList<>() → expect the List result (same instance)
        Arguments.of((Callable<List<String>>) () -> List.of("a", "b"), new ArrayList<>(), List.of("a", "b"), true, "Callable returns immutable list; that exact instance returned"), // 13. Callable throws RuntimeException, default singleton list → expect default list (same instance)
        Arguments.of((Callable<List<String>>) () -> {
            throw new RuntimeException("fail");
        }, Collections.singletonList("fallback"), Collections.singletonList("fallback"), true, "Callable throws; default singleton list returned"), // 14. Callable returns Boolean.TRUE, default Boolean.FALSE → expect true
        Arguments.of((Callable<Boolean>) () -> Boolean.TRUE, Boolean.FALSE, true, false, "Callable returns Boolean.TRUE; default ignored"), // 15. Callable is null, default "fallbackValue" → expect "fallbackValue"
        Arguments.of((Callable<String>) null, "fallbackValue", "fallbackValue", false, "Null callable; fallback string returned"), // 16. Callable is null, default null → expect null
        Arguments.of((Callable<Object>) null, null, null, false, "Null callable and null default; null returned"));
    }

    @Test
    @DisplayName("safelyIgnoreException returns callable result when no exception is thrown")
    void safelyIgnoreException_ReturnsCallableResult() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        Callable<String> callable = mock(Callable.class);
        String expected = "success";
        when(callable.call()).thenReturn(expected);
        String defaultValue = "fallback";
        // WHEN
        String actual = MetaUtils.safelyIgnoreException(callable, defaultValue);
        // THEN
        assertEquals(expected, actual, "The method should return the callable's result when no exception occurs");
        verify(callable, times(1)).call();
    }

    @Test
    @DisplayName("safelyIgnoreException returns default value when callable throws")
    void safelyIgnoreException_ReturnsDefaultOnException() throws Exception {
        // GIVEN
        @SuppressWarnings("unchecked")
        Callable<Integer> callable = mock(Callable.class);
        when(callable.call()).thenThrow(new RuntimeException("boom"));
        Integer defaultValue = 42;
        // WHEN
        Integer actual = MetaUtils.safelyIgnoreException(callable, defaultValue);
        // THEN
        assertEquals(defaultValue, actual, "The method should return the supplied default when the callable throws");
        verify(callable, times(1)).call();
    }

    @Test
    @DisplayName("safelyIgnoreException returns default value when callable is null")
    void safelyIgnoreException_NullCallableReturnsDefault() {
        // GIVEN
        Callable<Object> callable = null;
        Object defaultValue = new Object();
        // WHEN
        Object actual = MetaUtils.safelyIgnoreException(callable, defaultValue);
        // THEN
        // A NullPointerException would be thrown inside the method; it is caught and default returned
        assertSame(defaultValue, actual, "When the callable is null, the default value should be returned");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("safelyIgnoreExceptionProvider")
    void safelyIgnoreException_VariousScenarios(Callable<?> callable, Object defaultValue, Object expected, boolean sameInstance, String description) {
        // WHEN
        // Use a raw Callable to avoid generic type‑inference problems
        Object actual = MetaUtils.safelyIgnoreException((Callable) callable, defaultValue);
        // THEN
        if (sameInstance) {
            assertSame(expected, actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}
