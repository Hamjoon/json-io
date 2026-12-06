package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DayOfWeek;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ArrayFactory_getType_Test {

    /**
     * The factory under test – created for each test case.
     */
    private ArrayFactory<?> factory;

    /**
     * The class that will be supplied to the factory constructor.
     */
    private Class<?> suppliedClass;

    /**
     * Simple user‑defined class used in one of the test cases.
     */
    private static class CustomClass {
        // No content needed – the class existence is sufficient for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The concrete class can be changed per test if needed.
        suppliedClass = String.class;
        factory = new ArrayFactory<>(suppliedClass);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help the garbage collector; not strictly required.
        factory = null;
        suppliedClass = null;
    }

    /**
     * Provides the basic set of classes defined in the first JSON group.
     */
    private static Stream<Arguments> basicTypesProvider() {
        return Stream.of(Arguments.of(Integer.class, "When ArrayFactory is constructed with Integer.class, getType() should return Integer.class."), Arguments.of(String.class, "When ArrayFactory is constructed with String.class, getType() should return String.class."), Arguments.of(CustomClass.class, "When ArrayFactory is constructed with a user‑defined class (CustomClass), getType() should return that class."), Arguments.of(Integer[].class, "When ArrayFactory is constructed with an array type (Integer[].class), getType() should correctly return the array class."), Arguments.of(int.class, "When ArrayFactory is constructed with a primitive type (int.class), getType() should return the primitive class object."));
    }

    /**
     * Provides the additional diverse set of types defined in the second JSON group.
     */
    private static Stream<Arguments> additionalTypesProvider() {
        return Stream.of(Arguments.of(double.class, "When ArrayFactory is constructed with the primitive type double.class, getType() should return double.class."), Arguments.of(boolean.class, "When ArrayFactory is constructed with the primitive type boolean.class, getType() should return boolean.class."), Arguments.of(char.class, "When ArrayFactory is constructed with the primitive type char.class, getType() should return char.class."), Arguments.of(long.class, "When ArrayFactory is constructed with the primitive type long.class, getType() should return long.class."), Arguments.of(short.class, "When ArrayFactory is constructed with the primitive type short.class, getType() should return short.class."), Arguments.of(byte.class, "When ArrayFactory is constructed with the primitive type byte.class, getType() should return byte.class."), Arguments.of(Void.class, "When ArrayFactory is constructed with Void.class (a reference type representing void), getType() should return Void.class."), Arguments.of(int[].class, "When ArrayFactory is constructed with a primitive array type (int[].class), getType() should correctly return the array class."), Arguments.of(int[][].class, "When ArrayFactory is constructed with a multi‑dimensional primitive array type (int[][].class), getType() should return the correct multi‑dimensional array class."), Arguments.of(List.class, "When ArrayFactory is constructed with an interface type (java.util.List.class), getType() should return the interface class object."), Arguments.of(AbstractList.class, "When ArrayFactory is constructed with an abstract class (java.util.AbstractList.class), getType() should return that abstract class."), Arguments.of(DayOfWeek.class, "When ArrayFactory is constructed with an enum type (java.time.DayOfWeek.class), getType() should return the enum class."), Arguments.of(Map.Entry.class, "When ArrayFactory is constructed with a nested static interface (java.util.Map.Entry.class), getType() should return the nested type."), Arguments.of(ArrayList.class, "When ArrayFactory is constructed with a concrete collection class (java.util.ArrayList.class), getType() should return that class."));
    }

    @Test
    @DisplayName("getType() returns the class supplied to the constructor")
    void testGetTypeReturnsSuppliedClass() {
        // When
        Class<?> result = factory.getType();
        // Then
        assertSame(suppliedClass, result, "ArrayFactory#getType() should return the exact Class instance supplied to the constructor");
    }

    @Test
    @DisplayName("getType() works with array component types")
    void testGetTypeWithArrayComponent() {
        // Arrange – use an array class (e.g., Integer[])
        suppliedClass = Integer[].class;
        factory = new ArrayFactory<>(suppliedClass);
        // Act
        Class<?> result = factory.getType();
        // Assert
        assertSame(suppliedClass, result, "ArrayFactory#getType() must correctly handle array Class objects");
    }

    @Test
    @DisplayName("getType() works with primitive wrapper classes")
    void testGetTypeWithPrimitiveWrapper() {
        // Arrange – use a primitive wrapper class
        suppliedClass = int.class;
        factory = new ArrayFactory<>(suppliedClass);
        // Act
        Class<?> result = factory.getType();
        // Assert
        assertSame(suppliedClass, result, "ArrayFactory#getType() should correctly return primitive Class objects");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("basicTypesProvider")
    @DisplayName("ArrayFactory#getType – basic type matrix")
    void testGetTypeBasicTypes(Class<?> typeUnderTest, String description) {
        // Arrange
        suppliedClass = typeUnderTest;
        factory = new ArrayFactory<>(suppliedClass);
        // Act
        Class<?> result = factory.getType();
        // Assert
        assertSame(suppliedClass, result, description);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("additionalTypesProvider")
    @DisplayName("ArrayFactory#getType – additional type matrix")
    void testGetTypeAdditionalTypes(Class<?> typeUnderTest, String description) {
        // Arrange
        suppliedClass = typeUnderTest;
        factory = new ArrayFactory<>(suppliedClass);
        // Act
        Class<?> result = factory.getType();
        // Assert
        assertSame(suppliedClass, result, description);
    }
}