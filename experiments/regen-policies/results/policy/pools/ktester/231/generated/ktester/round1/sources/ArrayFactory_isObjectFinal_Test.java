package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ArrayFactory_isObjectFinal_Test {

    private ArrayFactory<?> factory;

    /**
     * Simple dummy class used solely for testing the generic type handling of
     * {@link ArrayFactory}.
     */
    private static class Dummy {
        // No fields or methods – just a placeholder type.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default initialisation – a concrete type is required for the generic.
        // The specific type does not matter for the isObjectFinal() contract.
        factory = new ArrayFactory<>(String.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup instance reference
        factory = null;
    }

    /**
     * Supplies a stream of {@link Class} objects representing different generic
     * type arguments to be used in the parameterized test.
     *
     * @return a stream of class objects
     */
    private static Stream<Class<?>> provideGenericTypes() {
        return Stream.of(String.class, Integer.class, Object.class, // A custom dummy class to increase coverage
        Dummy.class);
    }

    @Test
    void isObjectFinal_ShouldReturnTrue() {
        // Given: factory is initialised in @BeforeEach
        // When
        boolean result = factory.isObjectFinal();
        // Then
        assertTrue(result, "ArrayFactory.isObjectFinal() should always return true");
    }

    /**
     * Parameterized test that creates {@link ArrayFactory} instances with a range
     * of generic type arguments and asserts that {@code isObjectFinal()} still
     * returns {@code true}. This demonstrates that the method's return value is
     * independent of the generic type parameter.
     *
     * @param type the class used as the generic type argument for the factory
     */
    @ParameterizedTest(name = "isObjectFinal returns true for generic type {0}")
    @MethodSource("provideGenericTypes")
    void isObjectFinal_WithVariousGenericTypes_ReturnsTrue(Class<?> type) {
        // Re‑initialise the factory with the supplied generic type.
        factory = new ArrayFactory<>(type);
        // When
        boolean result = factory.isObjectFinal();
        // Then
        assertTrue(result, () -> "Expected true for generic type " + type.getSimpleName() + " but got false");
    }
}