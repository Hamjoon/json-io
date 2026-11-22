package com.cedarsoftware.io.reflect.filters.method;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class NamedMethodFilter_filter_Test {

    /**
     * The class that the filter is configured to accept.
     */
    private static Class<?> EXPECTED_CLASS;

    /**
     * The method name that the filter is configured to accept.
     */
    private static String EXPECTED_METHOD_NAME;

    /**
     * Instance under test.
     */
    private NamedMethodFilter filter;

    @BeforeAll
    static void setupBeforeAll() {
        // Deterministic values used by the majority of tests.
        EXPECTED_CLASS = String.class;
        EXPECTED_METHOD_NAME = "toString";
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh filter for each test to guarantee isolation.
        filter = new NamedMethodFilter(EXPECTED_CLASS, EXPECTED_METHOD_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up, but reset the reference for clarity.
        filter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear static test data.
        EXPECTED_CLASS = null;
        EXPECTED_METHOD_NAME = null;
    }

    private static Stream<Arguments> basicScenarioProvider() {
        return Stream.of(// Both match → true
        Arguments.of(String.class, "toString", true), // Class matches, method differs → false
        Arguments.of(String.class, "hashCode", false), // Method matches, class differs → false
        Arguments.of(Integer.class, "toString", false), // Neither matches → false
        Arguments.of(Integer.class, "hashCode", false), // Method name argument is null → false (no exception)
        Arguments.of(String.class, null, false), // Class argument is null → false (no exception)
        Arguments.of(null, "toString", false));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Empty method name matches empty string
        Arguments.of(String.class, "", String.class, "", true), // Case‑sensitive mismatch
        Arguments.of(String.class, "toString", String.class, "ToString", false), // Primitive class match
        Arguments.of(int.class, "intValue", int.class, "intValue", true), // Array class match
        Arguments.of(String[].class, "clone", String[].class, "clone", true), // Superclass vs subclass mismatch (strict Class.equals)
        Arguments.of(java.util.AbstractList.class, "size", java.util.ArrayList.class, "size", false), // Both arguments null (internal fields non‑null) → false
        Arguments.of(String.class, "toString", null, null, false), // Whitespace method name differs → false
        Arguments.of(String.class, "toString", String.class, "   ", false), // Method name contains a null character → false
        Arguments.of(String.class, "toString", String.class, "toString\u0000", false));
    }

    private static Stream<Arguments> nullInternalProvider() {
        return Stream.of(// internal clazz = null
        Arguments.of(null, "toString", String.class, "toString"), // internal methodName = null
        Arguments.of(Integer.class, null, Integer.class, "intValue"), // both internal fields null
        Arguments.of(null, null, null, null));
    }

    @Test
    void filter_ReturnsTrue_WhenClassAndMethodMatch() {
        // given
        Class<?> clazz = EXPECTED_CLASS;
        String methodName = EXPECTED_METHOD_NAME;
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertTrue(result, "Filter should return true when both class and method name match");
    }

    @Test
    void filter_ReturnsFalse_WhenClassMatchesButMethodDiffers() {
        // given
        Class<?> clazz = EXPECTED_CLASS;
        // different method name
        String methodName = "hashCode";
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertFalse(result, "Filter should return false when method name differs");
    }

    @Test
    void filter_ReturnsFalse_WhenMethodMatchesButClassDiffers() {
        // given
        // different class
        Class<?> clazz = Integer.class;
        String methodName = EXPECTED_METHOD_NAME;
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertFalse(result, "Filter should return false when class differs");
    }

    @Test
    void filter_ReturnsFalse_WhenNeitherClassNorMethodMatch() {
        // given
        Class<?> clazz = Integer.class;
        String methodName = "hashCode";
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertFalse(result, "Filter should return false when neither class nor method name match");
    }

    /**
     * Parameterized test covering the four logical possibilities described in the original
     * test class plus the null‑argument variations.
     */
    @ParameterizedTest(name = "{index}: clazz={0}, methodName={1} → expected={2}")
    @MethodSource("basicScenarioProvider")
    void filter_BasicScenarios(Class<?> clazz, String methodName, boolean expected) {
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertEquals(expected, result, () -> String.format("filter.filter(%s, %s) should be %s", clazz, methodName, expected));
    }

    /**
     * Parameterized test that builds a filter with the required internal state
     * for each edge‑case and then invokes {@code filter()} with the supplied arguments.
     */
    @ParameterizedTest(name = "{index}: internalClazz={0}, internalMethod={1}, inputClazz={2}, inputMethod={3} → expected={4}")
    @MethodSource("edgeCaseProvider")
    void filter_EdgeCases(Class<?> internalClazz, String internalMethod, Class<?> inputClazz, String inputMethod, boolean expected) {
        // Arrange: create a filter with the specified internal configuration.
        NamedMethodFilter edgeFilter = new NamedMethodFilter(internalClazz, internalMethod);
        // Act
        boolean result = edgeFilter.filter(inputClazz, inputMethod);
        // Assert
        assertEquals(expected, result, () -> String.format("Filter(%s,%s).filter(%s,%s) expected %s but got %s", internalClazz, internalMethod, inputClazz, inputMethod, expected, result));
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the filter’s internal
     * {@code clazz} or {@code methodName} field is {@code null}.
     */
    @ParameterizedTest(name = "{index}: internalClazz={0}, internalMethod={1}, inputClazz={2}, inputMethod={3}")
    @MethodSource("nullInternalProvider")
    void filter_InternalNullFields_ThrowsNPE(Class<?> internalClazz, String internalMethod, Class<?> inputClazz, String inputMethod) {
        // Arrange: construct a filter with a null internal field.
        NamedMethodFilter nullFilter = new NamedMethodFilter(internalClazz, internalMethod);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> nullFilter.filter(inputClazz, inputMethod), () -> String.format("Expected NPE when filter has internal clazz=%s, method=%s", internalClazz, internalMethod));
    }
}
