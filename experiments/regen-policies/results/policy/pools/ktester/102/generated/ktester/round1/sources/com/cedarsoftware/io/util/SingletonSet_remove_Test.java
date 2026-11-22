package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonSet_remove_Test {

    private SingletonSet<String> singletonSetWithElement;

    private SingletonSet<String> emptySingletonSet;

    private static final String EXPECTED_MESSAGE = "Cannot remove item from singleton set";

    /**
     * Simple class whose {@code equals} method always returns {@code true}.
     * Used to verify that even a "matching" object does not bypass the immutability contract.
     */
    private static final class AlwaysEqual {

        @Override
        public boolean equals(Object obj) {
            return true;
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonSet containing a non‑null element
        singletonSetWithElement = new SingletonSet<>("test");
        // Initialise a SingletonSet using the no‑arg constructor (element will be UNINITIALIZED)
        emptySingletonSet = new SingletonSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly required)
        singletonSetWithElement = null;
        emptySingletonSet = null;
    }

    /**
     * Supplies a stream of arguments covering all cases described in the JSON test data.
     *
     * @return stream of {@link Arguments}
     */
    static Stream<Arguments> provideRemoveArguments() {
        // Helper objects used in the test cases
        Object alwaysEqual = new AlwaysEqual();
        Object stringBuilder = new StringBuilder("element");
        Object intArray = new int[] { 1, 2, 3 };
        return Stream.of(// null argument
        Arguments.of((Object) null), // element that would be present in the set
        Arguments.of("element"), // a different element
        Arguments.of("differentElement"), // argument of a different type (Integer)
        Arguments.of(12345), // a generic Object instance
        Arguments.of(new Object()), // StringBuilder with same textual content
        Arguments.of(stringBuilder), // object whose equals() always returns true
        Arguments.of(alwaysEqual), // the exact reference used to create the set (the literal "test")
        Arguments.of("test"), // an array object
        Arguments.of(intArray));
    }

    @Test
    void remove_ShouldThrowUnsupportedOperationException_WhenCalledOnNonEmptySingletonSet() {
        // given – the set is already prepared in @BeforeEach
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonSetWithElement.remove("any"));
    }

    @Test
    void remove_ShouldThrowUnsupportedOperationException_WhenCalledOnEmptySingletonSet() {
        // given – the empty set is already prepared in @BeforeEach
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> emptySingletonSet.remove("any"));
    }

    /**
     * Parameterized test that verifies {@code remove} throws the expected exception
     * (including the exact message) for a comprehensive set of argument values.
     *
     * @param o the argument passed to {@code remove}
     */
    @ParameterizedTest(name = "{index} => remove({0}) throws UnsupportedOperationException")
    @MethodSource("provideRemoveArguments")
    void remove_ShouldThrowUnsupportedOperationException_ForVariousInputs(Object o) {
        // Test against a non‑empty set
        UnsupportedOperationException ex1 = assertThrows(UnsupportedOperationException.class, () -> singletonSetWithElement.remove(o));
        assertEquals(EXPECTED_MESSAGE, ex1.getMessage(), "Exception message should match for non‑empty set");
        // Test against an empty set
        UnsupportedOperationException ex2 = assertThrows(UnsupportedOperationException.class, () -> emptySingletonSet.remove(o));
        assertEquals(EXPECTED_MESSAGE, ex2.getMessage(), "Exception message should match for empty set");
    }
}
