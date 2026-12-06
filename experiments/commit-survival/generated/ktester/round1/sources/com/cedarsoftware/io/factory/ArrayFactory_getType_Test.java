package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ArrayFactory_getType_Test {

    // Factories used in the tests
    private ArrayFactory<String> stringFactory;

    private ArrayFactory<int[]> intArrayFactory;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factories with concrete Class objects
        stringFactory = new ArrayFactory<>(String.class);
        intArrayFactory = new ArrayFactory<>(int[].class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (optional)
        stringFactory = null;
        intArrayFactory = null;
    }

    /**
     * Supplies a stream of arguments: the class to construct the factory with
     * and the expected result from {@code getType()}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> typeProvider() {
        return Stream.of(// standard reference type
        Arguments.of(String.class, String.class, "String.class should be returned unchanged"), // primitive type
        Arguments.of(int.class, int.class, "Primitive int.class should be returned unchanged"), // null argument – the factory is allowed to hold a null type
        Arguments.of(null, null, "Factory constructed with null should return null"));
    }

    @Test
    void getType_returnsConstructorSuppliedClass_forObjectType() {
        // given – factory created in @BeforeEach with String.class
        // when
        Class<?> result = stringFactory.getType();
        // then
        assertEquals(String.class, result, "getType() should return the class supplied to the constructor");
    }

    @Test
    void getType_returnsConstructorSuppliedClass_forArrayType() {
        // given – factory created in @BeforeEach with int[].class
        // when
        Class<?> result = intArrayFactory.getType();
        // then
        assertEquals(int[].class, result, "getType() should correctly handle array class types");
    }

    @Test
    void getType_isConsistentAcrossMultipleCalls() {
        // given – a fresh factory
        ArrayFactory<Double> doubleFactory = new ArrayFactory<>(Double.class);
        // when
        Class<?> firstCall = doubleFactory.getType();
        Class<?> secondCall = doubleFactory.getType();
        // then
        assertSame(firstCall, secondCall, "Multiple invocations of getType() should return the same Class instance");
        assertEquals(Double.class, firstCall);
    }

    @ParameterizedTest(name = "[{index}] getType() with constructor arg {0}")
    @MethodSource("typeProvider")
    void getType_returnsSuppliedClass_orNull(Class<?> constructorArg, Class<?> expected, String description) {
        // given – a factory built with the supplied constructor argument
        @SuppressWarnings({ "unchecked", "rawtypes" })
        ArrayFactory<?> factory = new ArrayFactory(constructorArg);
        // when
        Class<?> actual = factory.getType();
        // then
        assertEquals(expected, actual, description);
    }

    @Test
    void getType_multipleCalls_returnSameReference_forListClass() {
        // given – a factory for java.util.List (reference type)
        ArrayFactory<java.util.List> listFactory = new ArrayFactory<>(java.util.List.class);
        // when – invoke getType() several times
        Class<?> first = listFactory.getType();
        Class<?> second = listFactory.getType();
        Class<?> third = listFactory.getType();
        // then – all references must be identical (==)
        assertSame(first, second, "Second call should return the same Class instance as first");
        assertSame(first, third, "Third call should also return the same Class instance");
        assertEquals(java.util.List.class, first, "Returned Class should be java.util.List");
    }
}
