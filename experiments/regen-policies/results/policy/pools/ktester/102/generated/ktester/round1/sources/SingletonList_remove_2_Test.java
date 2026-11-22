package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SingletonList_remove_2_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a SingletonList with a non‑null element for each test
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly required)
        singletonList = null;
    }

    /**
     * Supplies the set of index values described in the JSON test cases.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideIndices() {
        return Stream.of(// standard case
        arguments(0), // negative index
        arguments(-1), // index greater than size
        arguments(1), // extreme positive
        arguments(Integer.MAX_VALUE), // extreme negative
        arguments(Integer.MIN_VALUE), // another out‑of‑bounds positive
        arguments(2), // large positive far beyond size
        arguments(1000), // large negative
        arguments(-999));
    }

    @Test
    void remove_int_throwsUnsupportedOperationException() {
        // Given: a SingletonList with a single element (already prepared in @BeforeEach)
        // When / Then: invoking remove(int) must throw UnsupportedOperationException
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(0), "Expected remove(int) to throw UnsupportedOperationException");
        // Verify the exception message matches the contract
        assertEquals("Cannot remove items to SingletonList", ex.getMessage(), "Exception message should match the contract");
    }

    /**
     * Parameterized test that verifies the same exception is thrown for a variety of
     * index values, including negative, zero, positive, and extreme integer values.
     */
    @ParameterizedTest(name = "remove({0}) throws UnsupportedOperationException")
    @MethodSource("provideIndices")
    void remove_int_throwsUnsupportedOperationException_forVariousIndices(int index) {
        // When / Then: any index must result in UnsupportedOperationException with the correct message
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.remove(index), () -> "remove(" + index + ") should throw UnsupportedOperationException");
        assertEquals("Cannot remove items to SingletonList", ex.getMessage(), "Exception message should be consistent for index " + index);
    }
}
