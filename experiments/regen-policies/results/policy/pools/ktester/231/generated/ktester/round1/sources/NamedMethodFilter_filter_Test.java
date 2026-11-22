package com.cedarsoftware.io.reflect.filters.method;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NamedMethodFilter_filter_Test {

    private NamedMethodFilter filter;

    private static final Class<?> EXPECTED_CLASS = String.class;

    private static final String EXPECTED_METHOD = "toString";

    @BeforeEach
    void setupBeforeEach() {
        // Create a filter instance with known values for each test.
        filter = new NamedMethodFilter(EXPECTED_CLASS, EXPECTED_METHOD);
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// Both arguments null → false (null‑check branch)
        Arguments.of(String.class, "myMethod", null, null, false, "Both arguments are null; should return false."), // Class null, method non‑null → false
        Arguments.of(String.class, "myMethod", null, "anyMethod", false, "Class argument is null; should return false."), // Method name null → false
        Arguments.of(String.class, "myMethod", String.class, null, false, "Method name argument is null; should return false."), // Exact match → true
        Arguments.of(String.class, "myMethod", String.class, "myMethod", true, "Both class and method name match; should return true."), // Class matches, method differs → false
        Arguments.of(String.class, "myMethod", String.class, "otherMethod", false, "Class matches but method name differs; should return false."), // Method matches, class differs → false
        Arguments.of(String.class, "myMethod", Integer.class, "myMethod", false, "Method name matches but class differs; should return false."), // Both differ → false
        Arguments.of(String.class, "myMethod", Integer.class, "otherMethod", false, "Both class and method name differ; should return false."));
    }

    private static Stream<Arguments> primitiveAndArrayProvider() {
        return Stream.of(// Primitive int match → true
        Arguments.of(int.class, "intMethod", int.class, "intMethod", true, "Primitive int class and matching method name; should return true."), // Primitive int, method differs → false
        Arguments.of(int.class, "intMethod", int.class, "otherMethod", false, "Primitive int class but different method name; should return false."), // String array match → true
        Arguments.of(String[].class, "arrayMethod", String[].class, "arrayMethod", true, "String[] class and matching method name; should return true."), // String array, method null → false
        Arguments.of(String[].class, "arrayMethod", String[].class, null, false, "String[] class with null method name; should return false."));
    }

    private static Stream<Arguments> emptyAndWhitespaceProvider() {
        return Stream.of(// Both empty strings → true
        Arguments.of(String.class, "", String.class, "", true, "Both filter and argument method names are empty strings; should return true."), // Both single space → true
        Arguments.of(String.class, " ", String.class, " ", true, "Both filter and argument method names are a single space; should return true."), // Filter empty, argument space → false
        Arguments.of(String.class, "", String.class, " ", false, "Filter method name empty, argument is a space; should return false."));
    }

    private static Stream<Arguments> internalNullFieldsProvider() {
        return Stream.of(// Internal clazz null → NPE on this.clazz.equals(...)
        Arguments.of(null, "myMethod", String.class, "myMethod", NullPointerException.class, "Internal clazz is null; invoking filter should throw NPE."), // Internal methodName null → NPE on this.methodName.equals(...)
        Arguments.of(String.class, null, String.class, "myMethod", NullPointerException.class, "Internal methodName is null; invoking filter should throw NPE."), // Both internal fields null → NPE regardless of arguments
        Arguments.of(null, null, Integer.class, "anyMethod", NullPointerException.class, "Both internal fields null; invoking filter should throw NPE."));
    }

    @Test
    void filter_returnsTrue_whenClassAndMethodMatch() {
        // given
        Class<?> clazz = EXPECTED_CLASS;
        String methodName = EXPECTED_METHOD;
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertTrue(result, "Filter should return true when both class and method name match");
    }

    @Test
    void filter_returnsFalse_whenClassIsNull() {
        // given
        Class<?> clazz = null;
        String methodName = EXPECTED_METHOD;
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertFalse(result, "Filter should return false when class argument is null");
    }

    @Test
    void filter_returnsFalse_whenMethodNameIsNull() {
        // given
        Class<?> clazz = EXPECTED_CLASS;
        String methodName = null;
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertFalse(result, "Filter should return false when method name argument is null");
    }

    @Test
    void filter_returnsFalse_whenClassDoesNotMatch() {
        // given
        // different from EXPECTED_CLASS
        Class<?> clazz = Integer.class;
        String methodName = EXPECTED_METHOD;
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertFalse(result, "Filter should return false when class does not match");
    }

    @Test
    void filter_returnsFalse_whenMethodNameDoesNotMatch() {
        // given
        Class<?> clazz = EXPECTED_CLASS;
        // different from EXPECTED_METHOD
        String methodName = "hashCode";
        // when
        boolean result = filter.filter(clazz, methodName);
        // then
        assertFalse(result, "Filter should return false when method name does not match");
    }

    /**
     * Branch‑coverage group – verifies all logical branches of the filter method.
     */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("branchCoverageProvider")
    void filter_branchCoverage(Class<?> internalClazz, String internalMethod, Class<?> argClazz, String argMethod, Object expected, String description) {
        NamedMethodFilter filter = new NamedMethodFilter(internalClazz, internalMethod);
        if (expected instanceof Boolean) {
            boolean result = filter.filter(argClazz, argMethod);
            assertEquals(expected, result, description);
        } else if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> filter.filter(argClazz, argMethod), description);
        }
    }

    /**
     * Primitive and array class handling.
     */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("primitiveAndArrayProvider")
    void filter_primitiveAndArray(Class<?> internalClazz, String internalMethod, Class<?> argClazz, String argMethod, Object expected, String description) {
        NamedMethodFilter filter = new NamedMethodFilter(internalClazz, internalMethod);
        if (expected instanceof Boolean) {
            boolean result = filter.filter(argClazz, argMethod);
            assertEquals(expected, result, description);
        } else {
            // No exception expectations in this group.
            fail("Unexpected expectation type");
        }
    }

    /**
     * Empty and whitespace method name handling.
     */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("emptyAndWhitespaceProvider")
    void filter_emptyAndWhitespace(Class<?> internalClazz, String internalMethod, Class<?> argClazz, String argMethod, Object expected, String description) {
        NamedMethodFilter filter = new NamedMethodFilter(internalClazz, internalMethod);
        if (expected instanceof Boolean) {
            boolean result = filter.filter(argClazz, argMethod);
            assertEquals(expected, result, description);
        } else {
            fail("Unexpected expectation type");
        }
    }

    /**
     * Internal fields being null – should result in NullPointerException when
     * the equals() call is reached.
     */
    @ParameterizedTest(name = "{index}: {5}")
    @MethodSource("internalNullFieldsProvider")
    void filter_internalNullFields(Class<?> internalClazz, String internalMethod, Class<?> argClazz, String argMethod, Class<? extends Throwable> expectedException, String description) {
        NamedMethodFilter filter = new NamedMethodFilter(internalClazz, internalMethod);
        assertThrows(expectedException, () -> filter.filter(argClazz, argMethod), description);
    }
}
