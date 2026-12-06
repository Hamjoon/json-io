package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConvertableFactory_getType_Test {

    /**
     * Factory that should return {@link String}.class from {@code getType()}.
     */
    private ConvertableFactory<String> stringFactory;

    /**
     * Factory that should return {@link Integer}.class from {@code getType()}.
     */
    private ConvertableFactory<Integer> integerFactory;

    /**
     * Simple user‑defined class used to ensure that {@code getType()} works with
     * non‑standard, application‑specific types.
     */
    static class MyCustomClass {
        // No fields or methods required – the class exists solely for type identity testing.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise factories with concrete class arguments.
        stringFactory = new ConvertableFactory<>(String.class);
        integerFactory = new ConvertableFactory<>(Integer.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary but keeps the pattern consistent.
        stringFactory = null;
        integerFactory = null;
    }

    /**
     * Provides a stream of arguments: the class supplied to the constructor and the
     * expected result from {@code getType()}. The third case uses {@code null}
     * to verify the method tolerates a missing type.
     */
    private static Stream<Arguments> typeProvider() {
        return Stream.of(// case 1 – standard JDK class
        Arguments.of(String.class, String.class, "When constructed with String.class, getType() returns String.class"), // case 2 – user‑defined class
        Arguments.of(MyCustomClass.class, MyCustomClass.class, "When constructed with MyCustomClass.class, getType() returns MyCustomClass.class"), // case 3 – null argument
        Arguments.of(null, null, "When constructed with null, getType() returns null"));
    }

    @Test
    @DisplayName("getType() should return the class supplied to the constructor (String)")
    void getTypeReturnsSuppliedStringClass() {
        // Given: a ConvertableFactory created with String.class (already set up in @BeforeEach)
        // When
        Class<? extends String> result = stringFactory.getType();
        // Then
        assertNotNull(result, "The returned type should not be null");
        assertEquals(String.class, result, "getType() must return the exact class passed to the constructor");
    }

    @Test
    @DisplayName("getType() should return the class supplied to the constructor (Integer)")
    void getTypeReturnsSuppliedIntegerClass() {
        // Given: a ConvertableFactory created with Integer.class (already set up in @BeforeEach)
        // When
        Class<? extends Integer> result = integerFactory.getType();
        // Then
        assertNotNull(result, "The returned type should not be null");
        assertEquals(Integer.class, result, "getType() must return the exact class passed to the constructor");
    }

    @Test
    @DisplayName("getType() should correctly handle a subclass relationship")
    void getTypeWithSubclass() {
        // Given: a factory created with Number.class, but we request the type for a subclass (Integer)
        ConvertableFactory<Number> numberFactory = new ConvertableFactory<>(Number.class);
        // When
        Class<? extends Number> result = numberFactory.getType();
        // Then
        assertEquals(Number.class, result, "Factory should return the exact class it was constructed with, even if a subclass exists");
    }

    @Test
    @DisplayName("Constructor should allow null class argument and getType() should return null")
    void getTypeReturnsNullWhenConstructedWithNull() {
        // Given
        ConvertableFactory<Object> nullFactory = new ConvertableFactory<>(null);
        // When
        Class<? extends Object> result = nullFactory.getType();
        // Then
        assertNull(result, "When constructed with null, getType() should return null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("typeProvider")
    @DisplayName("Parameterized getType() verification for various class arguments")
    void parameterizedGetType(Class<?> suppliedClass, Class<?> expectedClass, String description) {
        // Given: a factory created with the supplied class (may be null)
        ConvertableFactory<Object> factory = new ConvertableFactory<>(suppliedClass);
        // When
        Class<?> actual = factory.getType();
        // Then
        if (expectedClass == null) {
            assertNull(actual, description);
        } else {
            assertNotNull(actual, description);
            assertEquals(expectedClass, actual, description);
        }
    }
}
