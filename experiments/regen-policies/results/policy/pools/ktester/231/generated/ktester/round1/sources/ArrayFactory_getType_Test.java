package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DayOfWeek;
import java.util.AbstractList;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayFactory_getType_Test {

    /**
     * Factory instance used in the tests.
     */
    private ArrayFactory<?> factory;

    /**
     * The class that was supplied to the factory constructor.
     */
    private Class<?> expectedType;

    @AfterEach
    void teardownAfterEach() {
        // Reset the fields to avoid accidental cross‑test contamination.
        factory = null;
        expectedType = null;
    }

    /**
     * Supplies the test data for {@link #getType_returnsExpectedClass(Class, Class, String)}.
     *
     * @return a stream of arguments: (constructor type, expected return, description)
     */
    private static Stream<Arguments> provideTypes() {
        return Stream.of(// Regular reference type
        Arguments.of(String.class, String.class, "Verify that getType() returns the exact Class object that was supplied to the ArrayFactory constructor for a regular reference type."), // Primitive array
        Arguments.of(int[].class, int[].class, "Check that getType() correctly returns an array Class object (primitive array) when the factory is created for int[]."), // Interface type
        Arguments.of(java.util.List.class, java.util.List.class, "Ensure that getType() works for an interface type; the method should simply return the Class object representing the interface."), // Primitive type constant (Integer.TYPE == int.class)
        Arguments.of(Integer.TYPE, int.class, "Validate that getType() returns the primitive Class object (int.class) when the factory is constructed with a primitive type constant."), // Null type (constructor permits null)
        Arguments.of(null, null, "Confirm the behavior when the factory is instantiated with a null type; getType() should return null without throwing an exception."), // Multi‑dimensional primitive array
        Arguments.of(int[][].class, int[][].class, "Verify that getType() returns a multi‑dimensional primitive array class correctly (int[][].class)."), // Multi‑dimensional object array
        Arguments.of(String[][].class, String[][].class, "Check that getType() returns a multi‑dimensional object array class correctly (String[][].class)."), // Enum type
        Arguments.of(DayOfWeek.class, DayOfWeek.class, "Ensure that getType() works for an enum type; it should simply return the enum's Class object."), // Annotation type
        Arguments.of(Override.class, Override.class, "Validate that getType() returns an annotation type's Class object correctly."), // Nested interface (Map.Entry)
        Arguments.of(Map.Entry.class, Map.Entry.class, "Confirm that getType() handles a nested interface (Map.Entry) and returns the exact Class object."), // Primitive double
        Arguments.of(double.class, double.class, "Test that getType() returns a primitive type class (double) when the factory is constructed with double.class."), // Wrapper class
        Arguments.of(Integer.class, Integer.class, "Check that getType() correctly returns the wrapper class (Integer.class) for a non‑primitive reference type."), // Abstract class
        Arguments.of(AbstractList.class, AbstractList.class, "Verify that getType() works for an abstract class; it should simply return the Class object representing the abstract type."), // Private static inner class (Collections.EmptyList) – use runtime class reference
        Arguments.of(Collections.EMPTY_LIST.getClass(), Collections.EMPTY_LIST.getClass(), "Ensure that getType() returns the Class object for a private static inner class (Collections.EmptyList)."), // Generic array (AtomicReference[])
        Arguments.of(AtomicReference[].class, AtomicReference[].class, "Validate that getType() correctly returns an array class whose component type is a generic class (AtomicReference[])."));
    }

    @Test
    void getType_returnsClassProvidedToConstructor_forObjectArray() {
        // GIVEN
        expectedType = String[].class;
        factory = new ArrayFactory<>(expectedType);
        // WHEN
        Class<?> actual = factory.getType();
        // THEN
        assertSame(expectedType, actual, "ArrayFactory.getType() should return the exact Class object supplied to the constructor");
    }

    @Test
    void getType_returnsClassProvidedToConstructor_forPrimitiveArray() {
        // GIVEN
        expectedType = int[].class;
        factory = new ArrayFactory<>(expectedType);
        // WHEN
        Class<?> actual = factory.getType();
        // THEN
        assertSame(expectedType, actual, "ArrayFactory.getType() must work with primitive array types as well");
    }

    @Test
    void getType_returnsClassProvidedToConstructor_forMultiDimensionalArray() {
        // GIVEN
        expectedType = double[][][].class;
        factory = new ArrayFactory<>(expectedType);
        // WHEN
        Class<?> actual = factory.getType();
        // THEN
        assertSame(expectedType, actual, "ArrayFactory.getType() should correctly handle multi‑dimensional arrays");
    }

    @Test
    void getType_isConsistentAcrossMultipleCalls() {
        // GIVEN
        expectedType = Character[].class;
        factory = new ArrayFactory<>(expectedType);
        // WHEN / THEN
        assertSame(expectedType, factory.getType(), "First call to getType() should return the expected class");
        assertSame(expectedType, factory.getType(), "Subsequent calls to getType() should return the same class instance");
    }

    /**
     * Parameterized test that covers every scenario described in the JSON test cases.
     *
     * @param type          the {@link Class} supplied to the {@link ArrayFactory} constructor
     * @param expected      the {@link Class} that {@code getType()} is expected to return
     * @param description   a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideTypes")
    void getType_returnsExpectedClass(Class<?> type, Class<?> expected, String description) {
        // GIVEN: a factory created with the supplied type (which may be {@code null})
        expectedType = expected;
        factory = new ArrayFactory<>(type);
        // WHEN: invoking the method under test
        Class<?> actual = factory.getType();
        // THEN: the returned class must match the expectation
        if (expected == null) {
            assertNull(actual, () -> "Expected getType() to return null when factory is constructed with null");
        } else {
            assertSame(expected, actual, () -> "Expected getType() to return the exact Class object supplied to the constructor");
        }
    }
}
