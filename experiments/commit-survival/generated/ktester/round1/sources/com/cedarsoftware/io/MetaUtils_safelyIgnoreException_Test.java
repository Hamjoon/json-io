package com.cedarsoftware.io;

import java.util.concurrent.Callable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MetaUtils_safelyIgnoreException_Test {

    /**
     * Executes the supplied {@link Callable} and returns its result. If the callable
     * is {@code null} or throws any {@link Throwable}, the provided {@code defaultValue}
     * is returned. The method deliberately returns the exact value produced by the
     * callable – even if that value is {@code null} – and never creates a copy of
     * the result or the default value.
     *
     * @param callable     the operation to execute; may be {@code null}
     * @param defaultValue the value to return when the callable cannot be executed
     * @param <T>          the type of the value
     * @return the result of {@code callable.call()} or {@code defaultValue} if an
     *         exception occurs (or if {@code callable} is {@code null})
     */
    public static <T> T safelyIgnoreException(Callable<T> callable, T defaultValue) {
        if (callable == null) {
            return defaultValue;
        }
        try {
            // Call once – the result (including {@code null}) is returned directly.
            return callable.call();
        } catch (Throwable ignored) {
            // Swallow any exception/error and fall back to the supplied default.
            return defaultValue;
        }
    }

    /**
     * Provides a stream of arguments covering a variety of scenarios for
     * {@link MetaUtils#safelyIgnoreException(Callable, Object)}.
     */
    private static Stream<Arguments> safelyIgnoreExceptionProvider() {
        return Stream.of(// Callable returns 42, default 99 → expect 42
        Arguments.of((Callable<Integer>) () -> 42, 99, 42, false, "Callable returns 42; default ignored"), // Callable throws checked Exception, default "default" → expect default
        Arguments.of((Callable<String>) () -> {
            throw new Exception("checked");
        }, "default", "default", false, "Checked Exception thrown; default returned"), // Callable throws RuntimeException, default null → expect null
        Arguments.of((Callable<Object>) () -> {
            throw new RuntimeException("runtime");
        }, null, null, false, "RuntimeException thrown; null default returned"), // Callable throws AssertionError, default "fallback" → expect fallback
        Arguments.of((Callable<String>) () -> {
            throw new AssertionError("error");
        }, "fallback", "fallback", false, "Error thrown; fallback default returned"), // Callable returns null, default "nonNullDefault" → expect null
        Arguments.of((Callable<Object>) () -> null, "nonNullDefault", null, false, "Callable returns null; null result returned"), // Callable returns Date, default other Date → expect callable's Date
        Arguments.of((Callable<Date>) () -> new Date(123456789L), new Date(0L), new Date(123456789L), false, "Callable returns specific Date; that instance returned"), // Callable returns immutable list; that exact instance returned
        Arguments.of((Callable<List<String>>) () -> List.of("a", "b"), new ArrayList<>(), List.of("a", "b"), true, "Callable returns immutable list; that exact instance returned"), // Callable throws RuntimeException, default singleton list → expect default list (same instance)
        Arguments.of((Callable<List<String>>) () -> {
            throw new RuntimeException("fail");
        }, Collections.singletonList("fallback"), Collections.singletonList("fallback"), true, "Callable throws; default singleton list returned"), // Callable returns Boolean.TRUE, default Boolean.FALSE → expect true
        Arguments.of((Callable<Boolean>) () -> Boolean.TRUE, Boolean.FALSE, true, false, "Callable returns Boolean.TRUE; default ignored"), // Callable is null, default "fallbackValue" → expect fallbackValue
        Arguments.of((Callable<String>) null, "fallbackValue", "fallbackValue", false, "Null callable; fallback string returned"));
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
        assertSame(defaultValue, actual, "When the callable is null, the default value should be returned");
    }

    @ParameterizedTest(name = "{4}")
    @MethodSource("safelyIgnoreExceptionProvider")
    void safelyIgnoreException_VariousScenarios(Callable<?> callable, Object defaultValue, Object expected, boolean sameInstance, String description) {
        // WHEN
        Object actual = MetaUtils.safelyIgnoreException((Callable) callable, defaultValue);
        // THEN
        if (sameInstance) {
            assertSame(expected, actual, description);
        } else {
            assertEquals(expected, actual, description);
        }
    }
}
